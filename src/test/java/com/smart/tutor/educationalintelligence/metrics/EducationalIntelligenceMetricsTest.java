package com.smart.tutor.educationalintelligence.metrics;

import com.smart.tutor.educationalintelligence.EducationalIntelligenceTestFixtures;
import com.smart.tutor.educationalintelligence.factory.EducationalIntelligenceFactory;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceContext;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceProfile;
import com.smart.tutor.educationalintelligence.policy.EducationalIntelligencePolicy;
import com.smart.tutor.educationalintelligence.service.EducationalProfileBuilder;
import com.smart.tutor.educationalintelligence.service.EducationalSummaryBuilder;
import com.smart.tutor.educationalintelligence.validator.EducationalIntelligenceValidator;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EducationalIntelligenceMetricsTest {

    private final EducationalIntelligenceFactory factory = new EducationalIntelligenceFactory(
            new EducationalIntelligenceValidator(),
            new EducationalProfileBuilder(new EducationalIntelligencePolicy()),
            new EducationalSummaryBuilder());

    @Test
    void recordProfileBuiltUpdatesCountersAndDistributions() {
        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        EducationalIntelligenceMetrics metrics = new EducationalIntelligenceMetrics(registry);

        Long studentId = 3L;
        EducationalIntelligenceContext context = EducationalIntelligenceTestFixtures.context(studentId);
        EducationalIntelligenceProfile profile = factory.build(studentId, context);

        metrics.recordProfileBuilt(profile, true);
        metrics.recordProfileBuilt(profile, false);

        EducationalIntelligenceMetrics.Snapshot snapshot = metrics.snapshot();

        assertThat(snapshot.totalProfilesBuilt()).isEqualTo(2);
        assertThat(snapshot.totalProfilesCreated()).isEqualTo(1);
        assertThat(snapshot.totalProfilesUpdated()).isEqualTo(1);
        assertThat(snapshot.averageEducationalScore()).isEqualTo(profile.educationalScore().value());
    }
}
