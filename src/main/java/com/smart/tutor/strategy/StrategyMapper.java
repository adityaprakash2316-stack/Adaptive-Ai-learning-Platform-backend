package com.smart.tutor.strategy;
import com.smart.tutor.strategy.dto.StrategyDTO;
import org.springframework.stereotype.Component;
import java.util.List;
/**
 * Strategy Mapper (Chapter 9D -- Strategy Selection Engine).
 *
 * Flattens a {@link StrategyResult} into a {@link StrategyDTO} for the
 * API layer -- same Mapper Pattern role {@code LearningDiagnosisMapper}
 * plays in Chapter 9C. Contains no logic beyond field-by-field
 * flattening; every value it copies was already computed by {@link
 * StrategyAnalyzer}/{@link StrategySelector}/{@link StrategyFactory}.
 */
@Component
public class StrategyMapper {
    public StrategyDTO toDto(StrategyResult result) {
        StrategyDTO dto = new StrategyDTO();
        dto.setStrategyId(result.strategyId());
        dto.setStudentId(result.studentId());
        dto.setSessionId(result.sessionId());
        dto.setDiagnosisId(result.diagnosisId());
        dto.setSelectedStrategy(result.selectedStrategy().name());
        dto.setRankingScore(result.rankingScore());
        dto.setSelectionReason(result.selectionReason());
        dto.setConfidenceOverall(result.confidence().overall());
        dto.setDiagnosisReliability(result.confidence().diagnosisReliability());
        dto.setRankingMargin(result.confidence().rankingMargin());
        dto.setAlternativeStrategies(result.alternativeStrategies().stream().map(Enum::name).toList());
        dto.setHeadline(result.teacherSummary().headline());
        dto.setHighlights(result.teacherSummary().highlights());
        dto.setTimestamp(result.timestamp());
        return dto;
    }
}
