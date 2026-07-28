package com.smart.tutor.pipeline.orchestration;

import com.smart.tutor.pipeline.client.PipelineStatusClient;
import com.smart.tutor.pipeline.dto.PipelineStatusDTO;
import com.smart.tutor.pipeline.execution.PipelineExecutionRecord;
import com.smart.tutor.pipeline.execution.PipelineExecutionStatus;
import com.smart.tutor.pipeline.execution.PipelineExecutionSummary;
import com.smart.tutor.pipeline.history.PipelineExecutionHistoryStore;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PipelineExecutionManager {

    private final PipelineStatusClient pipelineStatusClient;
    private final PipelineExecutionHistoryStore pipelineExecutionHistoryStore;

    public PipelineExecutionManager(PipelineStatusClient pipelineStatusClient, PipelineExecutionHistoryStore pipelineExecutionHistoryStore) {
        this.pipelineStatusClient = pipelineStatusClient;
        this.pipelineExecutionHistoryStore = pipelineExecutionHistoryStore;
    }

    public PipelineStatusDTO checkStatus(String pipelineId, String executionId) {
        return pipelineStatusClient.getStatus(pipelineId, executionId);
    }

    public PipelineExecutionSummary summarize(String pipelineId) {
        List<PipelineExecutionRecord> records = pipelineExecutionHistoryStore.historyFor(pipelineId);
        long successful = records.stream().filter(record -> record.status() == PipelineExecutionStatus.COMPLETED).count();
        long failed = records.stream().filter(record -> record.status() == PipelineExecutionStatus.FAILED).count();
        double averageDurationMs = records.stream()
                .filter(record -> record.completedAt() != null)
                .mapToLong(record -> record.completedAt().toEpochMilli() - record.startedAt().toEpochMilli())
                .average()
                .orElse(0.0);
        return new PipelineExecutionSummary(pipelineId, records.size(), successful, failed, averageDurationMs);
    }
}
