# AI Web Test Automation — Java + Playwright + Claude API

Write web tests in plain English. Claude AI interprets each step and drives a real browser via Playwright.

## How It Works

```
Plain English .txt file
        ↓
JUnit 5 discovers scenarios
        ↓
Claude API (tool-use loop)
        ↓
Playwright executes browser actions
        ↓
HTML Report generated
```

1. You write test steps in plain English in `.txt` files
2. Claude API receives your steps alongside 20 Playwright tool definitions
3. Claude calls tools (navigate, click, type, assert, screenshot…) — Java executes them
4. The loop repeats until Claude declares `TEST PASSED` or `TEST FAILED`
5. An HTML report is written to `test-output/reports/latest.html`

## Prerequisites

- Java 17+
- Maven 3.9+
- An [Anthropic API key](https://console.anthropic.com/)

## Setup

```bash
# 1. Clone and enter the project
git clone <repo-url>
cd web-ui-playwrightmcp-cloudeapi-langchain

# 2. Install Playwright browser (one-time)
mvn exec:java -e -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install chromium"

# 3. Set your API key
export ANTHROPIC_API_KEY=sk-ant-...
```

## Running Tests

```bash
# Run all scenarios
mvn test

# Run with visible browser (useful for debugging)
mvn test -Dplaywright.headless=false

# Run only scenarios tagged 'smoke'
mvn test -Dtest.tags=smoke

# Use Firefox instead of Chromium
mvn test -Dplaywright.browser=firefox
```

## Writing Test Scenarios

Create `.txt` files under `src/test/resources/test-scenarios/`. Each file can contain multiple scenarios.

**Format:**

```text
# Lines starting with # are comments

@scenario: Login with valid credentials
@url: https://example.com/login
@tags: smoke, auth

Navigate to the login page
Type "user@example.com" into the email field
Type "SecurePass123" into the password field
Click the Sign In button
Assert that "Welcome" is visible on the page
Take a screenshot named "login_success"


@scenario: Search returns results
@url: https://example.com
@tags: regression

Navigate to https://example.com
Type "test automation" into the search box
Press Enter to submit
Assert that the page title contains "Search Results"
Take a screenshot named "search_results"
```

**Directives:**

| Directive | Required | Description |
|---|---|---|
| `@scenario:` | Yes | Starts a new scenario with this name |
| `@url:` | No | Starting URL (Claude will navigate here first) |
| `@tags:` | No | Comma-separated tags for filtering |

All other non-blank, non-comment lines are treated as test steps.

## Available Tools (Claude can call these)

| Tool | Description |
|---|---|
| `navigate` | Go to a URL |
| `click` | Click an element |
| `type_text` | Type into an input field |
| `press_key` | Press Enter, Tab, Escape, etc. |
| `select_option` | Choose a dropdown option |
| `hover` | Hover over an element |
| `scroll_to` | Scroll element into view |
| `get_text` | Read element's text content |
| `get_page_title` | Get current page title |
| `get_current_url` | Get current URL |
| `get_page_content` | Get visible page text |
| `assert_visible` | Assert element is visible |
| `assert_not_visible` | Assert element is hidden |
| `assert_text_contains` | Assert element text contains string |
| `assert_title_contains` | Assert page title contains string |
| `assert_url_contains` | Assert URL contains string |
| `assert_element_count` | Assert number of matching elements |
| `wait_for_element` | Wait until element appears |
| `wait_for_url` | Wait for URL to match pattern |
| `take_screenshot` | Capture a screenshot |
| `evaluate_js` | Execute JavaScript on the page |

## Project Structure

```
src/
├── main/java/com/aitest/
│   ├── config/TestConfig.java              # Settings (API key, browser, output dirs)
│   ├── claude/
│   │   ├── ClaudeApiClient.java            # HTTP client for Anthropic API
│   │   ├── ToolRegistry.java               # All 20 tool definitions
│   │   ├── ConversationOrchestrator.java   # Tool-use conversation loop
│   │   └── model/                          # Request/response data classes
│   ├── playwright/
│   │   ├── BrowserManager.java             # Playwright lifecycle management
│   │   └── PlaywrightToolExecutor.java     # Executes Claude's tool calls
│   ├── parser/
│   │   ├── TestScenario.java               # Parsed scenario data model
│   │   └── TestScenarioParser.java         # Reads plain-English .txt files
│   └── report/
│       ├── ScenarioReport.java             # Report data model
│       ├── TestStepResult.java             # Per-step result
│       └── HtmlReportGenerator.java        # Generates HTML report
├── main/resources/
│   ├── logback.xml                         # Logging configuration
│   └── templates/report.ftl               # FreeMarker HTML report template
└── test/
    ├── java/com/aitest/runner/
    │   └── AiTestRunner.java               # JUnit 5 @TestFactory entry point
    └── resources/test-scenarios/
        ├── google_search.txt               # Sample: Google search tests
        ├── wikipedia_navigation.txt        # Sample: Wikipedia navigation tests
        └── example_form.txt               # Sample: Form interaction tests
```

## Output

- **HTML Report:** `test-output/reports/latest.html` (also timestamped copy)
- **Screenshots:** `test-output/screenshots/`
- **Logs:** `test-output/logs/ai-test.log`

## Configuration

All settings are controlled via environment variables and system properties:

| Setting | How to set | Default |
|---|---|---|
| API Key | `ANTHROPIC_API_KEY` env var | — (required) |
| Headless mode | `-Dplaywright.headless=false` | `true` |
| Browser | `-Dplaywright.browser=firefox` | `chromium` |
| Timeout | `-Dplaywright.timeout=60000` | `30000` ms |
| Tag filter | `-Dtest.tags=smoke` | all scenarios |

## Technology Stack

| Component | Technology |
|---|---|
| Language | Java 17 |
| Build | Maven |
| Browser automation | [Playwright for Java](https://playwright.dev/java/) |
| AI model | Claude (`claude-opus-4-6`) via [Anthropic API](https://docs.anthropic.com/) |
| AI integration | Tool use / function calling over HTTP (OkHttp + Jackson) |
| Test runner | JUnit 5 (`@TestFactory` / `DynamicTest`) |
| Reports | FreeMarker HTML templates |
| Logging | SLF4J + Logback |
