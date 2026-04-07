package com.aitest.playwright;

/**
 * Result of executing a Playwright tool.
 * Failures are returned as results (not exceptions) so Claude can reason about them.
 */
public class ToolResult {

    private final boolean success;
    private final String output;
    private final String errorMessage;

    private ToolResult(boolean success, String output, String errorMessage) {
        this.success = success;
        this.output = output;
        this.errorMessage = errorMessage;
    }

    public static ToolResult ok(String output) {
        return new ToolResult(true, output, null);
    }

    public static ToolResult fail(String error) {
        return new ToolResult(false, null, error);
    }

    public boolean isSuccess() { return success; }
    public String getOutput() { return output; }
    public String getErrorMessage() { return errorMessage; }

    /**
     * Content to send back to Claude as a tool_result block.
     */
    public String toContent() {
        return success ? output : "ERROR: " + errorMessage;
    }

    @Override
    public String toString() {
        return success ? "OK: " + output : "FAIL: " + errorMessage;
    }
}
