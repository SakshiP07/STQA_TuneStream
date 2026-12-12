package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.TestConfig;
import utils.WaitUtils;

import java.util.List;

public class LoginPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By usernameInput = By.id("username");
    private final By passwordInput = By.id("password");
    private final By submitButton = By.cssSelector("button.auth-button");
    private final By registerLink = By.linkText("Register here");
    private final By errorBanner = By.cssSelector(".error-banner");
    private final By homeHeading = By.cssSelector("header.hero-banner h1");
    private final By libraryLink = By.xpath("//a[contains(@class,'sidebar-link')][contains(.,'Songs Library')]");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = WaitUtils.wait(driver);
    }

    public LoginPage open() {
        // Direct requests to client routes such as /login return 404 on the deployed host.
        driver.get(TestConfig.frontendUrl() + "/");
        WaitUtils.waitForPageLoad(driver);
        clearSession();
        driver.get(TestConfig.frontendUrl() + "/");
        WaitUtils.waitForPageLoad(driver);
        wait.until(ExpectedConditions.visibilityOfElementLocated(usernameInput));
        WaitUtils.pause();
        return this;
    }

    public LoginPage enterCredentials(String usernameOrEmail, String password) {
        WebElement username = WaitUtils.visible(driver, usernameInput);
        username.clear();
        username.sendKeys(usernameOrEmail);

        WebElement passwordField = WaitUtils.visible(driver, passwordInput);
        passwordField.clear();
        passwordField.sendKeys(password);
        WaitUtils.pause();
        return this;
    }

    public LoginPage submit() {
        WaitUtils.clickable(driver, submitButton).click();
        WaitUtils.pause();
        return this;
    }

    public LoginPage login(String usernameOrEmail, String password) {
        enterCredentials(usernameOrEmail, password);
        submit();
        return this;
    }

    public LoginPage loginWithTestAccount() {
        requireTestCredentials();
        open();
        login(TestConfig.testEmail(), TestConfig.testPassword());
        waitForAuthenticatedHome();
        return this;
    }

    public String waitForAuthenticatedHome() {
        wait.until(webDriver -> "/".equals(currentPath()));
        WaitUtils.waitForPageLoad(driver);
        WebElement heading = wait.until(ExpectedConditions.visibilityOfElementLocated(homeHeading));
        wait.until(ExpectedConditions.visibilityOfElementLocated(libraryLink));
        WaitUtils.pause();
        return heading.getText();
    }

    public String errorMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(errorBanner)).getText().trim();
    }

    public boolean isLoginFormVisible() {
        List<WebElement> fields = driver.findElements(usernameInput);
        return !fields.isEmpty() && fields.get(0).isDisplayed();
    }

    public String currentPath() {
        Object path = ((JavascriptExecutor) driver).executeScript("return window.location.pathname");
        return path == null ? "" : path.toString();
    }

    public boolean hasAuthToken() {
        Object token = ((JavascriptExecutor) driver).executeScript("return window.localStorage.getItem('token');");
        return token != null && !token.toString().isBlank();
    }

    public LoginPage openRegistration() {
        WaitUtils.clickable(driver, registerLink).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("email")));
        WaitUtils.pause();
        return this;
    }

    public static void requireTestCredentials() {
        if (TestConfig.testEmail().isBlank() || TestConfig.testPassword().isBlank()) {
            throw new AssertionError("Set TEST_EMAIL and TEST_PASSWORD in the project .env file or environment before running this test.");
        }
    }

    private void clearSession() {
        ((JavascriptExecutor) driver).executeScript(
            "window.localStorage.clear(); window.sessionStorage.clear();"
        );
    }
}
