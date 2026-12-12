package base;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.testng.ITestListener;
import org.testng.ITestResult;
import utils.TestConfig;

import java.io.IOException;
import java.nio.file.Files;

/**
 * Writes a readable Extent HTML report for the Selenium suite.
 * Failure screenshots are captured by FailureScreenshotListener.
 */
public class ExtentReportListener implements ITestListener {
    private static final ExtentReports REPORTS = createReport();
    private static final ThreadLocal<ExtentTest> CURRENT = new ThreadLocal<>();

    private static ExtentReports createReport() {
        try {
            Files.createDirectories(TestConfig.reportsDir());
        } catch (IOException ignored) {
            // Report writing will fail later if the folder cannot be created.
        }
        ExtentSparkReporter spark = new ExtentSparkReporter(
            TestConfig.reportsDir().resolve("extent-report.html").toString()
        );
        spark.config().setDocumentTitle("TuneStream Selenium Report");
        spark.config().setReportName("TuneStream Java Selenium Results");
        ExtentReports reports = new ExtentReports();
        reports.attachReporter(spark);
        return reports;
    }

    @Override
    public void onTestStart(ITestResult result) {
        CURRENT.set(REPORTS.createTest(result.getTestClass().getRealClass().getSimpleName()));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentTest test = CURRENT.get();
        if (test != null) {
            test.pass("Test passed.");
        }
        REPORTS.flush();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = CURRENT.get();
        if (test != null) {
            test.fail(result.getThrowable());
        }
        REPORTS.flush();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = CURRENT.get();
        if (test != null) {
            test.skip(result.getThrowable() == null ? "Test skipped." : result.getThrowable().getMessage());
        }
        REPORTS.flush();
    }
}
