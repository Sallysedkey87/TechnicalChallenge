# PR: Add Employee automation (PIM) + branch cleanup

## Summary

Adds a Page Object Model layer and TestNG scenario for OrangeHRM's
PIM → Add Employee flow: log in, create an employee with a unique
timestamped name, capture the auto-generated Employee ID, and verify it
two ways in the Employee List — by name search and by ID search. A second
scenario covers entering an explicit Employee ID at creation time and
confirming it's honored rather than overridden.

Alongside the new flow, this PR rebuilds the framework's core layers
(`DriverManager`/`DriverFactory`, `ElementActions`, `ConfigReader`,
`BasePage`, `BaseTest`, `TestListener`) against the practice-framework
conventions (thread-safe driver lifecycle, single catch-and-wrap exception
policy, explicit-waits-only, Log4j2 + Allure), and removes the code left
over from the previous branch that no longer compiled against them
(`AdminAddUserTest`, the duplicate `base.BaseTest`, a dead `ConfigReader`
that had silently drifted out of sync with the one actually in use).

## Locator resilience — the row-matching step

`EmployeeListPage.getEmployeeIdForName` locates the target row by
splitting the input name and requiring **both** the first-name and
last-name parts to appear as cell text within the same row container —
never by row index or position. This matters because OrangeHRM's
Employee List table renders first and last name in separate cells (there
is no single "full name" cell to match against directly, which the
literal task spec implied but the real DOM doesn't support), has no
`id`/`data-*` attribute tying a row's name to its Employee ID column, and
re-sorts on refresh. Once the correct row is identified by content, the
Employee ID cell is read by a fixed position *within that row* — that's
ordinary column navigation, not the row-selection-by-index pattern this
approach was built to avoid. The net effect: the same employee is found
correctly whether it's the first row or the fiftieth, whether the table
just re-sorted, and whether another test run inserted employees
concurrently in the shared demo environment.

## Known gaps (see README "Known gaps" for the full list)

- `EmployeeListPage.searchByName`'s behavior against a possible
  autocomplete dropdown is unverified — needs a real run to confirm
  whether plain type+submit actually filters this screen.
- The success toast's inner markup was inferred from an earlier example
  page, not captured at actual save-time — locator may need adjustment
  once verified against a real save.
- `AddUserPage`, `SystemUsersPage`, and the old constructor-injected
  `pages.BasePage` remain in the tree, unrelated to this task and not
  wired into anything — left in place pending a decision on whether a
  future Add User scenario is still wanted.

## AI usage

Built iteratively with Claude. Full prompt log, plus notes on every
AI-suggested locator/wait/value that was rejected or rewritten and why,
is in `AI_Prompt_Log.md`.
