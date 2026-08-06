# Original Repository: Blocking Review Comments

The following five major comments apply to pre-existing code and would prevent approval if I were the second reviewer. They are documented rather than changed to keep the challenge implementation scoped.

## 1. Replace fixed sleeps and preserve interruption

`AddUserPage.java` uses multiple `Thread.sleep` calls and swallows `InterruptedException`. This creates slow, flaky tests and can leave interrupted test workers running. Wait for a concrete autocomplete or validation state with `WebDriverWait`, and restore the interrupt flag if interruption must be caught.

## 2. Do not hide navigation and page-load failures

`BaseTest.java` and `BasePage.java` catch broad exceptions during initial navigation and document readiness, print warnings, and continue. Tests can then fail much later with misleading element errors. Catch only expected timeout types and fail setup with the original cause when the application cannot be reached.

## 3. Remove brittle exact-class and positional locators

`LoginPage.java` relies on complete `class` attribute strings and positional XPath expressions for required-field messages. Any harmless class-order or markup change breaks the tests. Anchor locators to labels, stable attributes, semantic roles, and local relationships instead.

## 4. Remove machine-specific and destructive repair scripts

`test-report.sh` changes to a hard-coded personal macOS path, while the repair scripts recursively delete user-level Maven and Selenium caches. These scripts are unsafe and non-portable. Resolve paths from the repository root, limit cleanup to project outputs by default, and require explicit confirmation for shared-cache deletion.

## 5. Separate CI reporting from mandatory test execution

The GitHub workflow makes the standard cross-browser job depend on the Healenium job, then always deploys reports and sends email from that first job. A Healenium infrastructure or notification problem prevents independent browser coverage and creates external side effects on every run. Decouple test jobs, pin container/action versions, and move publishing/email into a gated reporting job that consumes test artifacts.
