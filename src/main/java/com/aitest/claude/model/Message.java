package com.aitest.claude.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Represents a message in the Claude API conversation.
 * content can be either a String (simple user message) or a List<ContentBlock>.
 */
public class Message {

    @JsonProperty("role")
    private final String role;

    @JsonProperty("content")
    private final Object content; // String or List<ContentBlock>

    private Message(String role, Object content) {
        this.role = role;
        this.content = content;
    }

    public static Message user(String text) {
        return new Message("user", text);
    }

    public static Message userWithBlocks(List<ContentBlock> blocks) {
        return new Message("user", blocks);
    }

    public static Message assistant(List<ContentBlock> blocks) {
        return new Message("assistant", blocks);
    }

    public String getRole() { return role; }
    public Object getContent() { return content; }

    @SuppressWarnings("unchecked")
    public List<ContentBlock> getContentBlocks() {
        if (content instanceof List) {
            return (List<ContentBlock>) content;
        }
        return List.of(new ContentBlock.TextBlock(content.toString()));
    }
}
