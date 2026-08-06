# Video Demo Handoff

A genuine execution recording could not be created or uploaded from this environment because no screen-recording utility is installed and no link or credentials were provided for the external **CL Task Demos** drive.

For the final recording, run Chrome in visible mode and capture the complete browser flow plus the Maven result:

```powershell
$env:HEADLESS = "false"
mvn clean test "-Dsurefire.suiteXmlFiles=testng-pim-employee.xml" "-Dheal-enabled=false"
```

The recording should visibly show the unique employee name, successful-save toast, generated Employee ID on Personal Details, the single full-name search result with the matching ID, the single ID-search result, and Maven's final TestNG result. Upload the resulting video to **CL Task Demos** and add its share link to the pull request.
