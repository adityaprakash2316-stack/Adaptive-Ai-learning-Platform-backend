package com.smart.tutor.data.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "data.validation")
public class ValidationProperties {

    private double thinRecordWarningRatio = 0.2;

    public double getThinRecordWarningRatio() {
        return thinRecordWarningRatio;
    }

    public void setThinRecordWarningRatio(double thinRecordWarningRatio) {
        this.thinRecordWarningRatio = thinRecordWarningRatio;
    }
}
