package com.smart.tutor.controller;

import com.smart.tutor.adaptation.AdaptationContext;
import com.smart.tutor.adaptation.AdaptationMapper;
import com.smart.tutor.adaptation.AdaptationMetrics;
import com.smart.tutor.adaptation.AdaptationService;
import com.smart.tutor.adaptation.AdaptationStatistics;
import com.smart.tutor.adaptation.dto.AdaptationDTO;
import com.smart.tutor.adaptation.dto.AdaptationUpdateRequest;
import com.smart.tutor.adaptive.TutorStatus;
import com.smart.tutor.feedback.FeedbackConfidence;
import com.smart.tutor.interaction.InteractionConfidence;
import com.smart.tutor.interaction.InteractionEvaluation;
import com.smart.tutor.interaction.InteractionScore;
import com.smart.tutor.model.AdaptationHistory;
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
@RequestMapping("/api/v1/adaptation")
public class AdaptationController {

    private final AdaptationService adaptationService;
    private final AdaptationMapper mapper;

    public AdaptationController(AdaptationService adaptationService, AdaptationMapper mapper) {
        this.adaptationService = adaptationService;
        this.mapper = mapper;
    }

    @PostMapping("/update")
    public ResponseEntity<AdaptationDTO> update(@Valid @RequestBody AdaptationUpdateRequest request) {
        AdaptationContext context = toContext(request);
        return ResponseEntity.ok(mapper.toDto(adaptationService.update(context)));
    }

    @GetMapping("/history/{studentId}")
    public ResponseEntity<List<AdaptationHistory>> history(@PathVariable Long studentId) {
        return ResponseEntity.ok(adaptationService.historyForStudent(studentId));
    }

    @GetMapping("/metrics")
    public ResponseEntity<AdaptationMetrics.AdaptationMetricsSnapshot> metrics() {
        return ResponseEntity.ok(adaptationService.metricsSnapshot());
    }

    @GetMapping("/statistics")
    public ResponseEntity<AdaptationStatistics> statistics() {
        return ResponseEntity.ok(adaptationService.statistics());
    }

    private AdaptationContext toContext(AdaptationUpdateRequest request) {
        InteractionConfidence.Source source = InteractionConfidence.Source.valueOf(request.confidenceSource());
        InteractionConfidence confidence = source == InteractionConfidence.Source.SELF_REPORTED
                ? InteractionConfidence.selfReported(request.confidenceValue())
                : InteractionConfidence.inferred(request.confidenceValue());

        FeedbackConfidence feedbackConfidence = new FeedbackConfidence(
                request.feedbackConfidenceOverall(),
                request.feedbackConfidenceDataCompleteness(),
                request.feedbackConfidenceSignalAgreement());

        return new AdaptationContext(
                request.tutorSessionId(),
                request.studentId(),
                request.sessionId(),
                request.interactionId(),
                InteractionScore.of(request.accuracy()),
                InteractionScore.of(request.engagement()),
                confidence,
                InteractionEvaluation.CorrectnessLevel.valueOf(request.correctness()),
                request.feedbackId(),
                feedbackConfidence,
                request.feedbackStrengths(),
                request.feedbackImprovementAreas(),
                request.totalSteps(),
                request.completedSteps(),
                request.completionFraction(),
                request.conversationTurnCount(),
                request.lessonDeliveryCount(),
                request.responsesRecorded(),
                TutorStatus.valueOf(request.tutorStatus()),
                request.sessionDurationMinutes());
    }
}
