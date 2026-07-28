package com.smart.tutor.learningpath.dto;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

class LearningPathGenerateRequestTest {

    @Test
    void studentIdIsReturnedByAccessor() {
        LearningPathGenerateRequest request = new LearningPathGenerateRequest(1L);

        assertThat(request.studentId()).isEqualTo(1L);
    }

    @Test
    void constructorDoesNotThrowOnNullStudentId() {
        assertThatCode(() -> new LearningPathGenerateRequest(null)).doesNotThrowAnyException();
    }

    @Test
    void equalsAndHashCodeAreBasedOnStudentId() {
        LearningPathGenerateRequest first = new LearningPathGenerateRequest(1L);
        LearningPathGenerateRequest second = new LearningPathGenerateRequest(1L);

        assertThat(first).isEqualTo(second);
        assertThat(first.hashCode()).isEqualTo(second.hashCode());
    }
}
