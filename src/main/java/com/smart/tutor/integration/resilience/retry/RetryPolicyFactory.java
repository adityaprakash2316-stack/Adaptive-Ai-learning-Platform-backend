package com.smart.tutor.integration.resilience.retry;

import com.smart.tutor.integration.properties.RetryProperties;
import io.github.resilience4j.retry.RetryConfig;
import org.springframework.stereotype.Component;

@Component
public class RetryPolicyFactory {

    private final RetryProperties retryProperties;

    public RetryPolicyFactory(RetryProperties retryProperties) {
        this.retryProperties = retryProperties;
    }

    public RetryConfig buildConfig() {
        return RetryConfig.custom()
                .maxAttempts(retryProperties.getMaxAttempts())
                .waitDuration(retryProperties.getWaitDuration())
                .build();
    }
}
