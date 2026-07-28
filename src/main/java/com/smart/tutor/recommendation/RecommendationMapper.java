package com.smart.tutor.recommendation;

import com.smart.tutor.recommendation.dto.RecommendationDTO;
import org.springframework.stereotype.Component;

@Component
public class RecommendationMapper {

    public RecommendationDTO toDto(RecommendationResult result) {
        return new RecommendationDTO(
                result.recommendationId(),
                result.studentId(),
                result.recommendedTopics(),
                result.recommendedPractice(),
                result.recommendedRevision(),
                result.recommendedResources(),
                result.priority(),
                result.score().value(),
                result.score().band(),
                result.confidence().value(),
                result.confidence().band(),
                result.reasons(),
                result.summary().headline(),
                result.summary().highlights(),
                result.timestamp());
    }
}
