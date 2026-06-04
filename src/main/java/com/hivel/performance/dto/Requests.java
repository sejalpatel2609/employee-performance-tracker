package com.hivel.performance.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public final class Requests {

    public record CreateEmployeeRequest(
            @NotBlank @Size(max = 150) String name,
            @NotBlank @Size(max = 100) String department,
            @NotBlank @Size(max = 100) String role,
            @NotNull @PastOrPresent LocalDate joiningDate
    ) {
    }

    public record SubmitReviewRequest(
            @NotNull Long employeeId,
            @NotNull Long cycleId,
            @NotNull @Min(1) @Max(5) Integer rating,
            String reviewerNotes
    ) {
    }
}
