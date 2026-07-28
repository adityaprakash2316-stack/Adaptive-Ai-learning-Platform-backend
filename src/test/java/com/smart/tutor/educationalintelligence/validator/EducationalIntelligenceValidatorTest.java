package com.smart.tutor.educationalintelligence.validator;

import com.smart.tutor.educationalintelligence.EducationalIntelligenceTestFixtures;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceContext;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EducationalIntelligenceValidatorTest {

    private final EducationalIntelligenceValidator validator = new EducationalIntelligenceValidator();

    @Test
    void acceptsAConsistentContext() {
        EducationalIntelligenceContext context = EducationalIntelligenceTestFixtures.context(1L);

        assertThat(context.studentId()).isEqualTo(1L);
        validator.validate(context);
    }

    @Test
    void rejectsAContextWithAMismatchedUpstreamStudentId() {
        EducationalIntelligenceContext context = EducationalIntelligenceTestFixtures.mismatchedContext(1L, 2L);

        assertThatThrownBy(() -> validator.validate(context))
                .isInstanceOf(EducationalIntelligenceValidationException.class)
                .hasMessageContaining("personalization");
    }
}
