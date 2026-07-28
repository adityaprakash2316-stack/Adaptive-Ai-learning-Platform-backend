package com.smart.tutor.operations.alerts;

import com.smart.tutor.operations.logging.CentralLoggingService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class AlertDispatcher {

    private final List<NotificationPlaceholder> notificationPlaceholders;
    private final CentralLoggingService centralLoggingService;

    public AlertDispatcher(List<NotificationPlaceholder> notificationPlaceholders, CentralLoggingService centralLoggingService) {
        this.notificationPlaceholders = notificationPlaceholders;
        this.centralLoggingService = centralLoggingService;
    }

    public void dispatch(AlertEvent alertEvent) {
        centralLoggingService.logWarn("alert.dispatched", Map.of(
                "ruleName", alertEvent.ruleName(),
                "severity", alertEvent.severity().name(),
                "message", alertEvent.message()));
        notificationPlaceholders.forEach(placeholder -> placeholder.notify(alertEvent));
    }
}
