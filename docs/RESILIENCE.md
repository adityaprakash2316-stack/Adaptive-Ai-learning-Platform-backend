# Resilience

## The problem

`SelfReflectionService.buildContext()` reads six reports from six other
engines (`LearningAnalyticsService`, `PersonalizationService`,
`RecommendationService`, `KnowledgeGapService`,
`DifficultyAdaptationService`, `GoalLearningPathService`) plus four history
tables and a student profile, all through in-process `preview()` calls.
They're in-process Java method calls, not network calls to a separate
service -- but each one still ends up doing real work against MySQL
underneath, and MySQL calls can hang: a lock wait, connection pool
exhaustion, a slow query under load, a network blip to the database. Before
this change, there was no timeout anywhere in that chain. One slow call
meant `/api/v1/reflection/evaluate` (and `/student/{id}`) would simply hang
for as long as the underlying JDBC call did -- no bound, no fallback, and
nothing stopping every concurrent reflection request from piling up the
same way if the slowness were, say, a locked row a batch job was holding.

## What was added

- **`ReflectionUpstreamGateway`** -- a new component that wraps each of the
  six `preview()` calls in a `CompletableFuture` run on a small dedicated
  thread pool (`ReflectionAsyncConfig`, sized via
  `reflection.upstream.executor-pool-size`, default 6 -- one thread per
  call so all six genuinely run in parallel instead of one after another).
- **`@TimeLimiter`, `@CircuitBreaker`, `@Retry`** (Resilience4j) on each of
  those six gateway methods, all sharing one named instance,
  `reflectionUpstream`, configured in `application.yml`:
  - Each call is bounded to **3 seconds**. Past that, the call is
    cancelled and treated as a failure.
  - A failure is retried **once** (200ms wait) -- covers a one-off blip
    without doubling the worst case for a genuinely stuck call.
  - The circuit breaker opens after 50% of the last 20 calls fail (minimum
    10 calls observed first), so a *sustained* problem in one upstream
    engine stops sending it more traffic for 10 seconds rather than
    retrying into an already-broken dependency.
  - Every failure -- timeout, retry exhaustion, or an open circuit --
    surfaces as **`ReflectionUpstreamUnavailableException`**, naming which
    engine failed and for which student, instead of a raw
    `TimeoutException` or `CallNotPermittedException`.
- **`SelfReflectionService.buildContext()`** now fires all six gateway
  calls immediately and only blocks once, on
  `CompletableFuture.allOf(...).join()` -- so the six calls run
  concurrently instead of sequentially, and the whole context build is
  bounded by the slowest single call plus its retry, not the sum of all
  six.
- **`ReflectionController`** maps `ReflectionUpstreamUnavailableException`
  to **HTTP 503** with the failing engine name in the body, instead of a
  generic 500.

## What did not change

- The six upstream services' own `preview()` implementations are
  untouched -- this wraps the call, it doesn't change what's inside it.
- No other chapter's controller or service was touched. Every other
  chapter's engine-to-engine calls are exactly as resilient (or not) as
  they were before this change.

## Proof, not just annotations

Adding `@TimeLimiter`/`@CircuitBreaker`/`@Retry` is easy to get wrong in
ways that silently do nothing (the most common: calling an annotated
method from another method in the same class bypasses the Spring AOP
proxy entirely, so the annotations never fire). Two tests exist
specifically to catch that:

- `ReflectionUpstreamResilienceIT` makes `personalizationService.preview()`
  block for 30 seconds and asserts the whole `SelfReflectionService.preview()`
  call still fails, as `ReflectionUpstreamUnavailableException`, in well
  under 9 seconds -- proving the timeout is actually wired through the real
  Spring context, not just declared.
- `SelfReflectionServiceTransactionalIT` (from the `@Transactional` work)
  continues to pass unchanged, confirming this refactor didn't disturb the
  history/audit write atomicity already in place.

## Applying this to other chapters

This is the reference pattern, not something every chapter needs to adopt
automatically. A chapter should consider the same treatment if it makes
multiple in-process calls into other engines and a slow one could
currently block its own request indefinitely -- that's a separate,
explicit decision per chapter, same as the Micrometer migration in
`docs/OBSERVABILITY.md`.
