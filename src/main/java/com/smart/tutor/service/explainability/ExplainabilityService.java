package com.smart.tutor.service.explainability;

import com.smart.tutor.model.ExplainabilityRecord;
import com.smart.tutor.repository.ExplainabilityRecordRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Owns persistence of explainability records. Deliberately dumb -- all the
 * "when do we write one of these" logic lives in AgentOrchestrator, which
 * is the only caller. Kept as its own class (rather than folding into
 * AgentOrchestrator) so teacher-dashboard read paths can depend on this
 * without depending on the whole orchestration layer.
 */
@Service
public class ExplainabilityService {

    private final ExplainabilityRecordRepository repository;

    public ExplainabilityService(ExplainabilityRecordRepository repository) {
        this.repository = repository;
    }

    public ExplainabilityRecord record(String agentName, Long studentId, Long sessionId, Long conceptId,
                                        String decisionSummary, String reasoning, Double confidence,
                                        ExplainabilityRecord.Outcome outcome) {
        ExplainabilityRecord record = new ExplainabilityRecord();
        record.setAgentName(agentName);
        record.setStudentId(studentId);
        record.setSessionId(sessionId);
        record.setConceptId(conceptId);
        record.setDecisionSummary(decisionSummary);
        record.setReasoning(reasoning);
        record.setConfidence(confidence);
        record.setOutcome(outcome);
        return repository.save(record);
    }

    public List<ExplainabilityRecord> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<ExplainabilityRecord> forSession(Long sessionId) {
        return repository.findBySessionIdOrderByCreatedAtDesc(sessionId);
    }

    public List<ExplainabilityRecord> forAgent(String agentName) {
        return repository.findByAgentNameOrderByCreatedAtDesc(agentName);
    }

    public List<ExplainabilityRecord> fallbacksOnly() {
        return repository.findByOutcomeOrderByCreatedAtDesc(ExplainabilityRecord.Outcome.FALLBACK);
    }
}
