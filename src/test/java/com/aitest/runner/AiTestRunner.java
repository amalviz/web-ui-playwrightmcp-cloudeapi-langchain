package com.aitest.runner;

import com.aitest.claude.ClaudeApiClient;
import com.aitest.claude.ConversationOrchestrator;
import com.aitest.claude.ToolRegistry;
import com.aitest.config.TestConfig;
import com.aitest.parser.TestScenario;
import com.aitest.parser.TestScenarioParser;
import com.aitest.report.HtmlReportGenerator;
import com.aitest.report.ScenarioReport;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.fail;

/**
 * JUnit 5 test runner that dynamically discovers and executes all test scenarios
 * found in src/test/resources/test-scenarios/*.txt
 *
 * Usage:
 *   export ANTHROPIC_API_KEY=sk-ant-...
 *   mvn test
 *
 * Options:
 *   -Dplaywright.headless=false  → Run with visible browser
 *   -Dplaywright.browser=firefox → Use Firefox instead of Chromium
 *   -Dtest.tags=smoke            → Run only scenarios tagged 'smoke'
 */
@DisplayName("AI-Powered Web Test Automation")
class AiTestRunner {

    private static TestConfig config;
    private static ConversationOrchestrator orchestrator;
    private static HtmlReportGenerator reportGenerator;
    private static final List<ScenarioReport> allReports = new ArrayList<>();

    @BeforeAll
    static void setup() {
        config = TestConfig.getInstance();
        ClaudeApiClient claude = new ClaudeApiClient(config);
        ToolRegistry tools = new ToolRegistry();
        orchestrator = new ConversationOrchestrator(claude, tools, config);
        reportGenerator = new HtmlReportGenerator(config);
    }

    @TestFactory
    @DisplayName("Natural Language Test Scenarios")
    Stream<DynamicTest> runAllScenarios() {
        Path scenariosDir = Paths.get("src/test/resources/test-scenarios");
        List<TestScenario> scenarios = TestScenarioParser.parseDirectory(scenariosDir);

        String tagFilter = System.getProperty("test.tags");

        return scenarios.stream()
            .filter(s -> tagFilter == null || tagFilter.isBlank() || s.getTags().contains(tagFilter))
            .map(scenario -> DynamicTest.dynamicTest(
                scenario.getName(),
                () -> {
                    ScenarioReport report = orchestrator.runScenario(scenario);
                    synchronized (allReports) {
                        allReports.add(report);
                    }
                    if (!report.isPassed()) {
                        fail("Scenario FAILED: " + scenario.getName() +
                             "\n\nReason: " + report.getFailureReason());
                    }
                }
            ));
    }

    @AfterAll
    static void generateReport() {
        if (!allReports.isEmpty()) {
            String reportPath = reportGenerator.generate(allReports);
            if (reportPath != null) {
                System.out.println("\n========================================");
                System.out.println("HTML Report: " + reportPath);
                System.out.println("Latest:      " + reportPath.replace(
                    reportPath.substring(reportPath.lastIndexOf('/') + 1), "latest.html"));
                System.out.println("========================================\n");
            }
        }
    }
}
