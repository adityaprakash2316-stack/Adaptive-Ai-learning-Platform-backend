package com.smart.tutor.frontend.assembler;

import com.smart.tutor.dto.StudentDashboardResponse;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceProfile;
import com.smart.tutor.frontend.dto.dashboard.AnalyticsSummaryDTO;
import com.smart.tutor.frontend.dto.dashboard.KnowledgeGapSummaryDTO;
import com.smart.tutor.frontend.dto.dashboard.LearningPathSummaryDTO;
import com.smart.tutor.frontend.dto.dashboard.NotificationDTO;
import com.smart.tutor.frontend.dto.dashboard.RecommendationSummaryDTO;
import com.smart.tutor.frontend.dto.dashboard.ReflectionSummaryDTO;
import com.smart.tutor.frontend.dto.student.StudentProfileDTO;
import com.smart.tutor.frontend.viewmodel.DashboardViewModel;
import com.smart.tutor.frontend.viewmodel.HeaderViewModel;
import com.smart.tutor.frontend.viewmodel.LearningSummaryViewModel;
import com.smart.tutor.frontend.viewmodel.OverviewCard;
import com.smart.tutor.frontend.viewmodel.OverviewCardsViewModel;
import com.smart.tutor.frontend.viewmodel.QuickActionItem;
import com.smart.tutor.frontend.viewmodel.QuickActionsViewModel;
import com.smart.tutor.frontend.viewmodel.StatisticsSummaryViewModel;
import com.smart.tutor.knowledgegap.KnowledgeGapConfidence;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Component
public class StudentDashboardAssembler {

    public DashboardViewModel assemble(StudentProfileDTO profile, StudentDashboardResponse legacyDashboard,
                                        EducationalIntelligenceProfile intelligenceProfile,
                                        long totalLessonsDelivered) {
        AnalyticsSummaryDTO analytics = new AnalyticsSummaryDTO(
                intelligenceProfile.learningAnalytics().learningSummary().headline(),
                intelligenceProfile.learningAnalytics().learningSummary().highlights(),
                intelligenceProfile.learningAnalytics().learningVelocity().value(),
                intelligenceProfile.learningAnalytics().learningVelocity().band().name());

        RecommendationSummaryDTO recommendations = new RecommendationSummaryDTO(
                intelligenceProfile.recommendationSummary().headline(),
                intelligenceProfile.recommendationSummary().highlights());

        LearningPathSummaryDTO learningPath = new LearningPathSummaryDTO(
                intelligenceProfile.learningPath().learningSummary().headline(),
                intelligenceProfile.learningPath().learningSummary().highlights(),
                intelligenceProfile.learningPath().expectedCompletionTimeline());

        KnowledgeGapSummaryDTO knowledgeGap = new KnowledgeGapSummaryDTO(
                intelligenceProfile.knowledgeGapProfile().summary().headline(),
                intelligenceProfile.knowledgeGapProfile().summary().highlights(),
                intelligenceProfile.knowledgeGapProfile().severity().band().name());

        ReflectionSummaryDTO reflection = new ReflectionSummaryDTO(
                intelligenceProfile.reflectionSummary().headline(),
                intelligenceProfile.reflectionSummary().highlights());

        LearningSummaryViewModel learningSummary = new LearningSummaryViewModel(
                orZero(legacyDashboard.getOverallMasteryPercent()),
                orZero(legacyDashboard.getLearningStreakDays()),
                orZero(legacyDashboard.getTotalTimeSpentMinutes()),
                intelligenceProfile.learningReadiness().name());

        StatisticsSummaryViewModel statisticsSummary = new StatisticsSummaryViewModel(
                totalLessonsDelivered,
                orZero(legacyDashboard.getOverallMasteryPercent()),
                orZero(legacyDashboard.getLearningStreakDays()));

        OverviewCardsViewModel overviewCards = new OverviewCardsViewModel(List.of(
                new OverviewCard("Overall mastery",
                        formatPercent(legacyDashboard.getOverallMasteryPercent()), null),
                new OverviewCard("Learning streak",
                        legacyDashboard.getLearningStreakDays() + " days", null),
                new OverviewCard("Educational score",
                        String.format(Locale.ROOT, "%.0f%%", intelligenceProfile.educationalScore().value() * 100),
                        null),
                new OverviewCard("Readiness", intelligenceProfile.learningReadiness().name(), null)));

        HeaderViewModel header = new HeaderViewModel(profile.name(), initialOf(profile.name()),
                buildNotifications(intelligenceProfile).size());

        QuickActionsViewModel quickActions = new QuickActionsViewModel(List.of(
                new QuickActionItem("Continue lesson", "/workspace/" + profile.studentId(), "play"),
                new QuickActionItem("View learning path", "/dashboard/" + profile.studentId() + "/path", "map"),
                new QuickActionItem("Review knowledge gaps", "/dashboard/" + profile.studentId() + "/gaps",
                        "alert")));

        return new DashboardViewModel(profile, header, overviewCards, learningSummary, statisticsSummary,
                analytics, recommendations, learningPath, knowledgeGap, reflection,
                buildNotifications(intelligenceProfile), quickActions);
    }

    private List<NotificationDTO> buildNotifications(EducationalIntelligenceProfile profile) {
        List<NotificationDTO> notifications = new ArrayList<>();

        if (profile.knowledgeGapProfile().severity().band().name().equals("HIGH")) {
            notifications.add(new NotificationDTO("KNOWLEDGE_GAP", "HIGH",
                    "Significant knowledge gaps detected -- review is recommended before moving on."));
        }

        if (profile.learningReadiness().name().equals("NOT_READY")) {
            notifications.add(new NotificationDTO("READINESS", "HIGH",
                    "Current signals suggest this student is not yet ready for new material."));
        }

        if (profile.knowledgeGapProfile().confidence().band() == KnowledgeGapConfidence.Band.LOW) {
            notifications.add(new NotificationDTO("KNOWLEDGE_GAP", "LOW",
                    "Knowledge gap confidence is low -- more interaction data is needed."));
        }

        return notifications;
    }

    private double orZero(Double value) {
        return value == null ? 0.0 : value;
    }

    private int orZero(Integer value) {
        return value == null ? 0 : value;
    }

    private String formatPercent(Double value) {
        return value == null ? "0%" : String.format(Locale.ROOT, "%.0f%%", value);
    }

    private String initialOf(String name) {
        return name == null || name.isBlank() ? "?" : name.substring(0, 1).toUpperCase(Locale.ROOT);
    }
}
