package com.example.vocabulary.vocabulary.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.vocabulary.common.error.GlobalExceptionHandler;
import com.example.vocabulary.common.error.RequestIdFilter;
import com.example.vocabulary.vocabulary.application.VocabularyApplicationService;
import com.example.vocabulary.vocabulary.application.VocabularyItemResult;
import com.example.vocabulary.vocabulary.domain.TermType;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(VocabularyController.class)
@Import({GlobalExceptionHandler.class, RequestIdFilter.class})
class VocabularyControllerTest {
    @Autowired MockMvc mockMvc;
    @MockBean VocabularyApplicationService service;
    @Test void returns_validation_error_contract_for_blank_term() throws Exception {
        mockMvc.perform(post("/api/vocabulary-items").contentType(MediaType.APPLICATION_JSON).content("{\"term\":\"\",\"termType\":\"WORD\",\"meaningZh\":\"x\"}"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR")).andExpect(jsonPath("$.fieldErrors[0].field").value("term"));
    }
    @Test void creates_item_through_service() throws Exception {
        Instant now = Instant.parse("2026-07-15T20:30:00Z");
        when(service.upsert(any())).thenReturn(new VocabularyItemResult(1L, "unwind", "unwind", TermType.WORD, null, "verb", "放松", null, null, 1, now, now, now, now, true));
        mockMvc.perform(post("/api/vocabulary-items").contentType(MediaType.APPLICATION_JSON).content("{\"term\":\"unwind\",\"termType\":\"WORD\",\"meaningZh\":\"放松\"}"))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(1)).andExpect(jsonPath("$.created").value(true));
    }
    @Test void detail_includes_read_only_review_defaults() throws Exception {
        Instant now = Instant.parse("2026-07-15T20:30:00Z");
        when(service.getById(1L)).thenReturn(new VocabularyItemResult(1L, "unwind", "unwind", TermType.WORD, null, "verb", "放松", null, null, 1, now, now, now, now, true));
        mockMvc.perform(get("/api/vocabulary-items/1"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.reviewStatus").value("NEW"))
            .andExpect(jsonPath("$.familiarityLevel").value(0)).andExpect(jsonPath("$.reviewCount").value(0))
            .andExpect(jsonPath("$.correctCount").value(0)).andExpect(jsonPath("$.incorrectCount").value(0))
            .andExpect(jsonPath("$.consecutiveCorrectCount").value(0)).andExpect(jsonPath("$.lastReviewedAt").doesNotExist())
            .andExpect(jsonPath("$.nextReviewAt").value(now.toString()));
    }
}
