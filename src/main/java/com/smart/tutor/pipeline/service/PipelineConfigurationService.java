package com.smart.tutor.pipeline.service;

import com.smart.tutor.pipeline.dto.PipelineConfigurationDTO;
import com.smart.tutor.pipeline.validation.PipelineConfigurationValidator;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class PipelineConfigurationService {

    private final Map<String, PipelineConfigurationDTO> configurations = new ConcurrentHashMap<>();
    private final PipelineConfigurationValidator pipelineConfigurationValidator;

    public PipelineConfigurationService(PipelineConfigurationValidator pipelineConfigurationValidator) {
        this.pipelineConfigurationValidator = pipelineConfigurationValidator;
    }

    public PipelineConfigurationDTO saveConfiguration(PipelineConfigurationDTO configurationDTO) {
        pipelineConfigurationValidator.validate(configurationDTO);
        configurations.put(configurationDTO.pipelineId(), configurationDTO);
        return configurationDTO;
    }

    public PipelineConfigurationDTO getConfiguration(String pipelineId) {
        return configurations.getOrDefault(pipelineId, new PipelineConfigurationDTO(pipelineId, Map.of()));
    }
}
