package com.smart.tutor.data.catalog;

import com.smart.tutor.data.configuration.GovernanceProperties;
import com.smart.tutor.service.behavior.DatasetMetadata;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DatasetDiscovery {

    private final DatasetSearch datasetSearch;
    private final GovernanceProperties governanceProperties;

    public DatasetDiscovery(DatasetSearch datasetSearch, GovernanceProperties governanceProperties) {
        this.datasetSearch = datasetSearch;
        this.governanceProperties = governanceProperties;
    }

    public List<DatasetMetadata> discoverUsableDatasets() {
        return datasetSearch.byMinimumQuality(governanceProperties.getMinimumQualityScore());
    }
}
