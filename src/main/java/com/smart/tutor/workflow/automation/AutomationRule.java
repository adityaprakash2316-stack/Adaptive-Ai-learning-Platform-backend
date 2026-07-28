package com.smart.tutor.workflow.automation;

public record AutomationRule(
        String ruleName,
        AutomationTriggerType triggerType,
        Runnable action) {
}
