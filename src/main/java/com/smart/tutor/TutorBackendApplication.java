package com.smart.tutor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Application entry point.
 *
 * This class did not exist anywhere in the project prior to this
 * commit -- every phase of this codebase (Phase 1's README says as
 * much: "Drop these into the project generated from Spring
 * Initializr") assumed it would be supplied by Spring Initializr
 * scaffolding, which was never actually generated/committed here.
 * Without it there is no `public static void main`, no
 * `@SpringBootApplication`, and `mvn spring-boot:run` has nothing to
 * run.
 *
 * Placed at the root of the `com.smart.tutor` package (not inside
 * `controller`, `service`, etc.) so Spring Boot's default component
 * scan -- which scans this class's package and every subpackage --
 * covers the entire existing tree (`controller`, `dto`, `event`,
 * `mapper`, `model`, `prediction`, `repository`, `service` and all of
 * `service`'s subpackages) with no `@ComponentScan`/`@EntityScan`
 * override needed. Every `@Entity`, `@Repository`, `@Service`,
 * `@Component`, and `@RestController` in this project already lives
 * under `com.smart.tutor`, so this one placement is sufficient.
 *
 * No other configuration lives here deliberately -- profile-specific
 * settings (datasource, logging, ml.prediction.*) belong in
 * application.yml / application-{profile}.yml, not hardcoded here.
 */
@SpringBootApplication
public class TutorBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(TutorBackendApplication.class, args);
    }
}
