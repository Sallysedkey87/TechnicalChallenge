# OrangeHRM Test Automation

Selenium + TestNG automation for OrangeHRM, built around a PIM Add
Employee scenario: log in, add an employee with a unique name, verify the
auto-generated Employee ID in the Employee List by both name search and
ID search.

## Stack

- Java 17, Maven
- Selenium 4.29 (Selenium Manager resolves drivers automatically)
- TestNG 7.9
- Log4j2
- Allure (`@Step` annotations — dependency still needs adding to
  `pom.xml`, see Known Gaps below)

## Project structure

```
src/main/java/com/orangehrm/
├── driver/      DriverManager (thread-safe lifecycle), DriverFactory (creation only)
├── core/        BasePage — shared driver access + navigation for page objects
├── elements/    ElementActions — centralized waits/interactions, ElementInteractionException
├── config/      ConfigReader — classpath-loaded, system property -> env var -> file priority chain
├── utils/       ScreenshotUtil (Allure attachment), ExtentReportManager (legacy, unused by current tests)
├── listeners/   TestListener — Allure/logging bridge for TestNG events
└── pages/       LoginPage, DashboardPage, EmployeeListPage, AddEmployeePage

src/test/java/com/orangehrm/tests/
├── BaseTest.java          Driver lifecycle only — create in setUp, unload in tearDown
├── LoginTest.java         Login scenario
└── AddEmployeeTest.java   Add Employee + verify in list (name search + ID cross-check)
```

## Setup

Credentials come from `config.properties` (`valid.username` / `valid.password`).
These are OrangeHRM's public demo credentials — acceptable for the shared
demo instance this points at, but should move to environment variables for
any real target application.

```bash
export APP_USERNAME=Admin
export APP_PASSWORD=admin123
```

## Running tests

```bash
mvn test
```

Override the browser at runtime:

```bash
mvn test -DBROWSER=firefox
```

## Design notes

- **One class per page** (Page Object Model) — locators are `private`,
  methods expose user behaviour.
- **Thread-safe by design** — `DriverManager` uses `ThreadLocal<WebDriver>`
  wrapped in `ThreadGuard.protect()`.
- **No hardcoding** — timeouts and base URL come from `ConfigReader`,
  never inline in code.
- **Fail fast** — `ElementActions` never swallows an exception; failures
  throw `ElementInteractionException` with the locator and action that
  failed.
- **Explicit waits only** — no `Thread.sleep`, no implicit waits. The
  success-toast wait (`AddEmployeePage.waitForSuccessToastToAppearAndDisappear`)
  waits for visibility then invisibility via `ExpectedConditions`.
- **Locator resilience** — `EmployeeListPage.getEmployeeIdForName` finds
  the target row by matching both name parts as cell text within the same
  row container, then walks to the ID cell in that row. No row index or
  positional locator, so table re-sorts or concurrent inserts elsewhere in
  the list can't point it at the wrong employee.

## Known gaps (tracked, not yet resolved)

- **Allure dependency isn't in `pom.xml` yet** — `@Step` annotations are
  used throughout but won't resolve until `allure-testng` is added.
- **Log4j2 dependency isn't in `pom.xml` yet** — same story; needs
  `log4j-api`/`log4j-core` plus a `log4j2.xml` in `src/test/resources`.
- **Employee Name search autocomplete is unverified** — `EmployeeListPage.searchByName`
  types and submits directly; unconfirmed whether this screen's search
  field needs a suggestion selected first to actually filter.
- **Success toast inner markup is unverified** — the container id
  (`oxd-toaster_1`) is confirmed from the real DOM, but the message
  paragraph's exact class was not captured at actual save-time.
- `AddUserPage.java`, `SystemUsersPage.java`, and the old constructor-injected
  `pages.BasePage.java` are leftover from the original repo, unrelated to
  the Add Employee task, and not wired into anything current.

## AI usage

This project was built iteratively with AI assistance. See
`AI_Prompt_Log.md` in the project's external resources folder for the
full prompt log and notes on any AI-suggested code that was rejected or
rewritten.
