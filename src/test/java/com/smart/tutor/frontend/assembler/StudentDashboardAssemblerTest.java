package com.smart.tutor.frontend.assembler;

import com.smart.tutor.dto.StudentDashboardResponse;
import com.smart.tutor.educationalintelligence.EducationalIntelligenceTestFixtures;
import com.smart.tutor.educationalintelligence.factory.EducationalIntelligenceFactory;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceContext;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceProfile;
import com.smart.tutor.educationalintelligence.policy.EducationalIntelligencePolicy;
import com.smart.tutor.educationalintelligence.service.EducationalProfileBuilder;
import com.smart.tutor.educationalintelligence.service.EducationalSummaryBuilder;
import com.smart.tutor.educationalintelligence.validator.EducationalIntelligenceValidator;
import com.smart.tutor.frontend.dto.student.StudentProfileDTO;
import com.smart.tutor.frontend.viewmodel.DashboardViewModel;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class StudentDashboardAssemblerTest {

    private final EducationalIntelligenceFactory factory = new EducationalIntelligenceFactory(
            new EducationalIntelligenceValidator(),
            new EducationalProfileBuilder(new EducationalIntelligencePolicy()),
            new EducationalSummaryBuilder());

    private final StudentDashboardAssembler assembler = new StudentDashboardAssembler();

    @Test
    void assemblesADashboardViewModelFromLegacyAndIntelligenceData() {
        Long studentId = 55L;
        StudentProfileDTO profile = new StudentProfileDTO(studentId, "Ada Lovelace", "ada@example.com", "VISUAL",
                "Python", "sports");

        StudentDashboardResponse legacy = new StudentDashboardResponse();
        legacy.setOverallMasteryPercent(72.5);
        legacy.setWeakTopics(List.of("recursion"));
        legacy.setStrongTopics(List.of("loops"));
        legacy.setTotalHintUsage(3);
        legacy.setLearningStreakDays(5);
        legacy.setTotalTimeSpentMinutes(120);

        EducationalIntelligenceContext context = EducationalIntelligenceTestFixtures.context(studentId);
        EducationalIntelligenceProfile intelligenceProfile = factory.build(studentId, context);

        DashboardViewModel viewModel = assembler.assemble(profile, legacy, intelligenceProfile, 8L);

        assertThat(viewModel.profile()).isEqualTo(profile);
        assertThat(viewModel.header().studentName()).isEqualTo("Ada Lovelace");
        assertThat(viewModel.header().avatarInitial()).isEqualTo("A");
        assertThat(viewModel.learningSummary().masteryPercent()).isEqualTo(72.5);
        assertThat(viewModel.learningSummary().streakDays()).isEqualTo(5);
        assertThat(viewModel.learningSummary().learningReadiness())
                .isEqualTo(intelligenceProfile.learningReadiness().name());
        assertThat(viewModel.statisticsSummary().totalLessonsDelivered()).isEqualTo(8L);
        assertThat(viewModel.analytics().headline())
                .isEqualTo(intelligenceProfile.learningAnalytics().learningSummary().headline());
        assertThat(viewModel.recommendations().headline())
                .isEqualTo(intelligenceProfile.recommendationSummary().headline());
        assertThat(viewModel.overviewCards().cards()).hasSize(4);
        assertThat(viewModel.quickActions().actions()).isNotEmpty();
    }

    @Test
    void raisesAKnowledgeGapNotificationWhenSeverityIsHigh() {
        Long studentId = 56L;
        StudentProfileDTO profile = new StudentProfileDTO(studentId, "Grace Hopper", "grace@example.com", "CODING",
                "Java", "video games");
        StudentDashboardResponse legacy = new StudentDashboardResponse();
        legacy.setOverallMasteryPercent(40.0);
        legacy.setWeakTopics(List.of());
        legacy.setStrongTopics(List.of());
        legacy.setTotalHintUsage(10);
        legacy.setLearningStreakDays(1);
        legacy.setTotalTimeSpentMinutes(30);

        // Knowledge gap severity 0.9 lands in the HIGH band and should trip a notification.
        EducationalIntelligenceContext context = EducationalIntelligenceTestFixtures.context(studentId, 0.3, 0.9,
                0.3, 0.3);
        EducationalIntelligenceProfile intelligenceProfile = factory.build(studentId, context);

        DashboardViewModel viewModel = assembler.assemble(profile, legacy, intelligenceProfile, 2L);

        assertThat(viewModel.notifications()).isNotEmpty();
        assertThat(viewModel.notifications())
                .anyMatch(notification -> notification.type().equals("KNOWLEDGE_GAP"));
    }
}
