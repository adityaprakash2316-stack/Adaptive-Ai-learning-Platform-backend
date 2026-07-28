package com.smart.tutor.frontend.viewmodel;

import com.smart.tutor.frontend.dto.dashboard.AnalyticsSummaryDTO;
import com.smart.tutor.frontend.dto.dashboard.KnowledgeGapSummaryDTO;
import com.smart.tutor.frontend.dto.dashboard.LearningPathSummaryDTO;
import com.smart.tutor.frontend.dto.dashboard.NotificationDTO;
import com.smart.tutor.frontend.dto.dashboard.RecommendationSummaryDTO;
import com.smart.tutor.frontend.dto.dashboard.ReflectionSummaryDTO;
import com.smart.tutor.frontend.dto.student.StudentProfileDTO;

import java.util.List;

public record DashboardViewModel(
        StudentProfileDTO profile,
        HeaderViewModel header,
        OverviewCardsViewModel overviewCards,
        LearningSummaryViewModel learningSummary,
        StatisticsSummaryViewModel statisticsSummary,
        AnalyticsSummaryDTO analytics,
        RecommendationSummaryDTO recommendations,
        LearningPathSummaryDTO learningPath,
        KnowledgeGapSummaryDTO knowledgeGap,
        ReflectionSummaryDTO reflection,
        List<NotificationDTO> notifications,
        QuickActionsViewModel quickActions) {

    public DashboardViewModel {
        notifications = notifications == null ? List.of() : List.copyOf(notifications);
    }
}
