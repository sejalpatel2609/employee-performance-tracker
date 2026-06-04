package com.hivel.performance.service;

import com.hivel.performance.dto.Requests.SubmitReviewRequest;
import com.hivel.performance.dto.Responses.CycleSummaryResponse;
import com.hivel.performance.dto.Responses.ReviewResponse;
import com.hivel.performance.entity.Goal;
import com.hivel.performance.entity.PerformanceReview;
import com.hivel.performance.entity.ReviewCycle;
import com.hivel.performance.exception.ResourceNotFoundException;
import com.hivel.performance.repository.GoalRepository;
import com.hivel.performance.repository.PerformanceReviewRepository;
import com.hivel.performance.repository.ReviewCycleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final PerformanceReviewRepository reviewRepository;
    private final ReviewCycleRepository cycleRepository;
    private final GoalRepository goalRepository;
    private final EmployeeService employeeService;

    @Transactional
    public ReviewResponse submitReview(SubmitReviewRequest req) {
        var employee = employeeService.getOrThrow(req.employeeId());
        var cycle    = getCycleOrThrow(req.cycleId());

        PerformanceReview review = PerformanceReview.builder()
                .employee(employee)
                .cycle(cycle)
                .rating(req.rating())
                .reviewerNotes(req.reviewerNotes())
                .build();

        return toReviewResponse(reviewRepository.save(review));
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getReviewsByEmployee(Long employeeId) {
        // Verify employee exists first
        employeeService.getOrThrow(employeeId);
        return reviewRepository.findByEmployeeIdWithCycle(employeeId)
                .stream()
                .map(this::toReviewResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CycleSummaryResponse getCycleSummary(Long cycleId) {
        ReviewCycle cycle = getCycleOrThrow(cycleId);

        Double avgRating  = reviewRepository.avgRatingByCycle(cycleId);
        Object[] topRow   = reviewRepository.topPerformerByCycle(cycleId);
        long completed    = goalRepository.countByCycleIdAndStatus(cycleId, Goal.Status.completed);
        long missed       = goalRepository.countByCycleIdAndStatus(cycleId, Goal.Status.missed);
        long total        = goalRepository.countByCycleId(cycleId);

        CycleSummaryResponse.TopPerformer topPerformer = null;
        if (topRow != null) {
            topPerformer = new CycleSummaryResponse.TopPerformer(
                    ((Number) topRow[0]).longValue(),
                    (String) topRow[1],
                    ((Number) topRow[2]).doubleValue()
            );
        }

        return new CycleSummaryResponse(
                cycle.getId(),
                cycle.getName(),
                avgRating,
                topPerformer,
                completed,
                missed,
                total
        );
    }

    private ReviewCycle getCycleOrThrow(Long cycleId) {
        return cycleRepository.findById(cycleId)
                .orElseThrow(() -> new ResourceNotFoundException("ReviewCycle", cycleId));
    }

    private ReviewResponse toReviewResponse(PerformanceReview r) {
        return new ReviewResponse(
                r.getId(),
                r.getCycle().getId(),
                r.getCycle().getName(),
                r.getRating(),
                r.getReviewerNotes(),
                r.getSubmittedAt()
        );
    }
}
