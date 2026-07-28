package com.smart.tutor.adaptation;

import com.smart.tutor.adaptation.dto.AdaptationDTO;
import org.springframework.stereotype.Component;

@Component
public class AdaptationMapper {

    public AdaptationDTO toDto(AdaptationResult result) {
        return new AdaptationDTO(
                result.adaptationId(),
                result.studentId(),
                result.tutorSessionId(),
                result.updatedMemorySummary().state().name(),
                result.updatedMemorySummary().overallSessionPerformance(),
                result.updatedLearningProfile().motivationScoreAfter(),
                result.updatedLearningProfile().persistenceScoreAfter(),
                result.knowledgeGraphChanges().conceptsReinforced(),
                result.knowledgeGraphChanges().conceptsFlaggedWeak(),
                result.updatedMemorySummary().conversationTurnCount(),
                result.updatedMemorySummary().lessonDeliveryCount(),
                result.behaviorUpdates().behaviorId(),
                result.featureUpdates().featureStoreId(),
                result.featureUpdates().featuresUpdated(),
                result.adaptationSummary().headline(),
                result.adaptationSummary().highlights(),
                result.timestamp());
    }
}
