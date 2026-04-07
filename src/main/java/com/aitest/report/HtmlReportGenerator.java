package com.aitest.report;

import com.aitest.config.TestConfig;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import freemarker.template.TemplateExceptionHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Generates a self-contained HTML test report using FreeMarker templates.
 */
public class HtmlReportGenerator {

    private static final Logger log = LoggerFactory.getLogger(HtmlReportGenerator.class);
    private static final DateTimeFormatter TIMESTAMP_FMT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss").withZone(ZoneId.systemDefault());
    private static final DateTimeFormatter DISPLAY_FMT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault());

    private final TestConfig config;
    private final Configuration freemarker;

    public HtmlReportGenerator(TestConfig config) {
        this.config = config;
        this.freemarker = new Configuration(Configuration.VERSION_2_3_32);
        this.freemarker.setClassLoaderForTemplateLoading(
            HtmlReportGenerator.class.getClassLoader(), "templates");
        this.freemarker.setDefaultEncoding("UTF-8");
        this.freemarker.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
    }

    public String generate(List<ScenarioReport> reports) {
        try {
            Path outDir = Paths.get(config.getReportOutputDir());
            Files.createDirectories(outDir);

            String timestamp = TIMESTAMP_FMT.format(Instant.now());
            String filename = "test-report-" + timestamp + ".html";
            Path reportPath = outDir.resolve(filename);

            Map<String, Object> model = buildModel(reports);

            Template template = freemarker.getTemplate("report.ftl");
            try (Writer writer = new BufferedWriter(
                    new OutputStreamWriter(new FileOutputStream(reportPath.toFile()), StandardCharsets.UTF_8))) {
                template.process(model, writer);
            }

            // Copy as latest.html for easy CI access
            Path latestPath = outDir.resolve("latest.html");
            Files.copy(reportPath, latestPath, StandardCopyOption.REPLACE_EXISTING);

            log.info("HTML report generated: {}", reportPath.toAbsolutePath());
            log.info("Latest report: {}", latestPath.toAbsolutePath());
            return reportPath.toAbsolutePath().toString();

        } catch (IOException | TemplateException e) {
            log.error("Failed to generate HTML report: {}", e.getMessage(), e);
            return null;
        }
    }

    private Map<String, Object> buildModel(List<ScenarioReport> reports) {
        long totalPassed = reports.stream().filter(ScenarioReport::isPassed).count();
        long totalFailed = reports.size() - totalPassed;
        long totalDurationMs = reports.stream().mapToLong(ScenarioReport::getDurationMs).sum();
        int totalInputTokens = reports.stream().mapToInt(ScenarioReport::getTotalInputTokens).sum();
        int totalOutputTokens = reports.stream().mapToInt(ScenarioReport::getTotalOutputTokens).sum();

        Map<String, Object> model = new HashMap<>();
        model.put("reports", reports);
        model.put("totalScenarios", reports.size());
        model.put("totalPassed", totalPassed);
        model.put("totalFailed", totalFailed);
        model.put("totalDurationMs", totalDurationMs);
        model.put("totalInputTokens", totalInputTokens);
        model.put("totalOutputTokens", totalOutputTokens);
        model.put("generatedAt", DISPLAY_FMT.format(Instant.now()));
        model.put("displayFmt", DISPLAY_FMT);
        return model;
    }
}
