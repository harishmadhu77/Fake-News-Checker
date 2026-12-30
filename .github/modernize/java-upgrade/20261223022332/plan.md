# Upgrade Plan: fake news prediction (20261223022332)

- **Generated**: 2026-12-23T07:53:09+05:30
- **HEAD Branch**: N/A
- **HEAD Commit ID**: N/A

## Available Tools

**JDKs**
- JDK 25.0.3: C:\Program Files\Java\jdk-25.0.3\bin (target project JDK, used by upgrade and validation)
- JDK 17: not available (baseline will be skipped)

**Build Tools**
- Maven: no system Maven installation found
- Maven 3.9+: **<TO_BE_INSTALLED>** (required for environment setup and validation)

## Guidelines

> Note: You can add any specific guidelines or constraints for the upgrade process here if needed, bullet points are preferred.

- Upgrade Java runtime to Java 25.
- Use auto-execution mode without asking questions unless a genuine blocker requires user input.
- Preserve unrelated behavior.
- Use the current environment and available JDK 25.0.3.

## Options

- Working branch: appmod/java-upgrade-20261223022332
- Run tests before and after the upgrade: true

## Upgrade Goals

- Java 25

## Technology Stack

| Technology/Dependency | Current | Min Compatible Version | Why Incompatible |
| --------------------- | ------- | ---------------------- | ---------------- |
| Java | 17 | 25 | User requested |
| Spring Boot | 3.2.5 | 3.5.16 | Current Spring Boot line predates Java 25 support; 3.5.x is the compatible stable line |
| Maven | unavailable | 3.9.0 | Maven 3.9+ is recommended for current Java upgrades |
| maven-compiler-plugin | 3.13.0 | 3.13.0 | Compatible with Java 25 |
| spring-boot-maven-plugin | managed by Boot 3.2.5 | managed by Boot 3.5.16 | Must align with the upgraded Spring Boot parent |

## Derived Upgrades

- Set `maven.compiler.release` to 25 so main and test sources compile for Java 25.
- Upgrade Spring Boot parent from 3.2.5 to 3.5.16 to use framework and ASM versions compatible with Java 25.
- Update README prerequisites and stack from Java 17 to Java 25.
- Install Maven 3.9+ because no system Maven installation is available.

## Impact Analysis

### Dependency Changes

| File | Dependency | Current | Action | Target | Reason |
|------|------------|---------|--------|--------|--------|
| pom.xml | spring-boot-starter-parent | 3.2.5 | upgrade | 3.5.16 | Java 25-compatible Spring Boot line |
| pom.xml | maven.compiler.release | 17 | upgrade | 25 | Compile and test sources for Java 25 |

### Source Code Changes

No source changes are required. Compatibility scan found no `javax.*`, `sun.*`, `jdk.internal.*`, reflection, `SecurityManager`, or removed-JDK-API usage.

### Configuration Changes

No application configuration changes are required.

### CI/CD Changes

No CI/CD files are present.

### Documentation Changes

| File | Location | Current | Required Change | Reason |
|------|----------|---------|----------------|--------|
| README.md | Tech stack | Java 17 | Java 25 | Keep documented prerequisites aligned |
| README.md | Prerequisites | JDK 17 | JDK 25 | Keep documented prerequisites aligned |

### Risks & Warnings

- **Spring Boot 3.2.5 → 3.5.16**: The project uses standard Spring Boot starters and APIs, but dependency-management changes could expose transitive incompatibilities. **Mitigation**: compile main/test sources, run the full test suite, and fix any failures.
- **No base JDK 17**: A pre-upgrade baseline cannot be run with JDK 17. **Mitigation**: use the existing target reports only as context and validate the upgraded project with JDK 25.
- **No Git repository**: Version control operations are unavailable. **Mitigation**: record all file changes in progress and summary files; do not initialize Git.

## Upgrade Steps

- Step 1: Setup Environment
  - **Rationale**: Install the required Maven build tool and verify JDK 25 availability.
  - **Changes to Make**: Install Maven 3.9+; no project files change.
  - **Verification**: Use JDK 25.0.3 and `mvn -version`; expected Maven 3.9+ and Java 25.

- Step 2: Setup Baseline
  - **Rationale**: The current project uses Java 17, but JDK 17 is unavailable.
  - **Changes to Make**: Skip baseline compilation/tests.
  - **Verification**: Record `SKIPPED` because base JDK 17 is unavailable.

- Step 3: Upgrade Java and Spring Boot Compatibility
  - **Rationale**: Align the compiler release and framework dependency line with Java 25.
  - **Changes to Make**: Apply Dependency Changes in `pom.xml`; update README documentation changes.
  - **Verification**: With JDK 25.0.3 and Maven 3.9+, run `mvn clean test-compile -q`; expected successful main and test compilation.

- Step 4: CVE Validation & Fix
  - **Rationale**: Check direct dependencies for known vulnerabilities and fix reported CVEs when patched versions are available.
  - **Changes to Make**: Extract direct dependencies and scan with the Java CVE validation tool; apply minimal version fixes if required.
  - **Verification**: Run `mvn clean test-compile -q`, then re-scan direct dependencies.

- Step 5: Final Validation
  - **Rationale**: Confirm Java 25 compilation and all tests pass.
  - **Changes to Make**: Resolve any build/test failures and remove temporary workarounds.
  - **Verification**: Run `mvn clean test -q` with JDK 25.0.3 and Maven 3.9+; expected 100% test pass rate.
