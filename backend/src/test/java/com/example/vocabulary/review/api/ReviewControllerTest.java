package com.example.vocabulary.review.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.vocabulary.common.error.GlobalExceptionHandler;
import com.example.vocabulary.common.error.RequestIdFilter;
import com.example.vocabulary.review.application.DueReviewItem;
import com.example.vocabulary.review.application.ReviewApplicationService;
import com.example.vocabulary.review.application.ReviewHistoryItem;
import com.example.vocabulary.review.application.ReviewStats;
import com.example.vocabulary.review.application.ReviewSubmissionResult;
import com.example.vocabulary.review.domain.ReviewRating;
import com.example.vocabulary.review.domain.ReviewSchedule;
import com.example.vocabulary.review.domain.ReviewState;
import com.example.vocabulary.review.domain.ReviewStatus;
import com.example.vocabulary.vocabulary.application.PagedResult;
import com.example.vocabulary.vocabulary.application.VocabularyItemNotFoundException;
import com.example.vocabulary.vocabulary.domain.TermType;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ReviewController.class)
@Import({GlobalExceptionHandler.class, RequestIdFilter.class})
class ReviewControllerTest {
    private static final Instant NOW = Instant.parse("2026-07-16T12:00:00Z");
    @Autowired MockMvc mockMvc;
    @MockBean ReviewApplicationService service;

    @Test void due_returns_complete_item_and_page_contract_without_writing() throws Exception {
        when(service.due(any())).thenReturn(new PagedResult<>(List.of(due()), 0, 20, 1, 1));
        mockMvc.perform(get("/api/reviews/due")).andExpect(status().isOk()).andExpect(jsonPath("$.page").value(0)).andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.content[0].id").value(7)).andExpect(jsonPath("$.content[0].term").value("recall"))
            .andExpect(jsonPath("$.content[0].termType").value("WORD")).andExpect(jsonPath("$.content[0].phonetic").value("/rɪˈkɔːl/"))
            .andExpect(jsonPath("$.content[0].meaningZh").value("回忆")).andExpect(jsonPath("$.content[0].reviewStatus").value("NEW"))
            .andExpect(jsonPath("$.content[0].familiarityLevel").value(0)).andExpect(jsonPath("$.content[0].reviewCount").value(0))
            .andExpect(jsonPath("$.content[0].correctCount").value(0)).andExpect(jsonPath("$.content[0].incorrectCount").value(0))
            .andExpect(jsonPath("$.content[0].consecutiveCorrectCount").value(0)).andExpect(jsonPath("$.content[0].lastReviewedAt").doesNotExist()).andExpect(jsonPath("$.content[0].nextReviewAt").value(NOW.toString()));
        verify(service).due(any());
    }

    @Test void due_supports_empty_and_rejects_invalid_pagination() throws Exception {
        when(service.due(any())).thenReturn(new PagedResult<>(List.of(), 0, 20, 0, 0));
        mockMvc.perform(get("/api/reviews/due")).andExpect(status().isOk()).andExpect(jsonPath("$.content").isEmpty());
        mockMvc.perform(get("/api/reviews/due?page=-1")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        mockMvc.perform(get("/api/reviews/due?size=0")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/reviews/due?size=101")).andExpect(status().isBadRequest());
    }

    @Test void due_count_is_a_json_object_for_nonzero_and_zero() throws Exception {
        when(service.dueCount()).thenReturn(3L); mockMvc.perform(get("/api/reviews/due/count")).andExpect(status().isOk()).andExpect(jsonPath("$.count").value(3));
        when(service.dueCount()).thenReturn(0L); mockMvc.perform(get("/api/reviews/due/count")).andExpect(status().isOk()).andExpect(jsonPath("$.count").value(0));
    }

    @Test void submits_all_ratings_and_exposes_full_response() throws Exception {
        for (ReviewRating rating : ReviewRating.values()) {
            when(service.submit(eq(7L), eq(rating))).thenReturn(submission(rating));
            mockMvc.perform(post("/api/reviews/7").contentType(MediaType.APPLICATION_JSON).content("{\"rating\":\"" + rating + "\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.vocabularyItemId").value(7)).andExpect(jsonPath("$.term").value("recall"))
                .andExpect(jsonPath("$.rating").value(rating.name())).andExpect(jsonPath("$.previousStatus").value("NEW"))
                .andExpect(jsonPath("$.newStatus").exists()).andExpect(jsonPath("$.previousFamiliarityLevel").value(0))
                .andExpect(jsonPath("$.newFamiliarityLevel").exists()).andExpect(jsonPath("$.reviewCount").value(1))
                .andExpect(jsonPath("$.correctCount").exists()).andExpect(jsonPath("$.incorrectCount").exists())
                .andExpect(jsonPath("$.consecutiveCorrectCount").exists()).andExpect(jsonPath("$.lastReviewedAt").value(NOW.toString())).andExpect(jsonPath("$.nextReviewAt").exists());
        }
    }

    @Test void review_validation_and_not_found_use_stable_errors() throws Exception {
        mockMvc.perform(post("/api/reviews/7").contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        mockMvc.perform(post("/api/reviews/7").contentType(MediaType.APPLICATION_JSON).content("{\"rating\":\"NOPE\"}")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_REVIEW_RATING"));
        mockMvc.perform(post("/api/reviews/7").contentType(MediaType.APPLICATION_JSON).content("{")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_REVIEW_RATING"));
        when(service.submit(eq(404L), any())).thenThrow(new VocabularyItemNotFoundException());
        mockMvc.perform(post("/api/reviews/404").contentType(MediaType.APPLICATION_JSON).content("{\"rating\":\"GOOD\"}")).andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("VOCABULARY_ITEM_NOT_FOUND"));
    }

    @Test void stats_returns_all_fields_and_history_filters_and_contract() throws Exception {
        when(service.stats()).thenReturn(new ReviewStats(4,2,1,1,1,1,3,1,1,1,0,3,1));
        mockMvc.perform(get("/api/reviews/stats")).andExpect(status().isOk()).andExpect(jsonPath("$.totalVocabulary").value(4)).andExpect(jsonPath("$.dueNow").value(2)).andExpect(jsonPath("$.newCount").value(1)).andExpect(jsonPath("$.masteredCount").value(1)).andExpect(jsonPath("$.correctToday").value(3)).andExpect(jsonPath("$.incorrectToday").value(1));
        when(service.history(eq(ReviewRating.GOOD), eq(7L), any())).thenReturn(new PagedResult<>(List.of(history()),0,20,1,1));
        mockMvc.perform(get("/api/reviews/history?rating=GOOD&vocabularyItemId=7")).andExpect(status().isOk()).andExpect(jsonPath("$.content[0].term").value("recall")).andExpect(jsonPath("$.content[0].rating").value("GOOD")).andExpect(jsonPath("$.content[0].previousStatus").value("NEW")).andExpect(jsonPath("$.content[0].reviewedAt").value(NOW.toString()));
        mockMvc.perform(get("/api/reviews/history?rating=NOPE")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_REVIEW_RATING"));
    }

    private DueReviewItem due() { return new DueReviewItem(7,"recall",TermType.WORD,"/rɪˈkɔːl/",null,"回忆",null,null,ReviewStatus.NEW,0,0,0,0,0,null,NOW); }
    private ReviewSubmissionResult submission(ReviewRating rating) { ReviewSchedule s = new ReviewSchedule(rating == ReviewRating.AGAIN ? 0 : 1,1,rating == ReviewRating.AGAIN ? 0 : 1,rating == ReviewRating.AGAIN ? 1 : 0,rating == ReviewRating.AGAIN ? 0 : 1,rating == ReviewRating.AGAIN ? ReviewStatus.LEARNING : ReviewStatus.LEARNING,NOW,NOW.plusSeconds(600)); return new ReviewSubmissionResult(7,"recall",rating,new ReviewState(0,0,0,0,0,ReviewStatus.NEW),s); }
    private ReviewHistoryItem history() { return new ReviewHistoryItem(1,7,"recall",TermType.WORD,ReviewRating.GOOD,ReviewStatus.NEW,ReviewStatus.LEARNING,0,1,0,1,NOW,NOW.plusSeconds(86400)); }
}
