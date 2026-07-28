package com.smart.tutor.integration.configuration;

import com.smart.tutor.integration.properties.ClientProperties;
import com.smart.tutor.integration.properties.GatewayProperties;
import com.smart.tutor.integration.properties.IntegrationProperties;
import com.smart.tutor.integration.properties.MonitoringProperties;
import com.smart.tutor.integration.properties.RetryProperties;
import com.smart.tutor.integration.properties.TimeoutProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({
        IntegrationProperties.class,
        GatewayProperties.class,
        ClientProperties.class,
        RetryProperties.class,
        TimeoutProperties.class,
        MonitoringProperties.class
})
public class IntegrationAutoConfiguration {
}
