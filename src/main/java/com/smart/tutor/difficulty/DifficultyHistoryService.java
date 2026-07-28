package com.smart.tutor.difficulty;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DifficultyHistoryService {

    private final DifficultyHistoryRepository repository;

    public DifficultyHistoryService(DifficultyHistoryRepository repository) {
        this.repository = repository;
    }

    public DifficultyHistory record(DifficultyProfile profile) {
        DifficultyHistory history = new DifficultyHistory();
        history.setDifficultyId(profile.difficultyId());
        history.setStudentId(profile.studentId());
        history.setRecommendedDifficulty(profile.recommendedDifficulty().name());
        history.setChallengeScoreValue(profile.challengeScore().value());
        history.setChallengeScoreBand(profile.challengeScore().band().name());
        history.setConfidenceValue(profile.confidence().value());
        history.setConfidenceBand(profile.confidence().band().name());
        history.setExplanation(profile.explanation());
        history.setSupportingFactors(profile.supportingFactors());
        history.setHighlights(profile.adaptationSummary().highlights());
        history.setGeneratedAt(profile.timestamp());
        return repository.save(history);
    }

    public List<DifficultyHistory> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<DifficultyHistory> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }
}
