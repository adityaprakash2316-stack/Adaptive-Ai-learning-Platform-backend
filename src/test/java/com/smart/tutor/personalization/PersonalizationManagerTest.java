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
class PersonalizationManagerTest {

    @Mock
    private PersonalizationAnalyzer analyzer;

    @Mock
    private PersonalizationContext context;

    @Mock
    private PersonalizationResult result;

    private PersonalizationManager manager;

    @BeforeEach
    void setUp() {
        manager = new PersonalizationManager(analyzer);
    }

    @Test
    void processDelegatesToAnalyzer() {
        when(analyzer.analyze(context)).thenReturn(result);

        PersonalizationResult actual = manager.process(context);

        assertThat(actual).isSameAs(result);
        verify(analyzer).analyze(context);
    }

    @Test
    void processRejectsNullContext() {
        assertThatThrownBy(() -> manager.process(null)).isInstanceOf(NullPointerException.class);
    }
}
