package com.smart.tutor.dto.memory;

/**
 * Memory Context (Phase 2, Chapter 4 / Module 9 memory optimization).
 *
 * The composite MemoryManager hands back: one instance of each of the
 * five specialized memories, with no field repeated across layers (see
 * each layer's javadoc for exactly which layer owns which fact). This is
 * the structured, typed counterpart to StudentMemoryContext.
 * toCompressedPromptSummary() -- useful when a caller wants to read or
 * display individual layers (e.g. a future "memory inspector" API)
 * rather than just a flattened prompt string.
 */
public class MemoryContext {

    private final ShortTermMemory shortTerm;
    private final LongTermMemory longTerm;
    private final BehaviorMemory behavior;
    private final KnowledgeMemory knowledge;
    private final LearningMemory learning;

    public MemoryContext(ShortTermMemory shortTerm, LongTermMemory longTerm, BehaviorMemory behavior,
                          KnowledgeMemory knowledge, LearningMemory learning) {
        this.shortTerm = shortTerm;
        this.longTerm = longTerm;
        this.behavior = behavior;
        this.knowledge = knowledge;
        this.learning = learning;
    }

    public ShortTermMemory getShortTerm() { return shortTerm; }
    public LongTermMemory getLongTerm() { return longTerm; }
    public BehaviorMemory getBehavior() { return behavior; }
    public KnowledgeMemory getKnowledge() { return knowledge; }
    public LearningMemory getLearning() { return learning; }
}
