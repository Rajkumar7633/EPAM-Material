# Testing Guide for Spring Agentic AI Application

## Quick Start Testing

### 1. Start the Application
```bash
mvn spring-boot:run
```

Wait for the message: `Started SpringAgenticApplication in X.XXX seconds`

### 2. Test the Agent Endpoint

#### Test 1: Pipeline Workflow (Chain Pattern)
This should trigger the ChainWorkflow which executes multiple steps sequentially:
```bash
curl -X POST http://localhost:8080/agent \
  -H "Content-Type: text/plain" \
  -d "Build and deploy pipeline for my application"
```

**Expected Behavior:**
- Router classifies the request
- If it contains "pipeline", triggers ChainWorkflow
- Executes steps: checkout → build → docker → deploy → test
- Returns final result

#### Test 2: Parallel Deployment Workflow
This should trigger the ParallelizationWorkflow which deploys to multiple environments in parallel:
```bash
curl -X POST http://localhost:8080/agent \
  -H "Content-Type: text/plain" \
  -d "Deploy application to multiple environments"
```

**Expected Behavior:**
- Router classifies the request
- If not "pipeline", triggers ParallelizationWorkflow
- Deploys to "dev" and "test" environments in parallel
- Returns list of deployment results

#### Test 3: Simple Classification Test
```bash
curl -X POST http://localhost:8080/agent \
  -H "Content-Type: text/plain" \
  -d "What should I do with this code review?"
```

### 3. Run Automated Test Script

```bash
./test-agent.sh
```

This script will run multiple test scenarios automatically.

### 4. Run Unit Tests

```bash
mvn test
```

## Understanding the Workflows

### RoutingWorkflow
- **Purpose**: Routes requests to appropriate workflow based on classification
- **Input**: Any text request
- **Output**: Result from either ChainWorkflow or ParallelizationWorkflow

### ChainWorkflow (Pipeline)
- **Purpose**: Sequential execution of operations
- **Steps**:
  1. Checkout code
  2. Build and package
  3. Create Docker image
  4. Deploy to test environment
  5. Run integration tests
- **Use Case**: When request contains "pipeline"

### ParallelizationWorkflow
- **Purpose**: Parallel execution of independent tasks
- **Use Case**: Deploying to multiple environments simultaneously
- **Environments**: dev, test (configurable)

### EvaluatorOptimizerWorkflow
- **Purpose**: Code review with iterative improvement
- **Use Case**: Review PRs and optimize suggestions
- **Note**: Currently not exposed via controller, but available as a component

## Testing Tips

1. **Check Application Logs**: Watch the console output to see which workflow is triggered
2. **Monitor Response Time**: Parallel workflows should be faster than sequential
3. **Verify AI Responses**: The AI should provide meaningful responses based on your prompts
4. **Test Edge Cases**: Try empty strings, very long inputs, special characters

## Troubleshooting

### If you get connection errors:
- Make sure the application is running: `lsof -i :8080`
- Check if OpenAI API key is set correctly in `application.yaml`

### If responses are slow:
- This is normal - AI API calls take time
- Parallel workflows should still be faster than sequential

### If you get empty responses:
- Check OpenAI API key is valid
- Check application logs for errors
- Verify network connectivity

## Example Test Scenarios

```bash
# Test 1: Pipeline request
curl -X POST http://localhost:8080/agent -H "Content-Type: text/plain" -d "Build and deploy pipeline for my application"

# Test 2: Deployment request  
curl -X POST http://localhost:8080/agent -H "Content-Type: text/plain" -d "Deploy application to multiple environments"

# Test 3: Code review request
curl -X POST http://localhost:8080/agent -H "Content-Type: text/plain" -d "Review my pull request"

# Test 4: General request
curl -X POST http://localhost:8080/agent -H "Content-Type: text/plain" -d "Help me with DevOps tasks"
```

## Expected Output Examples

### Pipeline Workflow Output:
```
[Step 1 Result] → [Step 2 Result] → [Step 3 Result] → [Step 4 Result] → [Final Test Results]
```

### Parallel Deployment Output:
```
[dev environment deployment result, test environment deployment result]
```

