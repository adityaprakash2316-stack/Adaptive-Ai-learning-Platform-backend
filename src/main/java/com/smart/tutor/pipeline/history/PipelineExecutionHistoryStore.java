package com.smart.tutor.pipeline.history;

import com.smart.tutor.pipeline.configuration.PipelineProperties;
import com.smart.tutor.pipeline.execution.PipelineExecutionRecord;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class PipelineExecutionHistoryStore {

    private final Map<String, List<PipelineExecutionRecord>> historyByPipeline = new ConcurrentHashMap<>();
    private final PipelineProperties pipelineProperties;

    public PipelineExecutionHistoryStore(PipelineProperties pipelineProperties) {
        this.pipelineProperties = pipelineProperties;
    }

    public void record(PipelineExecutionRecord executionRecord) {
        List<PipelineExecutionRecord> records = historyByPipeline.computeIfAbsent(
                executionRecord.pipelineId(), key -> new CopyOnWriteArrayList<>());
        records.add(0, executionRecord);
        while (records.size() > pipelineProperties.getHistoryLimit()) {
            records.remove(records.size() - 1);
        }
    }

    public List<PipelineExecutionRecord> historyFor(String pipelineId) {
        return List.copyOf(historyByPipeline.getOrDefault(pipelineId, List.of()));
    }

    public List<PipelineExecutionRecord> allHistory() {
        return historyByPipeline.values().stream()
                .flatMap(List::stream)
                .toList();
    }
}
