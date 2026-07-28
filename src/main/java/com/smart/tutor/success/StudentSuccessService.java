package com.smart.tutor.success;

import com.smart.tutor.model.Intervention;
import com.smart.tutor.model.StudentSuccessScoreHistory;
import com.smart.tutor.repository.InterventionRepository;
import com.smart.tutor.repository.StudentSuccessScoreHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class StudentSuccessService {

    private final StudentSuccessScoreCalculator scoreCalculator;
    private final StudentRiskAnalyzer riskAnalyzer;
    private final InterventionGenerator interventionGenerator;
    private final InterventionRepository interventionRepository;
    private final StudentSuccessScoreHistoryRepository scoreHistoryRepository;

    public StudentSuccessService(StudentSuccessScoreCalculator scoreCalculator, StudentRiskAnalyzer riskAnalyzer,
                                  InterventionGenerator interventionGenerator,
                                  InterventionRepository interventionRepository,
                                  StudentSuccessScoreHistoryRepository scoreHistoryRepository) {
        this.scoreCalculator = scoreCalculator;
        this.riskAnalyzer = riskAnalyzer;
        this.interventionGenerator = interventionGenerator;
        this.interventionRepository = interventionRepository;
        this.scoreHistoryRepository = scoreHistoryRepository;
    }

    public StudentSuccessScore score(Long studentId) {
        StudentSuccessScore score = scoreCalculator.compute(studentId);
        scoreHistoryRepository.save(toHistory(studentId, score));
        return score;
    }

    public List<StudentSuccessScoreHistory> scoreHistory(Long studentId) {
        return scoreHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public StudentRiskProfile risk(Long studentId) {
        return riskAnalyzer.analyze(studentId);
    }

    public List<Intervention> interventions(Long studentId) {
        return interventionRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<Intervention> generateInterventions(Long studentId) {
        StudentRiskProfile riskProfile = risk(studentId);
        return interventionGenerator.generate(riskProfile);
    }

    public StudentSuccessDashboard dashboard(Long studentId) {
        Objects.requireNonNull(studentId, "studentId");
        return new StudentSuccessDashboard(studentId, scoreCalculator.compute(studentId), risk(studentId),
                interventions(studentId));
    }

    private static StudentSuccessScoreHistory toHistory(Long studentId, StudentSuccessScore score) {
        StudentSuccessScoreHistory history = new StudentSuccessScoreHistory();
        history.setStudentId(studentId);
        history.setAcademicSuccess(score.academicSuccess());
        history.setLearningProgress(score.learningProgress());
        history.setEngagement(score.engagement());
        history.setConsistency(score.consistency());
        history.setCompletion(score.completion());
        history.setKnowledgeGrowth(score.knowledgeGrowth());
        history.setSkillMastery(score.skillMastery());
        history.setOverallSuccessIndex(score.overallSuccessIndex());
        history.setComputedAt(score.computedAt());
        return history;
    }
}
