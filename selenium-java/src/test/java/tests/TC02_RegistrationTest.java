package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.LoginPage;
import pages.RegistrationPage;

/** TC02 – User registration and authentication validation. */
public class TC02_RegistrationTest extends BaseTest {
    @Test
    public void registrationCreatesAccountThatCanSignIn() {
        LoginPage loginPage = new LoginPage(driver());
        RegistrationPage registrationPage = new RegistrationPage(driver());

        loginPage.open();
        loginPage.openRegistration();
        registrationPage.waitUntilLoaded();

        String username = registrationPage.uniqueUsername();
        String email = registrationPage.uniqueEmail();
        String password = registrationPage.registrationPassword();

        registrationPage.register(username, email, password);
        String message = registrationPage.successMessage();
        Assert.assertTrue(
            message.contains("Account created"),
            "Successful registration should show the account-created message."
        );

        registrationPage.waitForLoginRedirect();
        Assert.assertEquals(loginPage.currentPath(), "/login", "Registration should return the user to the login page.");
        Assert.assertFalse(loginPage.hasAuthToken(), "Registration does not sign the new account in automatically.");

        loginPage.login(email, password);
        String heading = loginPage.waitForAuthenticatedHome();

        Assert.assertEquals(loginPage.currentPath(), "/", "The new account should be able to sign in.");
        Assert.assertTrue(heading.startsWith("Hello,"), "The authenticated home page should greet the new user.");
        Assert.assertTrue(loginPage.hasAuthToken(), "Signing in after registration should store an authentication token.");
    }
}
