# Testara Varar (experimental)

An opt-in Markdown-native BDD integration, alongside rather than replacing
Testara Cucumber. Varar owns matching, document drift, comparisons and JUnit
discovery. Testara remains responsible for automation and dependency resolution.

## Local smoke test

Java 21, Maven 3.9+:

```sh
mvn -pl testara-varar -am test
```

The two counter examples use fresh state and execute through Varar's native
JUnit Platform engine. Change the expected value to see a failure. This smoke
test establishes engine wiring, not yet full Testara runtime parity.

## Consumer setup

Import the Testara BOM and explicitly align the JUnit BOM to 6.1.3 (before
other imported BOMs that manage JUnit; inspect the effective POM). Add
`io.github.ygrip:testara-varar` and `org.junit.platform:junit-platform-suite`
as test dependencies; use Surefire 3.6.1 or a verified compatible version.
Copy the config and suite pattern from this module, choosing your own step
package and oath glob. The dependency is not yet published.

The bridge exposes `TestaraVarar.component`, `command` and `matches` for
step bodies when a Testara context has already been initialized. It does not
yet bootstrap Testara or provide per-example resource cleanup. Do not put
Testara calls in Varar discovery/registration or parameter parsers.

JUnit 6 is required by the upstream 0.9.0 example; do not combine this
experimental adapter with Testara's existing JUnit 5 engine in the same JVM
until compatibility is verified. Keep separate Maven test modules if needed.

See [implementation plan](../docs/VARAR-INTEGRATION.md) for parity requirements
and merge gates. Upstream: https://varar.dev/ and
https://github.com/varar-dev/varar-examples/tree/main/java-junit-maven.
