package com.smart.tutor.pipeline.service;

import com.smart.tutor.pipeline.execution.PipelineExecutionHistory;
import com.smart.tutor.pipeline.history.PipelineExecutionHistoryStore;
import org.springframework.stereotype.Component;

@Component
public class PipelineHistoryService {

    private final PipelineExecutionHistoryStore pipelineExecutionHistoryStore;

    public PipelineHistoryService(PipelineExecutionHistoryStore pipelineExecutionHistoryStore) {
        this.pipelineExecutionHistoryStore = pipelineExecutionHistoryStore;
    }

    public PipelineExecutionHistory getHistory(String pipelineId) {
        return new PipelineExecutionHistory(pipelineId, pipelineExecutionHistoryStore.historyFor(pipelineId));
    }
}
