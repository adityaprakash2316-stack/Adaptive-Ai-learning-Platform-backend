package com.smart.tutor.difficulty;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface DifficultyHistoryRepository extends JpaRepository<DifficultyHistory, Long> {

    List<DifficultyHistory> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<DifficultyHistory> findTop50ByOrderByCreatedAtDesc();

    @Query("SELECT AVG(h.challengeScoreValue) FROM DifficultyHistory h")
    Double averageChallengeScoreValue();

    @Query("SELECT AVG(h.confidenceValue) FROM DifficultyHistory h")
    Double averageConfidenceValue();

    @Query("SELECT h.recommendedDifficulty, COUNT(h) FROM DifficultyHistory h GROUP BY h.recommendedDifficulty")
    List<Object[]> difficultyDistributionRaw();

    @Query("SELECT h.challengeScoreBand, COUNT(h) FROM DifficultyHistory h GROUP BY h.challengeScoreBand")
    List<Object[]> challengeScoreDistributionRaw();
}
