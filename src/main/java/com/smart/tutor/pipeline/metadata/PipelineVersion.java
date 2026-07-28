package com.smart.tutor.pipeline.metadata;

public record PipelineVersion(
        String versionLabel,
        int majorVersion,
        int minorVersion,
        boolean deprecated) {

    public static PipelineVersion initial() {
        return new PipelineVersion("1.0.0", 1, 0, false);
    }
}
