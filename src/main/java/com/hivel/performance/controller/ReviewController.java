package com.hivel.performance.controller;

import com.hivel.performance.dto.Requests.SubmitReviewRequest;
import com.hivel.performance.dto.Responses.CycleSummaryResponse;
import com.hivel.performance.dto.Responses.ReviewResponse;
import com.hivel.performance.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    /** POST /reviews */
    @PostMapping("/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse submitReview(@Valid @RequestBody SubmitReviewRequest req) {
        return reviewService.submitReview(req);
    }

    /** GET /cycles/{id}/summary */
    @GetMapping("/cycles/{id}/summary")
    public CycleSummaryResponse getCycleSummary(@PathVariable Long id) {
        return reviewService.getCycleSummary(id);
    }
}
