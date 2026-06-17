package com.codeval.service;

import com.codeval.dto.SubmissionResultDTO;
import com.codeval.dto.TestCaseResultDTO;
import com.codeval.entity.Submission;
import com.codeval.entity.TestCase;
import com.codeval.repository.TestCaseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

@Service
@RequiredArgsConstructor
public class ExecutionService {
    private final TestCaseRepository testCaseRepository;
    private static final int TIMEOUT_SECONDS = 5;
    private static final String TEMP_DIR = System.getProperty("java.io.tmpdir");

    public SubmissionResultDTO executeCode(Submission submission, String code) {
        List<TestCase> testCases = testCaseRepository.findByQuestionId(submission.getQuestionId());
        
        List<TestCaseResultDTO> results = new ArrayList<>();
        int passedCount = 0;
        int visiblePassed = 0;
        int visibleTotal = 0;
        int hiddenPassed = 0;
        int hiddenTotal = 0;

        for (TestCase testCase : testCases) {
            TestCaseResultDTO result = executeTestCase(code, testCase);
            results.add(result);

            if ("PASSED".equals(result.getStatus())) {
                passedCount++;
            }

            if (Boolean.TRUE.equals(testCase.getIsVisible())) {
                visibleTotal++;
                if ("PASSED".equals(result.getStatus())) {
                    visiblePassed++;
                }
            } else {
                hiddenTotal++;
                if ("PASSED".equals(result.getStatus())) {
                    hiddenPassed++;
                }
            }
        }

        int percentage = testCases.isEmpty() ? 0 : (passedCount * 100) / testCases.size();

        return SubmissionResultDTO.builder()
            .submissionId(submission.getId())
            .totalTestCases(testCases.size())
            .passedTestCases(passedCount)
            .percentage(java.math.BigDecimal.valueOf(percentage))
            .score(passedCount)
            .passedVisibleCases(visiblePassed)
            .passedHiddenCases(hiddenPassed)
            .totalVisibleCases(visibleTotal)
            .totalHiddenCases(hiddenTotal)
            .testCaseResults(results)
            .build();
    }

    private TestCaseResultDTO executeTestCase(String code, TestCase testCase) {
        try {
            if ("JAVA".equalsIgnoreCase("JAVA")) {
                return executeJavaCode(code, testCase);
            }
            return TestCaseResultDTO.builder()
                .testCaseId(testCase.getId())
                .status("ERROR")
                .errorMessage("Unsupported language")
                .isVisible(testCase.getIsVisible())
                .build();
        } catch (Exception e) {
            return TestCaseResultDTO.builder()
                .testCaseId(testCase.getId())
                .status("ERROR")
                .errorMessage(e.getMessage())
                .isVisible(testCase.getIsVisible())
                .build();
        }
    }

    private TestCaseResultDTO executeJavaCode(String code, TestCase testCase) throws Exception {
        String className = "Solution";
        String tempDirPath = Files.createTempDirectory("java_execution_").toString();

        try {
            // Write Java file
            Path javaFile = Paths.get(tempDirPath, className + ".java");
            Files.write(javaFile, code.getBytes(StandardCharsets.UTF_8));

            // Compile
            ProcessBuilder compileBuilder = new ProcessBuilder(
                "javac",
                javaFile.toString()
            );
            compileBuilder.directory(new File(tempDirPath));
            Process compileProcess = compileBuilder.start();

            if (!compileProcess.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                compileProcess.destroyForcibly();
                return TestCaseResultDTO.builder()
                    .testCaseId(testCase.getId())
                    .status("TIMEOUT")
                    .errorMessage("Compilation timeout")
                    .isVisible(testCase.getIsVisible())
                    .build();
            }

            if (compileProcess.exitValue() != 0) {
                String error = new String(compileProcess.getErrorStream().readAllBytes());
                return TestCaseResultDTO.builder()
                    .testCaseId(testCase.getId())
                    .status("ERROR")
                    .errorMessage("Compilation failed: " + error)
                    .isVisible(testCase.getIsVisible())
                    .build();
            }

            // Execute
            ProcessBuilder runBuilder = new ProcessBuilder(
                "java",
                "-cp",
                tempDirPath,
                className
            );
            runBuilder.directory(new File(tempDirPath));

            Process runProcess = runBuilder.start();
            
            // Provide input
            OutputStream stdin = runProcess.getOutputStream();
            stdin.write((testCase.getInput() + "\n").getBytes(StandardCharsets.UTF_8));
            stdin.close();

            // Capture output with timeout
            long startTime = System.currentTimeMillis();
            boolean completed = runProcess.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            long executionTime = System.currentTimeMillis() - startTime;

            if (!completed) {
                runProcess.destroyForcibly();
                return TestCaseResultDTO.builder()
                    .testCaseId(testCase.getId())
                    .status("TIMEOUT")
                    .errorMessage("Execution timeout exceeded")
                    .executionTimeMs((int) executionTime)
                    .isVisible(testCase.getIsVisible())
                    .build();
            }

            String actualOutput = new String(runProcess.getInputStream().readAllBytes()).trim();
            String expectedOutput = testCase.getExpectedOutput().trim();

            boolean passed = actualOutput.equals(expectedOutput);

            return TestCaseResultDTO.builder()
                .testCaseId(testCase.getId())
                .status(passed ? "PASSED" : "FAILED")
                .actualOutput(actualOutput)
                .executionTimeMs((int) executionTime)
                .isVisible(testCase.getIsVisible())
                .build();

        } finally {
            // Cleanup
            try {
                Files.walk(Paths.get(tempDirPath))
                    .sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            Files.delete(path);
                        } catch (IOException e) {
                            // Ignore
                        }
                    });
            } catch (IOException e) {
                // Ignore
            }
        }
    }
}
