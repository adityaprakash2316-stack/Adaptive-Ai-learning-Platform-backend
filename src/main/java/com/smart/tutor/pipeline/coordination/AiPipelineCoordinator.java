package com.smart.tutor.pipeline.coordination;

import com.smart.tutor.pipeline.dto.PipelineExecutionDTO;
import com.smart.tutor.pipeline.dto.PipelineResultDTO;
import com.smart.tutor.pipeline.events.PipelineEventPublisher;
import com.smart.tutor.pipeline.exception.PipelineExecutionException;
import com.smart.tutor.pipeline.client.PipelineGateway;
import com.smart.tutor.pipeline.registry.PipelineRegistryService;
import com.smart.tutor.pipeline.validation.PipelineRequestValidator;
import org.springframework.stereotype.Component;

@Component
public class AiPipelineCoordinator {

    private final PipelineRegistryService pipelineRegistryService;
    private final PipelineRequestValidator pipelineRequestValidator;
    private final ExecutionCoordinator executionCoordinator;
    private final PipelineGateway pipelineGateway;
    private final PipelineEventPublisher pipelineEventPublisher;

    public AiPipelineCoordinator(PipelineRegistryService pipelineRegistryService,
                                  PipelineRequestValidator pipelineRequestValidator,
                                  ExecutionCoordinator executionCoordinator,
                                  PipelineGateway pipelineGateway,
                                  PipelineEventPublisher pipelineEventPublisher) {
        this.pipelineRegistryService = pipelineRegistryService;
        this.pipelineRequestValidator = pipelineRequestValidator;
        this.executionCoordinator = executionCoordinator;
        this.pipelineGateway = pipelineGateway;
        this.pipelineEventPublisher = pipelineEventPublisher;
    }

    public PipelineResultDTO coordinate(PipelineExecutionDTO pipelineExecutionDTO) {
        pipelineRequestValidator.validate(pipelineExecutionDTO);
        pipelineRegistryService.requirePipeline(pipelineExecutionDTO.pipelineId());
        return executionCoordinator.coordinateExecution(pipelineExecutionDTO.pipelineId(), () -> {
            pipelineEventPublisher.started(this, pipelineExecutionDTO.pipelineId());
            try {
                PipelineResultDTO result = pipelineGateway.triggerExecution(pipelineExecutionDTO);
                if (result.success()) {
                    pipelineEventPublisher.completed(this, pipelineExecutionDTO.pipelineId());
                } else {
                    pipelineEventPublisher.failed(this, pipelineExecutionDTO.pipelineId(), result.errorMessage());
                }
                return result;
            } catch (Exception exception) {
                pipelineEventPublisher.failed(this, pipelineExecutionDTO.pipelineId(), exception.getMessage());
                throw new PipelineExecutionException("Pipeline coordination failed: " + pipelineExecutionDTO.pipelineId(), exception);
            }
        });
    }
}
