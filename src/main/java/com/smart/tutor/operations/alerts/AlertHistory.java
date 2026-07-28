package com.smart.tutor.operations.alerts;

import com.smart.tutor.operations.configuration.AlertProperties;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;

@Component
public class AlertHistory {

    private final ConcurrentLinkedDeque<AlertEvent> history = new ConcurrentLinkedDeque<>();
    private final AlertProperties alertProperties;

    public AlertHistory(AlertProperties alertProperties) {
        this.alertProperties = alertProperties;
    }

    public void add(AlertEvent alertEvent) {
        history.addFirst(alertEvent);
        while (history.size() > alertProperties.getHistoryLimit()) {
            history.removeLast();
        }
    }

    public List<AlertEvent> recent() {
        return List.copyOf(history);
    }
}
