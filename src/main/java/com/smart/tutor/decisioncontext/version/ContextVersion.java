package com.smart.tutor.decisioncontext.version;

import java.time.LocalDateTime;

/**
 * Context Version (Chapter 9A production hardening).
 *
 * A single, explicit stamp of "which code/config produced this
 * DecisionContext" -- Context Version, Schema Version, Generated
 * Timestamp, Builder Version, Policy Version, and Rule Engine Version,
 * exactly per the chapter's Context Versioning requirement.
 *
 * ARCHITECTURAL DECISION: this travels *alongside* a DecisionContext
 * (produced by {@link ContextVersionService}, carried by {@code
 * PipelineResult} and {@code DecisionContextSnapshot}) rather than being
 * added as a new field on {@link com.smart.tutor.decisioncontext.DecisionContext}
 * itself. DecisionContext's Builder/Factory/Assembler are completed,
 * tested modules (chapter brief: "Do NOT modify DecisionContext structure
 * unless required" / "Do NOT rewrite completed modules"), and every
 * field this record needs is either already static (schema/builder/
 * policy/rule-engine version strings) or already available elsewhere
 * (generatedTimestamp == DecisionContext#getCurrentTimestamp(),
 * contextVersion mirrors DecisionContextMetadata#getBuilderVersion()'s
 * role). Bolting a sixth near-duplicate metadata object onto an already-
 * immutable, already-tested class was judged higher risk than keeping
 * versioning as its own small, independently testable concept -- "only
 * enhance the production quality of the Cognitive Context Layer" is
 * better served by addition than by touching a finished class.
 */
public record ContextVersion(
        String contextVersion,
        String schemaVersion,
        LocalDateTime generatedTimestamp,
        String builderVersion,
        String policyVersion,
        String ruleEngineVersion
) {
    /** Combined "x.y.z-like" label useful for a single log field or audit column. */
    public String label() {
        return contextVersion + "/schema=" + schemaVersion + "/builder=" + builderVersion
                + "/policy=" + policyVersion + "/rules=" + ruleEngineVersion;
    }
}
