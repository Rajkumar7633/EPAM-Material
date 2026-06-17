#!/bin/bash

# Test script for Spring Agentic AI Application
# Make sure the application is running on port 8080

BASE_URL="http://localhost:8080"
AGENT_URL="$BASE_URL/agent"

# Colors for output
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${BLUE}=========================================="
echo "Testing Spring Agentic AI Application"
echo "==========================================${NC}"
echo ""

# Check if application is running
echo -e "${YELLOW}Checking if application is running...${NC}"
if ! curl -s "$BASE_URL/agent/health" > /dev/null 2>&1; then
    echo -e "${YELLOW}⚠️  Application doesn't seem to be running on port 8080${NC}"
    echo "Please start it with: mvn spring-boot:run"
    exit 1
fi
echo -e "${GREEN}✓ Application is running${NC}"
echo ""

# Test Health Endpoint
echo -e "${BLUE}Test 0: Health Check${NC}"
echo "---"
curl -s "$BASE_URL/agent/health" | python3 -m json.tool 2>/dev/null || curl -s "$BASE_URL/agent/health"
echo ""
echo "---"
echo ""

# Test Info Endpoint
echo -e "${BLUE}Test 0.5: Test Info Endpoint${NC}"
echo "---"
curl -s "$BASE_URL/agent/test" | python3 -m json.tool 2>/dev/null || curl -s "$BASE_URL/agent/test"
echo ""
echo "---"
echo ""

# Test 1: Pipeline request (should trigger ChainWorkflow)
echo -e "${BLUE}Test 1: Testing Pipeline Workflow (Chain Pattern)${NC}"
echo "Request: 'Build and deploy pipeline for my application'"
echo "Expected: Should trigger chain workflow with multiple steps"
echo "---"
RESPONSE1=$(curl -s -X POST "$AGENT_URL" \
  -H "Content-Type: text/plain" \
  -d "Build and deploy pipeline for my application")
echo -e "${GREEN}Response:${NC}"
echo "$RESPONSE1"
echo ""
echo "---"
echo ""

# Wait a bit between requests
sleep 2

# Test 2: Non-pipeline request (should trigger ParallelizationWorkflow)
echo -e "${BLUE}Test 2: Testing Parallel Deployment Workflow${NC}"
echo "Request: 'Deploy application to multiple environments'"
echo "Expected: Should trigger parallel deployment workflow"
echo "---"
RESPONSE2=$(curl -s -X POST "$AGENT_URL" \
  -H "Content-Type: text/plain" \
  -d "Deploy application to multiple environments")
echo -e "${GREEN}Response:${NC}"
echo "$RESPONSE2"
echo ""
echo "---"
echo ""

sleep 2

# Test 3: Simple classification test
echo -e "${BLUE}Test 3: Testing Routing/Classification${NC}"
echo "Request: 'What should I do with this code review?'"
echo "Expected: Should classify and route the request"
echo "---"
RESPONSE3=$(curl -s -X POST "$AGENT_URL" \
  -H "Content-Type: text/plain" \
  -d "What should I do with this code review?")
echo -e "${GREEN}Response:${NC}"
echo "$RESPONSE3"
echo ""
echo "---"
echo ""

sleep 2

# Test 4: Another pipeline test
echo -e "${BLUE}Test 4: Another Pipeline Test${NC}"
echo "Request: 'I need to set up a CI/CD pipeline'"
echo "---"
RESPONSE4=$(curl -s -X POST "$AGENT_URL" \
  -H "Content-Type: text/plain" \
  -d "I need to set up a CI/CD pipeline")
echo -e "${GREEN}Response:${NC}"
echo "$RESPONSE4"
echo ""
echo "---"
echo ""

echo -e "${GREEN}=========================================="
echo "Testing Complete!"
echo "==========================================${NC}"
echo ""
echo "Summary:"
echo "- If you see AI-generated responses, your agentic workflows are working!"
echo "- Pipeline requests should trigger ChainWorkflow (sequential steps)"
echo "- Other requests should trigger ParallelizationWorkflow (parallel deployments)"
echo "- Check application logs to see which workflow was triggered"

