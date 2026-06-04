package com.hivel.performance.repository;

import com.hivel.performance.entity.Goal;
import com.hivel.performance.entity.Goal.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface GoalRepository extends JpaRepository<Goal, Long> {

    long countByCycleIdAndStatus(Long cycleId, Status status);

    /**
     * Count all goals for a cycle regardless of status (useful for summary).
     */
    @Query("SELECT COUNT(g) FROM Goal g WHERE g.cycle.id = :cycleId")
    long countByCycleId(@Param("cycleId") Long cycleId);
}
