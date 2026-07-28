package com.smart.tutor.pipeline.validation;

import com.smart.tutor.pipeline.dto.PipelineConfigurationDTO;
import com.smart.tutor.pipeline.exception.PipelineConfigurationException;
import org.springframework.stereotype.Component;

@Component
public class PipelineConfigurationValidator {

    public void validate(PipelineConfigurationDTO configurationDTO) {
        if (configurationDTO.pipelineId() == null || configurationDTO.pipelineId().isBlank()) {
            throw new PipelineConfigurationException("Pipeline configuration requires a pipelineId");
        }
    }
}
