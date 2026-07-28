package com.smart.tutor.controller;

import com.smart.tutor.model.RecommendationHistory;
import com.smart.tutor.recommendation.RecommendationMapper;
import com.smart.tutor.recommendation.RecommendationResult;
import com.smart.tutor.recommendation.RecommendationService;
import com.smart.tutor.recommendation.RecommendationStatistics;
import com.smart.tutor.recommendation.RecommendationStatisticsService;
import com.smart.tutor.recommendation.dto.RecommendationDTO;
import com.smart.tutor.recommendation.dto.RecommendationGenerateRequest;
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
@RequestMapping("/api/v1/recommendation")
public class RecommendationController {

    private final RecommendationService recommendationService;
    private final RecommendationMapper mapper;
    private final RecommendationStatisticsService statisticsService;

    public RecommendationController(RecommendationService recommendationService, RecommendationMapper mapper,
                                     RecommendationStatisticsService statisticsService) {
        this.recommendationService = recommendationService;
        this.mapper = mapper;
        this.statisticsService = statisticsService;
    }

    @PostMapping("/generate")
    public ResponseEntity<RecommendationDTO> generate(@Valid @RequestBody RecommendationGenerateRequest request) {
        RecommendationResult result = recommendationService.generate(request.studentId());
        return ResponseEntity.ok(mapper.toDto(result));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<RecommendationDTO> student(@PathVariable Long studentId) {
        RecommendationResult result = recommendationService.preview(studentId);
        return ResponseEntity.ok(mapper.toDto(result));
    }

    @GetMapping("/history/{studentId}")
    public ResponseEntity<List<RecommendationHistory>> history(@PathVariable Long studentId) {
        return ResponseEntity.ok(recommendationService.historyForStudent(studentId));
    }

    @GetMapping("/statistics")
    public ResponseEntity<RecommendationStatistics> statistics() {
        return ResponseEntity.ok(statisticsService.compute());
    }
}
