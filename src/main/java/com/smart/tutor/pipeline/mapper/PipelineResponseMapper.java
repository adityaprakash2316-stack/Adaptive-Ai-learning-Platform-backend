package com.smart.tutor.pipeline.mapper;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smart.tutor.integration.dto.IntegrationResponse;
import com.smart.tutor.pipeline.dto.PipelineResultDTO;
import com.smart.tutor.pipeline.dto.PipelineStatusDTO;
import com.smart.tutor.pipeline.exception.PipelineIntegrationException;
import org.springframework.stereotype.Component;

@Component
public class PipelineResponseMapper {

    private final ObjectMapper objectMapper;

    public PipelineResponseMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public PipelineStatusDTO toStatusDTO(IntegrationResponse<String> integrationResponse) {
        return parse(integrationResponse, PipelineStatusDTO.class);
    }

    public PipelineResultDTO toResultDTO(IntegrationResponse<String> integrationResponse) {
        return parse(integrationResponse, PipelineResultDTO.class);
    }

    private <T> T parse(IntegrationResponse<String> integrationResponse, Class<T> targetType) {
        if (integrationResponse.body() == null || integrationResponse.body().isBlank()) {
            throw new PipelineIntegrationException("Empty response body from ML backend");
        }
        try {
            return objectMapper.readValue(integrationResponse.body(), targetType);
        } catch (Exception exception) {
            throw new PipelineIntegrationException("Failed to parse ML backend response", exception);
        }
    }
}
