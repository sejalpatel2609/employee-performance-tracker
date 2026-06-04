package com.hivel.performance.repository;

import com.hivel.performance.entity.PerformanceReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PerformanceReviewRepository extends JpaRepository<PerformanceReview, Long> {

    /**
     * Fetch all reviews for an employee, eagerly loading cycle to avoid N+1.
     */
    @Query("""
        SELECT r FROM PerformanceReview r
        JOIN FETCH r.cycle
        WHERE r.employee.id = :employeeId
        ORDER BY r.submittedAt DESC
        """)
    List<PerformanceReview> findByEmployeeIdWithCycle(@Param("employeeId") Long employeeId);

    /**
     * Average rating across all reviews in a cycle.
     */
    @Query("SELECT AVG(r.rating) FROM PerformanceReview r WHERE r.cycle.id = :cycleId")
    Double avgRatingByCycle(@Param("cycleId") Long cycleId);

    /**
     * Employee with the highest average rating in a cycle.
     * Returns [employeeId, employeeName, avgRating].
     */
    @Query("""
        SELECT r.employee.id, r.employee.name, AVG(r.rating)
        FROM PerformanceReview r
        WHERE r.cycle.id = :cycleId
        GROUP BY r.employee.id, r.employee.name
        ORDER BY AVG(r.rating) DESC
        LIMIT 1
        """)
    Object[] topPerformerByCycle(@Param("cycleId") Long cycleId);
}
