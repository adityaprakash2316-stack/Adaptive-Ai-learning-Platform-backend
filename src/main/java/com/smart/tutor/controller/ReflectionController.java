package com.smart.tutor.controller;

import com.smart.tutor.model.ReflectionHistory;
import com.smart.tutor.reflection.ReflectionMapper;
import com.smart.tutor.reflection.ReflectionReport;
import com.smart.tutor.reflection.ReflectionStatistics;
import com.smart.tutor.reflection.ReflectionStatisticsService;
import com.smart.tutor.reflection.ReflectionUpstreamUnavailableException;
import com.smart.tutor.reflection.SelfReflectionService;
import com.smart.tutor.reflection.dto.ReflectionDTO;
import com.smart.tutor.reflection.dto.ReflectionRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reflection")
public class ReflectionController {

    private final SelfReflectionService reflectionService;
    private final ReflectionMapper mapper;
    private final ReflectionStatisticsService statisticsService;

    public ReflectionController(SelfReflectionService reflectionService, ReflectionMapper mapper,
                                 ReflectionStatisticsService statisticsService) {
        this.reflectionService = reflectionService;
        this.mapper = mapper;
        this.statisticsService = statisticsService;
    }

    @PostMapping("/evaluate")
    public ResponseEntity<ReflectionDTO> evaluate(@Valid @RequestBody ReflectionRequest request) {
        ReflectionReport report = reflectionService.evaluate(request.studentId());
        return ResponseEntity.ok(mapper.toDto(report));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<ReflectionDTO> student(@PathVariable Long studentId) {
        ReflectionReport report = reflectionService.preview(studentId);
        return ResponseEntity.ok(mapper.toDto(report));
    }

    @GetMapping("/history/{studentId}")
    public ResponseEntity<List<ReflectionHistory>> history(@PathVariable Long studentId) {
        return ResponseEntity.ok(reflectionService.historyForStudent(studentId));
    }

    @GetMapping("/statistics")
    public ResponseEntity<ReflectionStatistics> statistics() {
        return ResponseEntity.ok(statisticsService.compute());
    }

    @ExceptionHandler(ReflectionUpstreamUnavailableException.class)
    public ResponseEntity<UpstreamUnavailableBody> handleUpstreamUnavailable(ReflectionUpstreamUnavailableException e) {
        UpstreamUnavailableBody body = new UpstreamUnavailableBody(e.getUpstreamEngine(), e.getStudentId(),
                e.getMessage());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
    }

    record UpstreamUnavailableBody(String upstreamEngine, Long studentId, String message) {
    }
}

