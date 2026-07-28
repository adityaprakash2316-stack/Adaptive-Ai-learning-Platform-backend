package com.smart.tutor.controller;

import com.smart.tutor.knowledgegap.KnowledgeGapHistory;
import com.smart.tutor.knowledgegap.KnowledgeGapMapper;
import com.smart.tutor.knowledgegap.KnowledgeGapReport;
import com.smart.tutor.knowledgegap.KnowledgeGapService;
import com.smart.tutor.knowledgegap.KnowledgeGapStatistics;
import com.smart.tutor.knowledgegap.KnowledgeGapStatisticsService;
import com.smart.tutor.knowledgegap.dto.KnowledgeGapDTO;
import com.smart.tutor.knowledgegap.dto.KnowledgeGapDetectRequest;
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
@RequestMapping("/api/v1/knowledge-gap")
public class KnowledgeGapController {

    private final KnowledgeGapService knowledgeGapService;
    private final KnowledgeGapMapper mapper;
    private final KnowledgeGapStatisticsService statisticsService;

    public KnowledgeGapController(KnowledgeGapService knowledgeGapService, KnowledgeGapMapper mapper,
                                   KnowledgeGapStatisticsService statisticsService) {
        this.knowledgeGapService = knowledgeGapService;
        this.mapper = mapper;
        this.statisticsService = statisticsService;
    }

    @PostMapping("/detect")
    public ResponseEntity<KnowledgeGapDTO> detect(@Valid @RequestBody KnowledgeGapDetectRequest request) {
        KnowledgeGapReport report = knowledgeGapService.detect(request.studentId());
        return ResponseEntity.ok(mapper.toDto(report));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<KnowledgeGapDTO> student(@PathVariable Long studentId) {
        KnowledgeGapReport report = knowledgeGapService.preview(studentId);
        return ResponseEntity.ok(mapper.toDto(report));
    }

    @GetMapping("/history/{studentId}")
    public ResponseEntity<List<KnowledgeGapHistory>> history(@PathVariable Long studentId) {
        return ResponseEntity.ok(knowledgeGapService.historyForStudent(studentId));
    }

    @GetMapping("/statistics")
    public ResponseEntity<KnowledgeGapStatistics> statistics() {
        return ResponseEntity.ok(statisticsService.compute());
    }
}
