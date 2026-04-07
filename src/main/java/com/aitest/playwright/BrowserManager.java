package com.aitest.playwright;

import com.aitest.config.TestConfig;
import com.microsoft.playwright.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Manages the Playwright browser lifecycle.
 * Each test scenario should use its own BrowserManager instance for isolation.
 * Implements AutoCloseable for use in try-with-resources.
 */
public class BrowserManager implements AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(BrowserManager.class);

    private final Playwright playwright;
    private final Browser browser;
    private final BrowserContext context;
    private final Page page;

    public BrowserManager(TestConfig config) {
        log.info("Launching {} browser (headless={})", config.getBrowserType(), config.isHeadless());

        this.playwright = Playwright.create();

        BrowserType.LaunchOptions launchOptions = new BrowserType.LaunchOptions()
            .setHeadless(config.isHeadless());

        this.browser = switch (config.getBrowserType().toLowerCase()) {
            case "firefox" -> playwright.firefox().launch(launchOptions);
            case "webkit" -> playwright.webkit().launch(launchOptions);
            default -> playwright.chromium().launch(launchOptions);
        };

        this.context = browser.newContext(new Browser.NewContextOptions()
            .setViewportSize(1280, 800));

        this.context.setDefaultTimeout(config.getDefaultTimeoutMs());

        this.page = context.newPage();
    }

    public Page getPage() {
        return page;
    }

    @Override
    public void close() {
        try {
            if (context != null) context.close();
            if (browser != null) browser.close();
            if (playwright != null) playwright.close();
            log.debug("Browser closed");
        } catch (Exception e) {
            log.warn("Error closing browser: {}", e.getMessage());
        }
    }
}
