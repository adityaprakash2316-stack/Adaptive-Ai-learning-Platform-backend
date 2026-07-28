package com.smart.tutor.operations.startup;

import com.smart.tutor.operations.health.DefaultReadinessCheck;
import com.smart.tutor.operations.logging.CentralLoggingService;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;

@Component
public class StartupValidator {

    private final DefaultReadinessCheck defaultReadinessCheck;
    private final CentralLoggingService centralLoggingService;

    public StartupValidator(DefaultReadinessCheck defaultReadinessCheck, CentralLoggingService centralLoggingService) {
        this.defaultReadinessCheck = defaultReadinessCheck;
        this.centralLoggingService = centralLoggingService;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        defaultReadinessCheck.markReady();
        centralLoggingService.logInfo("operations.startup.validated", Map.of("timestamp", Instant.now().toString()));
    }
}
