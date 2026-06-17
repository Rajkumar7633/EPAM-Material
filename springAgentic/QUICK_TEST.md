# Quick Test Guide

## 🚀 Quick Start Testing

### Step 1: Start Your Application
```bash
mvn spring-boot:run
```

Wait until you see: `Started SpringAgenticApplication in X.XXX seconds`

### Step 2: Test in 3 Ways

#### Option A: Use the Test Script (Easiest)
```bash
./test-agent.sh
```

#### Option B: Manual Testing with curl

**Test Health:**
```bash
curl http://localhost:8080/agent/health
```

**Test Pipeline Workflow:**
```bash
curl -X POST http://localhost:8080/agent \
  -H "Content-Type: text/plain" \
  -d "Build and deploy pipeline for my application"
```

**Test Parallel Deployment:**
```bash
curl -X POST http://localhost:8080/agent \
  -H "Content-Type: text/plain" \
  -d "Deploy application to multiple environments"
```

#### Option C: Use Browser/Postman

1. Open browser: `http://localhost:8080/agent/health`
2. Use Postman to POST to `http://localhost:8080/agent` with body type "text" and your request

### Step 3: Verify It's Working

✅ **Working correctly if:**
- You get AI-generated responses (not errors)
- Pipeline requests trigger sequential workflow
- Other requests trigger parallel deployment
- Application logs show workflow execution

❌ **Not working if:**
- Connection refused (app not running)
- Empty responses (check API key)
- Error messages (check logs)

## 📊 What Each Workflow Does

### 🔗 ChainWorkflow (Pipeline)
- Triggered when request contains "pipeline"
- Executes steps sequentially:
  1. Checkout code
  2. Build application
  3. Create Docker image
  4. Deploy to test
  5. Run tests

### ⚡ ParallelizationWorkflow
- Triggered for non-pipeline requests
- Deploys to multiple environments in parallel
- Faster than sequential execution

## 🧪 Test Examples

```bash
# Example 1: Pipeline
curl -X POST http://localhost:8080/agent \
  -H "Content-Type: text/plain" \
  -d "Build and deploy pipeline for my application"

# Example 2: Deployment
curl -X POST http://localhost:8080/agent \
  -H "Content-Type: text/plain" \
  -d "Deploy application to multiple environments"

# Example 3: General
curl -X POST http://localhost:8080/agent \
  -H "Content-Type: text/plain" \
  -d "Help me with DevOps tasks"
```

## 📝 Check Application Logs

Watch your terminal where `mvn spring-boot:run` is running to see:
- Which workflow is triggered
- AI API calls being made
- Any errors or issues

## 🆘 Troubleshooting

**Application won't start?**
- Check if port 8080 is available: `lsof -i :8080`
- Verify OpenAI API key in `application.yaml`

**No responses?**
- Check OpenAI API key is valid
- Check internet connection
- Look at application logs for errors

**Slow responses?**
- Normal! AI API calls take 2-10 seconds
- Parallel workflows should be faster than sequential

