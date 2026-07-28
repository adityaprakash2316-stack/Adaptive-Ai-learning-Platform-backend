package com.smart.tutor.controller;

import com.smart.tutor.model.PersonalizationHistory;
import com.smart.tutor.personalization.PersonalizationMapper;
import com.smart.tutor.personalization.PersonalizationProfile;
import com.smart.tutor.personalization.PersonalizationService;
import com.smart.tutor.personalization.PersonalizationStatistics;
import com.smart.tutor.personalization.PersonalizationStatisticsService;
import com.smart.tutor.personalization.StudyPatternAnalyzer;
import com.smart.tutor.personalization.dto.PersonalizationDTO;
import com.smart.tutor.personalization.dto.PersonalizationGenerateRequest;
import com.smart.tutor.personalization.dto.StudyPatternResponse;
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
@RequestMapping("/api/v1/personalization")
public class PersonalizationController {

    private final PersonalizationService personalizationService;
    private final PersonalizationMapper mapper;
    private final PersonalizationStatisticsService statisticsService;

    public PersonalizationController(PersonalizationService personalizationService, PersonalizationMapper mapper,
                                      PersonalizationStatisticsService statisticsService) {
        this.personalizationService = personalizationService;
        this.mapper = mapper;
        this.statisticsService = statisticsService;
    }

    @PostMapping("/generate")
    public ResponseEntity<PersonalizationDTO> generate(@Valid @RequestBody PersonalizationGenerateRequest request) {
        PersonalizationProfile profile = personalizationService.generate(request.studentId());
        return ResponseEntity.ok(mapper.toDto(profile));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<PersonalizationHistory>> student(@PathVariable Long studentId) {
        return ResponseEntity.ok(personalizationService.historyForStudent(studentId));
    }

    @GetMapping("/profile/{studentId}")
    public ResponseEntity<PersonalizationDTO> profile(@PathVariable Long studentId) {
        PersonalizationProfile profile = personalizationService.preview(studentId);
        return ResponseEntity.ok(mapper.toDto(profile));
    }

    @GetMapping("/patterns/{studentId}")
    public ResponseEntity<StudyPatternResponse> patterns(@PathVariable Long studentId) {
        StudyPatternAnalyzer.Result result = personalizationService.patternsForStudent(studentId);
        return ResponseEntity.ok(StudyPatternResponse.from(studentId, result));
    }

    @GetMapping("/statistics")
    public ResponseEntity<PersonalizationStatistics> statistics() {
        return ResponseEntity.ok(statisticsService.compute());
    }
}
