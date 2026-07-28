package com.smart.tutor.decisioncontext.version;

import com.smart.tutor.decisioncontext.DecisionContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Context Version Service (Chapter 9A production hardening).
 *
 * The single source of "what version is this build of the Cognitive
 * Context Layer" -- every version string is either a compile-time
 * constant (schema/rule-engine version, bumped by hand when those
 * shapes change) or externally configurable (context/policy version,
 * so an ops team can bump a policy generation without a redeploy).
 *
 * Deliberately reads {@link DecisionContext#getMetadata()}'s existing
 * {@code builderVersion} rather than inventing a second one -- see
 * {@link ContextVersion}'s javadoc for why this whole concept stays
 * out of DecisionContext itself.
 */
@Component
public class ContextVersionService {

    /** Bumped whenever DecisionContext's field set or derived-signal semantics change. */
    public static final String SCHEMA_VERSION = "9A-schema-v1";
    /** Bumped whenever DecisionRuleEngine's rule set or a rule's own evaluation semantics change. */
    public static final String RULE_ENGINE_VERSION = "9A-rules-v1";

    private final String contextVersion;
    private final String policyVersion;

    public ContextVersionService(@Value("${decision.context-version:9A-context-v1}") String contextVersion,
                                  @Value("${decision.policy-version:9A-policy-v1}") String policyVersion) {
        this.contextVersion = contextVersion;
        this.policyVersion = policyVersion;
    }

    /** Version stamp for a specific, already-built DecisionContext -- reuses its own
     * generatedTimestamp and builderVersion rather than fabricating new ones. */
    public ContextVersion versionOf(DecisionContext context) {
        LocalDateTime generatedAt = context.getCurrentTimestamp() == null ? LocalDateTime.now() : context.getCurrentTimestamp();
        String builderVersion = context.getMetadata() == null ? "unknown" : context.getMetadata().getBuilderVersion();
        return new ContextVersion(contextVersion, SCHEMA_VERSION, generatedAt, builderVersion, policyVersion, RULE_ENGINE_VERSION);
    }

    /** Version stamp for "right now," independent of any particular context -- useful for
     * a /version health endpoint or a snapshot taken outside the normal pipeline. */
    public ContextVersion current() {
        return new ContextVersion(contextVersion, SCHEMA_VERSION, LocalDateTime.now(), "9A-v1", policyVersion, RULE_ENGINE_VERSION);
    }
}
