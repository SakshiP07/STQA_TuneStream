package base;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;
import utils.TestConfig;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Saves a screenshot when a TestNG test fails. Password values are not written
 * into the screenshot file name.
 */
public class FailureScreenshotListener implements ITestListener {
    @Override
    public void onTestFailure(ITestResult result) {
        WebDriver driver = BaseTest.currentDriver();
        if (!(driver instanceof TakesScreenshot)) {
            return;
        }
        try {
            Files.createDirectories(TestConfig.screenshotsDir());
            String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
            String className = result.getTestClass().getRealClass().getSimpleName();
            Path destination = TestConfig.screenshotsDir().resolve(className + "-" + stamp + ".png");
            Path source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE).toPath();
            Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("Saved failure screenshot: " + destination.toAbsolutePath());
        } catch (Exception ignored) {
            // A missing screenshot must not hide the original assertion failure.
        }
    }
}
