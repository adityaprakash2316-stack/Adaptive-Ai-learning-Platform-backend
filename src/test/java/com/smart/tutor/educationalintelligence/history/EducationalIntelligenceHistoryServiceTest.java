package com.smart.tutor.educationalintelligence.history;

import com.smart.tutor.educationalintelligence.EducationalIntelligenceTestFixtures;
import com.smart.tutor.educationalintelligence.entity.EducationalIntelligenceHistory;
import com.smart.tutor.educationalintelligence.factory.EducationalIntelligenceFactory;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceContext;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceProfile;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceSnapshot;
import com.smart.tutor.educationalintelligence.policy.EducationalIntelligencePolicy;
import com.smart.tutor.educationalintelligence.repository.EducationalIntelligenceHistoryRepository;
import com.smart.tutor.educationalintelligence.service.EducationalProfileBuilder;
import com.smart.tutor.educationalintelligence.service.EducationalSummaryBuilder;
import com.smart.tutor.educationalintelligence.validator.EducationalIntelligenceValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EducationalIntelligenceHistoryServiceTest {

    @Mock
    private EducationalIntelligenceHistoryRepository repository;

    private final EducationalIntelligenceFactory factory = new EducationalIntelligenceFactory(
            new EducationalIntelligenceValidator(),
            new EducationalProfileBuilder(new EducationalIntelligencePolicy()),
            new EducationalSummaryBuilder());

    @Test
    void recordPersistsAHistoryRowAndReturnsAMatchingSnapshot() {
        EducationalIntelligenceHistoryService service = new EducationalIntelligenceHistoryService(repository);

        Long studentId = 9L;
        EducationalIntelligenceContext context = EducationalIntelligenceTestFixtures.context(studentId);
        EducationalIntelligenceProfile profile = factory.build(studentId, context);

        when(repository.save(any(EducationalIntelligenceHistory.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EducationalIntelligenceSnapshot snapshot = service.record(profile);

        ArgumentCaptor<EducationalIntelligenceHistory> captor =
                ArgumentCaptor.forClass(EducationalIntelligenceHistory.class);
        org.mockito.Mockito.verify(repository).save(captor.capture());

        EducationalIntelligenceHistory saved = captor.getValue();
        assertThat(saved.getProfileId()).isEqualTo(profile.profileId());
        assertThat(saved.getStudentId()).isEqualTo(studentId);
        assertThat(saved.getEducationalScoreValue()).isEqualTo(profile.educationalScore().value());
        assertThat(saved.getEducationalScoreBand()).isEqualTo(profile.educationalScore().band().name());
        assertThat(saved.getLearningReadiness()).isEqualTo(profile.learningReadiness().name());

        assertThat(snapshot.profileId()).isEqualTo(profile.profileId());
        assertThat(snapshot.educationalScoreValue()).isEqualTo(profile.educationalScore().value());
        assertThat(snapshot.learningReadiness()).isEqualTo(profile.learningReadiness());
        assertThat(snapshot.headline()).isEqualTo(profile.profileSummary().headline());
    }
}
