package com.smart.tutor.pipeline.validation;

import com.smart.tutor.pipeline.exception.PipelineValidationException;
import com.smart.tutor.pipeline.metadata.AiPipelineMetadata;
import org.springframework.stereotype.Component;

@Component
public class PipelineValidator {

    public void validate(AiPipelineMetadata metadata) {
        if (metadata.pipelineName() == null || metadata.pipelineName().isBlank()) {
            throw new PipelineValidationException("Pipeline name must not be blank");
        }
        if (metadata.capabilities().isEmpty()) {
            throw new PipelineValidationException("Pipeline must declare at least one capability");
        }
    }
}
