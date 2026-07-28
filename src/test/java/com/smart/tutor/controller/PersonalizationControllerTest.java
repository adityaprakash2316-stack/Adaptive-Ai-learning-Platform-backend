package com.smart.tutor.controller;

import com.smart.tutor.model.PersonalizationHistory;
import com.smart.tutor.personalization.PersonalizationConfidence;
import com.smart.tutor.personalization.PersonalizationMapper;
import com.smart.tutor.personalization.PersonalizationProfile;
import com.smart.tutor.personalization.PersonalizationService;
import com.smart.tutor.personalization.PersonalizationStatistics;
import com.smart.tutor.personalization.PersonalizationStatisticsService;
import com.smart.tutor.personalization.PersonalizationSummary;
import com.smart.tutor.personalization.dto.PersonalizationDTO;
import com.smart.tutor.personalization.dto.PersonalizationGenerateRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PersonalizationControllerTest {

    @Mock
    private PersonalizationService personalizationService;

    @Mock
    private PersonalizationMapper mapper;

    @Mock
    private PersonalizationStatisticsService statisticsService;

    private PersonalizationController controller;

    @BeforeEach
    void setUp() {
        controller = new PersonalizationController(personalizationService, mapper, statisticsService);
    }

    private PersonalizationProfile profile() {
        PersonalizationConfidence confidence = PersonalizationConfidence.of(0.5);
        PersonalizationSummary summary = PersonalizationSummary.of("Headline", List.of());
        return PersonalizationProfile.of("personalization-1-100", 1L, "VISUAL", "MODERATE", 20, "BALANCED",
                "DETAILED", "VISUAL", "WEEKLY", "QUIZ_BASED", "PRACTICE_DRIVEN", "GOAL_ORIENTED", confidence,
                List.of(), List.of(), summary);
    }

    private PersonalizationDTO dto() {
        PersonalizationProfile profile = profile();
        return new PersonalizationDTO(profile.profileId(), profile.studentId(), profile.learningStyle(),
                profile.preferredPace(), profile.preferredSessionDurationMinutes(), profile.preferredDifficulty(),
                profile.preferredExplanationStyle(), profile.preferredExampleType(),
                profile.preferredRevisionFrequency(), profile.preferredAssessmentStyle(),
                profile.preferredInteractionStyle(), profile.motivationPattern(), 0.5,
                PersonalizationConfidence.Band.MEDIUM, "Headline", List.of(), List.of(), List.of(),
                profile.timestamp());
    }

    @Test
    void generateDelegatesToPersonalizationServiceAndMapsToDto() {
        PersonalizationProfile profile = profile();
        PersonalizationDTO dto = dto();
        when(personalizationService.generate(1L)).thenReturn(profile);
        when(mapper.toDto(profile)).thenReturn(dto);

        var response = controller.generate(new PersonalizationGenerateRequest(1L));

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).isEqualTo(dto);
        verify(personalizationService).generate(1L);
    }

    @Test
    void studentDelegatesToPersonalizationServiceHistoryForStudent() {
        when(personalizationService.historyForStudent(1L)).thenReturn(List.of(new PersonalizationHistory()));

        var response = controller.student(1L);

        assertThat(response.getBody()).hasSize(1);
        verify(personalizationService).historyForStudent(1L);
    }

    @Test
    void profileDelegatesToPersonalizationServicePreviewAndMapsToDto() {
        PersonalizationProfile profile = profile();
        PersonalizationDTO dto = dto();
        when(personalizationService.preview(1L)).thenReturn(profile);
        when(mapper.toDto(profile)).thenReturn(dto);

        var response = controller.profile(1L);

        assertThat(response.getBody()).isEqualTo(dto);
        verify(personalizationService).preview(1L);
    }

    @Test
    void statisticsDelegatesToPersonalizationStatisticsService() {
        PersonalizationStatistics statistics = PersonalizationStatistics.empty();
        when(statisticsService.compute()).thenReturn(statistics);

        var response = controller.statistics();

        assertThat(response.getBody()).isSameAs(statistics);
        verify(statisticsService).compute();
    }
}
