package com.smart.tutor.learningpath;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface LearningPathHistoryRepository extends JpaRepository<LearningPathHistory, Long> {

    List<LearningPathHistory> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<LearningPathHistory> findTop50ByOrderByCreatedAtDesc();

    @Query("SELECT AVG(h.goalCount) FROM LearningPathHistory h")
    Double averageGoalCount();

    @Query("SELECT AVG(h.milestoneCount) FROM LearningPathHistory h")
    Double averageMilestoneCount();

    @Query("SELECT h.primaryGoalType, COUNT(h) FROM LearningPathHistory h GROUP BY h.primaryGoalType")
    List<Object[]> primaryGoalTypeDistributionRaw();
}
