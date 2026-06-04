package com.hivel.performance.repository;

import com.hivel.performance.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    /**
     * Filter employees by department whose average review rating is >= minRating.
     * Uses a LEFT JOIN so employees with no reviews are excluded (avg is null).
     */
    @Query("""
        SELECT e FROM Employee e
        JOIN PerformanceReview r ON r.employee = e
        WHERE e.department = :department
        GROUP BY e
        HAVING AVG(r.rating) >= :minRating
        """)
    List<Employee> findByDepartmentAndMinAvgRating(
            @Param("department") String department,
            @Param("minRating") double minRating);
}
