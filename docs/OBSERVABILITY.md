# Observability

## What changed and why

Every chapter that tracks its own counters (`ReflectionMetrics` and its
siblings across other chapters) originally did so with plain
`java.util.concurrent.atomic.LongAdder`/`DoubleAdder` fields on a singleton
`@Component`. That works for a quick in-process snapshot, but the moment
the application restarts (a deploy, a crash, a routine redeploy) every
counter resets to zero -- there is no history, no way to see "requests per
minute over the last day," and no way to alert on a metric trending in the
wrong direction.

Chapter 11G's `ReflectionMetrics` has been rewired onto
[Micrometer](https://micrometer.io/), which Spring Boot supports natively
via `spring-boot-starter-actuator`. Micrometer counters/summaries are
exported through `spring-boot-starter-actuator`'s `/actuator/prometheus`
endpoint, so a Prometheus server can scrape and store them outside the
application's own process -- metric history now survives an application
restart because it lives in Prometheus, not in JVM memory.

## What was added

- `pom.xml`: `spring-boot-starter-actuator` and
  `io.micrometer:micrometer-registry-prometheus`.
- `application.yml`: `management.endpoints.web.exposure.include` set to
  `health,info,metrics,prometheus` so those three endpoints are reachable;
  everything else stays disabled by default.
- `ReflectionMetrics` now takes a `MeterRegistry` constructor argument
  (auto-provided by Spring Boot once Actuator is on the classpath) and
  registers:
  - `reflection.reports.generated` (`Counter`)
  - `reflection.score` / `reflection.confidence` (`DistributionSummary`,
    tracks the full distribution, not just a running average)
  - `reflection.observations` (`Counter`, tagged `type=strength` /
    `weakness` / `improvement_opportunity`)
  - `reflection.insights.generated` (`Counter`)

The public `ReflectionMetrics.Snapshot` record and `snapshot()` method are
unchanged, so `ReflectionMetricsService` and anything already calling it
keeps working exactly as before -- the values just now come from Micrometer
meters instead of hand-rolled adders.

## Verifying it locally

```
curl http://localhost:8080/actuator/prometheus | grep reflection_
```

## Applying this to other chapters

This chapter is the reference implementation. Every other chapter's
`XMetrics` class can be migrated the same way: inject `MeterRegistry`,
replace `LongAdder`/`DoubleAdder` fields with `Counter`/`DistributionSummary`
instances registered in the constructor, keep the existing `Snapshot`
record's shape so nothing downstream has to change. That migration has not
been done for prior chapters yet -- it is a separate, explicit decision
per this project's "don't rewrite previous chapters" rule, not something
this change does implicitly.
