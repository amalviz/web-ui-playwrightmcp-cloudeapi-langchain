package com.aitest.claude;

import com.aitest.claude.model.*;
import com.aitest.config.TestConfig;
import com.aitest.parser.TestScenario;
import com.aitest.playwright.BrowserManager;
import com.aitest.playwright.PlaywrightToolExecutor;
import com.aitest.playwright.ToolResult;
import com.aitest.report.ScenarioReport;
import com.aitest.report.TestStepResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Orchestrates the Claude tool-use conversation loop for a single test scenario.
 *
 * Flow:
 *  1. Build initial prompt with all English test steps
 *  2. Send to Claude API
 *  3. Claude responds with tool_use calls
 *  4. Execute each tool with Playwright
 *  5. Return results to Claude
 *  6. Repeat until Claude responds with end_turn
 */
public class ConversationOrchestrator {

    private static final Logger log = LoggerFactory.getLogger(ConversationOrchestrator.class);

    private static final String SYSTEM_PROMPT = """
        You are an expert web test automation agent. You execute web UI test scenarios
        step by step using the provided browser tools.

        For each test step described in plain English:
        1. Determine the correct tool to call and its parameters
        2. Use Playwright selectors appropriately: CSS selectors, text= prefix for text matching,
           role= for ARIA roles (e.g. role=button[name="Submit"]), or XPath
        3. Prefer text= and role= selectors over fragile CSS/XPath when element descriptions are given
        4. Execute steps in order
        5. After key actions, take a screenshot to capture the state

        If a tool returns an error:
        - Try an alternative selector strategy before giving up
        - If the element truly doesn't exist, report the test as failed

        When all steps are complete, respond with a final summary:
        - State clearly: TEST PASSED or TEST FAILED
        - List any failed assertions with details
        - Do NOT call any more tools after the summary
        """;

    private final ClaudeApiClient claudeClient;
    private final ToolRegistry toolRegistry;
    private final TestConfig config;

    public ConversationOrchestrator(ClaudeApiClient claudeClient, ToolRegistry toolRegistry, TestConfig config) {
        this.claudeClient = claudeClient;
        this.toolRegistry = toolRegistry;
        this.config = config;
    }

    public ScenarioReport runScenario(TestScenario scenario) {
        Instant startTime = Instant.now();
        log.info("=== Running scenario: {} ===", scenario.getName());

        List<TestStepResult> stepResults = new ArrayList<>();
        List<String> screenshotPaths = new ArrayList<>();
        int totalInputTokens = 0;
        int totalOutputTokens = 0;

        try (BrowserManager browser = new BrowserManager(config)) {
            PlaywrightToolExecutor executor = new PlaywrightToolExecutor(browser.getPage(), config);

            // Build the initial user message
            String initialPrompt = buildInitialPrompt(scenario);
            List<Message> history = new ArrayList<>();
            history.add(Message.user(initialPrompt));

            int iterations = 0;
            boolean testPassed = false;
            String failureReason = null;
            String claudeSummary = "";

            while (iterations < TestConfig.MAX_TOOL_ITERATIONS) {
                iterations++;

                ClaudeRequest request = new ClaudeRequest(
                    TestConfig.CLAUDE_MODEL,
                    TestConfig.MAX_TOKENS,
                    SYSTEM_PROMPT,
                    toolRegistry.getTools(),
                    List.copyOf(history)
                );

                ClaudeResponse response = claudeClient.sendMessage(request);

                // Track token usage
                if (response.getUsage() != null) {
                    totalInputTokens += response.getUsage().getInputTokens();
                    totalOutputTokens += response.getUsage().getOutputTokens();
                }

                // Add assistant response to history
                history.add(Message.assistant(response.getContent()));

                String stopReason = response.getStopReason();
                log.debug("Claude stop_reason: {}, iteration: {}", stopReason, iterations);

                if ("end_turn".equals(stopReason)) {
                    // Claude finished — parse verdict from final text
                    claudeSummary = response.getTextContent();
                    log.info("Claude final response: {}", claudeSummary);
                    testPassed = claudeSummary.toUpperCase().contains("TEST PASSED");
                    if (!testPassed) {
                        failureReason = extractFailureReason(claudeSummary);
                    }
                    break;
                }

                if ("tool_use".equals(stopReason)) {
                    List<ContentBlock.ToolUseBlock> toolCalls = response.getToolUseCalls();
                    List<ContentBlock> toolResultBlocks = new ArrayList<>();

                    for (ContentBlock.ToolUseBlock call : toolCalls) {
                        long toolStart = System.currentTimeMillis();
                        Map<String, Object> toolInput = call.getInputAsMap();

                        ToolResult result = executor.execute(call.getName(), toolInput);
                        long toolDuration = System.currentTimeMillis() - toolStart;

                        log.info("Tool '{}' → {}", call.getName(), result);

                        stepResults.add(new TestStepResult(
                            call.getName(),
                            toolInput,
                            result.toContent(),
                            result.isSuccess(),
                            toolDuration
                        ));

                        // Collect screenshot paths from take_screenshot results
                        if ("take_screenshot".equals(call.getName()) && result.isSuccess()) {
                            screenshotPaths.add(result.getOutput().replace("Screenshot saved: ", "").trim());
                        }

                        toolResultBlocks.add(new ContentBlock.ToolResultBlock(
                            call.getId(),
                            result.toContent(),
                            !result.isSuccess()
                        ));
                    }

                    // Return tool results to Claude as a user message
                    history.add(Message.userWithBlocks(toolResultBlocks));

                } else {
                    // Unexpected stop reason
                    log.warn("Unexpected stop_reason: {}", stopReason);
                    break;
                }
            }

            if (iterations >= TestConfig.MAX_TOOL_ITERATIONS) {
                testPassed = false;
                failureReason = "Max tool-use iterations (" + TestConfig.MAX_TOOL_ITERATIONS + ") exceeded";
                log.error(failureReason);
            }

            long durationMs = Instant.now().toEpochMilli() - startTime.toEpochMilli();

            return ScenarioReport.builder(scenario)
                .passed(testPassed)
                .failureReason(failureReason)
                .steps(stepResults)
                .screenshotPaths(screenshotPaths)
                .totalInputTokens(totalInputTokens)
                .totalOutputTokens(totalOutputTokens)
                .durationMs(durationMs)
                .startTime(startTime)
                .claudeSummary(claudeSummary)
                .build();

        } catch (Exception e) {
            log.error("Fatal error running scenario '{}': {}", scenario.getName(), e.getMessage(), e);
            long durationMs = Instant.now().toEpochMilli() - startTime.toEpochMilli();
            return ScenarioReport.builder(scenario)
                .passed(false)
                .failureReason("Fatal error: " + e.getMessage())
                .steps(stepResults)
                .screenshotPaths(screenshotPaths)
                .totalInputTokens(totalInputTokens)
                .totalOutputTokens(totalOutputTokens)
                .durationMs(durationMs)
                .startTime(startTime)
                .build();
        }
    }

    private String buildInitialPrompt(TestScenario scenario) {
        StringBuilder sb = new StringBuilder();
        sb.append("Execute the following web test scenario.\n\n");
        sb.append("Scenario: ").append(scenario.getName()).append("\n");
        if (!scenario.getUrl().isBlank()) {
            sb.append("Starting URL: ").append(scenario.getUrl()).append("\n");
        }
        sb.append("\nTest steps (execute in order):\n");
        List<String> steps = scenario.getSteps();
        for (int i = 0; i < steps.size(); i++) {
            sb.append(i + 1).append(". ").append(steps.get(i)).append("\n");
        }
        sb.append("\nBegin execution now.");
        return sb.toString();
    }

    private String extractFailureReason(String claudeSummary) {
        // Return the full summary as the failure reason — it has Claude's analysis
        if (claudeSummary == null || claudeSummary.isBlank()) {
            return "Test failed (no summary from Claude)";
        }
        return claudeSummary.length() > 500 ? claudeSummary.substring(0, 500) + "..." : claudeSummary;
    }
}
