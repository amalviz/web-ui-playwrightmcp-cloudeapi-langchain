package com.aitest.claude.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Response from the Anthropic Messages API.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ClaudeResponse {

    @JsonProperty("id")
    private String id;

    @JsonProperty("type")
    private String type;

    @JsonProperty("role")
    private String role;

    @JsonProperty("content")
    private List<ContentBlock> content;

    @JsonProperty("stop_reason")
    private String stopReason;

    @JsonProperty("usage")
    private Usage usage;

    public String getId() { return id; }
    public String getType() { return type; }
    public String getRole() { return role; }
    public List<ContentBlock> getContent() { return content != null ? content : List.of(); }
    public String getStopReason() { return stopReason; }
    public Usage getUsage() { return usage; }

    public List<ContentBlock.ToolUseBlock> getToolUseCalls() {
        return getContent().stream()
            .filter(b -> b instanceof ContentBlock.ToolUseBlock)
            .map(b -> (ContentBlock.ToolUseBlock) b)
            .toList();
    }

    public String getTextContent() {
        return getContent().stream()
            .filter(b -> b instanceof ContentBlock.TextBlock)
            .map(b -> ((ContentBlock.TextBlock) b).getText())
            .reduce("", (a, b) -> a + b);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Usage {
        @JsonProperty("input_tokens")
        private int inputTokens;

        @JsonProperty("output_tokens")
        private int outputTokens;

        public int getInputTokens() { return inputTokens; }
        public int getOutputTokens() { return outputTokens; }
    }
}
