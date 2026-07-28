package com.smart.tutor.controller;

import com.smart.tutor.dto.FeatureStoreDTO;
import com.smart.tutor.mapper.FeatureStoreMapper;
import com.smart.tutor.model.StudentBehavior;
import com.smart.tutor.repository.StudentBehaviorRepository;
import com.smart.tutor.service.feature.FeatureSchema;
import com.smart.tutor.service.feature.FeatureSnapshot;
import com.smart.tutor.service.feature.FeatureStoreService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Feature Controller (Phase 2, Priorities 1 & 2).
 *
 * No business logic here -- same rule every controller in this codebase
 * follows. Exposes what FeatureStoreService persists and what
 * FeatureSchema statically defines.
 */
@RestController
@RequestMapping("/api/features")
@CrossOrigin(origins = "*")
public class FeatureController {

    private final FeatureStoreService featureStoreService;
    private final FeatureStoreMapper featureStoreMapper;
    private final StudentBehaviorRepository behaviorRepository;

    public FeatureController(FeatureStoreService featureStoreService,
                              FeatureStoreMapper featureStoreMapper,
                              StudentBehaviorRepository behaviorRepository) {
        this.featureStoreService = featureStoreService;
        this.featureStoreMapper = featureStoreMapper;
        this.behaviorRepository = behaviorRepository;
    }

    @GetMapping("/schema")
    public List<FeatureSchema.FeatureDefinition> schema() {
        return FeatureSchema.definitions();
    }

    @GetMapping("/store/student/{studentId}")
    public List<FeatureStoreDTO> forStudent(@PathVariable Long studentId) {
        return featureStoreService.forStudent(studentId).stream().map(featureStoreMapper::toDto).toList();
    }

    @GetMapping("/store/session/{sessionId}")
    public List<FeatureStoreDTO> forSession(@PathVariable Long sessionId) {
        return featureStoreService.forSession(sessionId).stream().map(featureStoreMapper::toDto).toList();
    }

    /** Extracts + persists a FeatureStore row for one existing StudentBehavior row on demand. */
    @PostMapping("/store/behavior/{behaviorId}")
    public ResponseEntity<FeatureStoreDTO> saveForBehavior(@PathVariable Long behaviorId) {
        return behaviorRepository.findById(behaviorId)
                .map(featureStoreService::save)
                .map(featureStoreMapper::toDto)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /** Backfills FeatureStore rows for every existing behavior belonging to a student. */
    @PostMapping("/store/backfill/student/{studentId}")
    public FeatureSnapshot backfillForStudent(@PathVariable Long studentId) {
        List<StudentBehavior> rows = behaviorRepository.findByStudentIdOrderByTimestampAsc(studentId);
        return featureStoreService.saveBatch(rows, studentId);
    }
}
