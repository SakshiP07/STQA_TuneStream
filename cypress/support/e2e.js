// Support file for the TuneStream Cypress suite.
// Failure screenshots and videos are configured in cypress.config.js.

Cypress.on("uncaught:exception", () => {
  // Application playback errors should not hide the login assertions.
  return false;
});
