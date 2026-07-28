package com.smart.tutor.data.dataset;

import com.smart.tutor.data.configuration.ValidationProperties;
import com.smart.tutor.data.metadata.DataValidationReport;
import com.smart.tutor.event.DatasetValidatedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class DatasetValidator {

    private final ValidationProperties validationProperties;
    private final Map<String, DataValidationReport> latestReports = new ConcurrentHashMap<>();

    public DatasetValidator(ValidationProperties validationProperties) {
        this.validationProperties = validationProperties;
    }

    @EventListener
    public void onDatasetValidated(DatasetValidatedEvent event) {
        List<String> findings = new ArrayList<>();
        double thinRatio = event.rowCount() == 0 ? 0.0 : (double) event.thinRowCount() / event.rowCount();
        if (thinRatio > validationProperties.getThinRecordWarningRatio()) {
            findings.add("Thin-record ratio " + thinRatio + " exceeds warning threshold "
                    + validationProperties.getThinRecordWarningRatio());
        }
        String subjectId = event.scope() + ":" + (event.studentId() == null ? "ALL" : event.studentId());
        DataValidationReport report = new DataValidationReport(subjectId, findings.isEmpty(), findings, Instant.now());
        latestReports.put(subjectId, report);
    }

    public DataValidationReport latestReportFor(String subjectId) {
        return latestReports.getOrDefault(subjectId, new DataValidationReport(subjectId, true, List.of(), Instant.now()));
    }
}
