# Database Migrations

Schema is owned by [Flyway](https://flywaydb.org/), not Hibernate. Every
table in this project was previously created by `spring.jpa.hibernate.ddl-
auto: update` (dev) or was expected to already exist (`validate` in prod,
with no migration tool to have created it). That gap is what this change
closes.

## What changed

- `spring-boot-starter-data-jpa` + `mysql-connector-j` are unchanged.
- Added `flyway-core` and `flyway-mysql` to `pom.xml`.
- Added `src/main/resources/db/migration/V1__baseline_schema.sql` -- one
  `CREATE TABLE` per `@Entity` in `com.smart.tutor.model`, generated
  directly from each entity's `@Table`/`@Column`/`@Lob`/`@Enumerated`
  annotations so it matches exactly what Hibernate's `ddl-auto: update` had
  been creating.
- `application.yml` now sets `spring.jpa.hibernate.ddl-auto: validate`
  (previously only `application-prod.yml` did this) and configures Flyway
  to scan `classpath:db/migration`.
- `application-dev.yml` no longer overrides `ddl-auto` to `update` -- it
  inherits `validate` from the base config, same as prod.
- `application-test.yml` (the H2 profile used by `ReasoningControllerIT` and
  any similar Spring context IT tests) sets `spring.flyway.enabled: false`
  and keeps its existing `ddl-auto: create-drop` against in-memory H2. The
  baseline migration is written in MySQL-specific SQL (`ENGINE=InnoDB`,
  `utf8mb4_0900_ai_ci`) and isn't meant to run against H2.

## Why `validate` everywhere now

`validate` makes Hibernate check, on every startup, that every entity's
table/column/nullability expectations are actually satisfied by the current
schema -- and fail fast if they aren't. `update` silently patches the schema
to match the entities, which hides the exact kind of drift a migration tool
exists to catch (a column renamed in Java but not in a shared dev database,
a nullability change that would break existing rows, and so on). With
Flyway + `validate`, the only way to change the schema is to add a new
migration file -- there is no other path, in dev or prod.

## Adding a new migration

1. Add or change the relevant `@Entity` class as usual.
2. Add a new file at `src/main/resources/db/migration/V{N}__{description}.sql`,
   where `{N}` is the next integer after the highest existing `V*` file and
   `{description}` is a short snake_case summary (e.g.
   `V2__add_reflection_confidence_index.sql`). Flyway runs migrations in
   version order and records each one in the `flyway_schema_history` table;
   never edit or renumber a migration that has already been applied to any
   shared environment.
3. Write plain MySQL DDL matching the entity change exactly -- column name,
   type, nullability, and any index/unique constraint. `mysql-connector-j`
   is already a dependency; there is no other tool required.
4. Run the app locally (`./mvnw spring-boot:run` with the `dev` profile, the
   default) against a local MySQL instance. Flyway will apply any pending
   migrations automatically at startup, then Hibernate's `validate` check
   confirms the entities and schema now agree.

## Existing local databases

If you already have a local dev MySQL database that Hibernate's old
`ddl-auto: update` created, you don't need to drop it. `spring.flyway.
baseline-on-migrate: true` (set in `application.yml`) tells Flyway: if
`flyway_schema_history` doesn't exist yet and the schema already has tables,
record everything at or below `baseline-version` (`1`, matching
`V1__baseline_schema.sql`) as already applied instead of trying to
re-`CREATE TABLE` them. A brand new, empty database just runs
`V1__baseline_schema.sql` normally. Either way, only run this against a
database you're comfortable Flyway taking ownership of going forward.

## Regenerating the baseline (not needed day-to-day)

`generate_baseline.py` at the project root parses every `@Entity` in
`com.smart.tutor.model` and prints the `CREATE TABLE` statements that became
`V1__baseline_schema.sql`. It was a one-time tool for introducing Flyway
into a project that had none -- it is not part of the build and should not
be run again for routine schema changes; write new migration files by hand
as described above instead.
