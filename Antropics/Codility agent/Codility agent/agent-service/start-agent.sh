#!/bin/bash
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
ENV_FILE="$SCRIPT_DIR/../.env"
if [ -f "$ENV_FILE" ]; then
  set -a
  # shellcheck disable=SC1090
  source "$ENV_FILE"
  set +a
fi
export GROQ_MODEL="${GROQ_MODEL:-llama-3.3-70b-versatile}"
export GEMINI_MODEL="${GEMINI_MODEL:-gemini-2.0-flash}"
export EPAM_DIAL_ENDPOINT="${EPAM_DIAL_ENDPOINT:-https://ai-proxy.lab.epam.com/openai/deployments/gpt-4o-mini-2024-07-18/chat/completions?api-version=2024-02-01}"
export AGENT_LLM_PROVIDER="${AGENT_LLM_PROVIDER:-groq}"

cd "$(dirname "$0")"
exec "/c/Users/RajKumar5/AppData/Local/Python/pythoncore-3.14-64/Scripts/uvicorn.exe" app.main:app --host 0.0.0.0 --port 8090
