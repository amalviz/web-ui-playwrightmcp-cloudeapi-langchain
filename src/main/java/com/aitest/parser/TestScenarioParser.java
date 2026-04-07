package com.aitest.parser;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

/**
 * Parses plain-English test scenario .txt files into TestScenario objects.
 *
 * File format:
 *   # This is a comment
 *   @scenario: Scenario name here
 *   @url: https://example.com
 *   @tags: smoke, regression
 *
 *   Navigate to the login page
 *   Enter "user@example.com" in the email field
 *   Click the Sign In button
 *   Assert that "Welcome" is visible on the page
 */
public class TestScenarioParser {

    private static final Logger log = LoggerFactory.getLogger(TestScenarioParser.class);

    public static List<TestScenario> parseDirectory(Path dir) {
        List<TestScenario> all = new ArrayList<>();
        try (Stream<Path> files = Files.walk(dir)) {
            files.filter(p -> p.toString().endsWith(".txt"))
                 .sorted()
                 .forEach(file -> all.addAll(parseFile(file)));
        } catch (IOException e) {
            throw new TestParseException("Failed to read test scenarios directory: " + dir, e);
        }
        log.info("Loaded {} scenarios from {}", all.size(), dir);
        return all;
    }

    public static List<TestScenario> parseFile(Path file) {
        List<TestScenario> scenarios = new ArrayList<>();

        String scenarioName = null;
        String url = "";
        List<String> tags = new ArrayList<>();
        List<String> steps = new ArrayList<>();

        try {
            List<String> lines = Files.readAllLines(file);
            for (String rawLine : lines) {
                String line = rawLine.strip();

                // Skip comments and blank lines
                if (line.isEmpty() || line.startsWith("#")) continue;

                if (line.startsWith("@scenario:")) {
                    // Save the previous scenario if one was being built
                    if (scenarioName != null && !steps.isEmpty()) {
                        scenarios.add(new TestScenario(scenarioName, url, tags, steps, file.toString()));
                    }
                    // Start a new scenario
                    scenarioName = line.substring("@scenario:".length()).strip();
                    url = "";
                    tags = new ArrayList<>();
                    steps = new ArrayList<>();

                } else if (line.startsWith("@url:")) {
                    url = line.substring("@url:".length()).strip();

                } else if (line.startsWith("@tags:")) {
                    String tagStr = line.substring("@tags:".length()).strip();
                    tags = Arrays.stream(tagStr.split(","))
                                 .map(String::strip)
                                 .filter(t -> !t.isEmpty())
                                 .toList();

                } else if (scenarioName != null) {
                    // Any non-directive, non-comment line is a test step
                    steps.add(line);
                } else {
                    log.warn("Ignoring line before @scenario directive in {}: {}", file.getFileName(), line);
                }
            }

            // Save the last scenario
            if (scenarioName != null && !steps.isEmpty()) {
                scenarios.add(new TestScenario(scenarioName, url, tags, steps, file.toString()));
            }

        } catch (IOException e) {
            throw new TestParseException("Failed to read test file: " + file, e);
        }

        log.info("Parsed {} scenario(s) from {}", scenarios.size(), file.getFileName());
        return scenarios;
    }

    public static class TestParseException extends RuntimeException {
        public TestParseException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
