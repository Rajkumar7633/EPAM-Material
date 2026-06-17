package com.Agent.springAgentic.workflow;

import com.Agent.springAgentic.client.CodeReviewClient;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class EvaluatorOptimizerWorkflow {

    private final CodeReviewClient reviewClient;

    public EvaluatorOptimizerWorkflow(CodeReviewClient reviewClient) {
        this.reviewClient = reviewClient;
    }

    public Map<String, String> review(String pr) {

        Map<String, String> suggestions = new HashMap<>();
        String evaluation = "";
        int maxIterations = 5; // Prevent infinite loop
        int iteration = 0;

        while (iteration < maxIterations) {
            String suggestionsResponse = reviewClient.call(
                    "Review PR: " + pr +
                            "\nPrevious suggestions: " + suggestions +
                            "\nEvaluation: " + evaluation +
                            "\nReturn suggestions as key-value pairs in format: key1:value1,key2:value2");

            // Parse the response into a map
            suggestions = parseSuggestions(suggestionsResponse);

            String evalResponse = reviewClient.call(
                    "Evaluate suggestions: " + suggestions + "\nReturn PASS or FAIL with reason");

            if (evalResponse.toUpperCase().contains("PASS")) {
                return suggestions;
            }
            evaluation = evalResponse;
            iteration++;
        }
        return suggestions; // Return suggestions even if max iterations reached
    }

    private Map<String, String> parseSuggestions(String response) {
        Map<String, String> result = new HashMap<>();
        if (response == null || response.trim().isEmpty()) {
            return result;
        }

        String[] pairs = response.split(",");
        for (String pair : pairs) {
            String[] keyValue = pair.split(":", 2);
            if (keyValue.length == 2) {
                result.put(keyValue[0].trim(), keyValue[1].trim());
            }
        }
        return result;
    }
}
