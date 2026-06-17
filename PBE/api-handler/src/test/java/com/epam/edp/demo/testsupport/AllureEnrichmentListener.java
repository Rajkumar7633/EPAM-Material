package com.epam.edp.demo.testsupport;

import io.qameta.allure.Allure;
import io.qameta.allure.model.Label;
import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.engine.support.descriptor.MethodSource;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.TestPlan;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Runs after Allure's JUnit Platform listener and adds execution steps, parameters,
 * labels, and attachments to each test so the Execution tab is populated.
 */
public class AllureEnrichmentListener implements TestExecutionListener {

    private static final AtomicBoolean METADATA_WRITTEN = new AtomicBoolean(false);
    private final Map<String, Long> startNanos = new ConcurrentHashMap<>();

    @Override
    public void testPlanExecutionStarted(TestPlan testPlan) {
        writeAllureMetadataOnce();
    }

    @Override
    public void executionStarted(TestIdentifier testIdentifier) {
        if (!testIdentifier.isTest()) {
            return;
        }

        testIdentifier.getSource().ifPresent(source -> {
            if (!(source instanceof MethodSource methodSource)) {
                return;
            }

            String className = methodSource.getClassName();
            String methodName = methodSource.getMethodName();
            String feature = resolveFeature(className);
            String story = simpleClassName(className);
            String readableName = humanReadableName(methodName);

            decorateTestCase(className, methodName, readableName, feature, story);

            startNanos.put(testIdentifier.getUniqueId(), System.nanoTime());

            Allure.step("1. Arrange — prepare test context", () -> {
                Allure.parameter("Test class", className);
                Allure.parameter("Test method", methodName);
                Allure.parameter("Layer", feature);
                Allure.parameter("Started at", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            });
        });
    }

    @Override
    public void executionFinished(TestIdentifier testIdentifier, TestExecutionResult testExecutionResult) {
        if (!testIdentifier.isTest()) {
            return;
        }

        Long started = startNanos.remove(testIdentifier.getUniqueId());
        long durationMs = started == null ? 0L : (System.nanoTime() - started) / 1_000_000L;
        boolean passed = testExecutionResult.getStatus() == TestExecutionResult.Status.SUCCESSFUL;
        String result = passed ? "PASSED" : testExecutionResult.getStatus().name();

        testIdentifier.getSource().ifPresent(source -> {
            if (!(source instanceof MethodSource methodSource)) {
                return;
            }
            String readableName = humanReadableName(methodSource.getMethodName());

            Allure.step("2. Act & Assert — " + readableName, () -> {
                Allure.parameter("Duration (ms)", String.valueOf(durationMs));
                Allure.parameter("Result", result);
            });

            if (passed) {
                Allure.addAttachment(
                        "Execution summary",
                        "text/plain",
                        "Test completed successfully in " + durationMs + " ms.");
            } else {
                testExecutionResult.getThrowable().ifPresent(throwable ->
                        Allure.addAttachment("Failure details", "text/plain", formatThrowable(throwable)));
            }
        });
    }

    private static void decorateTestCase(
            String className, String methodName, String readableName, String feature, String story) {
        Allure.getLifecycle().updateTestCase(testCase -> {
            testCase.setName(readableName);
            testCase.setFullName(className + "." + methodName);
            testCase.setDescriptionHtml(buildDescription(className, methodName, readableName, feature));

            List<Label> labels = new ArrayList<>(testCase.getLabels());
            addLabel(labels, "parentSuite", "api-handler");
            addLabel(labels, "suite", story);
            addLabel(labels, "feature", feature);
            addLabel(labels, "story", story);
            addLabel(labels, "package", packageName(className));
            addLabel(labels, "testClass", story);
            addLabel(labels, "testMethod", methodName);
            addLabel(labels, "framework", "JUnit 5");
            addLabel(labels, "language", "Java");
            testCase.setLabels(labels);
        });
    }

    private static void writeAllureMetadataOnce() {
        if (!METADATA_WRITTEN.compareAndSet(false, true)) {
            return;
        }
        Path resultsDir = Paths.get("target", "allure-results");
        try {
            Files.createDirectories(resultsDir);
            writeEnvironment(resultsDir.resolve("environment.properties"));
            writeCategories(resultsDir.resolve("categories.json"));
        } catch (IOException ignored) {
            // Report generation still works without metadata files.
        }
    }

    private static void writeEnvironment(Path file) throws IOException {
        String content = """
                Project=Travel Agency API Handler
                Module=api-handler
                Framework=Spring Boot 3.2.5
                Test.Framework=JUnit 5 + Mockito
                API.Base.URL=%s
                Java.Version=%s
                OS=%s
                Build.Tool=Maven
                Report.Generated=%s
                """.formatted(
                AllureApiResultHandler.resolveBaseUrl(),
                System.getProperty("java.version"),
                System.getProperty("os.name") + " " + System.getProperty("os.version"),
                LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        Files.writeString(file, content, StandardCharsets.UTF_8);
    }

    private static void writeCategories(Path file) throws IOException {
        String json = """
                [
                  {
                    "name": "Product defects",
                    "matchedStatuses": ["failed"],
                    "messageRegex": ".*AssertionError.*"
                  },
                  {
                    "name": "Test defects",
                    "matchedStatuses": ["broken"],
                    "messageRegex": ".*"
                  },
                  {
                    "name": "Ignored tests",
                    "matchedStatuses": ["skipped"]
                  }
                ]
                """;
        Files.writeString(file, json, StandardCharsets.UTF_8);
    }

    private static String resolveFeature(String className) {
        if (className.contains(".controller.")) {
            return "API Controllers";
        }
        if (className.contains(".service.impl.")) {
            return "Service Implementations";
        }
        if (className.contains(".service.")) {
            return "Business Services";
        }
        if (className.contains(".repository.")) {
            return "Data Repository";
        }
        if (className.contains(".security.")) {
            return "Security";
        }
        if (className.contains(".mapper.")) {
            return "DTO Mappers";
        }
        if (className.contains(".config.")) {
            return "Configuration";
        }
        if (className.contains(".scheduler.")) {
            return "Schedulers";
        }
        if (className.contains(".domain.")) {
            return "Domain Model";
        }
        if (className.contains(".dto.")) {
            return "DTOs";
        }
        if (className.contains(".exception.")) {
            return "Exception Handling";
        }
        if (className.contains(".openapi.")) {
            return "OpenAPI";
        }
        return "General";
    }

    private static String buildDescription(
            String className, String methodName, String readableName, String feature) {
        return """
                <p><strong>Test:</strong> %s</p>
                <p><strong>Class:</strong> %s</p>
                <p><strong>Method:</strong> %s</p>
                <p><strong>Layer:</strong> %s</p>
                <p><strong>Purpose:</strong> Validates %s behaviour in the %s layer.</p>
                """.formatted(readableName, className, methodName, feature, readableName, feature);
    }

    private static String humanReadableName(String methodName) {
        String[] parts = methodName.split("_");
        StringBuilder readable = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }
            if (!readable.isEmpty()) {
                readable.append(' ');
            }
            readable.append(Character.toUpperCase(part.charAt(0)));
            if (part.length() > 1) {
                readable.append(part.substring(1));
            }
        }
        return readable.toString();
    }

    private static String simpleClassName(String className) {
        int dot = className.lastIndexOf('.');
        return dot >= 0 ? className.substring(dot + 1) : className;
    }

    private static String packageName(String className) {
        int dot = className.lastIndexOf('.');
        return dot >= 0 ? className.substring(0, dot) : "";
    }

    private static void addLabel(List<Label> labels, String name, String value) {
        Label label = new Label();
        label.setName(name);
        label.setValue(value);
        labels.add(label);
    }

    private static String formatThrowable(Throwable throwable) {
        StringWriter writer = new StringWriter();
        throwable.printStackTrace(new PrintWriter(writer));
        return writer.toString();
    }
}
