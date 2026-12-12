package tests;

import base.BaseTest;
import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.LoginPage;
import utils.TestConfig;

/** TC06 – Reject incorrect password. */
public class TC06_InvalidPasswordTest extends BaseTest {
    @Test
    public void incorrectPasswordIsRejected() {
        Assert.assertFalse(
            TestConfig.testEmail().isBlank(),
            "Set TEST_EMAIL in the project .env file before running this test."
        );

        LoginPage loginPage = new LoginPage(driver());
        loginPage.open();
        loginPage.login(TestConfig.testEmail(), "DefinitelyWrongPassword!234");

        String message = loginPage.errorMessage();
        Assert.assertFalse(message.isBlank(), "An error message should appear when the password is incorrect.");
        Assert.assertTrue(
            message.toLowerCase().contains("incorrect password")
                || message.toLowerCase().contains("unable to log in")
                || message.toLowerCase().contains("not found"),
            "The login error should explain that authentication was rejected. Actual message: " + message
        );
        Assert.assertEquals(loginPage.currentPath(), "/login", "The user should remain on the login page.");
        Assert.assertTrue(loginPage.isLoginFormVisible(), "The login form should remain visible after a rejected login.");
        Assert.assertFalse(loginPage.hasAuthToken(), "A rejected login should leave the user unauthenticated.");
        Assert.assertTrue(
            driver().findElements(By.cssSelector("header.hero-banner h1")).isEmpty(),
            "The authenticated home page should not open after an incorrect password."
        );
    }
}
