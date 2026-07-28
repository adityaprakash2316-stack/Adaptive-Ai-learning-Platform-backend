package com.smart.tutor.memory.configuration;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({
        MemoryForgettingProperties.class
})
public class MemoryAutoConfiguration {
}

