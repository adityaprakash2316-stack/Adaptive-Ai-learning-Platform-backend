package com.smart.tutor.service;

import com.smart.tutor.dto.ReasonResponse;
import com.smart.tutor.dto.StudentDashboardResponse;
import com.smart.tutor.dto.TeacherDashboardResponse;
import com.smart.tutor.model.*;
import com.smart.tutor.repository.*;
import com.smart.tutor.service.agent.AnalyticsAgent;
import com.smart.tutor.service.agent.AnalyticsAgentInput;
import com.smart.tutor.service.orchestration.AgentExecutionContext;
import com.smart.tutor.service.orchestration.AgentOrchestrator;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    private static final double AT_RISK_MASTERY_THRESHOLD = 0.4;
    private static final int AT_RISK_ATTEMPT_THRESHOLD = 5;
    private static final double STRONG_THRESHOLD = 0.7;
    private static final double WEAK_THRESHOLD = 0.4;

    private final TutoringSessionRepository sessionRepository;
    private final TutoringMessageRepository messageRepository;
    private final StudentConceptMasteryRepository masteryRepository;
    private final ConceptRepository conceptRepository;
    private final AnalyticsAgent analyticsAgent;
    private final StreakCalculator streakCalculator;
    private final AgentOrchestrator agentOrchestrator;

    public AnalyticsService(TutoringSessionRepository sessionRepository,
                             TutoringMessageRepository messageRepository,
                             StudentConceptMasteryRepository masteryRepository,
                             ConceptRepository conceptRepository,
                             AnalyticsAgent analyticsAgent,
                             StreakCalculator streakCalculator,
                             AgentOrchestrator agentOrchestrator) {
        this.sessionRepository = sessionRepository;
        this.messageRepository = messageRepository;
        this.masteryRepository = masteryRepository;
        this.conceptRepository = conceptRepository;
        this.analyticsAgent = analyticsAgent;
        this.streakCalculator = streakCalculator;
        this.agentOrchestrator = agentOrchestrator;
    }

    public TeacherDashboardResponse buildTeacherDashboard() {
        List<TutoringSession> struggling = new ArrayList<>();
        struggling.addAll(sessionRepository.findByStatus(TutoringSession.Status.SURFACE_ONLY));
        struggling.addAll(sessionRepository.findByStatus(TutoringSession.Status.STILL_CONFUSED));

        Map<Long, Long> failedByConceptId = struggling.stream()
                .collect(Collectors.groupingBy(TutoringSession::getConceptId, Collectors.counting()));

        Map<String, Long> failedConceptNames = failedByConceptId.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .limit(5)
                .collect(Collectors.toMap(
                        e -> conceptRepository.findById(e.getKey()).map(Concept::getName).orElse("concept#" + e.getKey()),
                        Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));

        List<StudentConceptMastery> allMastery = masteryRepository.findAll();
        double avgMastery = allMastery.stream().mapToDouble(StudentConceptMastery::getMasteryScore).average().orElse(0.0);

        List<TutoringSession> allSessions = sessionRepository.findAll();
        double avgHintUsage = allSessions.stream().mapToInt(TutoringSession::getHintLevel).average().orElse(0.0);

        List<Long> atRiskStudents = allMastery.stream()
                .filter(m -> m.getMasteryScore() < AT_RISK_MASTERY_THRESHOLD && m.getAttempts() >= AT_RISK_ATTEMPT_THRESHOLD)
                .map(StudentConceptMastery::getStudentId)
                .distinct()
                .toList();

        List<String> commonMisconceptions = messageRepository.findAll().stream()
                .map(TutoringMessage::getMisconception)
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(m -> m, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .map(Map.Entry::getKey)
                .toList();

        AnalyticsAgentInput input = new AnalyticsAgentInput(
                failedConceptNames, commonMisconceptions, avgMastery, avgHintUsage, atRiskStudents.size());
        ReasonResponse insight = agentOrchestrator.execute(
                "AnalyticsAgent", analyticsAgent, input, AgentExecutionContext.platformWide(),
                r -> "Teacher dashboard recommendations (" + atRiskStudents.size() + " at-risk students)",
                () -> {
                    ReasonResponse fb = new ReasonResponse();
                    fb.setReason("Review the most-failed concepts listed above and consider adding "
                            + "more scaffolded examples for the most common misconceptions.");
                    fb.setConfidence(0.0);
                    return fb;
                });

        TeacherDashboardResponse response = new TeacherDashboardResponse();
        response.setMostFailedConcepts(new ArrayList<>(failedConceptNames.keySet()));
        response.setMostCommonMisconceptions(commonMisconceptions);
        response.setAtRiskStudentIds(atRiskStudents);
        response.setAverageMasteryAcrossStudents(round(avgMastery));
        response.setAverageHintUsage(round(avgHintUsage));
        response.setAiRecommendations(insight.getReason());
        return response;
    }

    public StudentDashboardResponse buildStudentDashboard(Long studentId) {
        return buildStudentDashboard(studentId, null);
    }

    public StudentDashboardResponse buildStudentDashboard(Long studentId, String periodType) {
        LocalDateTime periodStart = resolvePeriodStart(periodType);
        List<TutoringSession> allSessions = sessionRepository.findByStudentId(studentId);
        List<TutoringSession> sessions = periodStart == null ? allSessions
                : allSessions.stream()
                        .filter(s -> s.getCreatedAt() != null && !s.getCreatedAt().isBefore(periodStart))
                        .toList();

        List<StudentConceptMastery> allMasteries = masteryRepository.findByStudentId(studentId);
        List<StudentConceptMastery> masteries;
        if (periodStart == null) {
            masteries = allMasteries;
        } else {
            Set<Long> touchedConceptIds = sessions.stream()
                    .map(TutoringSession::getConceptId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            masteries = allMasteries.stream()
                    .filter(m -> touchedConceptIds.contains(m.getConceptId()))
                    .toList();
        }

        double overallMastery = masteries.stream().mapToDouble(StudentConceptMastery::getMasteryScore).average().orElse(0.0);

        List<String> weak = masteries.stream()
                .filter(m -> m.getMasteryScore() < WEAK_THRESHOLD)
                .map(m -> conceptRepository.findById(m.getConceptId()).map(Concept::getName).orElse("?"))
                .toList();
        List<String> strong = masteries.stream()
                .filter(m -> m.getMasteryScore() >= STRONG_THRESHOLD)
                .map(m -> conceptRepository.findById(m.getConceptId()).map(Concept::getName).orElse("?"))
                .toList();

        int totalHints = sessions.stream().mapToInt(TutoringSession::getHintLevel).sum();

        int streak = streakCalculator.computeStreakDays(sessions);
        int timeSpentMinutes = sessions.stream()
                .mapToInt(s -> (int) ChronoUnit.MINUTES.between(s.getCreatedAt(), s.getUpdatedAt()))
                .sum();

        StudentDashboardResponse response = new StudentDashboardResponse();
        response.setOverallMasteryPercent(round(overallMastery * 100));
        response.setWeakTopics(weak);
        response.setStrongTopics(strong);
        response.setTotalHintUsage(totalHints);
        response.setLearningStreakDays(streak);
        response.setTotalTimeSpentMinutes(timeSpentMinutes);
        return response;
    }

    private LocalDateTime resolvePeriodStart(String periodType) {
        if (periodType == null) {
            return null;
        }
        return switch (periodType.toUpperCase(Locale.ROOT)) {
            case "DAILY" -> LocalDateTime.now().minusDays(1);
            case "WEEKLY" -> LocalDateTime.now().minusDays(7);
            case "MONTHLY" -> LocalDateTime.now().minusDays(30);
            default -> null;
        };
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
