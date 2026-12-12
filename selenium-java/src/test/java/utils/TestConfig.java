package utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Loads deployed URLs and credentials from process environment variables,
 * then from the project .env file. Java does not read .env automatically.
 * Passwords stay outside source control and are never written to reports.
 */
public final class TestConfig {
    private static final Map<String, String> FILE_VALUES = loadEnvFile();

    private TestConfig() {
    }

    public static String frontendUrl() {
        return trimSlash(value("FRONTEND_URL", "https://tunestream-frontend-np88.onrender.com"));
    }

    public static String backendUrl() {
        return trimSlash(value("BACKEND_URL", "https://tunestream-backend-6mfv.onrender.com"));
    }

    public static String testEmail() {
        return value("TEST_EMAIL", "");
    }

    public static String testPassword() {
        return value("TEST_PASSWORD", "");
    }

    public static String registrationEmail() {
        return value("REGISTRATION_EMAIL", "");
    }

    public static String registrationPassword() {
        return value("REGISTRATION_PASSWORD", "");
    }

    public static boolean headless() {
        return !"false".equalsIgnoreCase(value("HEADLESS", "true"));
    }

    public static int timeoutSeconds() {
        try {
            return Integer.parseInt(value("SELENIUM_TIMEOUT", "45"));
        } catch (NumberFormatException ex) {
            return 45;
        }
    }

    public static long actionDelayMs() {
        try {
            return Math.max(0L, Long.parseLong(value("ACTION_DELAY_MS", "1200")));
        } catch (NumberFormatException ex) {
            return 1200L;
        }
    }

    public static Path reportsDir() {
        return Path.of("reports");
    }

    public static Path screenshotsDir() {
        return reportsDir().resolve("screenshots");
    }

    private static String value(String key, String fallback) {
        String fromEnvironment = System.getenv(key);
        if (fromEnvironment != null && !fromEnvironment.isBlank()) {
            return fromEnvironment.trim();
        }
        String fromProperty = System.getProperty(key);
        if (fromProperty != null && !fromProperty.isBlank()) {
            return fromProperty.trim();
        }
        String fromFile = FILE_VALUES.get(key);
        if (fromFile != null && !fromFile.isBlank()) {
            return fromFile.trim();
        }
        return fallback;
    }

    private static String trimSlash(String url) {
        if (url != null && url.endsWith("/")) {
            return url.substring(0, url.length() - 1);
        }
        return url;
    }

    private static Map<String, String> loadEnvFile() {
        Map<String, String> values = new HashMap<>();
        Path[] candidates = {
            Path.of("..", ".env"),
            Path.of(".env"),
            Path.of("..", "..", ".env")
        };
        for (Path candidate : candidates) {
            if (!Files.isRegularFile(candidate)) {
                continue;
            }
            try {
                for (String line : Files.readAllLines(candidate)) {
                    String trimmed = line.trim();
                    if (trimmed.isEmpty() || trimmed.startsWith("#") || !trimmed.contains("=")) {
                        continue;
                    }
                    int index = trimmed.indexOf('=');
                    String key = trimmed.substring(0, index).trim();
                    String fileValue = trimmed.substring(index + 1).trim();
                    if ((fileValue.startsWith("\"") && fileValue.endsWith("\""))
                        || (fileValue.startsWith("'") && fileValue.endsWith("'"))) {
                        fileValue = fileValue.substring(1, fileValue.length() - 1);
                    }
                    values.put(key, fileValue);
                }
                break;
            } catch (IOException ignored) {
                // Environment variables and defaults remain available.
            }
        }
        return values;
    }
}
