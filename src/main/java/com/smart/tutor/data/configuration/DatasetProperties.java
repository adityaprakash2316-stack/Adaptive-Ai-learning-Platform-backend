package com.smart.tutor.data.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "data.dataset")
public class DatasetProperties {

    private boolean autoRegisterOnExport = true;
    private int catalogHistoryLimit = 500;

    public boolean isAutoRegisterOnExport() {
        return autoRegisterOnExport;
    }

    public void setAutoRegisterOnExport(boolean autoRegisterOnExport) {
        this.autoRegisterOnExport = autoRegisterOnExport;
    }

    public int getCatalogHistoryLimit() {
        return catalogHistoryLimit;
    }

    public void setCatalogHistoryLimit(int catalogHistoryLimit) {
        this.catalogHistoryLimit = catalogHistoryLimit;
    }
}
