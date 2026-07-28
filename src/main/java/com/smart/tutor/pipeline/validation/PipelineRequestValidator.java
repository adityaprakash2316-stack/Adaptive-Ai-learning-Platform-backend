package com.smart.tutor.pipeline.validation;

import com.smart.tutor.pipeline.dto.PipelineExecutionDTO;
import com.smart.tutor.pipeline.exception.PipelineValidationException;
import org.springframework.stereotype.Component;

@Component
public class PipelineRequestValidator {

    public void validate(PipelineExecutionDTO executionDTO) {
        if (executionDTO.pipelineId() == null || executionDTO.pipelineId().isBlank()) {
            throw new PipelineValidationException("Execution request requires a pipelineId");
        }
    }
}
