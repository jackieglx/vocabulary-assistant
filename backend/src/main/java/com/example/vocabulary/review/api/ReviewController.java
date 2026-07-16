package com.example.vocabulary.review.api;
import com.example.vocabulary.review.api.dto.ReviewResponses;
import com.example.vocabulary.review.api.dto.SubmitReviewRequest;
import com.example.vocabulary.review.application.ReviewApplicationService;
import com.example.vocabulary.review.domain.ReviewRating;
import com.example.vocabulary.vocabulary.application.PagedResult;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/reviews") public class ReviewController {
 private final ReviewApplicationService service; public ReviewController(ReviewApplicationService service){this.service=service;}
 @GetMapping("/due") ReviewResponses.Page<ReviewResponses.Due> due(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size,@RequestParam(defaultValue="nextReviewAt,asc") String sort){return page(service.due(pageable(page,size,sort)),ReviewResponses::due);}
 @GetMapping("/due/count") ReviewResponses.Count dueCount(){return new ReviewResponses.Count(service.dueCount());}
 @PostMapping("/{id}") ReviewResponses.Submission submit(@PathVariable long id,@Valid @RequestBody SubmitReviewRequest request){return ReviewResponses.submission(service.submit(id,request.rating()));}
 @GetMapping("/stats") ReviewResponses.Stats stats(){return ReviewResponses.stats(service.stats());}
 @GetMapping("/history") ReviewResponses.Page<ReviewResponses.History> history(@RequestParam(required=false) ReviewRating rating,@RequestParam(required=false) Long vocabularyItemId,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size,@RequestParam(defaultValue="reviewedAt,desc") String sort){return page(service.history(rating,vocabularyItemId,pageable(page,size,sort)),ReviewResponses::history);}
 private org.springframework.data.domain.Pageable pageable(int page,int size,String sort){if(page<0||size<1||size>100)throw new IllegalArgumentException("invalid pagination");String[] p=sort.split(",",-1);if(p.length>2||!(p[0].equals("nextReviewAt")||p[0].equals("reviewedAt")))throw new IllegalArgumentException("invalid sort property");return PageRequest.of(page,size,Sort.by(p.length==2?Sort.Direction.fromString(p[1]):Sort.Direction.ASC,p[0]));}
 private <T,R> ReviewResponses.Page<R> page(PagedResult<T> p,java.util.function.Function<T,R> map){return new ReviewResponses.Page<>(p.content().stream().map(map).toList(),p.page(),p.size(),p.totalElements(),p.totalPages());}
}
