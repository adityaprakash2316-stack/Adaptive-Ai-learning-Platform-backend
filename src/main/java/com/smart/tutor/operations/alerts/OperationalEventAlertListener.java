package com.smart.tutor.operations.alerts;

import com.smart.tutor.operations.events.HealthDegradedEvent;
import com.smart.tutor.operations.events.SlowExecutionDetectedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class OperationalEventAlertListener {

    private final AlertManager alertManager;

    public OperationalEventAlertListener(AlertManager alertManager) {
        this.alertManager = alertManager;
    }

    @EventListener
    public void onHealthDegraded(HealthDegradedEvent event) {
        alertManager.raise("health-degraded", AlertSeverity.CRITICAL,
                event.getComponentName() + " degraded: " + event.getReason());
    }

    @EventListener
    public void onSlowExecution(SlowExecutionDetectedEvent event) {
        alertManager.raise("slow-execution", AlertSeverity.WARNING,
                event.getOperation() + " took " + event.getDurationMs() + "ms");
    }
}
