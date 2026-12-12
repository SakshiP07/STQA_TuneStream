const fs = require("fs");
const path = require("path");
const { defineConfig } = require("cypress");

function loadEnvFile(filePath) {
  const values = {};
  if (!fs.existsSync(filePath)) {
    return values;
  }

  const lines = fs.readFileSync(filePath, "utf8").split(/\r?\n/);
  for (const line of lines) {
    const trimmed = line.trim();
    if (!trimmed || trimmed.startsWith("#") || !trimmed.includes("=")) {
      continue;
    }
    const index = trimmed.indexOf("=");
    const key = trimmed.slice(0, index).trim();
    let value = trimmed.slice(index + 1).trim();
    if (
      (value.startsWith('"') && value.endsWith('"')) ||
      (value.startsWith("'") && value.endsWith("'"))
    ) {
      value = value.slice(1, -1);
    }
    values[key] = value;
  }
  return values;
}

const fileEnv = loadEnvFile(path.resolve(__dirname, "..", ".env"));
const frontendUrl = (
  process.env.FRONTEND_URL ||
  fileEnv.FRONTEND_URL ||
  "https://tunestream-frontend-np88.onrender.com"
).replace(/\/$/, "");

module.exports = defineConfig({
  e2e: {
    baseUrl: frontendUrl,
    specPattern: "e2e/**/*.cy.js",
    supportFile: "support/e2e.js",
    video: true,
    screenshotOnRunFailure: true,
    screenshotsFolder: "reports/screenshots",
    videosFolder: "reports/videos",
    defaultCommandTimeout: 20000,
    pageLoadTimeout: 60000,
    setupNodeEvents(on, config) {
      config.env.TEST_EMAIL = process.env.TEST_EMAIL || fileEnv.TEST_EMAIL || "";
      config.env.TEST_PASSWORD = process.env.TEST_PASSWORD || fileEnv.TEST_PASSWORD || "";
      config.env.FRONTEND_URL = frontendUrl;
      config.env.BACKEND_URL = (
        process.env.BACKEND_URL ||
        fileEnv.BACKEND_URL ||
        "https://tunestream-backend-6mfv.onrender.com"
      ).replace(/\/$/, "");

      on("after:spec", (spec, results) => {
        if (results && results.video) {
          const failed = (results.tests || []).some((test) =>
            (test.attempts || []).some((attempt) => attempt.state === "failed")
          );
          if (!failed && fs.existsSync(results.video)) {
            fs.unlinkSync(results.video);
          }
        }
      });

      return config;
    },
  },
});
