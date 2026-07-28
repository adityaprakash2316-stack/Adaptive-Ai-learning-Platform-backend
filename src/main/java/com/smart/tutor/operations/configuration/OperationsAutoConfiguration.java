package com.smart.tutor.operations.configuration;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
@EnableConfigurationProperties({
        OperationsMonitoringProperties.class,
        MetricsProperties.class,
        LoggingProperties.class,
        TracingProperties.class,
        AuditProperties.class,
        PerformanceProperties.class,
        HealthProperties.class,
        AlertProperties.class
})
public class OperationsAutoConfiguration {
}
