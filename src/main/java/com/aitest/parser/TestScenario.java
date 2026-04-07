package com.aitest.parser;

import java.util.List;

/**
 * Represents a single test scenario parsed from a plain-English .txt file.
 */
public class TestScenario {

    private final String name;
    private final String url;
    private final List<String> tags;
    private final List<String> steps;
    private final String sourceFile;

    public TestScenario(String name, String url, List<String> tags, List<String> steps, String sourceFile) {
        this.name = name;
        this.url = url;
        this.tags = List.copyOf(tags);
        this.steps = List.copyOf(steps);
        this.sourceFile = sourceFile;
    }

    public String getName() { return name; }
    public String getUrl() { return url; }
    public List<String> getTags() { return tags; }
    public List<String> getSteps() { return steps; }
    public String getSourceFile() { return sourceFile; }

    @Override
    public String toString() {
        return "TestScenario{name='" + name + "', url='" + url + "', steps=" + steps.size() + "}";
    }
}
