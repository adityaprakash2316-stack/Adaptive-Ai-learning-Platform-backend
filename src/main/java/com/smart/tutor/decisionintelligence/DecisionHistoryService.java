package com.smart.tutor.decisionintelligence;

import com.smart.tutor.model.DecisionHistory;
import com.smart.tutor.repository.DecisionHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DecisionHistoryService {

    private final DecisionHistoryRepository repository;

    public DecisionHistoryService(DecisionHistoryRepository repository) {
        this.repository = repository;
    }

    public DecisionHistory record(Decision decision) {
        DecisionHistory history = new DecisionHistory();
        history.setDecisionId(decision.decisionId());
        history.setStudentId(decision.studentId());
        history.setChosenAction(decision.chosenAction().name());
        history.setConfidenceScore(decision.confidence().score());
        history.setConfidenceBand(decision.confidence().band().name());
        history.setSummary(decision.explanation().summary());
        history.setGeneratedAt(decision.generatedAt());
        return repository.save(history);
    }

    public List<DecisionHistory> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<DecisionHistory> recent() {
        return repository.findTop200ByOrderByCreatedAtDesc();
    }
}
