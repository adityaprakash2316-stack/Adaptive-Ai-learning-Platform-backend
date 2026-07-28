package com.smart.tutor.integration.mapper;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smart.tutor.integration.exception.IntegrationException;
import org.springframework.stereotype.Component;

@Component
public class DtoMapper {

    private final ObjectMapper objectMapper;

    public DtoMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public <T> T convert(Object source, Class<T> targetType) {
        if (source == null) {
            return null;
        }
        try {
            return objectMapper.convertValue(source, targetType);
        } catch (IllegalArgumentException exception) {
            throw new IntegrationException("Failed to convert object to " + targetType.getSimpleName(), exception);
        }
    }
}
