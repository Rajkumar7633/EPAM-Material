# AI-Powered Feedback Moderation

## Overview
This feature implements automated feedback moderation using EPAM DIAL API (Azure OpenAI) to detect and flag inappropriate or harmful content before publication.

## Features
- **Automatic Content Moderation**: All customer feedback is automatically analyzed by AI before publication
- **Responsible AI**: Uses well-defined criteria to ensure fair and transparent moderation
- **Graceful Error Handling**: Service failures never block users from submitting feedback
- **Transparency**: Users are informed when their content is flagged with specific reasons
- **Manual Review**: Flagged content is available for admin review

## How It Works

### Submission Flow
1. User submits feedback through the booking feedback endpoint
2. Feedback content is sent to AI moderation service
3. AI evaluates the content based on predefined criteria
4. Based on the result:
   - **Approved**: Content is published immediately (status: "Published")
   - **Flagged**: Content is held for review (status: "Pending") and user is notified
   - **Error**: Content is accepted but flagged for manual review to preserve user experience

### Moderation Criteria

**Content is REJECTED if it contains:**
- Hate speech, discrimination, or harassment
- Explicit threats of violence or harm
- Graphic sexual content or explicit nudity descriptions
- Spam, repetitive nonsense, or incoherent text
- Doxxing or sharing of private personal information
- Content promoting illegal activities
- Extreme profanity used in an aggressive or harassing manner

**Content is APPROVED if it:**
- Contains mild profanity used for emphasis (not directed at others)
- Expresses strong opinions or criticism in a civil manner
- Discusses controversial topics respectfully
- Contains minor grammatical errors or typos
- Is brief but meaningful
- Uses slang or informal language appropriately

## Configuration

### Environment Variables
Set the following environment variable with your EPAM DIAL API key:

```bash
export AI_MODERATION_API_KEY=dial-your-api-key-here
```

### Application Properties
Configuration can be found in `application.properties` and `application-local.properties`:

```properties
# AI Moderation Configuration
app.ai.moderation.enabled=true                                      # Feature flag
app.ai.moderation.endpoint=https://ai-proxy.lab.epam.com/          # DIAL API endpoint
app.ai.moderation.api-key=${AI_MODERATION_API_KEY:}                # API key from env
app.ai.moderation.model=gpt-4.1-mini-2025-04-14                    # Model to use
app.ai.moderation.timeout-ms=5000                                   # Timeout in milliseconds
```

### Getting the API Key
Follow the instructions in `embed-ai-into-app.md` to:
1. Request DIAL API Key via support ticket
2. Receive personalized link to API key management portal
3. Copy your API key
4. Set it as environment variable

**Important**: 
- Requires EPAM VPN connection
- Key should never be committed to source code
- Use environment variables or secrets management

## API Response Changes

### FeedbackResponseDTO
The feedback response now includes moderation information:

```json
{
  "bookingId": "booking-123",
  "tourId": "tour-456",
  "authorName": "John Doe",
  "createdAt": "2026-05-27T09:00:00Z",
  "updatedAt": "2026-05-27T09:00:00Z",
  "rate": 5,
  "reviewContent": "Great service!",
  "flaggedForModeration": false,
  "status": "Published",
  "moderationStatus": "APPROVED",
  "moderationReason": null  // Only included if flagged or error
}
```

### Moderation Status Values
- `APPROVED`: Content passed moderation checks
- `FLAGGED`: Content flagged as potentially inappropriate
- `ERROR`: Moderation service error (content accepted but marked for review)

### Publication Status Values
- `Published`: Content is visible to other users
- `Pending`: Content is hidden, awaiting manual review

## Error Handling

The system implements graceful degradation to preserve user experience:

1. **Service Unavailable**: If AI service is down, feedback is accepted with status "ERROR" and flagged for manual review
2. **Network Timeout**: Same as service unavailable
3. **Invalid Response**: Logged and feedback accepted with error status
4. **Feature Disabled**: If `enabled=false`, all content is auto-approved

This ensures users can always submit feedback regardless of AI service availability.

## Testing

### Unit Tests
Run the AI moderation service tests:
```bash
mvn test -Dtest=AIModerationServiceImplTest
```

### Integration Testing
To test with actual AI service:
1. Set your API key: `export AI_MODERATION_API_KEY=dial-your-key`
2. Ensure EPAM VPN is connected
3. Submit feedback through the API
4. Check the moderation fields in the response

### Test Cases
- Positive feedback: "Great service!" → Should be approved
- Negative but civil: "Service was slow" → Should be approved
- Hate speech: "I hate [protected group]" → Should be flagged
- Threats: "I will hurt someone" → Should be flagged
- Spam: "http://spam.com buy now!!!" → Should be flagged

## Database Schema Changes

### ReviewEntity
New fields added:
- `moderationStatus`: String (APPROVED, FLAGGED, ERROR, NEEDS_EDIT)
- `moderationReason`: String (explanation from AI)
- `moderatedAt`: String (ISO 8601 timestamp)

Existing fields modified:
- `flaggedForModeration`: Now set based on AI moderation result
- `status`: Now set to "Pending" if flagged, "Published" if approved

## Security Considerations

1. **API Key Security**: Never commit API keys, use environment variables
2. **Privacy**: Only feedback text is sent to AI, no PII
3. **VPN Required**: DIAL API requires EPAM VPN connection
4. **Rate Limiting**: Consider adding rate limits to prevent abuse
5. **Audit Trail**: All moderation decisions are logged with reasons

## Responsible AI Principles

1. **Transparency**: Users are informed when content is flagged with specific reasons
2. **Fairness**: Criteria are well-defined and unbiased
3. **Human Oversight**: Flagged content available for manual admin review
4. **User Control**: Users can update their feedback if flagged
5. **Graceful Degradation**: System never blocks users due to AI failures

## Future Enhancements

1. **Async Processing**: Move moderation to background queue for better performance
2. **Admin Dashboard**: UI for reviewing flagged content
3. **Appeal Process**: Formal process for users to appeal flagged content
4. **Analytics**: Track moderation patterns and false positive rates
5. **Multi-language Support**: Extend moderation to support other languages
6. **Confidence Scores**: Include AI confidence scores in decisions
7. **A/B Testing**: Compare AI vs rule-based moderation effectiveness

## Troubleshooting

### "Moderation is disabled" in logs
- Check `app.ai.moderation.enabled` is set to `true`
- Check `AI_MODERATION_API_KEY` environment variable is set

### "AI Moderation API key is not configured"
- Ensure `AI_MODERATION_API_KEY` environment variable is set with valid key

### "Error during AI moderation: Connect timed out"
- Ensure EPAM VPN is connected
- Check network connectivity to `https://ai-proxy.lab.epam.com/`
- Verify API key is valid

### All feedback marked with ERROR status
- Check application logs for specific error messages
- Verify API endpoint and key configuration
- Test API connectivity separately using curl

## References
- EPAM DIAL API Documentation: See `embed-ai-into-app.md`
- Azure OpenAI SDK: https://learn.microsoft.com/en-us/java/api/overview/azure/ai-openai-readme
- Task Requirements: See `task.md`
