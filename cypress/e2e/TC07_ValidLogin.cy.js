/// <reference types="cypress" />

describe("TC07 – Successful login using valid credentials", () => {
  it("signs in with the configured test account and opens the home page", () => {
    const email = Cypress.env("TEST_EMAIL");
    const password = Cypress.env("TEST_PASSWORD");
    const frontendUrl = (Cypress.env("FRONTEND_URL") || Cypress.config("baseUrl")).replace(/\/$/, "");
    const backendUrl = (Cypress.env("BACKEND_URL") || "https://tunestream-backend-6mfv.onrender.com").replace(/\/$/, "");

    expect(email, "TEST_EMAIL must be set in the project .env file or environment").to.be.a("string").and.not.equal("");
    expect(password, "TEST_PASSWORD must be set in the project .env file or environment").to.be.a("string").and.not.equal("");

    cy.intercept("POST", `${backendUrl}/api/auth/login`).as("loginRequest");

    // Direct /login requests return 404 on the deployed host, so start at the frontend root.
    cy.visit("/", {
      onBeforeLoad(win) {
        win.localStorage.clear();
        win.sessionStorage.clear();

        // The deployed bundle sends API calls to https://tunestream-backend.onrender.com,
        // which returns 404. Rewrite those requests in the test browser only.
        const fromHost = "https://tunestream-backend.onrender.com";
        const rewrite = (url) => (typeof url === "string" ? url.split(fromHost).join(backendUrl) : url);

        const originalOpen = win.XMLHttpRequest.prototype.open;
        win.XMLHttpRequest.prototype.open = function (method, url, ...rest) {
          return originalOpen.call(this, method, rewrite(url), ...rest);
        };

        const originalFetch = win.fetch;
        win.fetch = function (input, init) {
          if (typeof input === "string") {
            input = rewrite(input);
          } else if (input && typeof input.url === "string") {
            input = new win.Request(rewrite(input.url), input);
          }
          return originalFetch.call(this, input, init);
        };

        const descriptor = Object.getOwnPropertyDescriptor(win.HTMLMediaElement.prototype, "src");
        if (descriptor && descriptor.set) {
          Object.defineProperty(win.HTMLMediaElement.prototype, "src", {
            configurable: true,
            enumerable: descriptor.enumerable,
            get: descriptor.get,
            set(value) {
              descriptor.set.call(this, rewrite(String(value)));
            },
          });
        }
      },
    });

    cy.location("pathname", { timeout: 30000 }).should("eq", "/login");
    cy.contains("h1", "TuneStream").should("be.visible");
    cy.contains("Sign in to continue streaming").should("be.visible");

    cy.get("#username").should("be.visible").clear().type(email, { log: false });
    cy.get("#password").should("be.visible").clear().type(password, { log: false });
    cy.get("button.auth-button").contains("Log In").click();

    cy.wait("@loginRequest", { timeout: 30000 }).then((interception) => {
      expect(interception.response, "login request should receive a response").to.exist;
      expect(interception.response.statusCode, "valid credentials should be accepted").to.eq(200);
    });

    cy.location("pathname", { timeout: 25000 }).should("eq", "/");
    cy.get("header.hero-banner h1").should("be.visible").and("contain", "Hello,");
    cy.contains("a.sidebar-link", "Songs Library").should("be.visible");
    cy.window().then((win) => {
      expect(win.localStorage.getItem("token"), "login should store an authentication token")
        .to.be.a("string")
        .and.not.equal("");
    });
    cy.url().should("eq", `${frontendUrl}/`);
    cy.get("#password").should("not.exist");
  });
});
