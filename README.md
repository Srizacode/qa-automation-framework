# Hybrid UI + API Regression Test Automation Framework

**Stack:** Java 17 · Selenium WebDriver 4 · Rest Assured · TestNG · Maven · Page Object Model · Apache POI (Excel) + Jackson (JSON) · Log4j2 · Allure · Selenium Grid on Docker · Jenkins · GitHub Actions

**Applications under test (free public demo sites, no company data):**

- UI: SauceDemo (https://www.saucedemo.com), an online shop: login, products, cart, checkout
- API: Restful-Booker (https://restful-booker.herokuapp.com), a hotel booking REST API

---

## 0. What is inside the zip

```
qa-automation-framework/
├── pom.xml                         <- Maven: all libraries + how to run tests
├── docker-compose.yml              <- Selenium Grid (Chrome, Firefox, Edge) in Docker
├── Jenkinsfile                     <- Jenkins CI pipeline
├── .github/workflows/test-automation.yml   <- GitHub Actions CI pipeline
├── docs/Manual_vs_Automated_Timing_Sheet.xlsx  <- fill this in for your results chapter
└── src/
    ├── main/java/com/qa/framework/
    │   ├── config/      ConfigReader            (CORE: reads settings)
    │   ├── driver/      DriverFactory, DriverManager  (CORE/EXECUTION: opens browsers, local or Grid)
    │   ├── pages/       BasePage, LoginPage, InventoryPage, CartPage, CheckoutPage  (PAGE LAYER = POM)
    │   ├── api/         ApiClient, AuthClient, BookingClient + models/  (API LAYER)
    │   └── utils/       WaitUtils, ScreenshotUtil, ExcelReader, JsonDataReader
    └── test/
        ├── java/com/qa/framework/
        │   ├── base/          BaseUITest, BaseApiTest       (TEST LAYER setup/teardown)
        │   ├── listeners/     TestListener (screenshots, timings), Retry
        │   ├── dataproviders/ TestDataProvider (Excel + JSON -> tests)
        │   └── tests/ui/ and tests/api/   <- the actual test cases (22 test cases)
        └── resources/
            ├── config/config.properties   <- URLs, browser, timeouts
            ├── testdata/login_data.xlsx, booking_data.json
            ├── schemas/create-booking-schema.json
            ├── testng/smoke.xml, regression.xml, ui.xml, api.xml, crossbrowser.xml
            └── log4j2.xml
```

---

## STEP 1 - Install the required apps (all free)

Use your **personal laptop**. Docker Desktop is free for personal and education use, but on a large company's laptop it needs a paid licence.

| # | App | Download | Why |
|---|-----|----------|-----|
| 1 | **Java JDK 17** (Eclipse Temurin) | https://adoptium.net → Temurin 17 (LTS) → Windows .msi | Language the framework is written in |
| 2 | **Apache Maven 3.9.x** | https://maven.apache.org/download.cgi → "Binary zip archive" | Downloads libraries and runs tests |
| 3 | **Git** | https://git-scm.com/download/win | Version control, needed for GitHub/Jenkins |
| 4 | **IntelliJ IDEA Community** | https://www.jetbrains.com/idea/download → Community (free) | Code editor |
| 5 | **Google Chrome** (Firefox/Edge optional) | https://www.google.com/chrome | Browser the UI tests drive |
| 6 | **Docker Desktop** (optional, Step 7) | https://www.docker.com/products/docker-desktop | Runs Selenium Grid |
| 7 | **GitHub account** (Step 8) | https://github.com | Free CI with GitHub Actions |
| 8 | **Jenkins** (optional, Step 9) | https://www.jenkins.io/download → "Generic Java package (.war)" | Second CI option |

You do **not** need to install ChromeDriver or Allure. Selenium downloads the driver itself, and Maven downloads Allure.

### 1a. Install Java 17

1. Run the Temurin `.msi`. On the "Custom Setup" screen, turn on **"Set JAVA_HOME variable"** and **"Add to PATH"**.
2. Open a **new** Command Prompt (Win + R → `cmd`) and check:
   ```
   java -version
   ```
   It should say `17.x`.

### 1b. Install Maven

1. Unzip `apache-maven-3.9.x-bin.zip` to `C:\Tools\` so you have `C:\Tools\apache-maven-3.9.x\bin`.
2. Windows search → **"Edit the system environment variables"** → **Environment Variables**.
3. Under *User variables*, select **Path** → **Edit** → **New** → paste `C:\Tools\apache-maven-3.9.x\bin` → OK on every window.
4. Open a **new** Command Prompt and check:
   ```
   mvn -v
   ```
   It should show Maven 3.9.x and Java 17.

### 1c. Install Git, IntelliJ and Chrome

Accept the default options in each installer. Check Git with `git --version`.

> **Document:** take a screenshot of `java -version`, `mvn -v` and `git --version` in one Command Prompt window. This is your "Environment setup" evidence.

---

## STEP 2 - Extract the project

1. Create the folder `C:\Projects\`.
2. Right-click the zip → **Extract All…** → choose `C:\Projects\`.
3. You should now have `C:\Projects\qa-automation-framework\pom.xml`.
   - If you see `qa-automation-framework\qa-automation-framework\`, move the inner folder up one level.

Keep the path short and without spaces. Spaces in the path can break the Allure agent.

---

## STEP 3 - Open it in IntelliJ

1. IntelliJ → **Open** → select `C:\Projects\qa-automation-framework` → **Trust Project**.
2. IntelliJ sees `pom.xml` and starts downloading libraries (bottom-right progress bar). The first time takes 3-10 minutes.
3. **File → Project Structure → Project → SDK** = 17. Set it if it's empty.
4. When finished, there should be no red underlines in `src/test/java/.../tests/ui/LoginTest.java`.

> **Document:** take a screenshot of the project tree in IntelliJ (it shows the layered structure for your design chapter).

---

## STEP 4 - First run: the smoke suite (about 1-3 minutes)

Open Command Prompt **in the project folder**:

```
cd C:\Projects\qa-automation-framework
mvn clean test -Dsuite=smoke
```

What happens: Maven compiles the code, TestNG runs the 7 **smoke** tests (UI + API), and Chrome opens and closes by itself.
At the end you should see `BUILD SUCCESS` and `Tests run: 7, Failures: 0`.

Run without a visible browser (faster):

```
mvn clean test -Dsuite=smoke -Dheadless=true
```

You can also run a single test class from IntelliJ: right-click `LoginTest.java` → **Run**.

> **Document:** take a screenshot of the console showing `Tests run ... BUILD SUCCESS`, and note the total time Maven prints.

---

## STEP 5 - See the Allure report

```
mvn allure:serve
```

Your browser opens the report: overview pie chart, every test with its steps, API request/response bodies, and a **screenshot for any failed UI test**.
Press `Ctrl + C` in the Command Prompt to stop it.

> **Document:** take screenshots of (1) the Overview page, (2) the Suites/Behaviors tab, (3) one API test showing the request and response, and (4) one failed test with its screenshot.
> To get a failure on purpose, change `"Products"` to `"Productz"` in `InventoryPage.isLoaded()`, run the smoke suite, take the screenshot, then **change it back**.

---

## STEP 6 - Run the full regression suite

```
mvn clean test -Dsuite=regression -Dheadless=true
mvn allure:serve
```

Other suites:

| Command | What runs |
|---|---|
| `mvn clean test -Dsuite=smoke` | 7 critical tests, fast feedback |
| `mvn clean test -Dsuite=regression` | All 22 test cases (≈32 runs including data rows) |
| `mvn clean test -Dsuite=ui` | Only browser tests |
| `mvn clean test -Dsuite=api` | Only API tests (no browser, a few seconds) |
| `mvn clean test -Dsuite=regression -Dbrowser=firefox` | Same tests in Firefox |

Every run also writes these:

- `target\execution-times.csv`: seconds per test plus the total suite time. **Use this for "automated time".**
- `target\logs\automation.log`: the Log4j2 log
- `target\screenshots\`: PNG files of failures

> **Document:** take screenshots of the regression console result and the Allure overview. Copy the TOTAL_SUITE_TIME from `execution-times.csv` into the timing sheet (Step 10).

---

## STEP 7 - Cross-browser runs on Selenium Grid (Docker)

1. Install and start **Docker Desktop**. Wait until it says "Engine running".
2. In the project folder:
   ```
   docker compose up -d
   ```
   The first time downloads about 2-3 GB.
3. Open http://localhost:4444. You should see Chrome, Firefox and Edge nodes.
4. Run the smoke UI tests on all 3 browsers **in parallel**:
   ```
   mvn clean test -Dsuite=crossbrowser -Drun.mode=grid
   ```
   Do **not** add `-Dbrowser` here, because each browser is set inside `crossbrowser.xml`.
5. Any other suite can also use the Grid:
   ```
   mvn clean test -Dsuite=regression -Drun.mode=grid -Dbrowser=firefox
   ```
6. Stop the Grid when done:
   ```
   docker compose down
   ```

> **Document:** take screenshots of (1) the Grid page at localhost:4444 with the 3 nodes, (2) the Grid page *during* a run showing active sessions, and (3) the Allure report showing chrome/firefox/edge.

---

## STEP 8 - CI with GitHub Actions (automatic runs)

1. On GitHub, create a **new public repository** named `qa-automation-framework`. Don't add a README; the project has one. Public repos get unlimited free Action minutes.
2. In Command Prompt, in the project folder:
   ```
   git init
   git add .
   git commit -m "Initial commit: hybrid UI + API test framework"
   git branch -M main
   git remote add origin https://github.com/<your-username>/qa-automation-framework.git
   git push -u origin main
   ```
   Git asks you to sign in to GitHub the first time.
3. On GitHub, open the **Actions** tab. A "Test Automation" run starts by itself (the smoke suite). Wait for the green tick.
4. Click the run → scroll to **Artifacts** → download `allure-report-smoke`. Unzip it and open `index.html` in Firefox, or run `npx allure open <folder>` if you have Node.
5. Manual run: **Actions → Test Automation → Run workflow** → choose `regression`.
6. The full regression suite also runs **every night at 02:00 IST** by itself.

**Quality gate demo:** break a test (as in Step 5), then commit and push. The run turns **red ❌**. Fix it and push again, and it turns **green ✅**. This shows that broken code is stopped.

> **Document:** take screenshots of (1) the Actions list with green and red runs, (2) the job log showing `mvn test` results, (3) the Artifacts section, and (4) the red → green quality gate sequence.

---

## STEP 9 - CI with Jenkins (optional, runs on your PC)

1. Download `jenkins.war` into `C:\Tools\`.
2. Start it:
   ```
   java -jar C:\Tools\jenkins.war --httpPort=8080
   ```
3. Open http://localhost:8080. Paste the admin password printed in the console → **Install suggested plugins** → create your admin user.
4. **Manage Jenkins → Plugins → Available** → install **Allure Jenkins Plugin** → restart Jenkins.
5. **Manage Jenkins → Tools**:
   - JDK: Name = `jdk17`, JAVA_HOME = your Temurin folder, e.g. `C:\Program Files\Eclipse Adoptium\jdk-17...`
   - Maven: Name = `maven3`, MAVEN_HOME = `C:\Tools\apache-maven-3.9.x`
   - Allure Commandline: Name = `allure`, tick "Install automatically"
6. **New Item** → name `qa-framework` → **Pipeline** → OK.
   - Pipeline → Definition = **Pipeline script from SCM** → SCM = Git → Repository URL = your GitHub repo URL → Branch = `*/main` → Script Path = `Jenkinsfile` → Save.
7. Click **Build Now**. The first build loads the parameters; after that, use **Build with Parameters** → choose SUITE and BROWSER.
8. Open the build → **Allure Report** link in the left menu.

> **Document:** take screenshots of (1) the pipeline Stage View, (2) the console output, (3) the Allure report inside Jenkins, and (4) the build history with pass/fail.

---

## STEP 10 - Measure results (the most important part for your dissertation)

Open `docs\Manual_vs_Automated_Timing_Sheet.xlsx`.

1. **Manual baseline. YOU must do this by hand:** open SauceDemo in a browser and execute each test case manually like a tester would (log in, check, write pass/fail). Time each one with a stopwatch and enter minutes in column **F**. Do the API cases manually in Postman or Bruno. **Never invent these numbers; examiners ask how you measured them.**
2. **Automated time:** take the seconds from `target\execution-times.csv`, divide by 60, and enter them in column **G**.
3. Column **H** calculates *Time saved %* by itself. The TOTAL row is your headline result (target ≥ 60%).
4. **Run Log** sheet: add one row per run (date, suite, where it ran, passed/failed, duration, bugs found). Aim for at least 5 runs on different days, which shows consistency.
5. **Test Inventory** sheet: the list of automated test cases for your appendix.

Formula used in the report:

```
Time saving % = (Manual time − Automated time) ÷ Manual time × 100
Automation coverage % = Automated test cases ÷ Total regression test cases × 100
```

---

## What to document - checklist for the report and viva

| Dissertation chapter | Evidence from this project |
|---|---|
| Environment / tools setup | Step 1 version screenshot; table of tools + versions (from `pom.xml`) |
| Framework design / architecture | IntelliJ project tree (Step 3); layer diagram: Test → Page/API → Core → Execution → Reporting |
| Implementation | Short code snippets: one Page Object (`LoginPage`), one API client (`BookingClient`), one test (`CheckoutTest.endToEndPurchase`), the Excel data provider |
| Data-driven testing | `login_data.xlsx` screenshot + Allure showing one test run per data row |
| Execution | Console results (Steps 4, 6), Grid screenshots (Step 7) |
| Reporting | Allure screenshots, including a failure with screenshot (Step 5) |
| CI/CD and quality gate | GitHub Actions and/or Jenkins screenshots, red → green demo (Steps 8-9) |
| Results and analysis | Filled timing sheet, coverage %, pass-rate chart from Run Log (Step 10) |
| Limitations | Public demo sites (not production); public API can be slow or reset its data; manual timings are by one tester |
| Future work | Self-healing locators, running only tests affected by a change, visual and performance testing |

---

## Common problems

| Problem | Fix |
|---|---|
| `'mvn' is not recognized` | Maven `bin` folder isn't in Path (Step 1b). Open a **new** Command Prompt after editing Path. |
| `release version 17 not supported` | Maven is using an older Java. Check that `mvn -v` shows Java 17 and that JAVA_HOME points to JDK 17. |
| First run is very slow | Normal: Maven downloads libraries once and Selenium downloads the browser driver once. |
| Chrome "change your password" pop-up | Already disabled in `DriverFactory`. If it still appears, run with `-Dheadless=true`. |
| API tests fail with 5xx or timeouts | The public Restful-Booker site is sometimes slow or resetting. Wait a few minutes and re-run; the retry setting re-runs a failure once. |
| `Could not start a new session` on Grid | Docker Desktop isn't running, or the Grid isn't up yet. Check http://localhost:4444. |
| Allure shows an empty report | Run `mvn clean test ...` **before** `mvn allure:serve`, from the same folder. |
| GitHub Action fails at "Run tests" but passes locally | Open the job log, then download the logs artifact and check `automation.log` plus any screenshots. |

---

## Settings you can change (`src/test/resources/config/config.properties`)

| Key | Default | Meaning |
|---|---|---|
| `browser` | chrome | chrome / firefox / edge |
| `headless` | false | true = no visible browser window |
| `run.mode` | local | local or grid |
| `grid.url` | http://localhost:4444 | Selenium Grid address |
| `explicit.wait` | 15 | Seconds to wait for an element |
| `retry.count` | 1 | Re-runs of a failed test |
| `ui.baseUrl` / `api.baseUrl` | demo sites | Change these to point the framework at another application |

Any key can be overridden on the command line (`-Dkey=value`) or with an environment variable (`HEADLESS=true`).

**Security rule:** the logins in `config.properties` are the **public demo** credentials published by SauceDemo and Restful-Booker. For any real or company application, never commit passwords to Git. Set them as environment variables (`UI_USERNAME`, `UI_PASSWORD`, `API_USERNAME`, `API_PASSWORD`) or as GitHub/Jenkins secrets.
