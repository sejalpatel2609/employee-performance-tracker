package com.hivel.performance.controller;

import com.hivel.performance.dto.Requests.CreateEmployeeRequest;
import com.hivel.performance.dto.Responses.EmployeeResponse;
import com.hivel.performance.dto.Responses.ReviewResponse;
import com.hivel.performance.service.EmployeeService;
import com.hivel.performance.service.ReviewService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;
    private final ReviewService   reviewService;

    /** POST /employees */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeResponse createEmployee(@Valid @RequestBody CreateEmployeeRequest req) {
        return employeeService.createEmployee(req);
    }

    /** GET /employees/{id}/reviews */
    @GetMapping("/{id}/reviews")
    public List<ReviewResponse> getReviews(@PathVariable Long id) {
        return reviewService.getReviewsByEmployee(id);
    }

    /** GET /employees?department={dept}&minRating={x} */
    @GetMapping
    public List<EmployeeResponse> filterEmployees(
            @RequestParam String department,
            @RequestParam @Min(1) @Max(5) double minRating) {
        return employeeService.filterByDepartmentAndMinRating(department, minRating);
    }
}
