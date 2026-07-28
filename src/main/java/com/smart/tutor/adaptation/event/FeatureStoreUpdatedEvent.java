package com.smart.tutor.adaptation.event;

public record FeatureStoreUpdatedEvent(Long studentId, Long featureStoreId, int featureCount) {
}
