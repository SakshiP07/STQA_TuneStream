package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.LoginPage;
import utils.TestConfig;

/** TC01 – Valid user login. */
public class TC01_ValidLoginTest extends BaseTest {
    @Test
    public void validLoginOpensHomePage() {
        LoginPage.requireTestCredentials();

        LoginPage loginPage = new LoginPage(driver());
        loginPage.open();
        loginPage.enterCredentials(TestConfig.testEmail(), TestConfig.testPassword());
        loginPage.submit();

        String heading = loginPage.waitForAuthenticatedHome();

        Assert.assertEquals(loginPage.currentPath(), "/", "Successful login should open the home page.");
        Assert.assertTrue(heading.startsWith("Hello,"), "The home page should greet the signed-in user.");
        Assert.assertTrue(loginPage.hasAuthToken(), "A successful login should store an authentication token.");
        Assert.assertFalse(loginPage.isLoginFormVisible(), "The login form should no longer be visible.");
    }
}
