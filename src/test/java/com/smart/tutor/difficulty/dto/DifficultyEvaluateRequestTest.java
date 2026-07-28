package com.smart.tutor.difficulty.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class DifficultyEvaluateRequestTest {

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
        DifficultyEvaluateRequest request = new DifficultyEvaluateRequest(1L);

        Set<ConstraintViolation<DifficultyEvaluateRequest>> violations = validator.validate(request);

        assertThat(violations).isEmpty();
    }

    @Test
    void nullStudentIdProducesViolation() {
        DifficultyEvaluateRequest request = new DifficultyEvaluateRequest(null);

        Set<ConstraintViolation<DifficultyEvaluateRequest>> violations = validator.validate(request);

        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getPropertyPath().toString()).isEqualTo("studentId");
    }

    @Test
    void studentIdIsRetrievable() {
        DifficultyEvaluateRequest request = new DifficultyEvaluateRequest(42L);

        assertThat(request.studentId()).isEqualTo(42L);
    }
}
