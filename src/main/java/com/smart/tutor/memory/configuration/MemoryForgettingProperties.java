package com.smart.tutor.memory.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "memory.forgetting")
public class MemoryForgettingProperties {

    private int minAgeDays = 90;

    private double importanceThreshold = 0.15;

    public int getMinAgeDays() { return minAgeDays; }
    public void setMinAgeDays(int minAgeDays) { this.minAgeDays = minAgeDays; }

    public double getImportanceThreshold() { return importanceThreshold; }
    public void setImportanceThreshold(double importanceThreshold) { this.importanceThreshold = importanceThreshold; }
}

