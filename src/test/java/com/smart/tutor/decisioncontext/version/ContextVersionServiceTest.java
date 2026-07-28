package com.smart.tutor.decisioncontext.version;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.DecisionContextFactory;
import com.smart.tutor.decisioncontext.RawMaterials;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ContextVersionServiceTest {

    private final DecisionContextFactory factory = new DecisionContextFactory();
    private final ContextVersionService versionService = new ContextVersionService("9A-context-v1", "9A-policy-v1");

    private DecisionContext dummyContext() {
        RawMaterials raw = new RawMaterials(1L, null, null, null, null, null, null, null, null, null, null);
        return factory.create(raw);
    }

    @Test
    void versionOfReadsBuilderVersionFromContextMetadata() {
        DecisionContext context = dummyContext();
        ContextVersion version = versionService.versionOf(context);
        assertEquals("9A-context-v1", version.contextVersion());
        assertEquals(ContextVersionService.SCHEMA_VERSION, version.schemaVersion());
        assertEquals(ContextVersionService.RULE_ENGINE_VERSION, version.ruleEngineVersion());
        assertEquals("9A-policy-v1", version.policyVersion());
        assertEquals(context.getMetadata().getBuilderVersion(), version.builderVersion());
        assertNotNull(version.generatedTimestamp());
    }

    @Test
    void currentReturnsAVersionIndependentOfAnyContext() {
        ContextVersion version = versionService.current();
        assertEquals("9A-context-v1", version.contextVersion());
        assertNotNull(version.generatedTimestamp());
    }

    @Test
    void labelCombinesAllFiveVersionComponents() {
        ContextVersion version = versionService.current();
        String label = version.label();
        assertTrue(label.contains("9A-context-v1"));
        assertTrue(label.contains(ContextVersionService.SCHEMA_VERSION));
        assertTrue(label.contains(ContextVersionService.RULE_ENGINE_VERSION));
        assertTrue(label.contains("9A-policy-v1"));
    }
}
