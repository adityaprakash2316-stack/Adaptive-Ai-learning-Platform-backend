package com.smart.tutor.operations.alerts;

public class ThresholdAlertRule implements AlertRule {

    private final String ruleName;
    private final long threshold;
    private final AlertSeverity alertSeverity;

    public ThresholdAlertRule(String ruleName, long threshold, AlertSeverity alertSeverity) {
        this.ruleName = ruleName;
        this.threshold = threshold;
        this.alertSeverity = alertSeverity;
    }

    @Override
    public String name() {
        return ruleName;
    }

    @Override
    public boolean evaluate(String subject, long value) {
        return value >= threshold;
    }

    @Override
    public AlertSeverity severity() {
        return alertSeverity;
    }
}
