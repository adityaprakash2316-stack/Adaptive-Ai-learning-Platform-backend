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
class KnowledgeGapManagerTest {

    @Mock
    private KnowledgeGapAnalyzer analyzer;

    @Mock
    private KnowledgeGapContext context;

    @Mock
    private KnowledgeGapProfile profile;

    private KnowledgeGapManager manager;

    @BeforeEach
    void setUp() {
        manager = new KnowledgeGapManager(analyzer);
    }

    @Test
    void processDelegatesToAnalyzer() {
        when(analyzer.analyze(context)).thenReturn(profile);

        KnowledgeGapProfile actual = manager.process(context);

        assertThat(actual).isSameAs(profile);
        verify(analyzer).analyze(context);
    }

    @Test
    void processRejectsNullContext() {
        assertThatThrownBy(() -> manager.process(null)).isInstanceOf(NullPointerException.class);
    }
}
