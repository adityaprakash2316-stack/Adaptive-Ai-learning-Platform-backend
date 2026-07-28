package com.smart.tutor.knowledgegap;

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
class KnowledgeGapEngineTest {

    @Mock
    private KnowledgeGapManager manager;

    @Mock
    private KnowledgeGapContext context;

    @Mock
    private KnowledgeGapProfile profile;

    private KnowledgeGapEngine engine;

    @BeforeEach
    void setUp() {
        engine = new KnowledgeGapEngine(manager);
    }

    @Test
    void detectWrapsManagerResultInKnowledgeGapResult() {
        when(manager.process(context)).thenReturn(profile);

        KnowledgeGapResult result = engine.detect(context);

        assertThat(result.profile()).isSameAs(profile);
        verify(manager).process(context);
    }

    @Test
    void detectRejectsNullContext() {
        assertThatThrownBy(() -> engine.detect(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void resultRejectsNullProfile() {
        assertThatThrownBy(() -> new KnowledgeGapResult(null)).isInstanceOf(NullPointerException.class);
    }
}
