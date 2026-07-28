package com.smart.tutor.knowledgegap.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class KnowledgeGapDetectRequestTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDownValidator() {
        factory.close();
    }

    @Test
    void validRequestHasNoViolations() {
        KnowledgeGapDetectRequest request = new KnowledgeGapDetectRequest(1L);

        Set<ConstraintViolation<KnowledgeGapDetectRequest>> violations = validator.validate(request);

        assertThat(violations).isEmpty();
    }

    @Test
    void nullStudentIdProducesViolation() {
        KnowledgeGapDetectRequest request = new KnowledgeGapDetectRequest(null);

        Set<ConstraintViolation<KnowledgeGapDetectRequest>> violations = validator.validate(request);

        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getPropertyPath().toString()).isEqualTo("studentId");
    }
}
