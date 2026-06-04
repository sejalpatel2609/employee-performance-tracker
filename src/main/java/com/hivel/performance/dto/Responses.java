package com.hivel.performance.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

// ── Request DTOs ──────────────────────────────────────────────

// ── Response DTOs ─────────────────────────────────────────────

public final class Responses {

    public record EmployeeResponse(
            Long id,
            String name,
            String department,
            String role,
            LocalDate joiningDate
    ) {}

    public record ReviewResponse(
            Long id,
            Long cycleId,
            String cycleName,
            Integer rating,
            String reviewerNotes,
            LocalDateTime submittedAt
    ) {}

    public record CycleSummaryResponse(
            Long cycleId,
            String cycleName,
            Double averageRating,
            TopPerformer topPerformer,
            long completedGoals,
            long missedGoals,
            long totalGoals
    ) {
        public record TopPerformer(Long employeeId, String name, Double avgRating) {}
    }

    public record EmployeeWithAvgRating(
            Long id,
            String name,
            String department,
            String role,
            LocalDate joiningDate
    ) {}
}
