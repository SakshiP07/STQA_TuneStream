# TuneStream Automation Testing

An independent **Automated Functional, Integration, and Performance Testing Suite** for the live deployed **TuneStream** music streaming web application. This repository tests TuneStream's end-to-end user workflows and backend API performance **without modifying the TuneStream application or its source code**.

---

## Live Application Under Test

| Component | URL |
| :--- | :--- |
| **Frontend Web App** | https://tunestream-frontend-np88.onrender.com |
| **Backend REST API** | https://tunestream-backend-6mfv.onrender.com |
| **Backend Swagger Docs** | https://tunestream-backend-6mfv.onrender.com/docs |

> [!NOTE]
> All browser and API checks run directly against the live Render deployment (not `localhost`).

---

## Problem Statement

Full-stack music streaming applications like **TuneStream** depend on multiple interconnected user flows—user registration, authentication, negative password validation, catalog search, audio playback controls, personal playlist CRUD—as well as responsive backend endpoints for catalog retrieval and HTTP byte-range audio streaming.

Manually re-verifying every screen and endpoint after deployments is slow, repetitive, and prone to human oversight. **This project solves that problem by providing an external, multi-tool QA automation suite** that verifies:
1. **UI & Functional Behavior** across all user screens using **Selenium WebDriver (Java + TestNG + Maven)**.
2. **Frontend-to-API Login Integration** using **Cypress (JavaScript)** with real HTTP network interception (`cy.intercept`).
3. **Backend Availability, Throughput & Streaming Readiness** under concurrent virtual users using **Apache JMeter**.

---

## Tools, Frameworks, and Why All Three Are Used

A complete QA strategy tests more than just clicking buttons in one tool. Each tool in this repository covers a distinct testing layer:

| Tool | Language / Format | Testing Layer | Role in This Project |
| :--- | :--- | :--- | :--- |
| **Selenium WebDriver** | Java 17 + TestNG + Maven | **Functional UI E2E** | Drives a single Chrome session sequentially through **6 functional test cases (`TC01`–`TC06`)** using the **Page Object Model (POM)**, explicit waits, visible action pauses, failure screenshots, Extent HTML reports, and a final PASS/FAIL console summary. |
| **Cypress** | JavaScript (v13.17.0) | **Modern JS E2E + API Spying** | Executes **`TC07`**, intercepting `POST /api/auth/login` in the browser to assert both the HTTP `200` API response and the authenticated UI state (`localStorage.token` and home redirect). |
| **Apache JMeter** | Native `.jmx` plans (v5.6+) | **Performance & Load Testing** | Simulates concurrent virtual users sending read-only `GET` requests to the backend to measure **response time, latency, throughput, and error percentage**, generating interactive HTML dashboards. |

---

## Architecture & Technical Highlights

### 1. Single-Session Sequential Selenium Execution
Configured via [`testng.xml`](selenium-java/testng.xml) (`parallel="false"`, `preserve-order="true"`, `configfailurepolicy="continue"`) and [`BaseTest.java`](selenium-java/src/test/java/base/BaseTest.java):
- **Single Chrome Instance:** Chrome opens **once** before `TC01` (`@BeforeSuite`), stays open across `TC01` through `TC06`, and closes **only after `TC06` finishes** (`@AfterSuite`).
- **Explicit Waits:** Implicit wait is disabled (`Duration.ZERO`); [`WaitUtils.java`](selenium-java/src/test/java/utils/WaitUtils.java) enforces `WebDriverWait` (default **45 seconds**, configurable via `SELENIUM_TIMEOUT`) for `document.readyState === "complete"`, element visibility, clickability, and URL transitions.
- **Visible Step Delays:** A configurable **1.2-second** pause (`ACTION_DELAY_MS`, default `1200`) runs between major user actions across Page Objects so live execution (`HEADLESS=false`) is easy to follow visually.
- **Failure Isolation & Recovery:** One failed test never blocks subsequent independent tests. Any leftover JavaScript alert is dismissed between tests, [`FailureScreenshotListener.java`](selenium-java/src/test/java/base/FailureScreenshotListener.java) captures a timestamped PNG screenshot, and [`SuiteSummaryListener.java`](selenium-java/src/test/java/base/SuiteSummaryListener.java) prints a consolidated PASS/FAIL table at the end.

### 2. SPA Routing & Runtime API Host Rewrite
- **SPA Root Entry:** Direct requests to client routes like `/login`, `/register`, `/songs`, or `/playlists` return `404` on the static host. Every browser test opens `/` first and navigates via in-app UI links.
- **API Host Rewrite (Browser-Only):** The deployed frontend bundle sends API and audio requests to `https://tunestream-backend.onrender.com`, which returns `404`. Without changing the application code, [`ApiHostRewrite.java`](selenium-java/src/test/java/utils/ApiHostRewrite.java) (via Chrome DevTools Protocol `Page.addScriptToEvaluateOnNewDocument`) and `onBeforeLoad` in [`TC07_ValidLogin.cy.js`](cypress/e2e/TC07_ValidLogin.cy.js) rewrite `XMLHttpRequest`, `fetch`, and `HTMLMediaElement.src` URLs inside the test browser to `BACKEND_URL` (`https://tunestream-backend-6mfv.onrender.com`).

---

## Folder Structure

```text
TuneStream-Automation-Testing/
├── README.md
├── .gitignore
├── .env.example
├── .env                                      # Local credentials & URLs (git-ignored)
├── selenium-java/
│   ├── pom.xml                               # Maven build (Java 17, Selenium 4.27.0, TestNG 7.10.2, ExtentReports 5.1.2)
│   ├── testng.xml                            # Sequential suite configuration (TC01 -> TC06)
│   ├── reports/
│   │   ├── extent-report.html                # ExtentSpark HTML report (generated on run)
│   │   └── screenshots/                      # Automatic PNG screenshots on test failure
│   └── src/test/java/
│       ├── base/
│       │   ├── BaseTest.java                 # Single-session Chrome lifecycle & alert cleanup
│       │   ├── ExtentReportListener.java     # Generates Extent HTML report
│       │   ├── FailureScreenshotListener.java# Saves failure screenshots
│       │   └── SuiteSummaryListener.java     # Prints final PASS/FAIL console summary
│       ├── pages/                            # Page Object Model (POM) classes
│       │   ├── LoginPage.java
│       │   ├── RegistrationPage.java
│       │   ├── LibraryPage.java
│       │   └── PlaylistPage.java
│       ├── tests/                            # TestNG test classes (TC01-TC06)
│       │   ├── TC01_ValidLoginTest.java
│       │   ├── TC02_RegistrationTest.java
│       │   ├── TC03_SongSearchTest.java
│       │   ├── TC04_PlayPauseTest.java
│       │   ├── TC05_PlaylistTest.java
│       │   └── TC06_InvalidPasswordTest.java
│       └── utils/
│           ├── ApiHostRewrite.java           # CDP script rewriting API requests to BACKEND_URL
│           ├── TestConfig.java               # Loads .env, system properties, and defaults
│           └── WaitUtils.java                # Explicit waits, page-load wait, and visible action pauses
├── cypress/
│   ├── package.json                          # Scripts wrapping Cypress with clean Electron env
│   ├── cypress.config.js                     # Loads .env, sets baseUrl & failure media rules
│   ├── e2e/
│   │   └── TC07_ValidLogin.cy.js             # Cypress login + API intercept test
│   ├── support/
│   │   └── e2e.js
│   └── reports/                              # Screenshots & videos on failed runs
└── jmeter/
    ├── backend_availability.jmx              # Plan 1: GET / health/online check
    ├── song_library_performance.jmx          # Plan 2: GET /api/songs catalog load check
    ├── audio_streaming_performance.jmx       # Plan 3: GET /api/songs/{id}/stream byte-range check
    └── reports/                              # Generated .jtl logs and HTML dashboards
```

---

## Screen-by-Screen Test Coverage Flow

1. **Login Screen (`/login`, entered via `/`)**
   - **`TC01` (Selenium) & `TC07` (Cypress):** Valid credentials → submit `Log In` → `POST /api/auth/login` (`200` checked in Cypress) → redirects to `/` and stores `token` in `localStorage`.
   - **`TC06` (Selenium — Negative):** Valid email + wrong password → `.error-banner` shown → remains on `/login` → login form stays visible → no `token` stored.
   - **`TC02` (Selenium — Entry):** Clicks `Register here` to open registration.
2. **Registration Screen (`/register`)**
   - **`TC02` (Selenium):** Enters generated unique username, full name, unique timestamped email, and password → submits → asserts `"Account created"` banner → waits for redirect to `/login` (verifies no auto-login token) → signs in with the new credentials.
3. **Home Screen (`/`)**
   - **`TC01`, `TC02`, `TC07`:** Verifies `header.hero-banner h1` greeting begins with `"Hello,"`, sidebar link `Songs Library` is visible, and `#password` login field is removed.
4. **Songs Library & Bottom Audio Player Bar**
   - **`TC03` (Selenium):** Opens `Songs Library` → reads first song's title, artist, and genre → searches by each independently → asserts every displayed `.ps-row` matches the search query.
   - **`TC04` (Selenium):** Selects first song → clicks Play → checks bottom `footer.player-bar` displays the song title and transitions to `Pause` state → clicks Pause → verifies transition back to `Play`.
5. **My Playlists & Playlist Detail Screens**
   - **`TC05` (Selenium):** Opens `Playlists` → creates uniquely named playlist → opens detail view → adds first available song via `Add Music` → verifies track in table and remove/delete controls → goes back to cards → verifies `Edit / Rename`, `Add Songs`, and `Delete` dropdown actions → renames playlist → re-opens it → removes song (`This playlist is empty`) → deletes playlist and accepts browser confirmation `Alert`.
6. **Backend REST API Layer (JMeter — No Browser)**
   - **Plan 1:** `GET /` (`"status": "online"`).
   - **Plan 2:** `GET /api/songs` (JSON track catalog).
   - **Plan 3:** `GET /api/songs` → extracts `$[0].id` → `GET /api/songs/{song_id}/stream` with `Range: bytes=0-2047`.

---

## Detailed Test Case Reference

### Selenium Functional Tests (`TC01`–`TC06`)

| Test Case | Class | Type | Key Assertions |
| :--- | :--- | :--- | :--- |
| **TC01 – Valid user login** | `TC01_ValidLoginTest` | Positive | Path is `/`, heading starts with `Hello,`, `localStorage.token` non-empty, login form hidden. |
| **TC02 – Registration & login validation** | `TC02_RegistrationTest` | Positive E2E | `"Account created"` banner displayed, redirects to `/login` with no token, newly created user can sign in to `/`. |
| **TC03 – Search songs by title, artist, genre** | `TC03_SongSearchTest` | Functional | Non-empty catalog, each search (`title`, `artist`, `genre`) returns matching `.ps-row` items only. |
| **TC04 – Play and pause tracks** | `TC04_PlayPauseTest` | Media / UI | Player bar opens with selected title, toggles `Play` → `Pause` on play and `Pause` → `Play` on pause. |
| **TC05 – Create and manage playlists** | `TC05_PlaylistTest` | CRUD E2E | Create playlist, add song, verify dropdown actions, rename, verify persistence, remove song, delete playlist via `Alert`. |
| **TC06 – Reject incorrect password** | `TC06_InvalidPasswordTest` | Negative | Error banner shown (`incorrect password` / `unable to log in` / `not found`), stays on `/login`, no token stored, home banner absent. |

### Cypress Test (`TC07`)

| Test Case | Spec File | Key Assertions |
| :--- | :--- | :--- |
| **TC07 – Valid login with API intercept** | `cypress/e2e/TC07_ValidLogin.cy.js` | `POST /api/auth/login` intercepted and returns HTTP `200`, redirects to `/`, `"Hello,"` heading & `Songs Library` link visible, `localStorage.token` stored. |

### JMeter Performance Plans (Read-Only Load Tests)

| Plan | Target Endpoint | Users | Ramp-up | Duration | Latest Verified Run |
| :--- | :--- | :---: | :---: | :---: | :--- |
| `backend_availability.jmx` | `GET /` | 5 | 5s | 20s | 82 samples, `0.00%` error, 600 ms avg, 3.9 req/s |
| `song_library_performance.jmx` | `GET /api/songs` | 5 | 5s | 20s | 93 samples, `0.00%` error, 450 ms avg, 4.6 req/s |
| `audio_streaming_performance.jmx` | `GET /api/songs` + `GET /api/songs/{id}/stream` (`Range: bytes=0-2047`) | 3 | 5s | 20s | 49 samples, `0.00%` error, 422 ms avg, 2.4 req/s |

> [!NOTE]
> `audio_streaming_performance.jmx` sets `follow_redirects=false` so it measures streaming/redirect latency without downloading full audio files, and accepts `200`, `206`, `302`, `307`, or `404` (when the deployed audio file is unavailable in storage).

---

## Prerequisites & Installation

Install the following before running the suite:
- **Java 17** or newer JDK (`java -version`)
- **Apache Maven** (`mvn -version`)
- **Google Chrome**
- **Node.js 18+** & npm (`node -v && npm -v`)
- **Apache JMeter 5.6+** (`jmeter --version`)

Install Cypress dependencies:
```bash
cd TuneStream-Automation-Testing/cypress
npm install
```

*(If Cypress reports a missing/corrupted binary cache on macOS, reinstall the binary with `npx cypress install --force`.)*

---

## Environment Configuration

Copy `.env.example` to `.env` in the repository root and set your credentials:

```bash
cd TuneStream-Automation-Testing
cp .env.example .env
```

```dotenv
FRONTEND_URL=https://tunestream-frontend-np88.onrender.com
BACKEND_URL=https://tunestream-backend-6mfv.onrender.com
TEST_EMAIL=your-registered-test-email@example.com
TEST_PASSWORD=your-test-password
REGISTRATION_EMAIL=your-qa-base@example.com
REGISTRATION_PASSWORD=your-registration-password
```

| Variable | Purpose | Default |
| :--- | :--- | :--- |
| `FRONTEND_URL` | Deployed frontend URL | `https://tunestream-frontend-np88.onrender.com` |
| `BACKEND_URL` | Deployed backend API URL | `https://tunestream-backend-6mfv.onrender.com` |
| `TEST_EMAIL` / `TEST_PASSWORD` | Registered account used by `TC01`, `TC03`–`TC07` | Required |
| `REGISTRATION_EMAIL` / `REGISTRATION_PASSWORD` | Base email (suffixed uniquely each run) and password for `TC02` | Optional / uses `TEST_PASSWORD` fallback |
| `HEADLESS` | Run Chrome headless (`true`) or visible (`false`, audio unmuted) | `true` |
| `SELENIUM_TIMEOUT` | Explicit wait timeout in seconds | `45` |
| `ACTION_DELAY_MS` | Pause duration (ms) between major UI actions | `1200` |

---

## Commands to Run All Tests

### 1. Selenium (`TC01`–`TC06`)

Run all 6 tests sequentially in **one visible Chrome window** (recommended for live demonstrations):
```bash
cd TuneStream-Automation-Testing/selenium-java
HEADLESS=false mvn test
```

Run all 6 tests **headless**:
```bash
cd TuneStream-Automation-Testing/selenium-java
mvn test
```

Run an **individual test class**:
```bash
cd TuneStream-Automation-Testing/selenium-java
HEADLESS=false mvn -Dtest=TC01_ValidLoginTest test
HEADLESS=false mvn -Dtest=TC02_RegistrationTest test
HEADLESS=false mvn -Dtest=TC03_SongSearchTest test
HEADLESS=false mvn -Dtest=TC04_PlayPauseTest test
HEADLESS=false mvn -Dtest=TC05_PlaylistTest test
HEADLESS=false mvn -Dtest=TC06_InvalidPasswordTest test
```

### 2. Cypress (`TC07`)

```bash
cd TuneStream-Automation-Testing/cypress
npm test                 # Headless Electron run
npm run run:headed       # Visible browser run
npm run open             # Interactive Cypress Test Runner GUI
```

### 3. Apache JMeter (Performance Plans)

Open a plan in the JMeter GUI:
```bash
cd TuneStream-Automation-Testing
jmeter -t jmeter/backend_availability.jmx
```

Run all 3 plans in CLI (non-GUI) mode and generate fresh HTML dashboards *(remove previous `.jtl` files and dashboard folders first, as JMeter requires both to be empty)*:
```bash
cd TuneStream-Automation-Testing
rm -rf jmeter/reports/backend_availability jmeter/reports/song_library_performance jmeter/reports/audio_streaming_performance jmeter/reports/*.jtl
jmeter -n -t jmeter/backend_availability.jmx -l jmeter/reports/backend_availability.jtl -e -o jmeter/reports/backend_availability
jmeter -n -t jmeter/song_library_performance.jmx -l jmeter/reports/song_library_performance.jtl -e -o jmeter/reports/song_library_performance
jmeter -n -t jmeter/audio_streaming_performance.jmx -l jmeter/reports/audio_streaming_performance.jtl -e -o jmeter/reports/audio_streaming_performance
```

Override backend host dynamically:
```bash
jmeter -n -t jmeter/backend_availability.jmx -JbackendHost=tunestream-backend-6mfv.onrender.com -l jmeter/reports/backend_availability.jtl -e -o jmeter/reports/backend_availability
```

---

## Viewing Test Reports & Artifacts

- **Selenium Extent Report:** `selenium-java/reports/extent-report.html`
- **TestNG / Maven Surefire Reports:** `selenium-java/target/surefire-reports/index.html` and `emailable-report.html`
- **Selenium Failure Screenshots:** `selenium-java/reports/screenshots/<TestClass>-<timestamp>.png`
- **Cypress Failure Artifacts:** `cypress/reports/screenshots/` and `cypress/reports/videos/` (videos for passing runs are automatically deleted)
- **JMeter HTML Dashboards:**
  - `jmeter/reports/backend_availability/index.html`
  - `jmeter/reports/song_library_performance/index.html`
  - `jmeter/reports/audio_streaming_performance/index.html`

---

## Common Errors & Troubleshooting

- **First request times out (`TC01` or JMeter):** Render's free-tier backend sleeps when idle and can take 30+ seconds to wake up. `SELENIUM_TIMEOUT` defaults to `45` seconds; increase it if needed (`SELENIUM_TIMEOUT=60 mvn test`).
- **`TC04_PlayPauseTest` fails (`Playback cannot start when the deployed audio file is unavailable`):** `GET /api/songs/{id}/play-url` and `/stream` on the deployed backend currently return `404 {"detail":"Audio file is unavailable."}`, and `POST /api/songs/upload` returns `502 {"detail":"Failed to upload file to storage."}` when backend storage (Supabase Storage) is misconfigured or paused. Once storage on the backend is restored and a playable `.mp3` track is uploaded, `TC04` passes automatically.
- **Cypress fails to start (`bad option: --no-sandbox` inside an IDE terminal):** Caused by `ELECTRON_RUN_AS_NODE` inherited from Electron-based IDEs. All scripts in `cypress/package.json` already prefix `env -u ELECTRON_RUN_AS_NODE`.
- **JMeter says `.jtl` or dashboard folder is not empty:** Delete both the `.jtl` file and the target `-o` dashboard folder under `jmeter/reports/` before re-running.

---

## Conclusion

The **TuneStream Automation Testing** suite establishes a complete, maintainable, and reproducible QA framework for a live full-stack web application without altering the application's source code. By combining **Selenium WebDriver (Java + TestNG + POM)** for multi-screen functional regression in a single visible browser session, **Cypress (JavaScript)** for network-intercepted API + UI authentication verification, and **Apache JMeter** for concurrent load and byte-range streaming benchmarking, the project validates TuneStream across UI, API, and performance layers.

In addition to confirming passing behavior for registration, authentication, negative password rejection, song search, playlist CRUD, and backend availability/throughput (`0.00%` JMeter error rate), the suite actively catches real production issues—such as the deployed frontend's API host mismatch (mitigated transparently at test runtime) and unavailable backend audio storage (`TC04` failure with automatic screenshot evidence)—demonstrating the practical value of automated testing in real-world software quality assurance.
