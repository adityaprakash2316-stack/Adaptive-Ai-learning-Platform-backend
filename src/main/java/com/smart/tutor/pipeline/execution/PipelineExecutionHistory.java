package com.smart.tutor.pipeline.execution;

import java.util.List;

public record PipelineExecutionHistory(
        String pipelineId,
        List<PipelineExecutionRecord> executions) {

    public PipelineExecutionHistory {
        executions = executions == null ? List.of() : List.copyOf(executions);
    }
}
