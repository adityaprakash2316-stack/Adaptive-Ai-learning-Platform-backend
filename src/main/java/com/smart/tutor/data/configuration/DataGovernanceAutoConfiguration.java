package com.smart.tutor.data.configuration;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({
        DatasetProperties.class,
        MetadataProperties.class,
        RegistryProperties.class,
        GovernanceProperties.class,
        ValidationProperties.class,
        AnalyticsProperties.class,
        DataClientProperties.class
})
public class DataGovernanceAutoConfiguration {
}
