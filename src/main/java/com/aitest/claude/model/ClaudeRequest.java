package com.aitest.claude.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Request body for the Anthropic Messages API.
 */
public class ClaudeRequest {

    @JsonProperty("model")
    private final String model;

    @JsonProperty("max_tokens")
    private final int maxTokens;

    @JsonProperty("system")
    private final String system;

    @JsonProperty("tools")
    private final List<ToolDefinition> tools;

    @JsonProperty("messages")
    private final List<Message> messages;

    public ClaudeRequest(String model, int maxTokens, String system,
                         List<ToolDefinition> tools, List<Message> messages) {
        this.model = model;
        this.maxTokens = maxTokens;
        this.system = system;
        this.tools = tools;
        this.messages = messages;
    }

    public String getModel() { return model; }
    public int getMaxTokens() { return maxTokens; }
    public String getSystem() { return system; }
    public List<ToolDefinition> getTools() { return tools; }
    public List<Message> getMessages() { return messages; }
}
