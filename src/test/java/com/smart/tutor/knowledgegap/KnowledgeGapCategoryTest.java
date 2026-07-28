package com.smart.tutor.knowledgegap;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class KnowledgeGapCategoryTest {

    @Test
    void containsAllExpectedCategories() {
        assertThat(KnowledgeGapCategory.values()).containsExactly(
                KnowledgeGapCategory.MISSING,
                KnowledgeGapCategory.WEAK,
                KnowledgeGapCategory.PREREQUISITE,
                KnowledgeGapCategory.MASTERY,
                KnowledgeGapCategory.DEPENDENCY,
                KnowledgeGapCategory.FORGOTTEN,
                KnowledgeGapCategory.REPEATED_MISTAKE,
                KnowledgeGapCategory.REVISION);
    }

    @Test
    void valueOfResolvesEachCategoryByName() {
        for (KnowledgeGapCategory category : KnowledgeGapCategory.values()) {
            assertThat(KnowledgeGapCategory.valueOf(category.name())).isEqualTo(category);
        }
    }
}
