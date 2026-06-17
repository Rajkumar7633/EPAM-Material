# ApprovalAgent

## Role
The ApprovalAgent is the core AI decision-making component of the Office Supply Management System. It integrates with **EPAM AI DIAL** (GPT-4o Mini) to intelligently analyze and approve or reject office supply requests based on inventory levels, historical usage patterns, and business rules.

## EPAM AI DIAL Configuration

| Field     | Value |
|-----------|-------|
| API Key   | `dial-u10g43vnsunzhpkde182z738jli` |
| Endpoint  | `https://ai-proxy.lab.epam.com/openai/deployments/gpt-4o-mini-2024-07-18/chat/completions?api-version=2024-02-01` |
| Header    | `Api-Key: dial-u10g43vnsunzhpkde182z738jli` |
| Model     | `gpt-4o-mini-2024-07-18` |
| Temperature | `0` (fully deterministic) |

## Decision Flow

```
Employee Request
      │
      ▼
RequestAgent.submitRequest()
      │
      ▼
InventoryAgent.checkStock()  →  Available Stock
      │
      ▼
ApprovalAgent.processApproval()
      │
      ├──► [PRIMARY] EPAM AI DIAL (GPT-4o Mini)
      │         │
      │         ▼
      │    POST /openai/deployments/gpt-4o-mini-2024-07-18/chat/completions
      │    Api-Key: dial-u10g43vnsunzhpkde182z738jli
      │         │
      │    Response: choices[0].message.content
      │    → parse JSON: {decision, confidence, reason}
      │
      └──► [FALLBACK] Rule-Based Engine (when API fails)
                │
           ┌────┴────┐
       approved   rejected
```

## AI Prompt Structure

```
You are an intelligent office supply approval agent.

REQUEST DETAILS:
- Request ID: REQ-ABC123
- Item Name: Pens
- Requested Quantity: 10 units
- Available Stock: 100 units

HISTORICAL DATA:
- Times this item was approved before: 5
- Total quantity approved historically: 80 units

DECISION RULES:
1. REJECT if available stock < requested quantity
2. REJECT if requested quantity > 80% of available stock
3. APPROVE if stock is sufficient and request is reasonable
4. Flag BULK requests (>50 units) with lower confidence

Respond ONLY with this exact JSON on one line, no other text:
{"decision": "approved", "confidence": 92, "reason": "Brief explanation"}
```

## EPAM AI DIAL Request Body

```json
{
  "temperature": 0,
  "messages": [
    {
      "role": "user",
      "content": "<structured prompt above>"
    }
  ]
}
```

## EPAM AI DIAL Response Format (OpenAI-compatible)

```json
{
  "choices": [
    {
      "message": {
        "role": "assistant",
        "content": "{\"decision\": \"approved\", \"confidence\": 92, \"reason\": \"Sufficient stock available\"}"
      }
    }
  ]
}
```

## Agent Output

```json
{
  "decision": "approved",
  "confidence": 92,
  "reason": "Stock available: 100 units, requested: 10 — well within limits",
  "source": "EPAM_AI_DIAL"
}
```

## Rule-Based Fallback Engine

Used when EPAM AI DIAL is unavailable:

| Condition | Decision |
|-----------|----------|
| `availableStock < requestedQuantity` | REJECTED — Insufficient stock |
| `requestedQuantity > availableStock × 0.8` | REJECTED — Exceeds 80% conservation threshold |
| Otherwise | APPROVED — Stock available |

Fallback output always has `"source": "RULE_ENGINE"`.

## Audit Logging

Every decision is logged by AuditAgent:
```
AI_DECISION  | EPAM_AI_DIAL | Request REQ-ABC123: approved (92%) - Stock available
RULE_DECISION| RULE_ENGINE  | Request REQ-XYZ999: rejected - Insufficient stock
```

## Dependencies

- `SupplyRequestRepository` — historical approval data
- `AuditAgent` — logs every decision
- `RestTemplate` — HTTP call to EPAM AI DIAL
- `ObjectMapper` — JSON parsing

## Related Agents

| Agent | Relationship |
|-------|-------------|
| `InventoryAgent` | Provides available stock count to RequestAgent before calling ApprovalAgent |
| `AuditAgent` | Logs all AI decisions and fallback decisions |
| `RequestAgent` | Orchestrates the full flow: submit → check stock → approve → deduct → notify |
| `NotificationAgent` | Receives final decision from RequestAgent to notify employee |
