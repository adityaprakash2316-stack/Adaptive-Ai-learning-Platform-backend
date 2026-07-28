package com.smart.tutor.educationalintelligence.controller;

import com.smart.tutor.educationalintelligence.dto.EducationalIntelligenceDTO;
import com.smart.tutor.educationalintelligence.dto.EducationalIntelligenceSummaryDTO;
import com.smart.tutor.educationalintelligence.mapper.EducationalIntelligenceMapper;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceProfile;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceSnapshot;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceSummary;
import com.smart.tutor.educationalintelligence.service.EducationalIntelligenceService;
import com.smart.tutor.educationalintelligence.validator.EducationalIntelligenceValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/educational-intelligence")
public class EducationalIntelligenceController {

    private final EducationalIntelligenceService service;
    private final EducationalIntelligenceMapper mapper;

    public EducationalIntelligenceController(EducationalIntelligenceService service,
                                              EducationalIntelligenceMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping("/build/{studentId}")
    public ResponseEntity<EducationalIntelligenceDTO> build(@PathVariable Long studentId) {
        EducationalIntelligenceProfile profile = service.build(studentId);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDto(profile));
    }

    @GetMapping("/{studentId}")
    public ResponseEntity<EducationalIntelligenceDTO> student(@PathVariable Long studentId) {
        EducationalIntelligenceProfile profile = service.preview(studentId);
        return ResponseEntity.ok(mapper.toDto(profile));
    }

    @GetMapping("/history/{studentId}")
    public ResponseEntity<List<EducationalIntelligenceSnapshot>> history(@PathVariable Long studentId) {
        return ResponseEntity.ok(service.historyForStudent(studentId));
    }

    @GetMapping("/summary/{studentId}")
    public ResponseEntity<EducationalIntelligenceSummaryDTO> summary(@PathVariable Long studentId) {
        EducationalIntelligenceSummary summary = service.summaryForStudent(studentId);
        return ResponseEntity.ok(mapper.toSummaryDto(studentId, summary));
    }

    @ExceptionHandler(EducationalIntelligenceValidationException.class)
    public ResponseEntity<ValidationErrorBody> handleValidation(EducationalIntelligenceValidationException e) {
        ValidationErrorBody body = new ValidationErrorBody(e.getStudentId(), e.getMessage());
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(body);
    }

    private record ValidationErrorBody(Long studentId, String message) {
    }
}
