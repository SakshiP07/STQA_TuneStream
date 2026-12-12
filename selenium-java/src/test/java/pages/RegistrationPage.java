package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.TestConfig;
import utils.WaitUtils;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class RegistrationPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By usernameInput = By.id("username");
    private final By fullNameInput = By.id("fullName");
    private final By emailInput = By.id("email");
    private final By passwordInput = By.id("password");
    private final By submitButton = By.cssSelector("button.auth-button");
    private final By successBanner = By.cssSelector(".success-banner");
    private final By errorBanner = By.cssSelector(".error-banner");
    private final By heading = By.xpath("//h1[normalize-space()='Create Account']");

    public RegistrationPage(WebDriver driver) {
        this.driver = driver;
        this.wait = WaitUtils.wait(driver);
    }

    public RegistrationPage waitUntilLoaded() {
        WaitUtils.waitForPageLoad(driver);
        wait.until(ExpectedConditions.visibilityOfElementLocated(heading));
        wait.until(ExpectedConditions.visibilityOfElementLocated(emailInput));
        return this;
    }

    public String uniqueEmail() {
        String stamp = ZonedDateTime.now(ZoneOffset.UTC).format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
            + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        String base = TestConfig.registrationEmail();
        if (base.contains("@")) {
            String[] parts = base.split("@", 2);
            String local = parts[0].split("\\+")[0];
            return local + "+" + stamp + "@" + parts[1];
        }
        return "tunestream.qa." + stamp + "@example.com";
    }

    public String uniqueUsername() {
        String stamp = ZonedDateTime.now(ZoneOffset.UTC).format(DateTimeFormatter.ofPattern("HHmmss"))
            + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        String username = "qa" + stamp;
        return username.length() > 50 ? username.substring(0, 50) : username;
    }

    public String registrationPassword() {
        if (!TestConfig.registrationPassword().isBlank()) {
            return TestConfig.registrationPassword();
        }
        if (!TestConfig.testPassword().isBlank()) {
            return TestConfig.testPassword();
        }
        throw new AssertionError("Set REGISTRATION_PASSWORD in the project .env file before running registration.");
    }

    public RegistrationPage register(String username, String email, String password) {
        return register(username, email, password, "TuneStream QA");
    }

    public RegistrationPage register(String username, String email, String password, String fullName) {
        waitUntilLoaded();
        fill(usernameInput, username);
        fill(fullNameInput, fullName);
        fill(emailInput, email);
        fill(passwordInput, password);
        WaitUtils.pause();
        WaitUtils.clickable(driver, submitButton).click();
        WaitUtils.pause();
        return this;
    }

    public String successMessage() {
        wait.until(webDriver ->
            !webDriver.findElements(successBanner).isEmpty() || !webDriver.findElements(errorBanner).isEmpty()
        );
        if (!driver.findElements(errorBanner).isEmpty() && driver.findElement(errorBanner).isDisplayed()) {
            throw new AssertionError("Registration was rejected: " + driver.findElement(errorBanner).getText().trim());
        }
        return wait.until(ExpectedConditions.visibilityOfElementLocated(successBanner)).getText().trim();
    }

    public RegistrationPage waitForLoginRedirect() {
        wait.until(webDriver -> "/login".equals(
            String.valueOf(((JavascriptExecutor) driver).executeScript("return window.location.pathname"))
        ));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username")));
        WaitUtils.pause();
        return this;
    }

    private void fill(By locator, String value) {
        WebElement field = WaitUtils.visible(driver, locator);
        field.clear();
        field.sendKeys(value);
    }
}
