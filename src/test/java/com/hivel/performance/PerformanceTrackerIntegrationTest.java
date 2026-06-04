package com.hivel.performance;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hivel.performance.dto.Dtos.Requests.CreateEmployeeRequest;
import com.hivel.performance.dto.Dtos.Requests.SubmitReviewRequest;
import com.hivel.performance.entity.ReviewCycle;
import com.hivel.performance.repository.ReviewCycleRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class PerformanceTrackerIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired ReviewCycleRepository cycleRepo;

    @Test
    void createEmployeeAndSubmitReview() throws Exception {
        // 1. Create a review cycle directly (no endpoint for this in spec)
        ReviewCycle cycle = cycleRepo.save(ReviewCycle.builder()
                .name("Q1 2025")
                .startDate(LocalDate.of(2025, 1, 1))
                .endDate(LocalDate.of(2025, 3, 31))
                .build());

        // 2. Create employee
        var createReq = new CreateEmployeeRequest("Alice", "Engineering", "SDE-2", LocalDate.of(2022, 6, 1));
        var result = mvc.perform(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(createReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andReturn();

        Long empId = mapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();

        // 3. Submit review
        var reviewReq = new SubmitReviewRequest(empId, cycle.getId(), 4, "Good quarter");
        mvc.perform(post("/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(reviewReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rating").value(4));

        // 4. Get reviews for employee
        mvc.perform(get("/employees/{id}/reviews", empId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].cycleName").value("Q1 2025"));

        // 5. Cycle summary
        mvc.perform(get("/cycles/{id}/summary", cycle.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.averageRating").value(4.0));
    }

    @Test
    void returns404ForUnknownEmployee() throws Exception {
        mvc.perform(get("/employees/9999/reviews"))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidRating() throws Exception {
        var req = new SubmitReviewRequest(1L, 1L, 6, "Too high");
        mvc.perform(post("/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }
}
