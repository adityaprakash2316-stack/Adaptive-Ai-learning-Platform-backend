package com.smart.tutor.difficulty;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class DifficultyAuditTest {

    @Test
    void settersAndGettersRoundTrip() {
        DifficultyAudit audit = new DifficultyAudit();
        LocalDateTime now = LocalDateTime.now();

        audit.setId(1L);
        audit.setDifficultyId("difficulty-1");
        audit.setStudentId(2L);
        audit.setInteractionCount(3);
        audit.setFeedbackCount(4);
        audit.setAdaptationCount(5);
        audit.setTutorSessionCount(6);
        audit.setGapMasteryGapCount(7);
        audit.setGapForgottenConceptCount(8);
        audit.setGapPrerequisiteGapCount(9);
        audit.setGapRevisionNeedCount(10);
        audit.setAdjustmentCount(11);
        audit.setCreatedAt(now);

        assertThat(audit.getId()).isEqualTo(1L);
        assertThat(audit.getDifficultyId()).isEqualTo("difficulty-1");
        assertThat(audit.getStudentId()).isEqualTo(2L);
        assertThat(audit.getInteractionCount()).isEqualTo(3);
        assertThat(audit.getFeedbackCount()).isEqualTo(4);
        assertThat(audit.getAdaptationCount()).isEqualTo(5);
        assertThat(audit.getTutorSessionCount()).isEqualTo(6);
        assertThat(audit.getGapMasteryGapCount()).isEqualTo(7);
        assertThat(audit.getGapForgottenConceptCount()).isEqualTo(8);
        assertThat(audit.getGapPrerequisiteGapCount()).isEqualTo(9);
        assertThat(audit.getGapRevisionNeedCount()).isEqualTo(10);
        assertThat(audit.getAdjustmentCount()).isEqualTo(11);
        assertThat(audit.getCreatedAt()).isEqualTo(now);
    }

    @Test
    void onCreateSetsCreatedAtWhenAbsent() throws Exception {
        DifficultyAudit audit = new DifficultyAudit();
        assertThat(audit.getCreatedAt()).isNull();

        var method = DifficultyAudit.class.getDeclaredMethod("onCreate");
        method.setAccessible(true);
        method.invoke(audit);

        assertThat(audit.getCreatedAt()).isNotNull();
    }
}
