package base;

import org.openqa.selenium.Alert;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Listeners;
import utils.ApiHostRewrite;
import utils.TestConfig;

import java.time.Duration;

/**
 * Manages a single shared Chrome session across TC01 through TC06.
 * Chrome opens once before the suite starts and closes only after all tests finish.
 */
@Listeners({FailureScreenshotListener.class, ExtentReportListener.class, SuiteSummaryListener.class})
public abstract class BaseTest {
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();
    private static WebDriver sharedDriver;

    @BeforeSuite(alwaysRun = true)
    public void openSuiteBrowser() {
        if (!browserIsOpen()) {
            sharedDriver = startChrome();
        }
    }

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        if (!browserIsOpen()) {
            sharedDriver = startChrome();
        }
        dismissUnexpectedAlert(sharedDriver);
        DRIVER.set(sharedDriver);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        dismissUnexpectedAlert(sharedDriver);
        DRIVER.remove();
    }

    @AfterSuite(alwaysRun = true)
    public void closeSuiteBrowser() {
        if (sharedDriver != null) {
            try {
                sharedDriver.quit();
            } catch (RuntimeException ignored) {
                // The browser may already have been closed.
            }
            sharedDriver = null;
        }
    }

    private static void dismissUnexpectedAlert(WebDriver driver) {
        if (driver == null) {
            return;
        }
        try {
            Alert alert = driver.switchTo().alert();
            alert.dismiss();
        } catch (NoAlertPresentException ignored) {
            // No alert left open from a previous test.
        } catch (RuntimeException ignored) {
            // Ignore if browser session is already unavailable.
        }
    }

    private static boolean browserIsOpen() {
        if (sharedDriver == null) {
            return false;
        }
        try {
            return !sharedDriver.getWindowHandles().isEmpty();
        } catch (RuntimeException ex) {
            return false;
        }
    }

    private static ChromeDriver startChrome() {
        ChromeOptions options = new ChromeOptions();
        if (TestConfig.headless()) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1440,1000");
        options.addArguments("--disable-gpu");
        options.addArguments("--no-sandbox");
        options.addArguments("--autoplay-policy=no-user-gesture-required");
        if (TestConfig.headless()) {
            options.addArguments("--mute-audio");
        }
        options.addArguments("--disable-dev-shm-usage");

        ChromeDriver driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        ApiHostRewrite.install(driver);
        return driver;
    }

    protected WebDriver driver() {
        return DRIVER.get();
    }

    public static WebDriver currentDriver() {
        return DRIVER.get();
    }
}
