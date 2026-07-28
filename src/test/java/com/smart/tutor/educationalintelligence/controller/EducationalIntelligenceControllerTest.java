package com.smart.tutor.educationalintelligence.controller;

import com.smart.tutor.educationalintelligence.EducationalIntelligenceTestFixtures;
import com.smart.tutor.educationalintelligence.dto.EducationalIntelligenceDTO;
import com.smart.tutor.educationalintelligence.dto.EducationalIntelligenceSummaryDTO;
import com.smart.tutor.educationalintelligence.factory.EducationalIntelligenceFactory;
import com.smart.tutor.educationalintelligence.mapper.EducationalIntelligenceMapper;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceContext;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceProfile;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceSnapshot;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceSummary;
import com.smart.tutor.educationalintelligence.policy.EducationalIntelligencePolicy;
import com.smart.tutor.educationalintelligence.service.EducationalIntelligenceService;
import com.smart.tutor.educationalintelligence.service.EducationalProfileBuilder;
import com.smart.tutor.educationalintelligence.service.EducationalSummaryBuilder;
import com.smart.tutor.educationalintelligence.validator.EducationalIntelligenceValidationException;
import com.smart.tutor.educationalintelligence.validator.EducationalIntelligenceValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EducationalIntelligenceControllerTest {

    @Mock
    private EducationalIntelligenceService service;

    private final EducationalIntelligenceMapper mapper = new EducationalIntelligenceMapper();
    private final EducationalIntelligenceFactory factory = new EducationalIntelligenceFactory(
            new EducationalIntelligenceValidator(),
            new EducationalProfileBuilder(new EducationalIntelligencePolicy()),
            new EducationalSummaryBuilder());

    private EducationalIntelligenceController controller;

    @BeforeEach
    void setUp() {
        controller = new EducationalIntelligenceController(service, mapper);
    }

    private EducationalIntelligenceProfile profile(Long studentId) {
        EducationalIntelligenceContext context = EducationalIntelligenceTestFixtures.context(studentId);
        return factory.build(studentId, context);
    }

    @Test
    void buildReturns201WithTheBuiltProfile() {
        Long studentId = 5L;
        EducationalIntelligenceProfile profile = profile(studentId);
        when(service.build(studentId)).thenReturn(profile);

        ResponseEntity<EducationalIntelligenceDTO> response = controller.build(studentId);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().studentId()).isEqualTo(studentId);
        assertThat(response.getBody().profileId()).isEqualTo(profile.profileId());
    }

    @Test
    void studentReturns200WithAFreshlyPreviewedProfile() {
        Long studentId = 6L;
        EducationalIntelligenceProfile profile = profile(studentId);
        when(service.preview(studentId)).thenReturn(profile);

        ResponseEntity<EducationalIntelligenceDTO> response = controller.student(studentId);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().educationalScoreValue()).isEqualTo(profile.educationalScore().value());
    }

    @Test
    void historyReturnsThePersistedSnapshotsForAStudent() {
        Long studentId = 7L;
        EducationalIntelligenceSnapshot snapshot = new EducationalIntelligenceSnapshot("profile-1", studentId, 0.6,
                com.smart.tutor.educationalintelligence.model.EducationalScore.Band.MEDIUM,
                com.smart.tutor.educationalintelligence.model.LearningReadiness.READY, "a", "p", "k", "r", "d", "l",
                "f", 0.8, "Headline", List.of("highlight"), profile(studentId).timestamp());
        when(service.historyForStudent(studentId)).thenReturn(List.of(snapshot));

        ResponseEntity<List<EducationalIntelligenceSnapshot>> response = controller.history(studentId);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsExactly(snapshot);
    }

    @Test
    void summaryReturns200WithTheStudentsAggregatedSummary() {
        Long studentId = 8L;
        EducationalIntelligenceSummary summary = EducationalIntelligenceSummary.of("Headline", List.of("h1"));
        when(service.summaryForStudent(studentId)).thenReturn(summary);

        ResponseEntity<EducationalIntelligenceSummaryDTO> response = controller.summary(studentId);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().studentId()).isEqualTo(studentId);
        assertThat(response.getBody().headline()).isEqualTo("Headline");
        assertThat(response.getBody().highlights()).containsExactly("h1");
    }

    @Test
    void validationExceptionsAreTranslatedToAn422Response() {
        Long studentId = 9L;
        when(service.build(studentId))
                .thenThrow(new EducationalIntelligenceValidationException(studentId, "inconsistent data"));

        assertThat(catchStatus(() -> controller.build(studentId))).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
    }

    private HttpStatus catchStatus(Runnable action) {
        try {
            action.run();
            throw new AssertionError("expected exception");
        } catch (EducationalIntelligenceValidationException e) {
            return (HttpStatus) controller.handleValidation(e).getStatusCode();
        }
    }
}
