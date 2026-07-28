package com.smart.tutor.data.metadata;

public record ValidationSummary(
        int totalChecked,
        int validCount,
        int invalidCount) {
}
