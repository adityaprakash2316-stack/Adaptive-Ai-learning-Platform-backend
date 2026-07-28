package com.smart.tutor.workflow.controller;

import com.smart.tutor.data.approval.ApprovalStatus;
import com.smart.tutor.workflow.approval.WorkflowApprovalGate;
import com.smart.tutor.workflow.approval.WorkflowApprovalRequest;
import com.smart.tutor.workflow.dashboard.JobDashboardResponse;
import com.smart.tutor.workflow.dashboard.TaskDashboardResponse;
import com.smart.tutor.workflow.dashboard.WorkflowDashboardResponse;
import com.smart.tutor.workflow.dashboard.WorkflowDashboardService;
import com.smart.tutor.workflow.maintenance.MaintenanceManager;
import com.smart.tutor.workflow.metadata.BatchMetadata;
import com.smart.tutor.workflow.metadata.PipelineMetadata;
import com.smart.tutor.workflow.metadata.ScheduleMetadata;
import com.smart.tutor.workflow.registry.BatchRegistry;
import com.smart.tutor.workflow.registry.PipelineRegistry;
import com.smart.tutor.workflow.registry.ScheduleRegistry;
import com.smart.tutor.workflow.scheduler.SchedulerManager;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/workflow")
public class WorkflowController {

    private final WorkflowDashboardService workflowDashboardService;
    private final MaintenanceManager maintenanceManager;
    private final ScheduleRegistry scheduleRegistry;
    private final SchedulerManager schedulerManager;
    private final PipelineRegistry pipelineRegistry;
    private final BatchRegistry batchRegistry;
    private final WorkflowApprovalGate approvalGate;

    public WorkflowController(WorkflowDashboardService workflowDashboardService,
                               MaintenanceManager maintenanceManager,
                               ScheduleRegistry scheduleRegistry,
                               SchedulerManager schedulerManager,
                               PipelineRegistry pipelineRegistry,
                               BatchRegistry batchRegistry,
                               WorkflowApprovalGate approvalGate) {
        this.workflowDashboardService = workflowDashboardService;
        this.maintenanceManager = maintenanceManager;
        this.scheduleRegistry = scheduleRegistry;
        this.schedulerManager = schedulerManager;
        this.pipelineRegistry = pipelineRegistry;
        this.batchRegistry = batchRegistry;
        this.approvalGate = approvalGate;
    }

    @GetMapping("/dashboard/workflows")
    public ResponseEntity<WorkflowDashboardResponse> workflowDashboard() {
        return ResponseEntity.ok(workflowDashboardService.buildWorkflowDashboard());
    }

    @GetMapping("/dashboard/tasks")
    public ResponseEntity<TaskDashboardResponse> taskDashboard() {
        return ResponseEntity.ok(workflowDashboardService.buildTaskDashboard());
    }

    @GetMapping("/dashboard/jobs")
    public ResponseEntity<JobDashboardResponse> jobDashboard() {
        return ResponseEntity.ok(workflowDashboardService.buildJobDashboard());
    }

    @PostMapping("/maintenance/run")
    public ResponseEntity<Map<String, Instant>> runMaintenance() {
        return ResponseEntity.ok(maintenanceManager.runMaintenanceNow());
    }

    @GetMapping("/schedules")
    public ResponseEntity<List<ScheduleMetadata>> schedules() {
        return ResponseEntity.ok(scheduleRegistry.findAll());
    }

    @DeleteMapping("/schedules/{scheduleId}")
    public ResponseEntity<Map<String, Boolean>> cancelSchedule(@PathVariable String scheduleId) {
        return ResponseEntity.ok(Map.of("cancelled", schedulerManager.cancel(scheduleId)));
    }

    @GetMapping("/pipelines")
    public ResponseEntity<List<PipelineMetadata>> pipelines() {
        return ResponseEntity.ok(pipelineRegistry.findAll());
    }

    @GetMapping("/batches")
    public ResponseEntity<List<BatchMetadata>> batches() {
        return ResponseEntity.ok(batchRegistry.findAll());
    }

    @PostMapping("/approvals")
    public ResponseEntity<WorkflowApprovalRequest> requestApproval(
            @RequestParam String workflowId, @RequestParam String requestedBy) {
        return ResponseEntity.ok(approvalGate.requestApproval(workflowId, requestedBy));
    }

    @PostMapping("/approvals/{requestId}/decide")
    public ResponseEntity<WorkflowApprovalRequest> decideApproval(
            @PathVariable String requestId, @RequestParam ApprovalStatus decision,
            @RequestParam(required = false) String note) {
        return ResponseEntity.ok(approvalGate.decide(requestId, decision, note));
    }
}
