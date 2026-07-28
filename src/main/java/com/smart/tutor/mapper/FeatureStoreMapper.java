package com.smart.tutor.mapper;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smart.tutor.dto.FeatureStoreDTO;
import com.smart.tutor.model.FeatureStore;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Entity <-> DTO translation for FeatureStore, kept as its own class
 * (Mapper Pattern) the same way BehaviorMapper is -- FeatureStoreService
 * and FeatureController never touch the raw JSON column directly.
 *
 * Uses a private ObjectMapper field rather than constructor injection,
 * matching the existing convention in QuizService / VectorStoreService /
 * RagIngestionService / GroqClient.
 */
@Component
public class FeatureStoreMapper {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final TypeReference<Map<String, Double>> FEATURE_MAP_TYPE = new TypeReference<>() {};

    public FeatureStoreDTO toDto(FeatureStore entity) {
        if (entity == null) return null;
        FeatureStoreDTO dto = new FeatureStoreDTO();
        dto.setId(entity.getId());
        dto.setStudentId(entity.getStudentId());
        dto.setSessionId(entity.getSessionId());
        dto.setBehaviorId(entity.getBehaviorId());
        dto.setFeatureVersion(entity.getFeatureVersion());
        dto.setFeatureVector(deserialize(entity.getFeatureVectorJson()));
        dto.setQualityScore(entity.getQualityScore());
        dto.setFeatureCount(entity.getFeatureCount());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }

    public String serialize(Map<String, Double> featureVector) {
        try {
            return objectMapper.writeValueAsString(featureVector);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to serialize feature vector", e);
        }
    }

    public Map<String, Double> deserialize(String json) {
        if (json == null || json.isBlank()) return new LinkedHashMap<>();
        try {
            return objectMapper.readValue(json, FEATURE_MAP_TYPE);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to deserialize feature vector", e);
        }
    }
}
