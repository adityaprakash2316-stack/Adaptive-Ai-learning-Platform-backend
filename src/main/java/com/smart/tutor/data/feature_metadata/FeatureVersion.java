package com.smart.tutor.data.feature_metadata;

public record FeatureVersion(
        String versionLabel,
        String schemaVersion,
        boolean deprecated) {
}
