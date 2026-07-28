package com.smart.tutor.analytics.event;

public record AnalyticsGeneratedEvent(String analyticsId, Long studentId, int insightCount) {
}
