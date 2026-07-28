package com.smart.tutor.controller;

import com.smart.tutor.learningpath.GoalLearningPathService;
import com.smart.tutor.learningpath.LearningPathHistory;
import com.smart.tutor.learningpath.LearningPathMapper;
import com.smart.tutor.learningpath.LearningPathResult;
import com.smart.tutor.learningpath.LearningPathStatistics;
import com.smart.tutor.learningpath.LearningPathStatisticsService;
import com.smart.tutor.learningpath.dto.LearningPathDTO;
import com.smart.tutor.learningpath.dto.LearningPathGenerateRequest;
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
@RequestMapping("/api/v1/learning-path")
public class LearningPathController {

    private final GoalLearningPathService goalLearningPathService;
    private final LearningPathMapper mapper;
    private final LearningPathStatisticsService statisticsService;

    public LearningPathController(GoalLearningPathService goalLearningPathService, LearningPathMapper mapper,
                                   LearningPathStatisticsService statisticsService) {
        this.goalLearningPathService = goalLearningPathService;
        this.mapper = mapper;
        this.statisticsService = statisticsService;
    }

    @PostMapping("/generate")
    public ResponseEntity<LearningPathDTO> generate(@Valid @RequestBody LearningPathGenerateRequest request) {
        LearningPathResult result = goalLearningPathService.generate(request.studentId());
        return ResponseEntity.ok(mapper.toDto(result));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<LearningPathDTO> student(@PathVariable Long studentId) {
        LearningPathResult result = goalLearningPathService.preview(studentId);
        return ResponseEntity.ok(mapper.toDto(result));
    }

    @GetMapping("/history/{studentId}")
    public ResponseEntity<List<LearningPathHistory>> history(@PathVariable Long studentId) {
        return ResponseEntity.ok(goalLearningPathService.historyForStudent(studentId));
    }

    @GetMapping("/statistics")
    public ResponseEntity<LearningPathStatistics> statistics() {
        return ResponseEntity.ok(statisticsService.compute());
    }
}
