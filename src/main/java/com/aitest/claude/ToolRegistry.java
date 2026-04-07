package com.aitest.claude;

import com.aitest.claude.model.ToolDefinition;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.List;

/**
 * Defines all Playwright tools that Claude can invoke during test execution.
 * Each tool maps to a Playwright action in PlaywrightToolExecutor.
 */
public class ToolRegistry {

    private final List<ToolDefinition> tools;

    public ToolRegistry() {
        ObjectMapper mapper = new ObjectMapper();
        this.tools = List.of(
            buildTool(mapper, "navigate",
                "Navigate the browser to a URL. Always start with this for a new scenario.",
                prop(mapper, "url", "string", "Full URL to navigate to, e.g. https://example.com")),

            buildTool(mapper, "click",
                "Click an element on the page. Use Playwright selectors: CSS, text=, role=, etc.",
                prop(mapper, "selector", "string", "Playwright selector: CSS selector, 'text=Button Label', 'role=button[name=\"Submit\"]', etc."),
                optProp(mapper, "description", "string", "Human-readable description of what is being clicked (for reporting)")),

            buildTool(mapper, "type_text",
                "Type text into an input field, textarea, or other editable element. Clears existing value first.",
                prop(mapper, "selector", "string", "Playwright selector for the input element"),
                prop(mapper, "text", "string", "Text to type into the element")),

            buildTool(mapper, "press_key",
                "Press a keyboard key. Use for Enter, Tab, Escape, Arrow keys, etc.",
                prop(mapper, "key", "string", "Key name: 'Enter', 'Tab', 'Escape', 'ArrowDown', etc."),
                optProp(mapper, "selector", "string", "Optional selector to focus before pressing the key")),

            buildTool(mapper, "select_option",
                "Select an option from a <select> dropdown element.",
                prop(mapper, "selector", "string", "Playwright selector for the <select> element"),
                prop(mapper, "value", "string", "The option value or visible label to select")),

            buildTool(mapper, "hover",
                "Move the mouse to hover over an element (useful for tooltips, dropdown menus).",
                prop(mapper, "selector", "string", "Playwright selector for the element to hover")),

            buildTool(mapper, "scroll_to",
                "Scroll an element into the viewport.",
                prop(mapper, "selector", "string", "Playwright selector for the element to scroll into view")),

            buildTool(mapper, "get_text",
                "Get the visible text content of an element. Use this to read dynamic content before asserting.",
                prop(mapper, "selector", "string", "Playwright selector for the element")),

            buildTool(mapper, "get_page_title",
                "Get the title of the current page.",
                /* no required params */ (ObjectNode[]) null),

            buildTool(mapper, "get_current_url",
                "Get the current browser URL.",
                /* no required params */ (ObjectNode[]) null),

            buildTool(mapper, "get_page_content",
                "Get a snapshot of the visible text on the page. Use sparingly for orientation when you need to understand page state.",
                /* no required params */ (ObjectNode[]) null),

            buildTool(mapper, "assert_visible",
                "Assert that an element is visible on the page. Fails the test if element is not visible.",
                prop(mapper, "selector", "string", "Playwright selector for the expected element"),
                optProp(mapper, "message", "string", "Custom failure message if assertion fails")),

            buildTool(mapper, "assert_text_contains",
                "Assert that an element's text content contains the expected string.",
                prop(mapper, "selector", "string", "Playwright selector for the element"),
                prop(mapper, "expected", "string", "Expected text substring to find in the element")),

            buildTool(mapper, "assert_title_contains",
                "Assert that the page title contains the expected string.",
                prop(mapper, "expected", "string", "Expected substring in the page title")),

            buildTool(mapper, "assert_url_contains",
                "Assert that the current URL contains the expected string.",
                prop(mapper, "expected", "string", "Expected substring in the current URL")),

            buildTool(mapper, "assert_element_count",
                "Assert the number of elements matching a selector equals the expected count.",
                prop(mapper, "selector", "string", "Playwright selector"),
                propInt(mapper, "expected_count", "Expected number of matching elements")),

            buildTool(mapper, "assert_not_visible",
                "Assert that an element is NOT present or visible on the page.",
                prop(mapper, "selector", "string", "Playwright selector for the element that should not be visible")),

            buildTool(mapper, "wait_for_element",
                "Wait until an element appears and is visible. Use before interacting with dynamically loaded content.",
                prop(mapper, "selector", "string", "Playwright selector for the element to wait for"),
                optPropInt(mapper, "timeout_ms", "Max wait time in milliseconds (default 30000)")),

            buildTool(mapper, "wait_for_url",
                "Wait until the current URL matches or contains the expected string.",
                prop(mapper, "url_pattern", "string", "URL substring or pattern to wait for")),

            buildTool(mapper, "take_screenshot",
                "Take a screenshot of the current page. Always take a screenshot after completing key steps and at test end.",
                prop(mapper, "name", "string", "Base name for the screenshot file (no extension)")),

            buildTool(mapper, "evaluate_js",
                "Execute JavaScript in the browser page context and return the result. Use for advanced operations.",
                prop(mapper, "script", "string", "JavaScript expression to evaluate (must be a single expression or return statement)"))
        );
    }

    public List<ToolDefinition> getTools() {
        return tools;
    }

    private ObjectNode prop(ObjectMapper m, String name, String type, String description) {
        ObjectNode n = m.createObjectNode();
        n.put("name", name);
        n.put("type", type);
        n.put("description", description);
        n.put("required", true);
        return n;
    }

    private ObjectNode optProp(ObjectMapper m, String name, String type, String description) {
        ObjectNode n = m.createObjectNode();
        n.put("name", name);
        n.put("type", type);
        n.put("description", description);
        n.put("required", false);
        return n;
    }

    private ObjectNode propInt(ObjectMapper m, String name, String description) {
        ObjectNode n = m.createObjectNode();
        n.put("name", name);
        n.put("type", "integer");
        n.put("description", description);
        n.put("required", true);
        return n;
    }

    private ObjectNode optPropInt(ObjectMapper m, String name, String description) {
        ObjectNode n = m.createObjectNode();
        n.put("name", name);
        n.put("type", "integer");
        n.put("description", description);
        n.put("required", false);
        return n;
    }

    private ToolDefinition buildTool(ObjectMapper m, String name, String description, ObjectNode... props) {
        ObjectNode schema = m.createObjectNode();
        schema.put("type", "object");
        ObjectNode properties = m.createObjectNode();
        java.util.List<String> required = new java.util.ArrayList<>();

        if (props != null) {
            for (ObjectNode prop : props) {
                String propName = prop.get("name").asText();
                ObjectNode propSchema = m.createObjectNode();
                propSchema.put("type", prop.get("type").asText());
                propSchema.put("description", prop.get("description").asText());
                properties.set(propName, propSchema);
                if (prop.get("required").asBoolean()) {
                    required.add(propName);
                }
            }
        }

        schema.set("properties", properties);
        if (!required.isEmpty()) {
            com.fasterxml.jackson.databind.node.ArrayNode reqArray = m.createArrayNode();
            required.forEach(reqArray::add);
            schema.set("required", reqArray);
        }

        return new ToolDefinition(name, description, schema);
    }
}
