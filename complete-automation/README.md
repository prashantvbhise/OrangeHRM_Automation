# OrangeHRM UI Test Automation

End-to-end UI tests for the [OrangeHRM](https://www.orangehrm.com/) open-source HR application, written in
Java with Selenium WebDriver, TestNG and ExtentReports, using the Page Object Model.

The tests run against the public demo site, OrangeHRM OS 5.9.1 at
<https://opensource-demo.orangehrmlive.com>. They cover every module except Maintenance: 76 test runs across
Login, Dashboard, Admin, PIM, Leave, Time, Recruitment, My Info, Performance, Directory, Claim and Buzz.

---

## Contents

1. [Tech stack](#tech-stack)
2. [Prerequisites](#prerequisites)
3. [Quick start](#quick-start)
4. [Running the tests](#running-the-tests)
5. [Configuration](#configuration)
6. [Reports, screenshots and retries](#reports-screenshots-and-retries)
7. [Project structure](#project-structure)
8. [Framework design](#framework-design)
9. [Reusable components](#reusable-components)
10. [Utilities](#utilities)
11. [Test data](#test-data)
12. [Test catalogue](#test-catalogue)
13. [Writing a new test](#writing-a-new-test)
14. [Working with the shared demo site](#working-with-the-shared-demo-site)
15. [Troubleshooting](#troubleshooting)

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

Both suites run every class under the `tests.*` packages and select tests by TestNG group, so a new test
class is picked up automatically as long as its tests are in the right group.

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
mvn test -DthreadCount=2    # fewer browsers when memory is short
```

A full regression run takes about 35 minutes with 2 browsers, depending on how busy the demo site is.

### Turning retries off

While developing or debugging a test, turn retries off so that a failure shows up at once:

```bash
mvn test -Dtest=LeaveRequestTest -Dretry.count=0
```

### Combining options

Options can be combined freely:

```bash
mvn test -Dtest=DirectoryTest -Dheadless=true -Dretry.count=0
mvn test -Dsuite=smoke -Dbrowser=edge -DthreadCount=2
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

### Overriding a setting

`ConfigReader` looks for each key in this order, and the first value it finds wins:

1. **A JVM property:** `-Dkey=value`, e.g. `mvn test -Dheadless=true`.
2. **An environment variable:** `ORANGEHRM_` followed by the key in capitals, with dots changed to
   underscores. For example, `ORANGEHRM_ADMIN_PASSWORD` overrides `admin.password`.
3. **The value in `config.properties`.**

So CI, or someone testing a private OrangeHRM instance, can change any setting without editing the file.
Keep real passwords in environment variables, not in `config.properties`.

---

## Reports, screenshots and retries

- **Extent report:** each run writes its own report to `reports/<yyyy-MM-dd_HH-mm-ss>/index.html`, so
  later runs never overwrite earlier ones. The run prints the path when it ends. `reports/` is git-ignored.
- **Screenshots:** when a test fails, `BaseTest` takes a screenshot before it closes the browser, and the
  report embeds it as Base64, so the report is a single self-contained file you can share.
- **Retries:** `RetryTransformer` gives every test a `RetryAnalyzer`, which re-runs a failed test up to
  `retry.count` times. This absorbs the shared demo site's occasional slowness and HTTP 500 errors. A test
  that needed a retry is still marked as **Retried** in the report, so flakiness stays visible.
- **Console summary:** Maven prints `Tests run / Failures / Errors / Skipped`. A test that failed once and
  passed on retry counts once as skipped (the first attempt) and once as passed.
- **Surefire output:** raw TestNG and Surefire results are written to `target/surefire-reports/`.

---

## Project structure

```
complete-automation/
├── pom.xml                         Dependencies, Java version, Surefire config (-Dsuite selects the suite)
├── README.md
├── reports/                        Extent reports, one folder per run (git-ignored)
└── src/test/
    ├── java/
    │   ├── base/                   BaseTest, BasePage, UiActions: the framework's foundation
    │   ├── components/             Reusable UI widgets: tables, drop-downs, menus, dialogs...
    │   ├── config/                 ConfigReader
    │   ├── data/                   Test data models (Employee, LeaveRequest...) and TestDataFactory
    │   ├── driver/                 DriverFactory (one browser per thread) and BrowserType
    │   ├── listeners/              Extent reporting, screenshots on failure, retries
    │   ├── pages/                  Page objects, one package per OrangeHRM module
    │   │   ├── admin/  auth/  buzz/  claim/  dashboard/  directory/
    │   │   └── leave/  performance/  pim/  recruitment/  time/
    │   ├── tests/                  Test classes, one package per module
    │   │   ├── admin/  auth/  buzz/  claim/  dashboard/  directory/
    │   │   └── leave/  myinfo/  performance/  pim/  recruitment/  time/
    │   └── utils/                  WaitUtils, XPathUtil, TestDataUtil, ScreenshotUtil
    └── resources/
        ├── config.properties       Default settings
        ├── META-INF/services/      Registers TestListener and RetryTransformer with TestNG
        ├── suites/                 regression.xml, smoke.xml
        └── testdata/               Files uploaded by tests (a CV, an employee attachment)
```

### What each layer does

| Layer | Package | Role |
|---|---|---|
| Tests | `tests.*` | Describe behaviour and make **assertions**. Know nothing about locators |
| Test bases | `tests.*.XxxTestBase` | Shared set-up for a module, e.g. "add an employee with a login and delete them after the test" |
| Page objects | `pages.*` | One class per screen. Expose **actions** and return data or the next page. No assertions |
| Components | `components` | Widgets that appear on many pages: table, drop-down, autocomplete, date picker, menus, dialogs, toasts |
| Foundation | `base` | Browser lifecycle, clean-up, safe clicks and typing, shared page features |
| Infrastructure | `driver`, `config`, `listeners`, `utils` | Browsers, settings, reporting, retries, waits, locator helpers |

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
- **`@AfterMethod`**, in this order:
  1. takes a screenshot if the test failed;
  2. runs the test's clean-up steps;
  3. closes the browser.
- **`loginPage()`** returns the login page object.
- **`switchUser(username, password)`** signs out through the server, signs in as someone else and opens
  their dashboard. It's used when a test needs two people, for example an employee submits and an admin
  approves.
- **`freshAdminSession()`** is `switchUser` for the configured admin. Clean-up steps use it.
- **`cleanUpAfterTest(description, step)`** registers a step that removes data the test created:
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
| `TestListener` | Creates the Extent test entry, logs pass, fail and skip, and attaches the failure screenshot. Each result keeps its own report entry, so parallel tests can't write to each other's |
| `ExtentManager` | One report per run, in a time-stamped folder |
| `RetryTransformer` / `RetryAnalyzer` | Give every `@Test` a retry analyser that re-runs failures up to `retry.count` times |

Both listeners are registered in `src/test/resources/META-INF/services/org.testng.ITestNGListener`, so they
apply to Maven and IDE runs alike. Don't list them in the suite XML as well.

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
| `TestDataUtil` | `uniqueName(prefix)` gives names such as `Auto_JobTitle_20261216143005_042`, unique across runs and threads |
| `ScreenshotUtil` | `captureBase64()` takes a screenshot of this thread's browser for the report |
| `ConfigReader` | `get`, `getInt`, `getBoolean` read settings with the JVM property, then environment, then file precedence |

---

## Test data

The demo site is **shared** with everyone on the internet and is **reset periodically**. The framework
therefore never relies on existing data, and every test creates what it needs:

- **Unique data:**
  - `TestDataFactory.newEmployee()` gives an employee a unique 10-digit employee ID and a unique last name,
    such as `KulkarniAuto712968`.
  - `newEmployeeWithLogin()` also gives them an ESS username and password.
  - Tests search by these unique values, never by common names.
- **Unique names:** job titles, locations, KPIs, posts and other records are named with
  `TestDataUtil.uniqueName(...)`, so they start with `Auto_` and are easy to recognise.
- **Clean-up:** every created record has a matching `cleanUpAfterTest` step. Deleting an employee also
  removes their leave, timesheets and similar records.
- **Data models** in `data/`:
  - `Employee`, `ContactDetails`, `EmergencyContact`, `Dependent`, `LeaveRequest`, `Candidate`.
  - Status enums: `LeaveStatus`, `CandidateStatus`.
  - Each model has fluent setters, e.g. `new Employee().firstName("Asha").lastName(...)`.
- **Files for upload:** these live in `src/test/resources/testdata/`. Get them with `TestDataFactory.testFile(name)`.
- **Dates:** `TestDataFactory.leaveDay(holidays)` picks a working day that isn't a holiday, so leave tests
  don't depend on the calendar.

### Module test bases

Module test bases build the set-up that several tests share:

| Base class | Provides |
|---|---|
| `PimTestBase` | `addAsAdmin(employee)`, `addAnother(employee)`, `addJobTitle()`. Each also deletes what it created after the test |
| `LeaveTestBase` | An employee with an ESS login and a leave entitlement; `signInAndOpenApply(employee)` |
| `RecruitmentTestBase` | A hiring-manager employee and a vacancy they manage; `deleteCandidateAfterTest(...)` |
| `ClaimTestBase` | An employee with a login, plus a claim event and expense type of the test's own |

---

## Test catalogue

76 test runs. Groups: every test is in `regression`; some are also in `smoke` (quick check), `e2e`
(multi-user business flows) and a module group (`admin`, `pim`, `leave`...).

| Module | Class | What is covered |
|---|---|---|
| **Login** | `LoginTest` | Admin login shows the user's name; wrong password rejected; empty fields reported as required; logout |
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
4. **Data:** create the data with `TestDataFactory` or `TestDataUtil.uniqueName`, and register a
   `cleanUpAfterTest` step **before** creating it.
5. **Run it alone** while developing, then run it with the suite:
   ```bash
   mvn test -Dtest=MyNewTest -Dheadless=true -Dretry.count=0
   ```

Example:

```java
public class LocationsTest extends BaseTest {

    @Test(groups = { "regression", "admin" }, description = "A location can be added, found by name and deleted")
    public void locationCanBeAddedFoundAndDeleted() {
        String name = TestDataUtil.uniqueName("Location");
        cleanUpAfterTest("delete location " + name,
                () -> freshAdminSession().openAdmin().openLocations().deleteIfPresent(name));
        LocationsPage locations = loginPage().loginAsAdmin().openAdmin().openLocations();

        assertEquals(locations.add(name, "Pune", "India"), "Successfully Saved");
        locations.searchByName(name);
        assertEquals(locations.getCellText(name, LocationsPage.COL_CITY), "Pune");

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
  the site. Test records are easy to find: employees' last names contain `Auto` and other records start with `Auto_`.

---

## Troubleshooting

| Symptom | What to do |
|---|---|
| `mvn` is not recognised | Install Maven or call IntelliJ's bundled `mvn.cmd` by its full path (see [Prerequisites](#prerequisites)) |
| A run is killed, or browsers crash | Memory is short: use `-DthreadCount=2` (or 1) and `-Dheadless=true` |
| `TimeoutException` on a page that looks right in the screenshot | Usually the demo site was slow. Re-run the test alone. Raise `timeout.seconds` if it keeps happening |
| `Unable to find an exact match for CDP version` warning | Harmless: Selenium is slightly older than the browser. Upgrade `selenium-java` to remove it |
| A test fails only in parallel runs | Check that it uses unique data and doesn't depend on records another test changes |
| Password pop-ups cover the page | Already turned off for Chrome and Edge in `DriverFactory`. For Firefox, use a clean profile |
| Need to see what happened | Open the Extent report (path printed at the end of the run): each failure has a screenshot and stack trace |
