package com.smart.tutor.pipeline.orchestration;

import com.smart.tutor.pipeline.coordination.AiPipelineCoordinator;
import com.smart.tutor.pipeline.dto.PipelineExecutionDTO;
import com.smart.tutor.pipeline.dto.PipelineResultDTO;
import com.smart.tutor.pipeline.execution.PipelineExecutionRecord;
import com.smart.tutor.pipeline.execution.PipelineExecutionStatus;
import com.smart.tutor.pipeline.history.PipelineExecutionHistoryStore;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class PipelineDispatcher {

    private final AiPipelineCoordinator aiPipelineCoordinator;
    private final PipelineExecutionHistoryStore pipelineExecutionHistoryStore;

    public PipelineDispatcher(AiPipelineCoordinator aiPipelineCoordinator, PipelineExecutionHistoryStore pipelineExecutionHistoryStore) {
        this.aiPipelineCoordinator = aiPipelineCoordinator;
        this.pipelineExecutionHistoryStore = pipelineExecutionHistoryStore;
    }

    public PipelineResultDTO dispatch(PipelineExecutionDTO pipelineExecutionDTO) {
        Instant startedAt = Instant.now();
        String executionId = UUID.randomUUID().toString();
        try {
            PipelineResultDTO result = aiPipelineCoordinator.coordinate(pipelineExecutionDTO);
            pipelineExecutionHistoryStore.record(new PipelineExecutionRecord(
                    executionId,
                    pipelineExecutionDTO.pipelineId(),
                    result.success() ? PipelineExecutionStatus.COMPLETED : PipelineExecutionStatus.FAILED,
                    startedAt,
                    Instant.now(),
                    result.errorMessage()));
            return result;
        } catch (Exception exception) {
            pipelineExecutionHistoryStore.record(new PipelineExecutionRecord(
                    executionId,
                    pipelineExecutionDTO.pipelineId(),
                    PipelineExecutionStatus.FAILED,
                    startedAt,
                    Instant.now(),
                    exception.getMessage()));
            throw exception;
        }
    }
}
