package com.smart.tutor.pipeline.configuration;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({
        PipelineProperties.class,
        PipelineClientProperties.class,
        PipelineExecutionProperties.class,
        PipelineRegistryProperties.class,
        LifecycleProperties.class
})
public class PipelineAutoConfiguration {
}
