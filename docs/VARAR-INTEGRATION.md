# Testara Varar integration plan

Status: experimental foundation; not a release-ready Cucumber equivalent.

## Architecture and scope

- Keep `testara-varar` a sibling of `testara-cucumber`, relying on core,
  command and validation. Do not depend on cucumber glue or the existing custom
  JUnit 5 engine. Use upstream `dev.varar:junit:0.9.0` and its `varar` engine.
- Keep Java 21, existing reactor/release conventions and BOM coordinates.
  Isolate JUnit 6 dependency management locally; confirm dependency trees,
  Maven Surefire and standalone consumer resolution before release. Upstream
  example pins JUnit Platform 6.1.3 and Surefire 3.6.1.
- Treat Markdown oaths, stimuli, sensors, typed state, native tables and fenced
  blocks as first-class concepts. Do not introduce a Gherkin parser or convert
  Markdown into Cucumber JSON.

## Implementation stages

### 1. Extract framework bootstrap and lifecycle

Study `testara-cucumber/.../factory/TestaraObjectFactory.java`,
`testara-cucumber/.../hooks/TestaraLifecycleHooks.java` and
`testara-junit5/.../extension/TestaraFrameworkExtension.java`. Extract common
runtime initialization into a framework-neutral component (configuration,
TestContextProvider, RootRegistry, ClassScanner, @LoadProperties,
@TestComponent registration, retryable interceptors). Keep existing runners
delegating to the extracted component and preserve their sequential shared
scope semantics. Fail initialization explicitly, guard against concurrent
initialization and allow a subsequent run after failure. Do not initialize
during Varar discovery, which may run repeatedly.

### 2. Example scope and cleanup

Inspect the pinned Varar engine and public lifecycle extension points.
Varar's step registration takes place at discovery; a state supplier creates
fresh state at execution. Use a supported around-example execution hook if
available; otherwise propose an upstream lifecycle API or a thin JUnit
engine adapter that can propagate setup/cleanup failures to the test result.
Do not rely on TestExecutionListener exceptions to fail tests or on Jupiter
@BeforeEach/@AfterEach for a separate engine.

Bind a unique scope key per example (including each table row), release
registry, retry collectors, UI/HTTP resources and ThreadLocals in finally.
Preserve primary exceptions and attach cleanup failures as suppressed.
Evaluate a shared run-scope opt-in separately; default to per-example
isolation. Fix ScopeContextLoader's first-provider selection before mixing
engines/Spring; never assume SPI order. Verify repeated launcher sessions,
parallel worker reuse, failure before initialization and after partial setup,
and nested launchers. No silent fallback to uninjected instances.

### 3. Thin native steps

Implement reusable registration functions for command/property resolution,
validation, shared scenario values and retryable actions. Use typed state
and return actual observations for sensors; avoid comparing expected values
inside sensors and avoid evaluating commands twice. Map only equivalent
semantics, not every Cucumber keyword. Reuse underlying Testara APIs; no
copy/paste from Cucumber glue. Provide explicit extension points for
consumer-specific steps.

Add independent opt-in adapters/examples for API (request specs, HTTP status,
body observations), UI (Screenplay page/actions/observations), database,
streaming and Elasticsearch. Keep these optional to avoid a monolithic
dependency graph. Verify each adapter with deterministic in-process fixtures
or existing integration harnesses. Never run arbitrary command text from
untrusted documentation in privileged CI.

### 4. Reporting and agent integration

Use native JUnit XML and Varar run records (Markdown source path and line).
Inspect the upstream result schema; add a separate reporter input adapter
instead of pretending its records are Cucumber JSON. Preserve existing HTML
report support and failure outcomes. Handle stale/missing reports and
zero-example runs explicitly. Evaluate baseline/lockfile workflow: commit
reviewed baselines, never auto-acknowledge drift in CI.

Extend Testara Agent project discovery, generation, review and execution to
choose a BDD backend explicitly or detect unambiguously. Add Markdown oath
indexing, step-expression linkage, varar config scaffolding, run selection
by native supported selectors, and native results parsing. Keep existing
Cucumber tags, CLI flags, and output unchanged; don't invent Varar tags.
Add a starter project/archetype and update architecture, getting started,
best practices and CLI/MCP documentation.

## Merge gates

- [ ] Maven reactor builds and existing Cucumber/JUnit5 suites regress cleanly.
- [ ] JUnit 6 is scoped to Varar; standalone consumer effective POM and
  dependency tree contain aligned JUnit Platform versions.
- [ ] Real Varar pass/fail/table/drift and zero-discovery regression tests.
- [ ] Real Testara bootstrap, component injection, command and validation
  smoke tests with no external infrastructure.
- [ ] Example scope isolated across success, failure, table rows and reruns;
  deterministic cleanup, including parallel and failure paths.
- [ ] Representative API/UI integration and documented optional slice coverage.
- [ ] Native report and agent support, or explicitly documented staged release
  scope with no unsupported parity claims.
- [ ] CI validates module and isolated consumer; release profile includes
  new artifact, sources, javadocs and BOM entry without publishing in PR CI.

## Sources

- https://varar.dev/tutorials/get-started/
- https://varar.dev/explanation/varar-for-cucumber-users/
- https://varar.dev/reference/run-results/
- https://github.com/varar-dev/varar-examples/tree/main/java-junit-maven
