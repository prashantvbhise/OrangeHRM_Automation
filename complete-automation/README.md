# OrangeHRM UI Test Automation

[![OrangeHRM UI tests](https://github.com/prashantvbhise/OrangeHRM_Automation/actions/workflows/ui-tests.yml/badge.svg)](https://github.com/prashantvbhise/OrangeHRM_Automation/actions/workflows/ui-tests.yml)

End-to-end UI tests for the [OrangeHRM](https://www.orangehrm.com/) open-source HR application, written in
Java with Selenium WebDriver, TestNG and ExtentReports, using the Page Object Model.

The tests run against the public demo site, OrangeHRM OS 5.9.1 at
<https://opensource-demo.orangehrmlive.com>. They cover every module except Maintenance: 79 test runs across
Login, Dashboard, Admin, PIM, Leave, Time, Recruitment, My Info, Performance, Directory, Claim and Buzz.

Tests drive the screens for the behaviour they check. They prepare and remove their data through OrangeHRM's REST
API, which is faster and more reliable than doing it through the screens.

---

## Contents

1. [Tech stack](#tech-stack)
2. [Prerequisites](#prerequisites)
3. [Quick start](#quick-start)
4. [Running the tests](#running-the-tests)
5. [Configuration](#configuration)
6. [Reports, screenshots and retries](#reports-screenshots-and-retries)
7. [Continuous integration](#continuous-integration)
8. [Project structure](#project-structure)
9. [Framework design](#framework-design)
10. [Reusable components](#reusable-components)
11. [Utilities](#utilities)
12. [Test data](#test-data)
13. [Test catalogue](#test-catalogue)
14. [Writing a new test](#writing-a-new-test)
15. [Working with the shared demo site](#working-with-the-shared-demo-site)
16. [Troubleshooting](#troubleshooting)

---

## Tech stack

| Tool | Version | Used for |
|---|---|---|
| Java | 17 | Language (`maven.compiler.release` 17) |
| Maven | 3.x | Build and test runner (Surefire 3.5.2) |
| Selenium WebDriver | 4.54.0 | Browser automation. Selenium Manager downloads the browser driver automatically |
| TestNG | 7.10.2 | Test framework: groups, suites, parallel runs, data providers, retries |
| ExtentReports | 5.1.2 | HTML report with screenshots |
| Commons IO | 2.16.1 | File helpers |
| Gson | 2.10.1 | JSON for the REST API client and the reference data file |

Supported browsers: **Chrome** (default), **Firefox** and **Edge**.

---

## Prerequisites

- **JDK 17** or newer, with `JAVA_HOME` set.
- **Maven 3.x** on the `PATH`. If Maven isn't installed, IntelliJ IDEA's bundled copy also works, e.g.
  `"C:\Program Files\JetBrains\IntelliJ IDEA Community Edition <version>\plugins\maven\lib\maven3\bin\mvn.cmd"`.
- **A supported browser** installed: Chrome, Firefox or Edge. You don't need to download a driver;
  Selenium Manager fetches the matching one on the first run.
- **Internet access** to the demo site.
- **RAM:** each browser takes several hundred MB. With less than about 2 GB free, run with 2 parallel
  browsers instead of 3 (see [Parallel runs](#parallel-runs)).

---

## Quick start

```bash
git clone https://github.com/prashantvbhise/OrangeHRM_Automation.git
cd OrangeHRM_Automation/complete-automation

# Smoke suite: a quick check of the main happy paths
mvn test -Dsuite=smoke

# Full regression suite, with no visible browser windows
mvn test -Dheadless=true
```

The report opens from the path printed at the end of the run:

```
Extent report: <project>/reports/<date_time>/index.html
```

---

## Running the tests

All commands are run from the `complete-automation` folder.

### Suites

The suite is chosen with `-Dsuite=<name>`, which loads `src/test/resources/suites/<name>.xml`.

| Command | Suite | What runs |
|---|---|---|
| `mvn test` | `regression` (default) | Every test in the `regression` group: the whole suite |
| `mvn test -Dsuite=smoke` | `smoke` | Tests in the `smoke` group: login, logout, user search, add an employee, a PIM report, Leave List |
| `mvn test -Dsuite=sweep` | `sweep` | Not a test run: deletes data that earlier runs left on the site (see [Leftover sweeper](#leftover-sweeper)). No browser opens |

The regression and smoke suites run every class under the `tests.*` packages and select tests by TestNG group,
so a new test class is picked up automatically as long as its tests are in the right group.

### Another OrangeHRM instance

```bash
mvn test -Denv=local     # reads config-local.properties (and reference-data-local.json) on top of the defaults
```

See [Environments](#environments).

### One class, or one test

```bash
# One class
mvn test -Dtest=BuzzTest

# Several classes
mvn test -Dtest="LocationsTest,PayGradesTest"

# One test method, or several methods of a class
mvn test -Dtest=ClaimTest#claimIsRejected
mvn test -Dtest="PerformanceTest#kpiCanBeAddedFoundAndDeleted+trackerIsShownToEmployee"
```

A run chosen with `-Dtest` runs one test at a time unless you give it a thread count: `-Dthread.count=2`.

### One module, or one group

`run.groups` replaces the suite's groups, so any module or mix of groups can be run without editing XML:

```bash
mvn test -Drun.groups=leave              # the Leave module
mvn test -Drun.groups=e2e                # only the multi-user business flows
mvn test -Drun.groups="pim,myinfo"       # two modules
```

### Headed or headless

```bash
mvn test -Dheadless=false   # watch the browsers (the default in config.properties)
mvn test -Dheadless=true    # no windows: faster, uses less memory, needed on CI
```

### Choosing a browser

```bash
mvn test -Dbrowser=firefox
mvn test -Dbrowser=edge
```

### Parallel runs

The suites run test **methods** in parallel (`parallel="methods"`), with 3 browsers at once by default. Each
thread has its own browser and its own test data, so tests never share state. To change the number of browsers:

```bash
mvn test -Dthread.count=2    # fewer browsers when memory is short
```

Every run starts by printing the settings it really uses, e.g.
`Run settings: suite 'OrangeHRM Smoke', ..., parallel methods with 2 threads, groups [auth], browser chrome (headless), retries 1, env default`.

A full regression run takes about 35 minutes, depending on how busy the demo site is.

### Turning retries off

While developing or debugging a test, turn retries off so that a failure shows up at once:

```bash
mvn test -Dtest=LeaveRequestTest -Dretry.count=0
```

### Combining options

Options can be combined freely:

```bash
mvn test -Dtest=DirectoryTest -Dheadless=true -Dretry.count=0
mvn test -Dsuite=smoke -Dbrowser=edge -Dthread.count=2
```

### From the IDE

Right-click a test class, a test method or a suite XML file and choose **Run**. The report listener and the
retry transformer are registered through `META-INF/services`, so reports and retries also work for runs
started from the IDE. Settings come from `config.properties` unless you add `-D...` VM options to the run
configuration.

---

## Configuration

Settings live in `src/test/resources/config.properties`:

| Key | Default | Meaning |
|---|---|---|
| `base.url` | `https://opensource-demo.orangehrmlive.com/web/index.php/auth/login` | Login page of the application under test |
| `browser` | `chrome` | `chrome`, `firefox` or `edge` |
| `headless` | `false` | `true` runs without browser windows |
| `timeout.seconds` | `20` | Longest time an explicit wait polls before it fails |
| `admin.username` / `admin.password` | `Admin` / `admin123` | The demo site's admin login |
| `date.format` | `yyyy-dd-MM` | Format the date inputs expect. The demo site uses year-**day**-month |
| `retry.count` | `1` | How many times a failed test is run again (`0` turns retries off) |
| `report.tester` | | Name shown as the tester in the report |
| `thread.count` | (suite XML: 3) | Tests (browsers) run at once. Also makes a `-Dtest` run parallel |
| `run.groups` | (suite XML) | Run only these TestNG groups, comma-separated |
| `sweep.before.run` | `false` | `true` runs the [leftover sweeper](#leftover-sweeper) before each suite |
| `sweep.min.age.minutes` | `60` | The sweeper keeps named test records younger than this, in case a run elsewhere is using them |

### Overriding a setting

`ConfigReader` looks for each key in this order, and the first value it finds wins:

1. **A JVM property:** `-Dkey=value`, e.g. `mvn test -Dheadless=true`.
2. **An environment variable:** `ORANGEHRM_` followed by the key in capitals, with dots changed to
   underscores. For example, `ORANGEHRM_ADMIN_PASSWORD` overrides `admin.password`.
3. **The environment's file:** `config-<env>.properties`, if an environment is chosen (see below).
4. **The value in `config.properties`.**

So CI, or someone testing a private OrangeHRM instance, can change any setting without editing the file.
Keep real passwords in environment variables, not in the properties files.

### Environments

An environment is a named set of settings for another OrangeHRM instance. Choose one with `-Denv=<name>` or the
`ORANGEHRM_ENV` environment variable. The run then reads:

- **`config-<name>.properties`:** any settings that differ from `config.properties`. Everything else keeps its
  default.
- **`testdata/reference-data-<name>.json`, if it exists:** any [reference data](#reference-data) values that differ.

`config-local.properties` is ready for the official OrangeHRM Docker image on `http://localhost:8080`. It uses the
year-month-day date format of a fresh installation and turns retries off. A fresh instance first needs the data
the tests pick from:
- a leave period and at least one leave type;
- at least one job title;
- at least two locations.

Run it with:

```bash
set ORANGEHRM_ADMIN_PASSWORD=<your admin password>      # PowerShell: $env:ORANGEHRM_ADMIN_PASSWORD="..."
mvn test -Denv=local
```

---

## Reports, screenshots and retries

Each run writes a folder `reports/<yyyy-MM-dd_HH-mm-ss>/`, so later runs never overwrite earlier ones. `reports/` is
git-ignored. The run prints the folder's two files when it ends:

- **`index.html`, the Extent report:**
  - **Run details:** the suite, environment and site address, browser, threads, groups and retries, so you can
    tell what a report covers.
  - **Every test:** its description, and categories for its groups (module, `smoke`, `e2e`...).
  - **A failed test:**
    - a screenshot of the page at the moment it failed, embedded as Base64 so the report is a single file you can share;
    - the page address;
    - the error;
    - the likely cause, when the shared site was at fault (see below).
  - **Categories** to filter on: `Retried`, `Clean-up-failed`, and one per cause.
- **`summary.md`, the run summary:**
  - the totals, and how many tests passed only after a retry;
  - the run details;
  - then three lists: the failed tests with their cause and page, the tests that needed a retry, and failed
    clean-up steps.
  - The same text is printed at the end of the run. It's Markdown, so CI shows it on the run's page.

### Likely causes

When a test fails, `utils.FailureDiagnosis` looks at the error and at the browser, which is still open, for signs
that the demo site rather than the application caused it:

| Cause | Sign |
|---|---|
| **Site ended the session** | The page says "Session Expired", or the browser is back on the login page (not counted for the `auth` tests) |
| **Site server error** | The page shows a server error, or an API call got an HTTP 5xx |
| **Site slow** | A wait ran out while a loading spinner was still showing |

A failure with **no cause** is the one to look at first: the application or the test is probably at fault.

### Retries

`RetryTransformer` gives every test a `RetryAnalyzer`, which re-runs a failed test up to `retry.count` times. This
absorbs the shared site's occasional slowness and errors. A test that needed a retry is still tagged **Retried**
in the report and listed in the summary, so flakiness stays visible. Maven's `Tests run / Failures / Errors /
Skipped` line counts the failed first attempt as skipped, and the retry as passed.

### Clean-up failures

A clean-up step that fails doesn't fail its test. It is printed as `Clean-up failed (...)`, logged on the test in
the report (category `Clean-up-failed`), and listed in the summary. Run `mvn test -Dsuite=sweep` afterwards to remove
what was left.

Raw TestNG and Surefire results, including JUnit-style XML, are in `target/surefire-reports/`.

---

## Continuous integration

The tests run on GitHub Actions through the workflow `.github/workflows/ui-tests.yml`, at the top of the repository.
It runs **only when started by hand**: there are no automatic runs on push or on a schedule.

### Starting a run

1. On GitHub, open the repository's **Actions** tab and choose **OrangeHRM UI tests**.
2. Click **Run workflow**, pick the options, and click the green **Run workflow** button.

| Option | Choices | Default |
|---|---|---|
| Suite | `smoke`, `regression`, `sweep` (only deletes leftover test data) | `smoke` |
| Browser | `chrome`, `firefox`, `edge` | `chrome` |
| Threads | 1 to 4 tests at once | 3 |
| Groups | TestNG groups, comma-separated, e.g. `leave,e2e`. Empty runs the whole suite | empty |
| Retries | 0, 1 or 2 | 1 |
| Delete leftover test data afterwards | runs the sweeper after the tests | on |

### What a run does

1. Checks out the code on a GitHub-hosted Linux machine, which already has the three browsers.
2. Sets up Java 17, with Maven's downloads cached between runs.
3. Runs `mvn test` headless with the chosen options.
4. Always, even when tests fail:
   - **Run summary:** `summary.md` is shown on the run's page (totals, failures with their likely cause,
     retries, failed clean-ups).
   - **Artifacts:** the Extent report and the Surefire results are uploaded as a zip, kept for 14 days.
5. If chosen, runs the sweeper (`-Dsuite=sweep`).

The run is marked failed if any test failed after its retries.

Only one run goes at a time: a second run waits for the first, so two runs never work on the demo's data
together. On CI (`CI=true`), Chrome and Edge also get `--disable-dev-shm-usage`, because Linux build machines give
them little shared memory.

### Settings and secrets

Nothing needs setting up for the public demo: its login is in `config.properties`. To test a private OrangeHRM,
add the repository secret `ORANGEHRM_ADMIN_PASSWORD` (Settings > Secrets and variables > Actions), and change the
site address with `ORANGEHRM_BASE_URL` in the workflow's `env:`, or with `-Denv=`.

### Running automatically later

Add triggers under `on:` in the workflow, next to `workflow_dispatch:`:

```yaml
  push:
    branches: [master]
    paths: ['complete-automation/**']      # smoke on every change to the tests
  schedule:
    - cron: '30 20 * * *'                  # every night at 20:30 UTC (02:00 in India)
```

A run started by a trigger has no inputs, so it uses the defaults. Change the defaults, or pass the suite in the
`mvn` command, to make it run the regression suite.

---

## Project structure

```
complete-automation/
├── pom.xml                         Dependencies, Java version, Surefire config (-Dsuite selects the suite)
├── README.md
├── reports/                        Extent reports, one folder per run (git-ignored)
└── src/test/
    ├── java/
    │   ├── api/                    REST API client: ApiSession, Records, EmployeeApi, LeaveApi, BuzzApi...
    │   ├── base/                   BaseTest, BasePage, UiActions: the framework's foundation
    │   ├── components/             Reusable UI widgets: tables, drop-downs, menus, dialogs...
    │   ├── config/                 ConfigReader (settings and environments)
    │   ├── data/                   Test data models (Employee, Location...), TestDataFactory, ReferenceData
    │   ├── driver/                 DriverFactory (one browser per thread) and BrowserType
    │   ├── housekeeping/           TestDataSweeper: deletes data earlier runs left behind
    │   ├── listeners/              Extent reporting, screenshots on failure, retries, sweep before a run
    │   ├── pages/                  Page objects, one package per OrangeHRM module
    │   │   ├── admin/  auth/  buzz/  claim/  dashboard/  directory/
    │   │   └── leave/  performance/  pim/  recruitment/  time/
    │   ├── tests/                  Test classes, one package per module
    │   │   ├── admin/  auth/  buzz/  claim/  dashboard/  directory/  housekeeping/
    │   │   └── leave/  myinfo/  performance/  pim/  recruitment/  time/
    │   └── utils/                  WaitUtils, XPathUtil, TestDataUtil, CsvData, ScreenshotUtil
    └── resources/
        ├── config.properties       Default settings
        ├── config-local.properties Settings for a local OrangeHRM (-Denv=local)
        ├── META-INF/services/      Registers the listeners with TestNG
        ├── suites/                 regression.xml, smoke.xml, sweep.xml
        └── testdata/               reference-data.json, invalid-logins.csv, files uploaded by tests
```

### What each layer does

| Layer | Package | Role |
|---|---|---|
| Tests | `tests.*` | Describe behaviour and make **assertions**. Know nothing about locators |
| Test bases | `tests.*.XxxTestBase` | Shared set-up for a module, e.g. "add an employee with a login and delete them after the test" |
| Page objects | `pages.*` | One class per screen. Expose **actions** and return data or the next page. No assertions |
| Components | `components` | Widgets that appear on many pages: table, drop-down, autocomplete, date picker, menus, dialogs, toasts |
| Foundation | `base` | Browser lifecycle, clean-up, safe clicks and typing, shared page features |
| API | `api` | Creating and deleting test data through OrangeHRM's REST API, without the browser |
| Test data | `data`, `housekeeping` | Data models, factories, reference data, and the leftover sweeper |
| Infrastructure | `driver`, `config`, `listeners`, `utils` | Browsers, settings, reporting, retries, waits, locator helpers, CSV reading |

---

## Framework design

### Page Object Model with fluent navigation

Each OrangeHRM screen has a page object in `pages/<module>/`. Actions that move to another screen return
that screen's page object, so a test reads as a user journey:

```java
PayGradePage grade = loginPage().loginAsAdmin()   // LoginPage -> DashboardPage
        .openAdmin()                               // -> SystemUsersPage
        .openPayGrades()                           // -> PayGradesPage
        .add(name);                                // -> PayGradePage (the new grade)
grade.addCurrency("INR - Indian Rupee", "10000", "20000");
```

Rules the pages follow:

- **No assertions in pages.** Pages return values (`getStats`, `getCellText`, `isListed`...) and the
  tests assert on them.
- **Each page waits for itself.** `waitUntilLoaded()` waits for the page's URL, its heading and for
  loading spinners to go away. Navigation methods return `new XxxPage().waitUntilLoaded()`.
- **Elements are found by what the user sees,** such as a field's label, a button's text or a column's
  header, rather than by position or generated ids. For example, `new OxdDropdown("Country")` and
  `table.getCellText(row, "City")`.
- **Modules with a top menu** have a menu class (`LeaveMenu`, `TimeMenu`, `RecruitmentMenu`, `ClaimMenu`,
  `PerformanceMenu`) that opens each of the module's pages. Pages of the same module share a base page
  (`LeaveBasePage`, `TimeBasePage`...).
- **Similar screens share one page object.** For example, `AdminListPage`, driven by the `AdminList` enum,
  covers eight Admin lists that differ only in their names.

### `base` package

| Class | What it does |
|---|---|
| `UiActions` | Parent of every page and component. `click` waits until the element is clickable and retries while a loading overlay covers it; if the sticky header is in the way, it scrolls the element to the centre. `type` replaces a field's text reliably in OrangeHRM's Vue inputs. `text` and `texts` re-read an element the page has redrawn. Also `isDisplayed` and `clearField` |
| `BasePage` | Parent of every page object. Gives access to the shared components: `header()`, `sideMenu()`, `topNav()`, `toast()`, plus `getFieldErrors()` for form validation messages |
| `BaseTest` | Parent of every test class. See below |

### `BaseTest`: the test lifecycle

- **`@BeforeMethod`** opens a new browser for the test, on the login page.
- **Between the test and `@AfterMethod`**, TestNG reports the result. For a failure, `TestListener` takes the
  screenshot and diagnoses the cause while the page is still open.
- **`@AfterMethod`** runs the test's clean-up steps, adds any that failed to the report, then closes the browser.
- **`loginPage()`** returns the login page object.
- **`switchUser(username, password)`** signs out through the server, signs in as someone else and opens
  their dashboard. It's used when a test needs two people, for example an employee submits and an admin
  approves.
- **`freshAdminSession()`** is `switchUser` for the configured admin. Tests use it, for example, to check
  that the admin sees an employee's change.
- **`openAppPage(path)`** opens a page directly, e.g. an employee's record by its empNumber.
- **`cleanUpAfterTest(description, step)`** registers a step that removes data the test created, usually
  through the API:
  - Steps run after the test, newest first, whether the test passed or failed.
  - Register the step *before* creating the data, so a test that fails part-way still cleans up.
  - A clean-up step that fails is logged as `Clean-up failed (...)` and doesn't fail the test.
  - Clean-up steps are kept per thread, so parallel tests never run each other's clean-up.

### Driver management

`DriverFactory` keeps one `WebDriver` per thread in a `ThreadLocal`. That's what makes parallel runs safe:
each test method gets its own browser, created in `@BeforeMethod` and closed in `@AfterMethod`. The browser
comes from the `browser` and `headless` settings. Chrome and Edge are started with their password manager
pop-ups turned off; otherwise those pop-ups cover the page after signing in with the demo's well-known password.

### Waiting strategy

The framework uses **explicit waits only**, with no implicit waits and no `Thread.sleep`.

- **Waits built into actions:** every action in `UiActions` waits before acting.
- **Loading spinners:** `WaitUtils.waitForLoadersToDisappear()` waits for OrangeHRM's spinners, which
  block clicks while data loads.
- **Reloads after Search or Reset:** these use `WaitUtils.waitForReload()`, which waits for the spinner
  to appear and then disappear, so stale results are never read.
- **Lists that load late:** methods that read such a list wait until it is complete. For example,
  `BuzzPage.getComments` waits until the number of comments shown matches the post's comment count.

### Listeners

| Class | What it does |
|---|---|
| `TestListener` | Creates the Extent test entry, logs pass, fail and skip, attaches the failure screenshot, page address and likely cause, and writes the run summary at the end. Each result keeps its own report entry, so parallel tests can't write to each other's |
| `ExtentManager` | One report per run, in a time-stamped folder, with the run details |
| `RetryTransformer` / `RetryAnalyzer` | Give every `@Test` a retry analyser that re-runs failures up to `retry.count` times |
| `RunSettingsListener` | Applies `thread.count` and `run.groups` to the suite before it starts, and prints the settings the run uses |
| `SweepBeforeRunListener` | With `sweep.before.run=true`, runs the [leftover sweeper](#leftover-sweeper) before each suite |

The listeners are registered in `src/test/resources/META-INF/services/org.testng.ITestNGListener`, so they
apply to Maven and IDE runs alike. Don't list them in the suite XML as well.

### The API layer

OrangeHRM's web pages get and save their data through a REST API under `/web/index.php/api/v2`. The `api`
package calls that API directly, to set up and clean up test data without going through the screens:

| Class | What it does |
|---|---|
| `ApiSession` | A signed-in admin session over plain HTTP, separate from the browser. It signs in the way the login form does (form token, then credentials). There is one session per thread, and it signs in again if the site expires it. `get`, `post`, `put`, `delete` return the response's `data` as JSON, and an error status throws an `ApiException` |
| `RecordType` + `Records` | The many "list of named records" endpoints, such as job titles, locations, leave types, claim events, vacancies, KPIs and projects: `list`, `find`, `idOf`, `create`, `delete`, `deleteNamed` |
| `EmployeeApi` | `create(employee)` (with an ESS login if the employee has login details), `search`, `findEmpNumber`, `delete`, `deleteIfPresent` |
| `LeaveApi` | Leave periods, `addEntitlement`, holidays (`holidayDates`, `deleteHolidaysNamed`) |
| `RecruitmentApi`, `OrganizationApi`, `BuzzApi` | Vacancies and candidates; organization units; Buzz posts (feed items) |

Why it's worth it:
- **Speed:** adding an employee through the API takes well under a second. Through the form it takes several.
- **Reliable clean-up:** a clean-up step no longer has to sign the browser out and in as admin, which is
  where slow-site timeouts used to happen. It works whoever the browser is signed in as.
- **Focus:** each test drives the screens only for the behaviour it checks. A test about the Add Employee form
  still uses the form (`PimTestBase.addThroughForm`), and so does one about adding a vacancy
  (`addVacancyThroughForm`).

---

## Reusable components

The `components` package holds the widgets OrangeHRM uses everywhere. Each one is found by its visible
label, so a page object needs only one line per field.

| Component | Use it for | Example |
|---|---|---|
| `OxdDropdown` | OrangeHRM's custom select boxes (Selenium's `Select` doesn't work on them), including multi-selects | `new OxdDropdown("User Role").select("Admin")`, `.selectFirstOption()`, `.getOptions()`, `.getSelected()` |
| `OxdAutocomplete` | "Type for hints..." fields such as Employee Name: types, waits for suggestions, picks one | `new OxdAutocomplete("Employee Name").selectFirstMatch(lastName)` |
| `OxdDatePicker` | Date inputs: types the date in the `date.format` setting instead of clicking the calendar | `new OxdDatePicker("From Date").setDate(LocalDate.now())` |
| `OxdTable` | The div-based results tables. Cells are read by **column header**, not position | `table.findRow("Name", name)`, `getCellText(row, "City")`, `getColumnValues(...)`, `getRecordCount()`, `clickRowAction(row, OxdTable.DELETE_ICON)`, `OxdTable.inSection("Currencies")` |
| `ConfirmDialog` | The "Are you Sure?" dialog before deleting | `new ConfirmDialog().confirm()` / `.cancel()` |
| `Toast` | The pop-up message after saving or deleting | `toast().waitForSuccess()` returns e.g. `"Successfully Saved"` |
| `SideMenu` + `MenuItem` | The left-hand main menu. Each method opens a module and returns its page or menu | `sideMenu().openLeave().openApply()`, `openBuzz()`, `openDirectory()`... |
| `TopNavTabs` | A module's tabs and their drop-down menus | `topNav().openMenu("Job", "Pay Grades")`, `topNav().open("Nationalities")` |
| `HeaderBar` | The top bar: module title and the user menu (log out) | `header().logout()` |
| `AttachmentsSection` | The Attachments section on every tab of an employee's record | `attachments().upload(file, comment)`, `getFileNames()` |

---

## Utilities

| Class | What it provides |
|---|---|
| `WaitUtils` | `getWait()`, `waitForVisible`, `waitForClickable`, `waitForInvisible`, `waitForUrlToContain` / `waitForUrlToNotContain`, `waitForLoadersToDisappear`, `waitForReload` |
| `XPathUtil` | Locators by visible text: `inputByLabel("City")`, `textareaByLabel(...)`, `formGroupByLabel(...)`, `radioOption(group, option)`, `heading("Add Currency")`, `submitUnder(formTitle)`, `sectionHeaderButton(heading)`, and `literal(text)`, which quotes any text safely for XPath, even text containing both `'` and `"` |
| `TestDataUtil` | `uniqueName(prefix)` gives names such as `Auto_JobTitle_20261216143005_042`, unique across runs and threads. `isTestName(name)` and `createdAt(name)` recognise such names, and their age, for the sweeper |
| `CsvData` | Reads a CSV file from `src/test/resources` for a data-driven test: `asDataProvider("testdata/invalid-logins.csv")`. `${config.key}` in a cell is replaced by that setting |
| `ScreenshotUtil` | `captureBase64()` takes a screenshot of this thread's browser for the report |
| `ConfigReader` | `get`, `getInt`, `getBoolean` read settings with the JVM property, then environment variable, then file precedence. `environment()` gives the `-Denv` chosen |

---

## Test data

The demo site is **shared** with everyone on the internet and is **reset periodically**. The test data strategy
follows from that:

1. **Every test creates its own data, with unique names.** No test relies on records it didn't create.
2. **Set-up goes through the API.** Only the behaviour under test goes through the screens.
3. **Every record created is deleted after the test,** through the API. A sweeper removes whatever a failed
   clean-up left behind.
4. **Values the tests pick from the site's own lists** are kept in a reference data file, not in the tests.
5. **Cases that differ only in their inputs** come from data files.

### Unique data

- **Employees:**
  - `TestDataFactory.newEmployee()` gives an employee a unique 10-digit employee ID and a unique last name,
    such as `KulkarniAuto712968`.
  - `newEmployeeWithLogin()` also gives them an ESS username and password.
  - Tests search by these unique values, never by common names.
- **Other records:** job titles, locations, KPIs, posts and the like are named with `TestDataUtil.uniqueName(...)`,
  such as `Auto_JobTitle_20261216143005_042`. The name records when it was created.
- **Factories:** `TestDataFactory` also builds `ContactDetails`, `EmergencyContact`, `Dependent`, `Candidate` and
  `Location`, with values from the reference data where the site's lists are involved.
- **Data models** in `data/`:
  - `Employee`, with fluent setters, e.g. `new Employee().firstName("Asha").lastName(...)`.
  - The records `ContactDetails`, `EmergencyContact`, `Dependent`, `Candidate`, `Location` and `LeaveRequest`
    (e.g. `LeaveRequest.oneDay(type, day, comment)`).
  - Status names: `LeaveStatus`, `CandidateStatus`.
- **Dates:** `TestDataFactory.leaveDay(holidays)` picks a working day that isn't a holiday, so leave tests don't
  depend on the calendar.
- **Files for upload:** these live in `src/test/resources/testdata/`. Get them with `TestDataFactory.testFile(name)`.

### Set-up and clean-up

Module test bases build the set-up that several tests share, through the [API layer](#the-api-layer). Each one
registers the matching clean-up before it creates anything:

| Base class | Provides |
|---|---|
| `PimTestBase` | `addAsAdmin(employee)`: adds the employee through the API, signs in as admin and opens their record. Also `addAnother(employee)` (admin already signed in), `addEmployee(employee)` (no browser), `addJobTitle()`, `openRecord(empNumber)`, and `addThroughForm(employee)` for tests of the Add Employee form |
| `LeaveTestBase` | `addEmployeeWithEntitlement(days)`: an employee with an ESS login, an entitlement for the current leave period, and a working day to take it; ends signed in as admin in Leave. Also `signInAndOpenApply(employee)` |
| `RecruitmentTestBase` | `addVacancy()`: a hiring manager and a vacancy they manage. Also `addVacancyThroughForm()` and `deleteCandidateAfterTest(...)` |
| `ClaimTestBase` | `addEmployeeAndClaimTypes()`: an employee with a login, plus a claim event and expense type of the test's own |

Deleting an employee also removes their login, leave, timesheets and similar records.

### Leftover sweeper

If a clean-up step fails (the site was slow, or reset in the middle of a test), its record stays on the site.
`housekeeping.TestDataSweeper` finds those records through the API and deletes them:

- **What it deletes:** only records named the way these tests name them, never anyone else's. That covers:
  - `Auto_..._<timestamp>_nnn` names;
  - employees whose last name is `<Name>Auto<6 digits>` and whose ID is the matching 10 digits;
  - candidates named `Cand<8 digits>`.
- **Where it looks:** Buzz posts, candidates, vacancies, employees, trackers, KPIs, projects, customers, claim
  events, expense types, leave types, holidays, every Admin list, locations, pay grades, job titles and
  organization units.
- **Age:** named records younger than `sweep.min.age.minutes` (60) are kept, in case a run elsewhere is using
  them. Employees and candidates carry no time, so they are deleted whatever their age. **Don't sweep while
  another run against the same site is going.**
- **Failures:** each kind of record is swept on its own, and a failure is reported without stopping the rest.

Run it on demand, or before every run:

```bash
mvn test -Dsuite=sweep                      # sweep now: prints what it deleted
mvn test -Dsweep.before.run=true            # sweep, then run the regression suite
```

`tests.housekeeping.TestDataSweeperTest` checks the sweeper itself. It plants old and young records, sweeps, and
checks what's gone and what's left. It belongs to no suite, so run it with `mvn test -Dtest=TestDataSweeperTest`
after changing the sweeper.

### Reference data

Some values must exist in the site's own lists: a country, a nationality, a currency. These, and an address that
goes with the country, are in `src/test/resources/testdata/reference-data.json`. They're read through
`ReferenceData.get()`:

```java
String nationality = ReferenceData.get().nationality();              // "Indian"
String currencyOption = ReferenceData.get().currency().option();     // "INR - Indian Rupee" (drop-downs)
String currencyName = ReferenceData.get().currency().name();         // "Indian Rupee" (tables)
```

For another OrangeHRM instance, put the values that differ in `reference-data-<env>.json` and run with `-Denv=<env>`.
The admin's username always comes from the config (`admin.username`).

### Data-driven tests

Tests that repeat the same steps with different inputs read them from a data provider:

- **From a file:** `LoginTest.invalidLoginIsRejected` runs once per row of `testdata/invalid-logins.csv`. Each
  row has a username and password, and the alert or field errors expected. Add a row to add a case.
  `${admin.username}` in a cell is filled in from the config.
- **From an enum:** `AdminListsTest` (the `AdminList` values) and `DashboardTest` (the `QuickLaunch` values).

---

## Test catalogue

79 test runs. Groups: every test is in `regression`; some are also in `smoke` (quick check), `e2e`
(multi-user business flows) and a module group (`admin`, `pim`, `leave`...). Two classes are outside the
regression suite on purpose: `SweepTestDataTest` (group `sweep`) and `TestDataSweeperTest` (group `housekeeping`).

| Module | Class | What is covered |
|---|---|---|
| **Login** | `LoginTest` | Admin login shows the user's name; 5 invalid logins from `invalid-logins.csv` (wrong password, unknown user, empty fields) are rejected with the right message; logout |
| **Dashboard** | `DashboardTest` | Each of the 6 Quick Launch buttons opens its page (data-driven) |
| **Admin** | `SystemUsersTest` | Search by username, filter by role, search by employee picked from suggestions |
| | `JobTitlesTest` | Add and delete a job title |
| | `AdminListsTest` | Add, rename and delete in 8 lists (data-driven): Employment Status, Job Categories, Nationalities, Skills, Education, Licenses, Languages, Memberships |
| | `LocationsTest` | Add a location, find it by name, check city, country and employee count, delete it |
| | `PayGradesTest` | A pay grade with a currency and salary range, shown in the list, then deleted |
| | `OrganizationStructureTest` | Add a unit and a sub-unit in the tree; deleting the unit removes both |
| **PIM** | `EmployeeTest` | Add with and without login (the new user can sign in); search by ID and by name; required fields; duplicate ID refused; personal details saved; delete |
| | `EmployeeTabsTest` | Contact details, emergency contacts, dependents, attachments, job details, termination (past employees), supervisor on Report-to |
| | `PimReportsTest` | A report opens and shows its columns |
| **Leave** | `LeaveRequestTest` | *e2e:* request then approve; reject (the day returns to the balance); employee cancels |
| | `AssignLeaveTest` | Assigned leave needs no approval; overlapping leave is refused |
| | `LeaveEntitlementTest` | An entitlement is listed for the current period |
| | `LeaveListTest` | Filter by date range |
| | `LeaveConfigurationTest` | Add and delete a leave type and a holiday |
| **Time** | `TimesheetTest` | *e2e:* submit then approve a timesheet; reject a timesheet |
| | `AttendanceTest` | Punch in and out, then see the record |
| | `ProjectInfoTest` | Customers; projects with activities |
| **Recruitment** | `HiringTest` | *e2e:* shortlist, interview, offer, hire; reject a candidate; candidate without a vacancy |
| | `VacancyTest` | Add and delete a vacancy |
| **My Info** | `MyInfoTest` | An employee edits their own personal and contact details (the admin sees the change); locked fields; emergency contacts and dependents; read-only job details |
| **Performance** | `PerformanceTest` | KPIs by job title; *e2e:* self-evaluation of an activated review; a tracker shown to the employee |
| **Directory** | `DirectoryTest` | Find a colleague by name (card and side panel); filter by job title and location; reset |
| **Claim** | `ClaimTest` | Events and expense types; *e2e:* submit with expenses then approve; reject; an admin claims for an employee |
| **Buzz** | `BuzzTest` | Post, comment, delete the comment, edit, delete; a colleague likes and comments; a colleague shares with a note |

---

## Writing a new test

1. **Page object:** in `pages/<module>/`, extend `BasePage` (or the module's base page).
   - Declare locators as `private static final By`, using `XPathUtil` and the components.
   - Add `waitUntilLoaded()`.
   - Make actions return data or the next page.
   - Add a way to reach the page from an existing one, e.g. a method on `SideMenu`, the module menu or
     `SystemUsersPage`.
2. **Test class:** in `tests/<module>/`, extend `BaseTest` (or a module test base such as `PimTestBase`).
3. **Groups:** put each test in `regression` and its module group, and in `smoke` if it's a quick,
   essential happy path. Write a `description` that states the behaviour; it appears in the report.
4. **Data:**
   - Create the data with `TestDataFactory` or `TestDataUtil.uniqueName`.
   - Take values from the site's own lists from `ReferenceData`.
   - Set up anything the test doesn't check through the `api` package.
   - Register a `cleanUpAfterTest` step that deletes the data through the API, **before** creating it.
5. **Run it alone** while developing, then run it with the suite:
   ```bash
   mvn test -Dtest=MyNewTest -Dheadless=true -Dretry.count=0
   ```

Example:

```java
public class LocationsTest extends BaseTest {

    @Test(groups = { "regression", "admin" }, description = "A location can be added, found by name and deleted")
    public void locationCanBeAddedFoundAndDeleted() {
        Location location = TestDataFactory.newLocation();     // unique name; city and country from reference data
        String name = location.name();
        cleanUpAfterTest("delete location " + name, () -> Records.deleteNamed(RecordType.LOCATIONS, name));
        LocationsPage locations = loginPage().loginAsAdmin().openAdmin().openLocations();

        assertEquals(locations.add(name, location.city(), location.country()), "Successfully Saved");
        locations.searchByName(name);
        assertEquals(locations.getCellText(name, LocationsPage.COL_CITY), location.city());

        assertEquals(locations.delete(name), "Successfully Deleted");
        assertEquals(locations.searchByName(name).getRecordCount(), 0);
    }
}
```

---

## Working with the shared demo site

The public demo is shared and is reset periodically. The tests are written to cope with that, but some
behaviour is worth knowing:

- **Data changes under you.** Other visitors rename the admin, delete lookup values or add records. Tests
  therefore create their own data and don't check the admin's display name.
- **Dates are year-day-month** (`yyyy-dd-MM`), set by `date.format`.
- **Slowness and HTTP 500s** happen. A retry usually passes. If the same test fails consistently, it's a real problem.
- **Resets** can wipe data, or sign a user out, in the middle of a test.
- **Some features can't be fully tested on the demo:**
  - Admin and supervisor performance review lists come back empty, so only the employee's self-evaluation is
    covered.
  - Submitted claims can't be deleted.
- **Leftovers:** if a clean-up step fails (look for `Clean-up failed` in the output), its record stays on
  the site. Run `mvn test -Dsuite=sweep` to remove it (see [Leftover sweeper](#leftover-sweeper)).

---

## Troubleshooting

| Symptom | What to do |
|---|---|
| `mvn` is not recognised | Install Maven or call IntelliJ's bundled `mvn.cmd` by its full path (see [Prerequisites](#prerequisites)) |
| A run is killed, or browsers crash | Memory is short: use `-Dthread.count=2` (or 1) and `-Dheadless=true` |
| `TimeoutException` on a page that looks right in the screenshot | Usually the demo site was slow. Re-run the test alone. Raise `timeout.seconds` if it keeps happening |
| `Unable to find an exact match for CDP version` warning | Harmless: Selenium is slightly older than the browser. Upgrade `selenium-java` to remove it |
| A test fails only in parallel runs | Check that it uses unique data and doesn't depend on records another test changes |
| Password pop-ups cover the page | Already turned off for Chrome and Edge in `DriverFactory`. For Firefox, use a clean profile |
| Need to see what happened | Open the Extent report (path printed at the end of the run): each failure has a screenshot and stack trace |
