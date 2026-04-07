package com.aitest.report;

import com.aitest.parser.TestScenario;

import java.time.Instant;
import java.util.List;

/**
 * Complete execution report for a single test scenario.
 */
public class ScenarioReport {

    private final TestScenario scenario;
    private final boolean passed;
    private final String failureReason;
    private final List<TestStepResult> steps;
    private final List<String> screenshotPaths;
    private final int totalInputTokens;
    private final int totalOutputTokens;
    private final long durationMs;
    private final Instant startTime;
    private final String claudeSummary;

    private ScenarioReport(Builder builder) {
        this.scenario = builder.scenario;
        this.passed = builder.passed;
        this.failureReason = builder.failureReason;
        this.steps = List.copyOf(builder.steps);
        this.screenshotPaths = List.copyOf(builder.screenshotPaths);
        this.totalInputTokens = builder.totalInputTokens;
        this.totalOutputTokens = builder.totalOutputTokens;
        this.durationMs = builder.durationMs;
        this.startTime = builder.startTime;
        this.claudeSummary = builder.claudeSummary;
    }

    public TestScenario getScenario() { return scenario; }
    public boolean isPassed() { return passed; }
    public String getFailureReason() { return failureReason; }
    public List<TestStepResult> getSteps() { return steps; }
    public List<String> getScreenshotPaths() { return screenshotPaths; }
    public int getTotalInputTokens() { return totalInputTokens; }
    public int getTotalOutputTokens() { return totalOutputTokens; }
    public long getDurationMs() { return durationMs; }
    public Instant getStartTime() { return startTime; }
    public String getClaudeSummary() { return claudeSummary; }

    public static Builder builder(TestScenario scenario) {
        return new Builder(scenario);
    }

    public static class Builder {
        private final TestScenario scenario;
        private boolean passed;
        private String failureReason;
        private List<TestStepResult> steps = List.of();
        private List<String> screenshotPaths = List.of();
        private int totalInputTokens;
        private int totalOutputTokens;
        private long durationMs;
        private Instant startTime = Instant.now();
        private String claudeSummary = "";

        public Builder(TestScenario scenario) { this.scenario = scenario; }

        public Builder passed(boolean passed) { this.passed = passed; return this; }
        public Builder failureReason(String reason) { this.failureReason = reason; return this; }
        public Builder steps(List<TestStepResult> steps) { this.steps = steps; return this; }
        public Builder screenshotPaths(List<String> paths) { this.screenshotPaths = paths; return this; }
        public Builder totalInputTokens(int n) { this.totalInputTokens = n; return this; }
        public Builder totalOutputTokens(int n) { this.totalOutputTokens = n; return this; }
        public Builder durationMs(long ms) { this.durationMs = ms; return this; }
        public Builder startTime(Instant t) { this.startTime = t; return this; }
        public Builder claudeSummary(String s) { this.claudeSummary = s; return this; }

        public ScenarioReport build() { return new ScenarioReport(this); }
    }
}
