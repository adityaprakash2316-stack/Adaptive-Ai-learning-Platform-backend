package com.smart.tutor.data.approval;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class ApprovalHistory {

    private final Map<String, List<ApprovalRequest>> historyByDataset = new ConcurrentHashMap<>();

    public void record(ApprovalRequest approvalRequest) {
        historyByDataset.computeIfAbsent(approvalRequest.datasetId(), key -> new CopyOnWriteArrayList<>()).add(approvalRequest);
    }

    public List<ApprovalRequest> historyFor(String datasetId) {
        return List.copyOf(historyByDataset.getOrDefault(datasetId, List.of()));
    }
}
