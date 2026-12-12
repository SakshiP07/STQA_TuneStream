# TuneStream Automation Testing

This project is a separate software testing suite for the deployed TuneStream music application. It does not change the TuneStream application or its source code.

All browser and API checks use the live deployment:

- Frontend: https://tunestream-frontend-np88.onrender.com
- Backend: https://tunestream-backend-6mfv.onrender.com
- Backend API documentation: https://tunestream-backend-6mfv.onrender.com/docs

Tests use these deployed URLs. They do not use localhost.

## Project overview

TuneStream lets a user register, sign in, browse a song library, search for tracks, play audio, and manage personal playlists.

This suite checks that deployed behavior with three tools:

- Selenium with Java, Maven, TestNG, and the Page Object Model for six functional browser tests
- Cypress with JavaScript for one functional login test
- Apache JMeter for three backend performance plans

## Tools and languages

| Tool | Language | Purpose |
| --- | --- | --- |
| Selenium WebDriver | Java 17 | Functional browser tests |
| Maven | Java build | Compile and run the Selenium suite |
| TestNG | Java | Test execution, assertions, and reports |
| Cypress | JavaScript | One login test |
| Apache JMeter | Native `.jmx` plans | Performance testing |

## Folder structure

```
TuneStream-Automation-Testing/
├── README.md
├── .gitignore
├── .env.example
├── selenium-java/
│   ├── pom.xml
│   ├── testng.xml
│   └── src/test/java/
│       ├── base/
│       ├── pages/
│       ├── tests/
│       └── utils/
├── cypress/
│   ├── package.json
│   ├── cypress.config.js
│   ├── e2e/
│   │   └── TC07_ValidLogin.cy.js
│   └── support/
│       └── e2e.js
└── jmeter/
    ├── backend_availability.jmx
    ├── song_library_performance.jmx
    ├── audio_streaming_performance.jmx
    └── reports/
```

## Selenium test cases

Each case is a separate Java class under `selenium-java/src/test/java/tests/`.

### TC01 – Valid user login

File: `TC01_ValidLoginTest.java`

Opens the deployed frontend, enters valid credentials, submits login, and checks successful authentication. A successful login opens the home page, shows a greeting that starts with `Hello,`, and stores an authentication token.

### TC02 – User registration and authentication validation

File: `TC02_RegistrationTest.java`

Opens the registration page from the login page, registers a new user with valid details, and checks the success message `Account created! Redirecting to login...`. A unique email is generated for each run. The test then signs in with the new account and checks the authenticated home page.

### TC03 – Search songs by title, artist, or genre

File: `TC03_SongSearchTest.java`

Signs in, opens Songs Library, and searches by a title word, an artist, and a genre taken from the songs currently displayed. Each result must match the search query in the title, artist, or genre.

### TC04 – Play and pause tracks

File: `TC04_PlayPauseTest.java`

Signs in, opens Songs Library, selects a song, clicks Play, and checks the playing state. It then clicks Pause and checks the paused state.

### TC05 – Create and manage personal playlists

File: `TC05_PlaylistTest.java`

Signs in with the dedicated test account, creates a playlist, adds a song, and checks the playlist contents. It then checks that rename, add-song, remove-song, and delete actions are available, and uses those actions to manage the playlist created by the test.

### TC06 – Reject incorrect password

File: `TC06_InvalidPasswordTest.java`

Enters a registered email and an incorrect password, submits login, and checks that authentication is rejected. The test checks the error feedback, confirms the user stays on the login page, and confirms that no authentication token is stored.

Selenium uses explicit waits, TestNG assertions, and screenshots on failure. TestNG and Maven Surefire write HTML and XML reports under `selenium-java/target/surefire-reports/`.

## Cypress test case

### TC07 – Valid user login

File: `cypress/e2e/TC07_ValidLogin.cy.js`

Opens the deployed frontend, enters valid test-account credentials, submits login, and checks successful authentication and navigation to the home page. Credentials come from environment variables. Cypress assertions and built-in waiting are used. A screenshot is captured when the test fails, and the video is kept for a failed run.

Cypress contains only this one test.

## JMeter performance scenarios

The plans use read-only GET requests. They do not create accounts, playlists, or other data.

There is no separate `/health` path in the API documentation. The backend status endpoint is `GET /`, which returns JSON that includes `"status":"online"`.

`GET /api/songs` is the public song-library endpoint.

`GET /api/songs/{song_id}/stream` is the audio streaming endpoint. The streaming plan first reads `GET /api/songs`, takes the first song id, and requests `bytes=0-2047`. Redirects are not followed.

| Plan | Scenario | Users | Ramp-up | Duration |
| --- | --- | --- | --- | --- |
| `backend_availability.jmx` | Backend availability | 5 | 5 seconds | 20 seconds |
| `song_library_performance.jmx` | Song library GET | 5 | 5 seconds | 20 seconds |
| `audio_streaming_performance.jmx` | Audio streaming GET | 3 | 5 seconds | 20 seconds |

Each plan includes a thread group, HTTP request samplers, response assertions, a ramp-up period, and listeners for response time, throughput, and error percentage. The command-line `-e -o` options generate an HTML dashboard.

## Installation

Install these tools first:

- Java 17 or a newer compatible JDK
- Apache Maven
- Google Chrome
- Node.js 18 or newer
- Apache JMeter 5.6 or newer

### Java and Maven setup

Confirm Java and Maven:

```bash
java -version
mvn -version
```

Maven downloads Selenium and TestNG the first time a Java test runs. The compiler target is Java 17.

### Node.js and Cypress setup

```bash
node -v
npm -v
cd TuneStream-Automation-Testing/cypress
npm install
```

### JMeter setup

Install Apache JMeter and add its `bin` directory to `PATH`, or call the `jmeter` executable by its full path.

```bash
jmeter --version
```

## Environment configuration

Copy the example file and fill in the credential fields:

```bash
cd TuneStream-Automation-Testing
cp .env.example .env
```

`.env.example` contains:

```
FRONTEND_URL=https://tunestream-frontend-np88.onrender.com
BACKEND_URL=https://tunestream-backend-6mfv.onrender.com
TEST_EMAIL=
TEST_PASSWORD=
REGISTRATION_EMAIL=
REGISTRATION_PASSWORD=
```

- `FRONTEND_URL` is the deployed website.
- `BACKEND_URL` is the deployed API.
- `TEST_EMAIL` and `TEST_PASSWORD` belong to a registered account used by login, search, playback, playlist, and Cypress tests.
- `REGISTRATION_EMAIL` is an optional base address. TC02 adds a unique suffix for each run.
- `REGISTRATION_PASSWORD` is the password used when TC02 creates an account.

Java does not read `.env` automatically. `utils/TestConfig.java` loads the project `.env` file and gives process environment variables priority. Cypress loads the same `.env` file in `cypress.config.js`, and process environment variables also take priority there.

Keep real passwords only in `.env` or the local environment. `.env` is ignored by Git. Do not commit that file.

The deployed site serves the application at the root URL. A direct browser request to `/login`, `/register`, `/songs`, or `/playlists` returns 404. The tests therefore open the frontend root and move through the pages with the application links.

The deployed frontend currently sends API and audio requests to `https://tunestream-backend.onrender.com`, which does not serve this TuneStream API. The browser tests rewrite those requests to `BACKEND_URL` so the checks reach the configured backend. This rewrite happens only inside the test browser.

Set `HEADLESS=false` to watch the Selenium browser in Google Chrome. Headed runs leave audio unmuted so playback can be heard.

TC04 uploads this Downloads file:

`~/Downloads/Golden Slippers - Fisk University Jubilee Singers clip.mp3`

That clip is taken from the Fisk University Jubilee Singers recording saved in Downloads. The suite keeps one Chrome window open while the six classes run together.

## Commands to run each Selenium test independently

Run these commands from the Java project folder:

```bash
cd TuneStream-Automation-Testing/selenium-java
```

```bash
mvn -Dtest=TC01_ValidLoginTest test
mvn -Dtest=TC02_RegistrationTest test
mvn -Dtest=TC03_SongSearchTest test
mvn -Dtest=TC04_PlayPauseTest test
mvn -Dtest=TC05_PlaylistTest test
mvn -Dtest=TC06_InvalidPasswordTest test
```

## Command to run all Selenium tests

```bash
cd TuneStream-Automation-Testing/selenium-java
mvn test
```

This runs `testng.xml`, which includes all six Java classes together.

To run that same suite in a visible Chrome window:

```bash
cd TuneStream-Automation-Testing/selenium-java
HEADLESS=false mvn test
```

## Commands to run Cypress

Run the login test without opening the Cypress window:

```bash
cd TuneStream-Automation-Testing/cypress
npm test
```

Open the Cypress runner:

```bash
cd TuneStream-Automation-Testing/cypress
npm run open
```

Then choose E2E testing and run `TC07_ValidLogin.cy.js`.

Run with a visible browser:

```bash
cd TuneStream-Automation-Testing/cypress
npm run run:headed
```

## How to run JMeter plans

Open a plan in the JMeter window:

```bash
cd TuneStream-Automation-Testing
jmeter -t jmeter/backend_availability.jmx
```

Replace the file name with `song_library_performance.jmx` or `audio_streaming_performance.jmx` to open the other plans.

Run a plan without the window and write a results file:

```bash
cd TuneStream-Automation-Testing
jmeter -n -t jmeter/backend_availability.jmx -l jmeter/reports/backend_availability.jtl -e -o jmeter/reports/backend_availability
jmeter -n -t jmeter/song_library_performance.jmx -l jmeter/reports/song_library_performance.jtl -e -o jmeter/reports/song_library_performance
jmeter -n -t jmeter/audio_streaming_performance.jmx -l jmeter/reports/audio_streaming_performance.jtl -e -o jmeter/reports/audio_streaming_performance
```

The HTML dashboard folder must be empty or absent before JMeter writes it. Remove an earlier dashboard folder before generating a new one.

To point a plan at another backend host, pass the host name only:

```bash
jmeter -n -t jmeter/backend_availability.jmx -JbackendHost=tunestream-backend-6mfv.onrender.com -l jmeter/reports/backend_availability.jtl -e -o jmeter/reports/backend_availability
```

## How to generate and view reports

**Selenium.** After a run, open `selenium-java/target/surefire-reports/index.html` in a browser. TestNG also writes `testng-results.xml` and an emailable HTML report in the same folder. The Extent HTML report is `selenium-java/reports/extent-report.html`. Failure screenshots are saved in `selenium-java/reports/screenshots/`.

**Cypress.** A failed run saves screenshots in `cypress/reports/screenshots/` and keeps the video in `cypress/reports/videos/`. The terminal output shows the assertion result.

**JMeter.** The `-e -o` options create an HTML dashboard. Open `index.html` inside the dashboard folder, for example `jmeter/reports/backend_availability/index.html`. The dashboard shows response time, throughput, and error percentage. The Summary Report and Aggregate Report listeners show the same measurements in the JMeter window.

## Common errors and troubleshooting

**Java or Maven is not found.** Install Java 17 or newer and Apache Maven, then open a new terminal.

**Chrome or ChromeDriver does not start.** Install Google Chrome and run the tests again. Selenium Manager downloads a matching driver when the machine can reach the network.

**`Set TEST_EMAIL and TEST_PASSWORD`.** Fill those values in `.env`. The account must already exist on the deployed application.

**Login stays on the form.** Confirm the email and password, and confirm the backend is online at https://tunestream-backend-6mfv.onrender.com.

**Registration says the email or username already exists.** Run TC02 again so it generates a new unique email and username.

**A page shows `Not Found`.** Open https://tunestream-frontend-np88.onrender.com and use the in-app links. Direct requests to client routes are not served by the host.

**The library has no songs.** TC03, TC04, and TC05 need at least one song in the deployed library.

**Play does not start.** The player stays paused when the audio file is unavailable. Check `GET /api/songs/{song_id}/stream` and `GET /api/songs/{song_id}/play-url` on the deployed backend. If those endpoints return `Audio file is unavailable.`, TC04 cannot observe a playing state.

**Cypress cannot find credentials.** Run Cypress from the `cypress` folder after `.env` contains `TEST_EMAIL` and `TEST_PASSWORD`.

**`jmeter: command not found`.** Install Apache JMeter and add its `bin` directory to `PATH`, or call the `jmeter` executable by its full path.

**JMeter says the dashboard folder is not empty.** Delete the previous dashboard folder under `jmeter/reports/` and run the command again.

**The first request is slow.** The deployed service can take extra time to wake up. Run the plan again after the first request has completed.

**Streaming returns 404.** The stream endpoint is the verified audio endpoint. A 404 with `Audio file is unavailable.` means the song record exists and the audio file does not. The streaming plan records that response instead of treating a missing file as a successful audio download.
