package com.smart.tutor.workflow.approval;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class WorkflowApprovalRegistry {

    private final Map<String, WorkflowApprovalRequest> requestsById = new ConcurrentHashMap<>();

    public WorkflowApprovalRequest save(WorkflowApprovalRequest request) {
        requestsById.put(request.requestId(), request);
        return request;
    }

    public Optional<WorkflowApprovalRequest> find(String requestId) {
        return Optional.ofNullable(requestsById.get(requestId));
    }
}
