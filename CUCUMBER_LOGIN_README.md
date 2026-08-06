# Cucumber Login Flow

## What was added
- Cucumber feature: `src/test/resources/features/login.feature`
- Step definitions: `src/test/java/com/orangehrm/stepdefinitions/LoginSteps.java`
- TestNG Cucumber runner: `src/test/java/com/orangehrm/runners/CucumberLoginTestRunner.java`
- Cucumber suite: `testng-cucumber.xml`
- Config keys in `src/test/resources/config.properties`:
  - `application.url`
  - `username`
  - `password`
  - `browser`

## Security behavior
- Credentials are read using:
  - `ConfigReader.getProperty("username")`
  - `ConfigReader.getProperty("password")`
- Password is never logged in plaintext.
- Log output masks password as: `Password = ********`

## Run
```powershell
mvn test -Dsurefire.suiteXmlFiles=testng-cucumber.xml
```

## Notes
- Existing framework keys (`app.url`, `valid.username`, `valid.password`) are kept for backward compatibility.

