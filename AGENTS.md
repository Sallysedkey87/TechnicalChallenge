# Repository Guidelines

## Project Structure & Module Organization

This is a Java 17 UI automation framework for OrangeHRM. Under `src/main/java/com/orangehrm`, keep page objects in `pages/` and helpers in `utils/`. Test setup belongs in `src/test/java/com/orangehrm/base`; TestNG classes belong in `src/test/java/com/orangehrm/tests`. Runtime settings are in `src/test/resources/`.

TestNG entry points are `testng.xml` (default smoke test), `testng-login-valid.xml`, and `testng-all.xml`. Healenium's Docker setup is in `healenium-2.1.10/`. Treat `target/`, `test-output/`, `reports/`, and `test-screenshots/` as generated artifacts.

## Build, Test, and Development Commands

- `mvn clean compile` compiles the framework with JDK 17.
- `mvn clean test` runs Maven's configured suite, `testng.xml`.
- `mvn test -Dsurefire.suiteXmlFiles=testng-all.xml` runs all login and admin-user scenarios.
- `mvn test -Dtest=LoginTest#testLoginWithValidCredentials` targets one TestNG method.
- `mvn clean install -DskipTests` verifies packaging without launching browsers.

Set `BROWSER=chrome|firefox|edge` and `HEADLESS=true` as overrides, or edit `config.properties`. Use Healenium's Docker Compose files only for self-healing tests.

## Coding Style & Naming Conventions

Use four-space indentation, PascalCase classes, camelCase members, and lowercase packages. Name page objects `*Page`, tests `*Test`, and test methods descriptively with a `test` prefix. Extend `BasePage` for UI abstractions and `BaseTest` for browser lifecycle; keep selectors and waits in page objects. No formatter or linter is configured, so match nearby code.

## Testing Guidelines

Tests use TestNG. Cover success and failure paths and add new tests to the appropriate suite XML. Keep tests independent, use page-object waits, and avoid fixed sleeps. Review Surefire results in `target/surefire-reports/`, Extent output in `reports/`, and failure images in `test-screenshots/`. There is no numeric coverage threshold.

## Commit & Pull Request Guidelines

History currently contains a single descriptive commit (`Initial commit: ...`), so use concise, imperative subjects such as `Add invalid-role user test`. Keep commits scoped and exclude generated reports, screenshots, IDE files, and secrets. Pull requests should explain the tested behavior, list commands and browsers run, link any issue, and attach screenshots or report excerpts when UI behavior or failures are relevant. Ensure the GitHub Actions cross-browser pipeline passes.

## Security & Configuration

The checked-in credentials are for the public demo only. Never commit real credentials, SMTP values, tokens, or local environment details; use environment variables or repository secrets instead.
