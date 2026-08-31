# Selenium + TestNG Automation Framework

A scalable, Page-Object-based UI automation framework built with Java, Selenium WebDriver, and TestNG.

## Stack

| Concern            | Library                                  |
|--------------------|-------------------------------------------|
| Browser automation | Selenium WebDriver 4                      |
| Test runner        | TestNG                                    |
| Driver binaries     | WebDriverManager (auto-downloads drivers) |
| Logging            | Log4j2                                    |
| Reporting          | Allure                                    |
| AI failure summary | Claude (Anthropic API), opt-in            |
| Self-healing locators | Healenium, opt-in                      |
| Build              | Maven                                     |

## Project structure

```
src/main/java/com/framework/
├── core/
│   ├── ConfigReader.java   # loads config.properties, -D overrides supported
│   ├── DriverFactory.java  # creates/quits WebDriver per thread
│   └── BaseTest.java       # TestNG @BeforeMethod/@AfterMethod driver lifecycle
├── pages/
│   ├── BasePage.java       # shared click/type/getText/wait helpers
│   ├── LoginPage.java      # sample page object
│   └── HomePage.java       # sample page object
└── utils/
    ├── WaitUtils.java       # centralised explicit waits
    └── ScreenshotUtils.java # failure screenshot capture

src/test/java/com/framework/
├── ai/
│   └── AiReportSummarizer.java # reads Allure results, asks Claude for a failure summary
├── listeners/
│   └── TestListener.java   # wires TestNG events -> Allure attachments + AI summary
└── tests/
    └── LoginTest.java      # sample test class

src/test/resources/
├── config.properties        # browser, baseUrl, timeouts, test data, self-healing toggle
└── healenium.properties     # Healenium backend connection settings (self-healing)

testng.xml                  # parallel cross-browser suite definition
```

## Running the tests

```bash
# Default run (uses browser/baseUrl from config.properties + testng.xml)
mvn test

# Override browser or base URL from the command line / CI
mvn test -Dbrowser=firefox -DbaseUrl=https://staging.example.com

# Run headless
mvn test -Dheadless=true
```

Reports and artifacts are written to `test-output/`:
- `test-output/allure-results/` — raw Allure result JSON + screenshot attachments.
  View with `allure serve test-output/allure-results`, or build a static site with
  `allure generate test-output/allure-results -o test-output/allure-report`
  (requires the [Allure commandline](https://allurereport.org/docs/install/) tool).
- `test-output/screenshots/` — screenshots captured automatically on test failure
- `test-output/logs/automation.log` — Log4j2 execution log
- `test-output/` (TestNG default reports: `emailable-report.html`, `index.html`)

### AI report summary

**The idea:** raw Allure/TestNG output tells you *what* passed or failed, but
not *why*, or which failures are actually related. After every suite run —
passed, failed, or mixed — `AiReportSummarizer`
(`src/test/java/com/framework/ai/AiReportSummarizer.java`) reads the Allure
result JSON from `test-output/allure-results/` and asks an LLM (Claude) to
turn that into a short markdown report at `test-output/ai-summary.md`:
overall pass/fail counts, failures grouped into likely root-cause clusters
with flaky/environment issues called out separately from real regressions,
and notes on the passing tests where relevant. It runs once per suite (not
per test), so it never slows down or affects individual test results.

This is enabled by default (`aiSummary.enabled=true` in `config.properties`;
set to `false`, or pass `-DaiSummary.enabled=false`, to turn it off).

**It will not call any API on its own — this requires your own Anthropic
account and API key**, which is a paid subscription (Anthropic bills by
usage; a free trial credit is typically available for new accounts). Without
a key, `mvn test` still runs fine and `test-output/ai-summary.md` is still
written, just with plain pass/fail counts and a note that AI analysis was
skipped — nothing breaks, you just don't get the AI write-up.

To enable the AI analysis:

1. Create/sign in to an Anthropic account and generate an API key at
   [console.anthropic.com/settings/keys](https://console.anthropic.com/settings/keys)
   (this is where the "subscription" — i.e. billing — is set up; the key
   itself looks like `sk-ant-api03-...`).
2. Put that key in the `ANTHROPIC_API_KEY` environment variable of the
   **same terminal session** you'll run `mvn test` from (setting it in one
   window doesn't carry over to another, and it doesn't persist once that
   terminal closes unless you save it as shown below):

   ```bash
   # macOS / Linux
   export ANTHROPIC_API_KEY=sk-ant-api03-...
   ```

   ```powershell
   # Windows PowerShell (prompt looks like "PS C:\...>")
   $env:ANTHROPIC_API_KEY = "sk-ant-api03-..."
   ```

   ```cmd
   :: Windows cmd.exe (prompt looks like "C:\...>", no "PS")
   set ANTHROPIC_API_KEY=sk-ant-api03-...
   ```
3. Run `mvn test` from that same window, then open
   `test-output/ai-summary.md`.

To persist the key across terminal sessions instead of setting it every
time, add the `export`/`$env:` line to your shell profile (`~/.bashrc`,
`~/.zshrc`, PowerShell `$PROFILE`), or set it as a permanent user/system
environment variable via your OS settings. Either way, never commit the key
to `config.properties` or any file in the repo — treat it like a password.

### Self-healing locators (Healenium)

**The idea:** UI automation breaks constantly because a locator (`By.id`,
`By.cssSelector`, etc.) stops matching after the app's markup changes, even
when the element itself is still there in spirit — same button, new
attribute. [Healenium](https://healenium.io/) sits between your test and
Selenium as a proxy: it records how each locator resolved on passing runs,
and when a locator later fails to find an element, it looks at the page's
current DOM, finds the closest match to what used to be there, "heals" the
locator on the fly so the test keeps running, and reports the drift so you
can fix the locator for good.

This is wired into `DriverFactory.initDriver()`
(`src/main/java/com/framework/core/DriverFactory.java`): when self-healing
is enabled, the raw `ChromeDriver`/`FirefoxDriver`/`EdgeDriver` is wrapped
with `SelfHealingDriver.create(driver)` before any timeouts/window setup, so
every locator call made through that driver (directly or via page objects
extending `BasePage`) is eligible for healing. No changes to page objects or
tests are required — healing is transparent at the `WebDriver` level.

It's **disabled by default** (`selfHealing.enabled=false` in
`config.properties`) because it requires a running Healenium backend
(a small service + Postgres database) to store and compare locator history —
without that backend up, enabling it will cause driver initialization to
fail trying to reach it.

To enable it:

1. Start the Healenium backend (backend service + Postgres) via Docker Compose,
   per the [Healenium quick-start guide](https://docs.healenium.io/getting-started/quickstart-guide).
   By default it exposes the backend on `http://localhost:7878`.
2. Point the framework at it in `src/test/resources/healenium.properties`:
   - `hlm.server.url` — URL of the Healenium backend (default `http://localhost:7878`)
   - `hlm.proxy.server.port` — local proxy port Healenium uses to intercept driver calls
   - `hlm.session.timeout` — session timeout (seconds) for the healing proxy
   - `hlm.score.cap` — minimum similarity score (0–1) a candidate element must
     hit to be accepted as a healed replacement; raise it to be stricter about
     what counts as "close enough"
   - `hlm.heal.enabled` — master on/off switch on the Healenium side itself
3. Turn it on for the framework: set `selfHealing.enabled=true` in
   `config.properties`, or pass `-DselfHealing.enabled=true` on the command line:

   ```bash
   mvn test -DselfHealing.enabled=true
   ```
4. Run your tests as usual. When a locator can't find its element, Healenium
   heals it, the test continues, and the healing event (old locator, new
   locator, score) is recorded by the backend — check the Healenium backend's
   reporting UI/API to review and promote healed locators back into your code.

`selfHealing.recoveryTries` (`config.properties`) controls how many healing
attempts Healenium makes per failed lookup before giving up and letting the
original `NoSuchElementException` propagate.

Self-healing is a safety net for locator drift, not a substitute for good
locators — treat healed-locator reports as a todo list for updating page
objects, not a permanent fix.

## Adding a new scenario (e.g. "search" or "checkout")

1. **Add a page object** in `src/main/java/com/framework/pages/`, extending `BasePage`.
   Define locators as `By` constants and expose intention-revealing methods
   (`searchFor(String term)`, not `typeIntoSearchBox(...)`).
2. **Add test data** to `src/test/resources/config.properties` if needed (or a
   dedicated `.properties`/CSV/JSON file under `src/test/resources` for larger data sets).
3. **Add a test class** under `src/test/java/com/framework/tests/`, extending `BaseTest`.
   Use the `driver` field BaseTest provides to construct your first page object; every
   subsequent page navigation should be modeled by page objects returning the next page object.
4. **Register the class** in `testng.xml` under the relevant `<test>` block's `<classes>`.

No changes to `BaseTest`, `DriverFactory`, or the listener are needed for new scenarios —
that plumbing is scenario-agnostic by design.

## Cross-browser / parallel execution

`testng.xml` runs three `<test>` blocks (Chrome, Firefox, Edge) in parallel
(`parallel="tests"`, `thread-count="3"`). `DriverFactory` uses a `ThreadLocal<WebDriver>`
so each thread's driver is fully isolated — safe for parallel execution without
extra locking in page objects or tests.

## Notes

- Sample `LoginPage`/`HomePage` target the public demo app https://www.saucedemo.com
  (already set as `baseUrl` in `config.properties`) so the suite runs out of the box.
  Swap the locators/`baseUrl` for your own application under test.
- Config resolution precedence: JVM `-D` system property > `config.properties` value.
- Self-healing (Healenium) is off by default and requires its own backend service;
  see [Self-healing locators](#self-healing-locators-healenium) above before enabling it.
