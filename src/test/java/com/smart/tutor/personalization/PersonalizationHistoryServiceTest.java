package com.smart.tutor.personalization;

import com.smart.tutor.model.PersonalizationHistory;
import com.smart.tutor.repository.PersonalizationHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PersonalizationHistoryServiceTest {

    @Mock
    private PersonalizationHistoryRepository repository;

    private PersonalizationHistoryService service;

    @BeforeEach
    void setUp() {
        service = new PersonalizationHistoryService(repository);
    }

    private PersonalizationProfile profile() {
        PersonalizationConfidence confidence = PersonalizationConfidence.of(0.9);
        PersonalizationSummary summary = PersonalizationSummary.of("Headline", List.of("Highlight"));
        return PersonalizationProfile.of("personalization-1-100", 1L, "VISUAL", "MODERATE", 25, "BALANCED",
                "DETAILED", "VISUAL", "WEEKLY", "QUIZ_BASED", "PRACTICE_DRIVEN", "GOAL_ORIENTED", confidence,
                List.of(), List.of(), summary);
    }

    @Test
    void recordMapsProfileFieldsOntoPersonalizationHistoryAndSaves() {
        when(repository.save(any(PersonalizationHistory.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PersonalizationHistory saved = service.record(profile());

        ArgumentCaptor<PersonalizationHistory> captor = ArgumentCaptor.forClass(PersonalizationHistory.class);
        verify(repository).save(captor.capture());
        PersonalizationHistory history = captor.getValue();

        assertThat(history.getProfileId()).isEqualTo("personalization-1-100");
        assertThat(history.getStudentId()).isEqualTo(1L);
        assertThat(history.getLearningStyle()).isEqualTo("VISUAL");
        assertThat(history.getPreferredPace()).isEqualTo("MODERATE");
        assertThat(history.getConfidenceValue()).isEqualTo(0.9);
        assertThat(history.getConfidenceBand()).isEqualTo("HIGH");
        assertThat(history.getHeadline()).isEqualTo("Headline");
        assertThat(saved).isSameAs(history);
    }

    @Test
    void forStudentDelegatesToRepository() {
        when(repository.findByStudentIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(new PersonalizationHistory()));

        List<PersonalizationHistory> result = service.forStudent(1L);

        assertThat(result).hasSize(1);
        verify(repository).findByStudentIdOrderByCreatedAtDesc(1L);
    }

    @Test
    void recentDelegatesToRepositoryTop50Query() {
        when(repository.findTop50ByOrderByCreatedAtDesc()).thenReturn(List.of(new PersonalizationHistory()));

        List<PersonalizationHistory> result = service.recent();

        assertThat(result).hasSize(1);
        verify(repository).findTop50ByOrderByCreatedAtDesc();
    }
}
