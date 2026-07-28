package com.smart.tutor;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * The standard Spring Initializr smoke test -- verifies the full
 * application context wires up without error. Was missing for the
 * same reason TutorBackendApplication.java was: this project never
 * went through actual Spring Initializr generation, only had files
 * "dropped into" a scaffold that was never committed.
 *
 * Runs against the "test" profile (in-memory H2, Flyway disabled,
 * Hibernate create-drop -- see application-test.yml) instead of the
 * "dev" profile's live MySQL datasource, so this test doesn't require
 * a reachable database to run and doesn't hit the Flyway/
 * entityManagerFactory circular depends-on failure that occurs when
 * Flyway's MySQL-specific migrations run against a test context.
 */
@SpringBootTest
@ActiveProfiles("test")
class TutorBackendApplicationTests {

    @Test
    void contextLoads() {
    }
}
