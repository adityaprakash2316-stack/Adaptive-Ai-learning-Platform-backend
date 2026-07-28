package com.smart.tutor.adaptation;

import com.smart.tutor.model.FeatureStore;
import com.smart.tutor.repository.FeatureStoreRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
public class FeatureStoreUpdater {

    private static final String FEATURE_VERSION = "adaptation-v1";

    private final FeatureStoreRepository repository;

    public FeatureStoreUpdater(FeatureStoreRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public FeatureUpdate update(AdaptationContext context, AdaptationProfile profile,
                                 BehaviorTimelineUpdater.TimelineEntry timelineEntry) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(profile, "profile");
        Objects.requireNonNull(timelineEntry, "timelineEntry");

        Map<String, Double> features = new LinkedHashMap<>();
        features.put("overallSessionPerformance", profile.overallSessionPerformance());
        features.put("accuracyValue", profile.accuracyValue());
        features.put("engagementValue", profile.engagementValue());
        features.put("confidenceValue", profile.confidenceValue());
        features.put("completionFraction", profile.completionFraction());

        FeatureStore entity = new FeatureStore();
        entity.setStudentId(context.studentId());
        entity.setSessionId(context.sessionId());
        entity.setBehaviorId(timelineEntry.behaviorId());
        entity.setFeatureVersion(FEATURE_VERSION);
        entity.setFeatureVectorJson(toJson(features));
        entity.setQualityScore(dataQuality(context));
        entity.setFeatureCount(features.size());

        FeatureStore saved = repository.save(entity);

        return new FeatureUpdate(
                context.studentId(),
                saved.getId(),
                List.copyOf(features.keySet()),
                saved.getQualityScore());
    }

    private double dataQuality(AdaptationContext context) {
        return context.responsesRecorded() >= 3 ? 1.0 : context.responsesRecorded() / 3.0;
    }

    private String toJson(Map<String, Double> features) {
        StringBuilder json = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, Double> entry : features.entrySet()) {
            if (!first) {
                json.append(",");
            }
            json.append("\"").append(entry.getKey()).append("\":").append(entry.getValue());
            first = false;
        }
        return json.append("}").toString();
    }

    public record FeatureUpdate(
            Long studentId,
            Long featureStoreId,
            List<String> featuresUpdated,
            double qualityScore) {
    }
}
