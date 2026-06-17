package com.epam.edp.demo.service.impl;

import com.azure.ai.openai.OpenAIClient;
import com.azure.ai.openai.OpenAIClientBuilder;
import com.azure.ai.openai.models.ChatCompletions;
import com.azure.ai.openai.models.ChatCompletionsFunctionToolCall;
import com.azure.ai.openai.models.ChatCompletionsFunctionToolDefinition;
import com.azure.ai.openai.models.ChatCompletionsFunctionToolDefinitionFunction;
import com.azure.ai.openai.models.ChatCompletionsFunctionToolSelection;
import com.azure.ai.openai.models.ChatCompletionsNamedFunctionToolSelection;
import com.azure.ai.openai.models.ChatCompletionsOptions;
import com.azure.ai.openai.models.ChatCompletionsToolDefinition;
import com.azure.ai.openai.models.ChatCompletionsToolSelection;
import com.azure.ai.openai.models.ChatRequestMessage;
import com.azure.ai.openai.models.ChatRequestSystemMessage;
import com.azure.ai.openai.models.ChatRequestUserMessage;
import com.azure.core.credential.AzureKeyCredential;
import com.azure.core.util.BinaryData;
import com.epam.edp.demo.config.AIAnalysisConfig;
import com.epam.edp.demo.dto.admin.ReportAnalysisRequest;
import com.epam.edp.demo.dto.admin.ReportAnalysisResponse;
import com.epam.edp.demo.service.AIReportAnalysisService;
import com.epam.edp.demo.util.PiiMaskingUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class AIReportAnalysisServiceImpl implements AIReportAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(AIReportAnalysisServiceImpl.class);

    private static final String FUNCTION_NAME = "submit_analysis";
    private static final String FIELD_SUMMARY = "summary";
    private static final String FIELD_KEY_TRENDS = "keyTrends";
    private static final String FIELD_ANOMALIES = "anomalies";
    private static final String FIELD_ACTIONABLE_INSIGHTS = "actionableInsights";
    private static final String AGENT_ROWS_KEY = "agentRows";
    private static final String TOUR_ROWS_KEY = "tourRows";

    private static final String MSG_SERVICE_DISABLED = "AI analysis service is not available or disabled";
    private static final String MSG_EMPTY_DATA = "No report data provided for analysis";
    private static final String MSG_SERVICE_UNAVAILABLE_PREFIX = "AI analysis temporarily unavailable: ";

    private static final String SYSTEM_PROMPT = """
            You are a business intelligence analyst for a travel agency. \
            Analyze the provided staff and business activity report data and identify key insights.

            Focus on:
            - Booking volumes and period-over-period changes
            - Revenue performance and trends
            - Agent or tour performance relative to each other
            - Customer satisfaction ratings and anomalies
            - Any data points that warrant management attention

            Be concise, specific, and data-driven. Use the delta percentages provided in the data.""";

    private static final String ANALYSIS_SCHEMA = """
            {
              "type": "object",
              "properties": {
                "summary": {
                  "type": "string",
                  "description": "High-level narrative summary of the report data (2-4 sentences)."
                },
                "keyTrends": {
                  "type": "array",
                  "items": { "type": "string" },
                  "description": "Key trends identified in the data."
                },
                "anomalies": {
                  "type": "array",
                  "items": { "type": "string" },
                  "description": "Anomalies, outliers or potential issues found."
                },
                "actionableInsights": {
                  "type": "array",
                  "items": { "type": "string" },
                  "description": "Specific, actionable recommendations for management."
                }
              },
              "required": ["summary", "keyTrends", "anomalies", "actionableInsights"]
            }""";

    private final AIAnalysisConfig config;
    private final ObjectMapper objectMapper;
    private OpenAIClient client;

    public AIReportAnalysisServiceImpl(AIAnalysisConfig config) {
        this.config = config;
        this.objectMapper = new ObjectMapper();
        initializeClient();
    }

    private void initializeClient() {
        if (!config.isEnabled()) {
            log.info("AI Report Analysis is disabled");
            return;
        }
        if (config.getApiKey() == null || config.getApiKey().isBlank()) {
            log.warn("AI Report Analysis API key is not configured. Feature will be disabled.");
            return;
        }
        try {
            this.client = new OpenAIClientBuilder()
                    .endpoint(config.getEndpoint())
                    .credential(new AzureKeyCredential(config.getApiKey()))
                    .buildClient();
            log.info("AI Report Analysis Service initialized with endpoint: {}", config.getEndpoint());
        } catch (Exception e) {
            log.error("Failed to initialize AI Report Analysis client: {}", e.getMessage(), e);
        }
    }

    @Override
    public ReportAnalysisResponse analyzeReport(ReportAnalysisRequest request, Map<String, Object> reportData) {
        if (!isServiceAvailable()) {
            return buildErrorResponse(MSG_SERVICE_DISABLED);
        }
        if (isReportDataEmpty(reportData)) {
            return buildErrorResponse(MSG_EMPTY_DATA);
        }
        try {
            String maskedJson = serializeMaskedData(reportData);
            String analysisJson = callLlm(maskedJson, request.getReportType());
            return parseAnalysisResult(analysisJson);
        } catch (Exception e) {
            log.error("Error during AI report analysis: {}", e.getMessage(), e);
            return buildErrorResponse(MSG_SERVICE_UNAVAILABLE_PREFIX + e.getMessage());
        }
    }

    private boolean isServiceAvailable() {
        return config.isEnabled() && client != null;
    }

    private boolean isReportDataEmpty(Map<String, Object> reportData) {
        if (reportData == null || reportData.isEmpty()) {
            return true;
        }
        Object agentRows = reportData.get(AGENT_ROWS_KEY);
        Object tourRows = reportData.get(TOUR_ROWS_KEY);
        boolean agentEmpty = !(agentRows instanceof List) || ((List<?>) agentRows).isEmpty();
        boolean tourEmpty = !(tourRows instanceof List) || ((List<?>) tourRows).isEmpty();
        return agentEmpty && tourEmpty;
    }

    private String serializeMaskedData(Map<String, Object> reportData) throws com.fasterxml.jackson.core.JsonProcessingException {
        Map<String, Object> masked = PiiMaskingUtil.maskReportData(reportData);
        return objectMapper.writeValueAsString(masked);
    }

    private String callLlm(String reportJson, String reportType) {
        ChatCompletionsFunctionToolDefinitionFunction functionSpec =
                new ChatCompletionsFunctionToolDefinitionFunction(FUNCTION_NAME)
                        .setDescription("Submit the business analysis result based on the report data.")
                        .setParameters(BinaryData.fromString(ANALYSIS_SCHEMA));

        ChatCompletionsToolDefinition toolDefinition =
                new ChatCompletionsFunctionToolDefinition(functionSpec);

        ChatCompletionsToolSelection toolChoice = new ChatCompletionsToolSelection(
                new ChatCompletionsNamedFunctionToolSelection(
                        new ChatCompletionsFunctionToolSelection(FUNCTION_NAME)
                )
        );

        String userMessage = "Report type: " + reportType + "\n\nReport data (JSON):\n" + reportJson;

        List<ChatRequestMessage> messages = new ArrayList<>();
        messages.add(new ChatRequestSystemMessage(SYSTEM_PROMPT));
        messages.add(new ChatRequestUserMessage(userMessage));

        ChatCompletionsOptions options = new ChatCompletionsOptions(messages)
                .setTools(List.of(toolDefinition))
                .setToolChoice(toolChoice)
                .setTemperature(0.2);

        ChatCompletions chatCompletions = client.getChatCompletions(config.getModel(), options);

        ChatCompletionsFunctionToolCall toolCall = (ChatCompletionsFunctionToolCall) chatCompletions
                .getChoices().get(0)
                .getMessage()
                .getToolCalls()
                .get(0);

        return toolCall.getFunction().getArguments();
    }

    private ReportAnalysisResponse parseAnalysisResult(String json) throws com.fasterxml.jackson.core.JsonProcessingException {
        JsonNode node = objectMapper.readTree(json);
        String summary = node.path(FIELD_SUMMARY).asText("");
        List<String> keyTrends = parseStringArray(node.path(FIELD_KEY_TRENDS));
        List<String> anomalies = parseStringArray(node.path(FIELD_ANOMALIES));
        List<String> actionableInsights = parseStringArray(node.path(FIELD_ACTIONABLE_INSIGHTS));
        return ReportAnalysisResponse.success(summary, keyTrends, anomalies, actionableInsights);
    }

    private List<String> parseStringArray(JsonNode arrayNode) {
        List<String> result = new ArrayList<>();
        if (arrayNode.isArray()) {
            arrayNode.forEach(item -> result.add(item.asText("")));
        }
        return result;
    }

    private ReportAnalysisResponse buildErrorResponse(String message) {
        log.warn("AI report analysis failed: {}", message);
        return ReportAnalysisResponse.error(message);
    }
}
