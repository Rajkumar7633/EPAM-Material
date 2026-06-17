#!/usr/bin/env bash
# start-local.sh — Assume Team6 role then start Spring Boot
# Run: bash start-local.sh

set -e
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

# AI Moderation API key — set your DIAL key here (do not commit)
# export AI_MODERATION_API_KEY="<YOUR_DIAL_KEY>"
if [ -z "$AI_MODERATION_API_KEY" ]; then
    echo -e "\033[33mWARNING: AI_MODERATION_API_KEY not set — moderation will auto-approve all reviews\033[0m"
fi

echo -e "\033[36mAssuming DeveloperAccessRoleTeam6...\033[0m"

ASSUME_OUTPUT=$(aws sts assume-role \
  --role-arn "arn:aws:iam::864899830479:role/org/DeveloperAccessRoleTeam6" \
  --role-session-name "local-dev" \
  --output json 2>&1) && ROLE_OK=true || ROLE_OK=false

if [ "$ROLE_OK" = true ]; then
    export AWS_ACCESS_KEY_ID=$(echo "$ASSUME_OUTPUT"     | python3 -c "import sys,json; print(json.load(sys.stdin)['Credentials']['AccessKeyId'])")
    export AWS_SECRET_ACCESS_KEY=$(echo "$ASSUME_OUTPUT" | python3 -c "import sys,json; print(json.load(sys.stdin)['Credentials']['SecretAccessKey'])")
    export AWS_SESSION_TOKEN=$(echo "$ASSUME_OUTPUT"     | python3 -c "import sys,json; print(json.load(sys.stdin)['Credentials']['SessionToken'])")
    EXPIRY=$(echo "$ASSUME_OUTPUT"                       | python3 -c "import sys,json; print(json.load(sys.stdin)['Credentials']['Expiration'])")
    export AWS_REGION="ap-southeast-1"
    export S3_BUCKET_NAME="run23-team6-files"
    export S3_MOCK_ENABLED="false"
    echo -e "\033[32mCredentials set. Expiry: $EXPIRY\033[0m"
    echo -e "\033[32mS3: run23-team6-files @ ap-southeast-1\033[0m"
else
    echo -e "\033[33mRole assumption failed — using LOCAL mock (files in /tmp/booking-docs/)\033[0m"
    export AWS_REGION="ap-southeast-1"
    export S3_BUCKET_NAME="run23-team6-files"
    export S3_MOCK_ENABLED="true"
fi

echo ""
echo -e "\033[36mStarting Spring Boot [profile=local | S3_MOCK=$S3_MOCK_ENABLED]\033[0m"
cd "$SCRIPT_DIR"
mvn spring-boot:run -Dspring.profiles.active=local -Dmaven.test.skip=true
