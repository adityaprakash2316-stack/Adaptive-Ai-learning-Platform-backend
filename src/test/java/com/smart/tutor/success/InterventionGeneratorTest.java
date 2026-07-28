package com.smart.tutor.success;

import com.smart.tutor.model.Intervention;
import com.smart.tutor.repository.InterventionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InterventionGeneratorTest {

    @Mock private InterventionRepository repository;

    @Test
    void skipsCategoryWithAlreadyOpenIntervention() {
        StudentRiskProfile profile = new StudentRiskProfile(1L, true,
                List.of(new StudentRiskIndicator("ENGAGEMENT", RiskSeverity.MEDIUM, "low engagement")),
                LocalDateTime.now());
        when(repository.findByStudentIdAndTriggerCategoryAndStatusIn(1L, "ENGAGEMENT", List.of("PENDING", "SCHEDULED")))
                .thenReturn(List.of(new Intervention()));

        InterventionGenerator generator = new InterventionGenerator(repository);
        List<Intervention> created = generator.generate(profile);

        assertThat(created).isEmpty();
    }

    @Test
    void createsInterventionForNewRiskCategory() {
        StudentRiskProfile profile = new StudentRiskProfile(1L, true,
                List.of(new StudentRiskIndicator("KNOWLEDGE_GAPS", RiskSeverity.MEDIUM, "3 weak concepts")),
                LocalDateTime.now());
        when(repository.findByStudentIdAndTriggerCategoryAndStatusIn(1L, "KNOWLEDGE_GAPS", List.of("PENDING", "SCHEDULED")))
                .thenReturn(List.of());
        when(repository.save(any(Intervention.class))).thenAnswer(inv -> inv.getArgument(0));

        InterventionGenerator generator = new InterventionGenerator(repository);
        List<Intervention> created = generator.generate(profile);

        assertThat(created).hasSize(1);
        assertThat(created.get(0).getType()).isEqualTo(InterventionType.TUTOR_RECOMMENDATION.name());
        assertThat(created.get(0).getStatus()).isEqualTo(InterventionStatus.PENDING.name());
    }
}
