package com.aitest.report;

import java.util.Map;

/**
 * Records the result of a single tool execution during a test scenario.
 */
public class TestStepResult {

    private final String toolName;
    private final Map<String, Object> inputParams;
    private final String output;
    private final boolean success;
    private final long durationMs;

    public TestStepResult(String toolName, Map<String, Object> inputParams,
                          String output, boolean success, long durationMs) {
        this.toolName = toolName;
        this.inputParams = inputParams;
        this.output = output;
        this.success = success;
        this.durationMs = durationMs;
    }

    public String getToolName() { return toolName; }
    public Map<String, Object> getInputParams() { return inputParams; }
    public String getOutput() { return output; }
    public boolean isSuccess() { return success; }
    public long getDurationMs() { return durationMs; }
}
