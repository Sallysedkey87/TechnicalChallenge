# AI Tool Usage Summary

## Prompts and Requests

- Asked the AI to inspect the complete existing repository before making changes, including its Maven/TestNG setup, page-object conventions, CI pipeline, Git history, and current worktree state.
- Asked for an implementation of the PIM Add Employee scenario that captures OrangeHRM's generated Employee ID and verifies it through both full-name and ID searches.
- Required resilient locators, explicit synchronization, meaningful TestNG value assertions, a dedicated suite, submission documentation, and five blocking review comments on the original repository.
- Directed the AI to keep all work on the existing `sameh-branch`.
- Asked the AI to compile, run the focused browser scenario, inspect artifacts, and report any external limitation honestly.

## Rejected or Modified Suggestions

- Rejected selecting the first table row or reading a fixed row index. The shared demo environment can add or re-sort records concurrently. The kept locator first identifies the row by both unique visible name parts, then uses XPath `preceding-sibling` traversal from the first-name cell to its Employee ID cell.
- Rejected `Thread.sleep` for the save toast and autocomplete. The implementation waits for the transient toast, suggestion, loading spinner, URL transition, and populated ID value with `WebDriverWait`/`ExpectedConditions`.
- Rejected plain `By.name`/`By.id` for the PIM screens. Inputs are anchored to visible labels through XPath axes, while name fields use partial placeholder CSS selectors.
- Modified the inherited test setup by setting the implicit wait to zero for this scenario. Mixing the repository's implicit wait with explicit waits would make timeout behavior unpredictable.
- Rejected an assertion that only checked whether a row was displayed. The test asserts one result, the complete generated name, and equality with the captured Employee ID in both search paths.
- Rejected keeping a diagnostic manual-ID override after the shared demo proposed an already-used automatic ID. A manual fallback could make that run pass but would violate the requirement to capture OrangeHRM's auto-generated ID; the submitted code instead reports the server-side collision clearly.

## Validation Judgment

AI output was treated as a draft: locators were checked against the page-object model, screenshots, and live table structure; compilation was run separately; and focused browser runs were used as acceptance checks. One run reached Add Employee but the shared demo rejected its automatic ID as already existing, and another was redirected with “Session Expired.” Assertions were not weakened to hide either external-state failure.
