package com.aitest.config;

/**
 * Central configuration for the AI test automation framework.
 * API keys are read exclusively from environment variables - never hardcoded.
 */
public class TestConfig {

    private static TestConfig instance;

    // Claude API settings
    public static final String CLAUDE_API_URL = "https://api.anthropic.com/v1/messages";
    public static final String CLAUDE_MODEL = "claude-opus-4-6";
    public static final String ANTHROPIC_VERSION = "2023-06-01";
    public static final int MAX_TOKENS = 4096;
    public static final int MAX_TOOL_ITERATIONS = 50;

    // Playwright settings
    private final boolean headless;
    private final String browserType;
    private final int defaultTimeoutMs;

    // Output settings
    private final String reportOutputDir;
    private final String screenshotDir;

    // API Key
    private final String anthropicApiKey;

    private TestConfig() {
        this.anthropicApiKey = requireEnv("ANTHROPIC_API_KEY");
        this.headless = Boolean.parseBoolean(System.getProperty("playwright.headless", "true"));
        this.browserType = System.getProperty("playwright.browser", "chromium");
        this.defaultTimeoutMs = Integer.parseInt(System.getProperty("playwright.timeout", "30000"));
        this.reportOutputDir = System.getProperty("report.output.dir", "test-output/reports");
        this.screenshotDir = System.getProperty("screenshot.dir", "test-output/screenshots");
    }

    public static synchronized TestConfig getInstance() {
        if (instance == null) {
            instance = new TestConfig();
        }
        return instance;
    }

    private static String requireEnv(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                "Required environment variable '" + name + "' is not set.\n" +
                "Please export it before running tests:\n" +
                "  export " + name + "=sk-ant-..."
            );
        }
        return value;
    }

    public String getAnthropicApiKey() { return anthropicApiKey; }
    public boolean isHeadless() { return headless; }
    public String getBrowserType() { return browserType; }
    public int getDefaultTimeoutMs() { return defaultTimeoutMs; }
    public String getReportOutputDir() { return reportOutputDir; }
    public String getScreenshotDir() { return screenshotDir; }
}
