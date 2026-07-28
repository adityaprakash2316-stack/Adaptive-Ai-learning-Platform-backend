package com.smart.tutor.knowledgegap;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class KnowledgeGapAuditTest {

    @Test
    void settersAndGettersRoundTrip() {
        KnowledgeGapAudit audit = new KnowledgeGapAudit();
        LocalDateTime now = LocalDateTime.now();

        audit.setId(1L);
        audit.setGapId("gap-1");
        audit.setStudentId(2L);
        audit.setInteractionCount(3);
        audit.setFeedbackCount(4);
        audit.setAdaptationCount(5);
        audit.setTutorSessionCount(6);
        audit.setAnalyticsInsightCount(7);
        audit.setWeakConceptCount(8);
        audit.setStrongConceptCount(9);
        audit.setDependencyFindingCount(10);
        audit.setReasonCount(11);
        audit.setCreatedAt(now);

        assertThat(audit.getId()).isEqualTo(1L);
        assertThat(audit.getGapId()).isEqualTo("gap-1");
        assertThat(audit.getStudentId()).isEqualTo(2L);
        assertThat(audit.getInteractionCount()).isEqualTo(3);
        assertThat(audit.getFeedbackCount()).isEqualTo(4);
        assertThat(audit.getAdaptationCount()).isEqualTo(5);
        assertThat(audit.getTutorSessionCount()).isEqualTo(6);
        assertThat(audit.getAnalyticsInsightCount()).isEqualTo(7);
        assertThat(audit.getWeakConceptCount()).isEqualTo(8);
        assertThat(audit.getStrongConceptCount()).isEqualTo(9);
        assertThat(audit.getDependencyFindingCount()).isEqualTo(10);
        assertThat(audit.getReasonCount()).isEqualTo(11);
        assertThat(audit.getCreatedAt()).isEqualTo(now);
    }

    @Test
    void onCreateSetsCreatedAtWhenAbsent() throws Exception {
        KnowledgeGapAudit audit = new KnowledgeGapAudit();
        assertThat(audit.getCreatedAt()).isNull();

        var method = KnowledgeGapAudit.class.getDeclaredMethod("onCreate");
        method.setAccessible(true);
        method.invoke(audit);

        assertThat(audit.getCreatedAt()).isNotNull();
    }
}
