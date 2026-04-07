package com.aitest.claude.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.Map;

/**
 * Sealed hierarchy representing all content block types in Claude API messages.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type", visible = true)
@JsonSubTypes({
    @JsonSubTypes.Type(value = ContentBlock.TextBlock.class, name = "text"),
    @JsonSubTypes.Type(value = ContentBlock.ToolUseBlock.class, name = "tool_use"),
    @JsonSubTypes.Type(value = ContentBlock.ToolResultBlock.class, name = "tool_result"),
})
public abstract class ContentBlock {

    @JsonProperty("type")
    public abstract String getType();

    // ---------- Text ----------

    public static class TextBlock extends ContentBlock {
        @JsonProperty("text")
        private String text;

        public TextBlock() {}

        public TextBlock(String text) {
            this.text = text;
        }

        @Override
        public String getType() { return "text"; }
        public String getText() { return text; }
    }

    // ---------- Tool Use (assistant → calls a tool) ----------

    public static class ToolUseBlock extends ContentBlock {
        @JsonProperty("id")
        private String id;

        @JsonProperty("name")
        private String name;

        @JsonProperty("input")
        private JsonNode input;

        public ToolUseBlock() {}

        @Override
        public String getType() { return "tool_use"; }
        public String getId() { return id; }
        public String getName() { return name; }
        public JsonNode getInput() { return input; }

        public Map<String, Object> getInputAsMap() {
            if (input == null) return Map.of();
            // Convert JsonNode to plain Map
            java.util.Map<String, Object> map = new java.util.LinkedHashMap<>();
            input.fields().forEachRemaining(entry -> {
                JsonNode val = entry.getValue();
                if (val.isTextual()) map.put(entry.getKey(), val.asText());
                else if (val.isInt()) map.put(entry.getKey(), val.asInt());
                else if (val.isLong()) map.put(entry.getKey(), val.asLong());
                else if (val.isBoolean()) map.put(entry.getKey(), val.asBoolean());
                else if (val.isDouble()) map.put(entry.getKey(), val.asDouble());
                else map.put(entry.getKey(), val.asText());
            });
            return map;
        }
    }

    // ---------- Tool Result (user → returns tool output) ----------

    public static class ToolResultBlock extends ContentBlock {
        @JsonProperty("tool_use_id")
        private String toolUseId;

        @JsonProperty("content")
        private String content;

        @JsonProperty("is_error")
        private boolean isError;

        public ToolResultBlock() {}

        public ToolResultBlock(String toolUseId, String content, boolean isError) {
            this.toolUseId = toolUseId;
            this.content = content;
            this.isError = isError;
        }

        @Override
        public String getType() { return "tool_result"; }
        public String getToolUseId() { return toolUseId; }
        public String getContent() { return content; }
        public boolean isError() { return isError; }
    }
}
