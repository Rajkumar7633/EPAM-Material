#!/usr/bin/env bash
# run-services.sh — Start all CodEval services
# Prerequisites: Java 21, Maven, Python 3.11+, Node.js 18+

set -e

BASE="$(cd "$(dirname "$0")" && pwd)"
LOGS="$BASE/logs"
mkdir -p "$LOGS"

# ── Load environment variables ────────────────────────────────────────────────
if [ -f "$BASE/.env" ]; then
  export $(grep -v '^#' "$BASE/.env" | xargs)
  echo "[env] Loaded .env"
fi

echo ""
echo "========================================"
echo "  CodEval Platform — Starting Services  "
echo "========================================"
echo ""
echo "  MongoDB URI : $SPRING_DATA_MONGODB_URI"
echo "  AI Provider : $AGENT_LLM_PROVIDER"
echo ""

# ── Free stale listeners (Windows): gateway/backends must bind 8080-8085, agent 8090, UIs 3000/3001
if command -v powershell.exe >/dev/null 2>&1; then
  echo "[ports] Ensuring 3000, 3001, 8080-8085, 8090 are free (Windows)..."
  powershell.exe -NoProfile -ExecutionPolicy Bypass -Command \
    'foreach ($port in 3000,3001,8080,8081,8082,8083,8084,8085,8090) { Get-NetTCPConnection -LocalPort $port -ErrorAction SilentlyContinue | Select-Object -ExpandProperty OwningProcess -Unique | ForEach-Object { Stop-Process -Id $_ -Force -ErrorAction SilentlyContinue } }' \
    2>/dev/null || true
  sleep 1
fi

# ── Helper ────────────────────────────────────────────────────────────────────
MVN="C:/Users/RajKumar5/Downloads/apache-maven-3.9.12-bin/apache-maven-3.9.12/bin/mvn.cmd"

start_java() {
  local name="$1"
  local dir="$BASE/backend/services/$name"
  local port="$2"
  echo "[java] Starting $name on port $port..."
  cd "$dir"
  "$MVN" -q spring-boot:run \
    -Dspring-boot.run.jvmArguments="-DSPRING_DATA_MONGODB_URI=$SPRING_DATA_MONGODB_URI -DJWT_SECRET=$JWT_SECRET -DAGENT_SERVICE_BASE_URL=$AGENT_SERVICE_BASE_URL -DKAFKA_BOOTSTRAP_SERVERS=$KAFKA_BOOTSTRAP_SERVERS -DSPRING_REDIS_HOST=$SPRING_REDIS_HOST -DSPRING_REDIS_PORT=$SPRING_REDIS_PORT" \
    > "$LOGS/$name.log" 2>&1 &
  echo "[java] $name PID $! → logs/$name.log"
  cd "$BASE"
}

# ── 0. Redis & Kafka via Docker ──────────────────────────────────────────────
start_infra() {
  if command -v docker >/dev/null 2>&1 && docker info >/dev/null 2>&1; then
    # Check if Redis is already running on 6379
    if ! (command -v nc >/dev/null 2>&1 && nc -z localhost 6379 2>/dev/null) && \
       ! (powershell.exe -NoProfile -Command 'Test-NetConnection -ComputerName localhost -Port 6379 -InformationLevel Quiet' 2>/dev/null | grep -qi true); then
      echo "[infra] Starting Redis on port 6379..."
      docker run -d --name codeval-redis --rm -p 6379:6379 redis:7-alpine > "$LOGS/redis.log" 2>&1 || \
        docker start codeval-redis >> "$LOGS/redis.log" 2>&1 || \
        echo "[infra] Redis may already be running or failed — check logs/redis.log"
    else
      echo "[infra] Redis already listening on 6379 — skipping"
    fi

    # Check if Kafka is already running on 9092
    if ! (command -v nc >/dev/null 2>&1 && nc -z localhost 9092 2>/dev/null) && \
       ! (powershell.exe -NoProfile -Command 'Test-NetConnection -ComputerName localhost -Port 9092 -InformationLevel Quiet' 2>/dev/null | grep -qi true); then
      echo "[infra] Starting Kafka (KRaft) on port 9092..."
      docker run -d --name codeval-kafka --rm \
        -p 9092:9092 \
        -e KAFKA_NODE_ID=1 \
        -e KAFKA_PROCESS_ROLES=broker,controller \
        -e KAFKA_LISTENERS="PLAINTEXT://:9092,CONTROLLER://:9093" \
        -e KAFKA_ADVERTISED_LISTENERS="PLAINTEXT://localhost:9092" \
        -e KAFKA_CONTROLLER_QUORUM_VOTERS="1@localhost:9093" \
        -e KAFKA_LISTENER_SECURITY_PROTOCOL_MAP="CONTROLLER:PLAINTEXT,PLAINTEXT:PLAINTEXT" \
        -e KAFKA_CONTROLLER_LISTENER_NAMES=CONTROLLER \
        -e KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR=1 \
        -e KAFKA_AUTO_CREATE_TOPICS_ENABLE=true \
        apache/kafka:3.8.0 > "$LOGS/kafka.log" 2>&1 || \
        docker start codeval-kafka >> "$LOGS/kafka.log" 2>&1 || \
        echo "[infra] Kafka may already be running or failed — check logs/kafka.log"
      echo "[infra] Waiting 8 s for Kafka to be ready..."
      sleep 8
    else
      echo "[infra] Kafka already listening on 9092 — skipping"
    fi
  else
    echo "[infra] Docker not available — Redis and Kafka must be started manually."
    echo "[infra] Run: docker compose up -d redis kafka"
  fi
}
start_infra

# ── 1. Agent Service (Python FastAPI on :8090) ────────────────────────────────
# Resolve Python: Git Bash on Windows often omits python from PATH; allow PYTHON in .env
resolve_python() {
  if [ -n "${PYTHON:-}" ] && command -v "$PYTHON" >/dev/null 2>&1; then
    echo "$PYTHON"
    return 0
  fi
  for cmd in python3.12 python3.11 python3 python; do
    if command -v "$cmd" >/dev/null 2>&1; then
      echo "$cmd"
      return 0
    fi
  done
  # Prefer python.org installs (wheels for pydantic); avoid 3.14+ unless nothing else exists (often no binary wheels yet).
  if [ -n "${LOCALAPPDATA:-}" ]; then
    for v in 312 311 313; do
      pyexe="${LOCALAPPDATA}/Programs/Python/Python${v}/python.exe"
      if [ -f "$pyexe" ]; then
        echo "$pyexe"
        return 0
      fi
    done
    shopt -s nullglob 2>/dev/null || true
    for pyexe in "${LOCALAPPDATA}/Python/pythoncore-"*/python.exe; do
      case "$pyexe" in
        *pythoncore-3.14*|*pythoncore-3.15*) continue ;;
      esac
      if [ -f "$pyexe" ]; then
        echo "$pyexe"
        shopt -u nullglob 2>/dev/null || true
        return 0
      fi
    done
    for pyexe in "${LOCALAPPDATA}/Python/pythoncore-"*/python.exe; do
      if [ -f "$pyexe" ]; then
        echo "$pyexe"
        shopt -u nullglob 2>/dev/null || true
        return 0
      fi
    done
    shopt -u nullglob 2>/dev/null || true
  fi
  echo "[agent] ERROR: Python 3.11 or 3.12 not found. Install from python.org (check Add to PATH) or set PYTHON= in .env" >&2
  return 1
}
PYTHON_CMD="$(resolve_python)" || exit 1
echo "[agent] Using Python: $PYTHON_CMD"

echo "[agent] Starting agent-service on port 8090..."
cd "$BASE/agent-service"
"$PYTHON_CMD" -m pip install -q -r requirements.txt
GROQ_API_KEY="$GROQ_API_KEY" \
GROQ_MODEL="${GROQ_MODEL:-llama-3.3-70b-versatile}" \
GEMINI_API_KEY="$GEMINI_API_KEY" \
GEMINI_MODEL="$GEMINI_MODEL" \
EPAM_DIAL_API_KEY="$EPAM_DIAL_API_KEY" \
EPAM_DIAL_ENDPOINT="$EPAM_DIAL_ENDPOINT" \
ANTHROPIC_API_KEY="$ANTHROPIC_API_KEY" \
ANTHROPIC_MODEL="${ANTHROPIC_MODEL:-claude-haiku-4-5-20251001}" \
AGENT_LLM_PROVIDER="$AGENT_LLM_PROVIDER" \
  "$PYTHON_CMD" -m uvicorn app.main:app --host 0.0.0.0 --port 8090 \
  > "$LOGS/agent-service.log" 2>&1 &
echo "[agent] PID $! → logs/agent-service.log"
cd "$BASE"

sleep 3

# ── 2. Java Microservices ─────────────────────────────────────────────────────
start_java auth-service 8081
start_java test-management-service 8082
start_java candidate-service 8083
start_java execution-service 8084
start_java scoring-analytics-service 8085

sleep 8

# ── 2b. API Gateway (routes /api/* to microservices on :8080) ───────────────────
echo "[java] Starting gateway-service on port 8080..."
cd "$BASE/backend/gateway-service"
"$MVN" -q spring-boot:run > "$LOGS/gateway-service.log" 2>&1 &
echo "[java] gateway-service PID $! → logs/gateway-service.log"
cd "$BASE"

sleep 3

# ── Free Next.js ports again before npm (covers races while Java was starting)
if command -v powershell.exe >/dev/null 2>&1; then
  echo "[ports] Ensuring 3000 and 3001 are free before frontend..."
  powershell.exe -NoProfile -ExecutionPolicy Bypass -Command \
    'foreach ($port in 3000,3001) { Get-NetTCPConnection -LocalPort $port -ErrorAction SilentlyContinue | Select-Object -ExpandProperty OwningProcess -Unique | ForEach-Object { Stop-Process -Id $_ -Force -ErrorAction SilentlyContinue } }' \
    2>/dev/null || true
  sleep 1
fi

# ── 3. Frontend (Next.js) ─────────────────────────────────────────────────────
echo "[frontend] Starting admin-ui on port 3001..."
cd "$BASE/frontend/apps/admin-ui"
npm run dev > "$LOGS/admin-ui.log" 2>&1 &
echo "[frontend] admin-ui PID $! → logs/admin-ui.log"
cd "$BASE"

echo "[frontend] Starting candidate-ui on port 3000..."
cd "$BASE/frontend/apps/candidate-ui"
npm run dev > "$LOGS/candidate-ui.log" 2>&1 &
echo "[frontend] candidate-ui PID $! → logs/candidate-ui.log"
cd "$BASE"

echo ""
echo "========================================"
echo "  All services started!"
echo "========================================"
echo "  Admin UI     → http://localhost:3001"
echo "  Candidate UI → http://localhost:3000"
echo "  Auth         → http://localhost:8081"
echo "  Test Mgmt    → http://localhost:8082"
echo "  Candidate    → http://localhost:8083"
echo "  Execution    → http://localhost:8084"
echo "  Scoring      → http://localhost:8085"
echo "  AI Agents    → http://localhost:8090"
echo "  API Gateway  → http://localhost:8080"
echo "========================================"
echo ""
echo "  MongoDB: connect MongoDB Compass to:"
echo "  $SPRING_DATA_MONGODB_URI"
echo "  Redis    → localhost:6379 (Docker)"
echo "  Kafka    → localhost:9092 (Docker)"
echo "========================================"
echo ""
echo "  Logs in: $LOGS/"
echo "  Stop all: ./stop-all.sh"
echo ""
