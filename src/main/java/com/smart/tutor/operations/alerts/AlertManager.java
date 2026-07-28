package com.smart.tutor.operations.alerts;

import com.smart.tutor.operations.configuration.AlertProperties;
import org.springframework.stereotype.Component;

@Component
public class AlertManager {

    private final AlertHistory alertHistory;
    private final AlertDispatcher alertDispatcher;
    private final AlertProperties alertProperties;

    public AlertManager(AlertHistory alertHistory, AlertDispatcher alertDispatcher, AlertProperties alertProperties) {
        this.alertHistory = alertHistory;
        this.alertDispatcher = alertDispatcher;
        this.alertProperties = alertProperties;
    }

    public void raise(String ruleName, AlertSeverity severity, String message) {
        if (!alertProperties.isEnabled()) {
            return;
        }
        AlertEvent alertEvent = AlertEvent.raise(ruleName, severity, message);
        alertHistory.add(alertEvent);
        alertDispatcher.dispatch(alertEvent);
    }
}
