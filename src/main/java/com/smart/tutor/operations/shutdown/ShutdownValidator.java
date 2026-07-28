package com.smart.tutor.operations.shutdown;

import com.smart.tutor.operations.health.DefaultReadinessCheck;
import com.smart.tutor.operations.logging.CentralLoggingService;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;

@Component
public class ShutdownValidator {

    private final DefaultReadinessCheck defaultReadinessCheck;
    private final CentralLoggingService centralLoggingService;

    public ShutdownValidator(DefaultReadinessCheck defaultReadinessCheck, CentralLoggingService centralLoggingService) {
        this.defaultReadinessCheck = defaultReadinessCheck;
        this.centralLoggingService = centralLoggingService;
    }

    @PreDestroy
    public void onShutdown() {
        defaultReadinessCheck.markNotReady();
        centralLoggingService.logInfo("operations.shutdown.initiated", Map.of("timestamp", Instant.now().toString()));
    }
}
