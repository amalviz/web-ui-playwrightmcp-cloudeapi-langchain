package com.aitest.playwright;

import com.aitest.config.TestConfig;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.WaitForSelectorState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Executes Playwright browser actions in response to Claude tool calls.
 * Failures are caught and returned as ToolResult.fail() so Claude can reason about them.
 */
public class PlaywrightToolExecutor {

    private static final Logger log = LoggerFactory.getLogger(PlaywrightToolExecutor.class);

    private final Page page;
    private final TestConfig config;

    public PlaywrightToolExecutor(Page page, TestConfig config) {
        this.page = page;
        this.config = config;
    }

    public ToolResult execute(String toolName, Map<String, Object> input) {
        log.info("Executing tool: {} with input: {}", toolName, input);
        try {
            return switch (toolName) {
                case "navigate"             -> navigate(input);
                case "click"                -> click(input);
                case "type_text"            -> typeText(input);
                case "press_key"            -> pressKey(input);
                case "select_option"        -> selectOption(input);
                case "hover"                -> hover(input);
                case "scroll_to"            -> scrollTo(input);
                case "get_text"             -> getText(input);
                case "get_page_title"       -> getPageTitle();
                case "get_current_url"      -> getCurrentUrl();
                case "get_page_content"     -> getPageContent();
                case "assert_visible"       -> assertVisible(input);
                case "assert_not_visible"   -> assertNotVisible(input);
                case "assert_text_contains" -> assertTextContains(input);
                case "assert_title_contains"-> assertTitleContains(input);
                case "assert_url_contains"  -> assertUrlContains(input);
                case "assert_element_count" -> assertElementCount(input);
                case "wait_for_element"     -> waitForElement(input);
                case "wait_for_url"         -> waitForUrl(input);
                case "take_screenshot"      -> takeScreenshot(input);
                case "evaluate_js"          -> evaluateJs(input);
                default -> ToolResult.fail("Unknown tool: " + toolName);
            };
        } catch (PlaywrightException e) {
            log.warn("Playwright error in tool '{}': {}", toolName, e.getMessage());
            return ToolResult.fail("Playwright error: " + e.getMessage());
        } catch (AssertionError e) {
            log.warn("Assertion failed in tool '{}': {}", toolName, e.getMessage());
            return ToolResult.fail("Assertion failed: " + e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error in tool '{}': {}", toolName, e.getMessage(), e);
            return ToolResult.fail("Unexpected error: " + e.getMessage());
        }
    }

    // ---- Tool Implementations ----

    private ToolResult navigate(Map<String, Object> input) {
        String url = str(input, "url");
        page.navigate(url);
        page.waitForLoadState();
        return ToolResult.ok("Navigated to: " + page.url());
    }

    private ToolResult click(Map<String, Object> input) {
        String selector = str(input, "selector");
        page.click(selector);
        return ToolResult.ok("Clicked: " + selector);
    }

    private ToolResult typeText(Map<String, Object> input) {
        String selector = str(input, "selector");
        String text = str(input, "text");
        page.fill(selector, text);
        return ToolResult.ok("Typed '" + text + "' into: " + selector);
    }

    private ToolResult pressKey(Map<String, Object> input) {
        String key = str(input, "key");
        String selector = optStr(input, "selector");
        if (selector != null) {
            page.locator(selector).press(key);
            return ToolResult.ok("Pressed '" + key + "' on element: " + selector);
        }
        page.keyboard().press(key);
        return ToolResult.ok("Pressed key: " + key);
    }

    private ToolResult selectOption(Map<String, Object> input) {
        String selector = str(input, "selector");
        String value = str(input, "value");
        List<String> selected = page.selectOption(selector, value);
        return ToolResult.ok("Selected option '" + value + "' from: " + selector + " (selected: " + selected + ")");
    }

    private ToolResult hover(Map<String, Object> input) {
        String selector = str(input, "selector");
        page.hover(selector);
        return ToolResult.ok("Hovered over: " + selector);
    }

    private ToolResult scrollTo(Map<String, Object> input) {
        String selector = str(input, "selector");
        page.locator(selector).scrollIntoViewIfNeeded();
        return ToolResult.ok("Scrolled to: " + selector);
    }

    private ToolResult getText(Map<String, Object> input) {
        String selector = str(input, "selector");
        String text = page.locator(selector).innerText();
        return ToolResult.ok("Text of '" + selector + "': " + text);
    }

    private ToolResult getPageTitle() {
        return ToolResult.ok("Page title: " + page.title());
    }

    private ToolResult getCurrentUrl() {
        return ToolResult.ok("Current URL: " + page.url());
    }

    private ToolResult getPageContent() {
        // Return visible text, truncated to avoid huge context
        String bodyText = (String) page.evaluate(
            "() => document.body ? document.body.innerText.substring(0, 3000) : 'No body'"
        );
        return ToolResult.ok("Page content (truncated):\n" + bodyText);
    }

    private ToolResult assertVisible(Map<String, Object> input) {
        String selector = str(input, "selector");
        String message = optStr(input, "message");
        boolean visible = page.locator(selector).isVisible();
        if (!visible) {
            String failMsg = message != null ? message : "Element not visible: " + selector;
            return ToolResult.fail(failMsg);
        }
        return ToolResult.ok("Element is visible: " + selector);
    }

    private ToolResult assertNotVisible(Map<String, Object> input) {
        String selector = str(input, "selector");
        boolean visible = page.locator(selector).isVisible();
        if (visible) {
            return ToolResult.fail("Element was expected to be hidden but is visible: " + selector);
        }
        return ToolResult.ok("Element is not visible (as expected): " + selector);
    }

    private ToolResult assertTextContains(Map<String, Object> input) {
        String selector = str(input, "selector");
        String expected = str(input, "expected");
        String actual = page.locator(selector).innerText();
        if (!actual.contains(expected)) {
            return ToolResult.fail(
                "Text assertion failed for '" + selector + "'.\n" +
                "Expected to contain: " + expected + "\n" +
                "Actual text: " + actual
            );
        }
        return ToolResult.ok("Text assertion passed. Element '" + selector + "' contains: " + expected);
    }

    private ToolResult assertTitleContains(Map<String, Object> input) {
        String expected = str(input, "expected");
        String actual = page.title();
        if (!actual.contains(expected)) {
            return ToolResult.fail(
                "Title assertion failed.\nExpected to contain: " + expected + "\nActual title: " + actual
            );
        }
        return ToolResult.ok("Title assertion passed. Title contains: " + expected);
    }

    private ToolResult assertUrlContains(Map<String, Object> input) {
        String expected = str(input, "expected");
        String actual = page.url();
        if (!actual.contains(expected)) {
            return ToolResult.fail(
                "URL assertion failed.\nExpected to contain: " + expected + "\nActual URL: " + actual
            );
        }
        return ToolResult.ok("URL assertion passed. URL contains: " + expected);
    }

    private ToolResult assertElementCount(Map<String, Object> input) {
        String selector = str(input, "selector");
        int expected = intVal(input, "expected_count");
        int actual = page.locator(selector).count();
        if (actual != expected) {
            return ToolResult.fail(
                "Element count assertion failed for '" + selector + "'.\n" +
                "Expected: " + expected + ", Actual: " + actual
            );
        }
        return ToolResult.ok("Element count assertion passed. Found " + actual + " elements matching: " + selector);
    }

    private ToolResult waitForElement(Map<String, Object> input) {
        String selector = str(input, "selector");
        Integer timeoutMs = optInt(input, "timeout_ms");
        Locator.WaitForOptions options = new Locator.WaitForOptions()
            .setState(WaitForSelectorState.VISIBLE);
        if (timeoutMs != null) {
            options.setTimeout(timeoutMs);
        }
        page.locator(selector).waitFor(options);
        return ToolResult.ok("Element is now visible: " + selector);
    }

    private ToolResult waitForUrl(Map<String, Object> input) {
        String urlPattern = str(input, "url_pattern");
        page.waitForURL("**" + urlPattern + "**");
        return ToolResult.ok("URL now contains: " + urlPattern + " (current: " + page.url() + ")");
    }

    private ToolResult takeScreenshot(Map<String, Object> input) {
        String name = str(input, "name");
        String timestamp = String.valueOf(Instant.now().toEpochMilli());
        String filename = name + "_" + timestamp + ".png";
        Path screenshotPath = Paths.get(config.getScreenshotDir(), filename);

        // Ensure directory exists
        screenshotPath.getParent().toFile().mkdirs();

        page.screenshot(new Page.ScreenshotOptions()
            .setPath(screenshotPath)
            .setFullPage(false));

        return ToolResult.ok("Screenshot saved: " + screenshotPath.toAbsolutePath());
    }

    private ToolResult evaluateJs(Map<String, Object> input) {
        String script = str(input, "script");
        Object result = page.evaluate(script);
        return ToolResult.ok("JS result: " + result);
    }

    // ---- Helpers ----

    private String str(Map<String, Object> input, String key) {
        Object val = input.get(key);
        if (val == null) throw new IllegalArgumentException("Missing required parameter: " + key);
        return val.toString();
    }

    private String optStr(Map<String, Object> input, String key) {
        Object val = input.get(key);
        return val != null ? val.toString() : null;
    }

    private int intVal(Map<String, Object> input, String key) {
        Object val = input.get(key);
        if (val == null) throw new IllegalArgumentException("Missing required parameter: " + key);
        return val instanceof Number n ? n.intValue() : Integer.parseInt(val.toString());
    }

    private Integer optInt(Map<String, Object> input, String key) {
        Object val = input.get(key);
        if (val == null) return null;
        return val instanceof Number n ? n.intValue() : Integer.parseInt(val.toString());
    }
}
