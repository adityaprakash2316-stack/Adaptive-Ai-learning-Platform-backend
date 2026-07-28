package com.smart.tutor.core;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AuditableHistoryEntityTest {

    private static final class TestEntity extends AuditableHistoryEntity {
    }

    @Test
    void onCreateSetsCreatedAtWhenAbsent() {
        TestEntity entity = new TestEntity();
        assertThat(entity.getCreatedAt()).isNull();

        entity.onCreate();

        assertThat(entity.getCreatedAt()).isNotNull();
    }

    @Test
    void onCreateDoesNotOverwriteExistingCreatedAt() {
        TestEntity entity = new TestEntity();
        var explicit = java.time.LocalDateTime.of(2020, 1, 1, 0, 0);
        entity.setCreatedAt(explicit);

        entity.onCreate();

        assertThat(entity.getCreatedAt()).isEqualTo(explicit);
    }

    @Test
    void idGetterAndSetterRoundTrip() {
        TestEntity entity = new TestEntity();
        entity.setId(42L);

        assertThat(entity.getId()).isEqualTo(42L);
    }
}
