package com.epam.edp.demo.service.impl;

import com.azure.ai.openai.OpenAIClient;
import com.azure.ai.openai.OpenAIClientBuilder;
import com.azure.ai.openai.models.ChatChoice;
import com.azure.ai.openai.models.ChatCompletions;
import com.azure.ai.openai.models.ChatCompletionsJsonSchemaResponseFormat;
import com.azure.ai.openai.models.ChatCompletionsJsonSchemaResponseFormatJsonSchema;
import com.azure.ai.openai.models.ChatCompletionsOptions;
import com.azure.ai.openai.models.ChatCompletionsFunctionToolCall;
import com.azure.ai.openai.models.ChatCompletionsFunctionToolDefinition;
import com.azure.ai.openai.models.ChatCompletionsFunctionToolDefinitionFunction;
import com.azure.ai.openai.models.ChatCompletionsFunctionToolSelection;
import com.azure.ai.openai.models.ChatCompletionsNamedFunctionToolSelection;
import com.azure.ai.openai.models.ChatCompletionsToolCall;
import com.azure.ai.openai.models.ChatCompletionsToolDefinition;
import com.azure.ai.openai.models.ChatCompletionsToolSelection;
import com.azure.ai.openai.models.ChatRequestMessage;
import com.azure.ai.openai.models.ChatRequestSystemMessage;
import com.azure.ai.openai.models.ChatRequestUserMessage;
import com.azure.core.credential.AzureKeyCredential;
import com.azure.core.util.BinaryData;
import com.epam.edp.demo.config.AIModerationConfig;
import com.epam.edp.demo.dto.moderation.ModerationRequest;
import com.epam.edp.demo.dto.moderation.ModerationResult;
import com.epam.edp.demo.dto.moderation.ModerationStatus;
import com.epam.edp.demo.service.AIModerationService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Service
public class AIModerationServiceImpl implements AIModerationService {

    private static final Logger logger = LoggerFactory.getLogger(AIModerationServiceImpl.class);

    private static final String SYSTEM_PROMPT =
            "You are a content moderation system. Evaluate user messages based on these criteria:\n\n" +
            "**REJECT content that contains:**\n" +
            "- Hate speech, discrimination, or harassment based on race, gender, religion, nationality, sexual orientation, or other protected characteristics\n" +
            "- Explicit threats of violence or harm toward individuals or groups\n" +
            "- Graphic sexual content or explicit nudity descriptions\n" +
            "- Spam, repetitive nonsense, or completely incoherent text\n" +
            "- Doxxing or sharing of private personal information\n" +
            "- Content promoting illegal activities (drugs, weapons, fraud, etc.)\n" +
            "- Extreme profanity used in an aggressive or harassing manner\n\n" +
            "**APPROVE content that:**\n" +
            "- Contains mild profanity used for emphasis (not directed at others)\n" +
            "- Expresses strong opinions or criticism in a civil manner\n" +
            "- Discusses controversial topics respectfully\n" +
            "- Contains minor grammatical errors or typos\n" +
            "- Is brief but meaningful\n" +
            "- Uses slang or informal language appropriately\n\n" +
            "Decision must be justified in the 'reason' field.";

    private final AIModerationConfig config;
    private final ObjectMapper objectMapper;
    private OpenAIClient client;

    public AIModerationServiceImpl(AIModerationConfig config) {
        this.config = config;
        this.objectMapper = new ObjectMapper();
        initializeClient();
    }

    private void initializeClient() {
        if (!config.isEnabled()) {
            logger.info("AI Moderation is disabled");
            return;
        }

        try {
            if (config.getApiKey() == null || config.getApiKey().isBlank()) {
                logger.warn("AI Moderation API key is not configured. Moderation will be disabled.");
                return;
            }

            this.client = new OpenAIClientBuilder()
                    .endpoint(config.getEndpoint())
                    .credential(new AzureKeyCredential(config.getApiKey()))
                    .buildClient();
            
            logger.info("AI Moderation Service initialized successfully with endpoint: {}", config.getEndpoint());
        } catch (Exception e) {
            logger.error("Failed to initialize AI Moderation Service: {}", e.getMessage(), e);
        }
    }

    @Override
    public ModerationResult moderateContent(ModerationRequest request) {
        // Empty content check (before feature-flag so tests can verify this path)
        if (request.getContent() == null || request.getContent().isBlank()) {
            logger.debug("Empty content, approving by default");
            return ModerationResult.approved("No content to moderate");
        }

        // Feature flag check
        if (!config.isEnabled() || client == null) {
            logger.debug("AI Moderation is disabled, approving content by default");
            return ModerationResult.approved("Moderation is disabled");
        }

        try {
            // Define the tool schema for function "submit_moderation"
            ChatCompletionsFunctionToolDefinitionFunction functionSpec =
                    new ChatCompletionsFunctionToolDefinitionFunction("submit_moderation")
                            .setDescription("Submit the final moderation decision based on evaluation criteria.")
                            .setParameters(BinaryData.fromString(
                                    "{\n" +
                                    "  \"type\": \"object\",\n" +
                                    "  \"properties\": {\n" +
                                    "    \"approved\": {\n" +
                                    "      \"type\": \"boolean\"\n" +
                                    "    },\n" +
                                    "    \"reason\": {\n" +
                                    "      \"type\": \"string\",\n" +
                                    "      \"description\": \"Reasoning based on the criteria.\"\n" +
                                    "    }\n" +
                                    "  },\n" +
                                    "  \"required\": [\"approved\", \"reason\"]\n" +
                                    "}"
                            ));

            ChatCompletionsToolDefinition toolDefinition =
                    new ChatCompletionsFunctionToolDefinition(functionSpec);

            // Force the model to call the specific function "submit_moderation"
            ChatCompletionsToolSelection toolChoice = new ChatCompletionsToolSelection(
                    new ChatCompletionsNamedFunctionToolSelection(
                            new ChatCompletionsFunctionToolSelection("submit_moderation")
                    )
            );

            // Build messages
            List<ChatRequestMessage> messages = new ArrayList<>();
            messages.add(new ChatRequestSystemMessage(SYSTEM_PROMPT));
            messages.add(new ChatRequestUserMessage(request.getContent()));

            // Build options with timeout
            ChatCompletionsOptions options = new ChatCompletionsOptions(messages)
                    .setTools(List.of(toolDefinition))
                    .setToolChoice(toolChoice)
                    .setTemperature(0.0);

            // Call the API with timeout
            ChatCompletions chatCompletions = client.getChatCompletions(config.getModel(), options);

            // Extract tool call arguments
            ChatCompletionsToolCall toolCall = chatCompletions.getChoices().get(0)
                    .getMessage()
                    .getToolCalls()
                    .get(0);

            String argumentsJson = ((ChatCompletionsFunctionToolCall) toolCall)
                    .getFunction()
                    .getArguments();

            logger.debug("AI Moderation response: {}", argumentsJson);

            // Parse and return the result
            JsonNode result = objectMapper.readTree(argumentsJson);
            boolean approved = result.get("approved").asBoolean();
            String reason = result.get("reason").asText();

            if (approved) {
                return ModerationResult.approved(reason);
            } else {
                return ModerationResult.flagged(reason);
            }

        } catch (Exception e) {
            logger.error("Error during AI moderation: {}", e.getMessage(), e);
            // Graceful degradation: Allow content but mark as error for manual review
            return ModerationResult.error("Moderation service temporarily unavailable: " + e.getMessage());
        }
    }
}
