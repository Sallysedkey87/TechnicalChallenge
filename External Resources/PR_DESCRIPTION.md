# Pull Request Description

This change adds an end-to-end TestNG scenario for creating a unique PIM employee and verifying the generated Employee ID through both full-name and ID searches. The Employee List locator deliberately does not use row position: it finds the table card containing both unique visible name values, anchors on the first-name cell, and traverses to the preceding sibling Employee ID cell. This remains stable when the table re-sorts or another employee is added concurrently because the relationship is evaluated within the name-matched row. Partial class/attribute selectors tolerate OrangeHRM's shared `oxd-` classes, while explicit waits synchronize autocomplete, loading overlays, the short-lived success toast, navigation, and the populated generated ID.

## Verification

Run the focused scenario with:

```bash
mvn clean test -Dsurefire.suiteXmlFiles=testng-pim-employee.xml
```
