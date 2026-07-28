package com.smart.tutor.personalization;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PersonalizationEngineTest {

    @Mock
    private PersonalizationManager manager;

    @Mock
    private PersonalizationContext context;

    @Mock
    private PersonalizationResult result;

    private PersonalizationEngine engine;

    @BeforeEach
    void setUp() {
        engine = new PersonalizationEngine(manager);
    }

    @Test
    void generateWrapsManagerResultInOutcome() {
        when(manager.process(context)).thenReturn(result);

        PersonalizationEngine.Outcome outcome = engine.generate(context);

        assertThat(outcome.result()).isSameAs(result);
        verify(manager).process(context);
    }

    @Test
    void generateRejectsNullContext() {
        assertThatThrownBy(() -> engine.generate(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void outcomeRejectsNullResult() {
        assertThatThrownBy(() -> new PersonalizationEngine.Outcome(null)).isInstanceOf(NullPointerException.class);
    }
}
