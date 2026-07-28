package com.smart.tutor.operations.alerts;

public interface AlertRule {

    String name();

    boolean evaluate(String subject, long value);

    AlertSeverity severity();
}
