package com.smart.tutor.pipeline.coordination;

import com.smart.tutor.pipeline.dto.PipelineExecutionDTO;
import com.smart.tutor.workflow.scheduler.SchedulerManager;
import org.springframework.stereotype.Component;

@Component
public class PipelineExecutionScheduler {

    private final SchedulerManager schedulerManager;
    private final AiPipelineCoordinator aiPipelineCoordinator;

    public PipelineExecutionScheduler(SchedulerManager schedulerManager, AiPipelineCoordinator aiPipelineCoordinator) {
        this.schedulerManager = schedulerManager;
        this.aiPipelineCoordinator = aiPipelineCoordinator;
    }

    public String scheduleCron(String pipelineId, String cronExpression, PipelineExecutionDTO pipelineExecutionDTO) {
        return schedulerManager.scheduleTask(
                "pipeline-" + pipelineId,
                "CRON",
                cronExpression,
                () -> aiPipelineCoordinator.coordinate(pipelineExecutionDTO));
    }

    public boolean cancelSchedule(String scheduleId) {
        return schedulerManager.cancel(scheduleId);
    }
}
