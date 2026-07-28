package com.smart.tutor.operations.alerts;

import org.springframework.stereotype.Component;

@Component
public class NoOpNotificationPlaceholder implements NotificationPlaceholder {

    @Override
    public void notify(AlertEvent alertEvent) {
    }
}
