package com.smart.tutor.controller;

import com.smart.tutor.difficulty.DifficultyAdaptationService;
import com.smart.tutor.difficulty.DifficultyHistory;
import com.smart.tutor.difficulty.DifficultyMapper;
import com.smart.tutor.difficulty.DifficultyProfile;
import com.smart.tutor.difficulty.DifficultyStatistics;
import com.smart.tutor.difficulty.DifficultyStatisticsService;
import com.smart.tutor.difficulty.dto.DifficultyDTO;
import com.smart.tutor.difficulty.dto.DifficultyEvaluateRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/difficulty")
public class DifficultyController {

    private final DifficultyAdaptationService difficultyAdaptationService;
    private final DifficultyMapper mapper;
    private final DifficultyStatisticsService statisticsService;

    public DifficultyController(DifficultyAdaptationService difficultyAdaptationService, DifficultyMapper mapper,
                                 DifficultyStatisticsService statisticsService) {
        this.difficultyAdaptationService = difficultyAdaptationService;
        this.mapper = mapper;
        this.statisticsService = statisticsService;
    }

    @PostMapping("/evaluate")
    public ResponseEntity<DifficultyDTO> evaluate(@Valid @RequestBody DifficultyEvaluateRequest request) {
        DifficultyProfile profile = difficultyAdaptationService.evaluate(request.studentId());
        return ResponseEntity.ok(mapper.toDto(profile));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<DifficultyDTO> student(@PathVariable Long studentId) {
        DifficultyProfile profile = difficultyAdaptationService.preview(studentId);
        return ResponseEntity.ok(mapper.toDto(profile));
    }

    @GetMapping("/history/{studentId}")
    public ResponseEntity<List<DifficultyHistory>> history(@PathVariable Long studentId) {
        return ResponseEntity.ok(difficultyAdaptationService.historyForStudent(studentId));
    }

    @GetMapping("/statistics")
    public ResponseEntity<DifficultyStatistics> statistics() {
        return ResponseEntity.ok(statisticsService.compute());
    }
}
