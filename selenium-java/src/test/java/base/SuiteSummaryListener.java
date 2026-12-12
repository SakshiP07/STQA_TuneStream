package base;

import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Collects PASS/FAIL/SKIP outcomes for all executed test cases and prints
 * a final summary block when the suite completes.
 */
public class SuiteSummaryListener implements ITestListener, ISuiteListener {
    private static final Map<String, TestOutcome> OUTCOMES = new LinkedHashMap<>();

    @Override
    public void onStart(ISuite suite) {
        OUTCOMES.clear();
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        record(result, "PASS", null);
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String reason = result.getThrowable() == null ? "Assertion or runtime failure" : result.getThrowable().getMessage();
        record(result, "FAIL", reason);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        String reason = result.getThrowable() == null ? "Skipped" : result.getThrowable().getMessage();
        record(result, "SKIP", reason);
    }

    @Override
    public void onFinish(ISuite suite) {
        int passed = 0;
        int failed = 0;
        int skipped = 0;

        System.out.println();
        System.out.println("================================================================");
        System.out.println("TUNESTREAM SELENIUM SUITE - FINAL PASS/FAIL SUMMARY");
        System.out.println("================================================================");

        for (TestOutcome outcome : OUTCOMES.values()) {
            switch (outcome.status) {
                case "PASS" -> passed++;
                case "FAIL" -> failed++;
                default -> skipped++;
            }
            System.out.printf("[%-4s] %-28s (%.1fs)%n", outcome.status, outcome.testName, outcome.durationSeconds);
            if (outcome.reason != null && !outcome.reason.isBlank()) {
                String singleLine = outcome.reason.replaceAll("\\s+", " ").trim();
                if (singleLine.length() > 140) {
                    singleLine = singleLine.substring(0, 137) + "...";
                }
                System.out.println("       Reason: " + singleLine);
            }
        }

        System.out.println("----------------------------------------------------------------");
        System.out.printf("Total: %d | Passed: %d | Failed: %d | Skipped: %d%n",
            OUTCOMES.size(), passed, failed, skipped);
        System.out.println("================================================================");
        System.out.println();
    }

    private static void record(ITestResult result, String status, String reason) {
        String name = result.getTestClass().getRealClass().getSimpleName();
        double seconds = Math.max(0L, result.getEndMillis() - result.getStartMillis()) / 1000.0;
        OUTCOMES.put(name, new TestOutcome(name, status, seconds, reason));
    }

    private static final class TestOutcome {
        final String testName;
        final String status;
        final double durationSeconds;
        final String reason;

        TestOutcome(String testName, String status, double durationSeconds, String reason) {
            this.testName = testName;
            this.status = status;
            this.durationSeconds = durationSeconds;
            this.reason = reason;
        }
    }
}
