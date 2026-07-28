package com.smart.tutor.decisioncontext;

import org.springframework.stereotype.Service;

/**
 * Decision Context Assembler (Chapter 9A).
 *
 * "Merge information collected from multiple modules into a single
 * immutable DecisionContext. No business logic. No decision logic. Only
 * assembly." -- this class is the thin seam between {@link
 * DecisionContextBuilder} (which knows how to *fetch* from seven
 * different modules) and {@link DecisionContextFactory} (which knows how
 * to *construct* a valid, immutable DecisionContext). Kept separate from
 * the Builder so a future second source of RawMaterials (e.g. a batch
 * job replaying historical data rather than fetching live) can reuse
 * this assembly step without going through live repositories at all.
 */
@Service
public class DecisionContextAssembler {

    private final DecisionContextFactory factory;

    public DecisionContextAssembler(DecisionContextFactory factory) {
        this.factory = factory;
    }

    public DecisionContext assemble(RawMaterials raw) {
        return factory.create(raw);
    }
}
