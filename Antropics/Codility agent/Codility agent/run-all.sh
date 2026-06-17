#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
RUN_DIR="${ROOT_DIR}/.run"
PID_DIR="${RUN_DIR}/pids"
LOG_DIR="${RUN_DIR}/logs"

mkdir -p "${PID_DIR}" "${LOG_DIR}"

load_env_file() {
  local file_path="$1"
  if [[ -f "${file_path}" ]]; then
    while IFS= read -r line || [[ -n "${line}" ]]; do
      [[ -z "${line}" || "${line}" == \#* ]] && continue
      local key="${line%%=*}"
      local value="${line#*=}"
      # Preserve secrets literally (no $ expansion from shell).
      printf -v "${key}" "%s" "${value}"
      export "${key}"
    done < "${file_path}"
  fi
}

start_service() {
  local name="$1"
  local workdir="$2"
  local command="$3"
  local pid_file="${PID_DIR}/${name}.pid"
  local log_file="${LOG_DIR}/${name}.log"

  if [[ -f "${pid_file}" ]]; then
    local existing_pid
    existing_pid="$(cat "${pid_file}")"
    if kill -0 "${existing_pid}" 2>/dev/null; then
      echo "[skip] ${name} already running (pid ${existing_pid})"
      return
    fi
    rm -f "${pid_file}"
  fi

  (
    cd "${workdir}"
    nohup bash -lc "${command}" > "${log_file}" 2>&1 &
    echo $! > "${pid_file}"
  )

  echo "[ok] started ${name}"
}

echo "==> Loading local secrets"
load_env_file "${ROOT_DIR}/.env.secrets"

export JWT_SECRET="${JWT_SECRET:-codeval-dev-super-secret-jwt-key-256-bits-minimum-1234567890}"
export SPRING_DATASOURCE_URL="${SPRING_DATASOURCE_URL:-jdbc:postgresql://localhost:5432/codeval}"
export SPRING_DATASOURCE_USERNAME="${SPRING_DATASOURCE_USERNAME:-codeval}"
export SPRING_DATASOURCE_PASSWORD="${SPRING_DATASOURCE_PASSWORD:-codeval}"
export SPRING_REDIS_HOST="${SPRING_REDIS_HOST:-localhost}"
export SPRING_REDIS_PORT="${SPRING_REDIS_PORT:-6379}"
export KAFKA_BOOTSTRAP_SERVERS="${KAFKA_BOOTSTRAP_SERVERS:-localhost:9092}"

echo "==> Starting infrastructure containers"
docker compose -f "${ROOT_DIR}/infra/docker/docker-compose.platform.yml" up -d postgres redis kafka minio agent-service

echo "==> Starting backend services"
start_service "auth-service" "${ROOT_DIR}/backend" "mvn -q -f services/auth-service/pom.xml spring-boot:run"
start_service "test-management-service" "${ROOT_DIR}/backend" "mvn -q -f services/test-management-service/pom.xml spring-boot:run"
start_service "candidate-service" "${ROOT_DIR}/backend" "mvn -q -f services/candidate-service/pom.xml spring-boot:run"
start_service "execution-service" "${ROOT_DIR}/backend" "mvn -q -f services/execution-service/pom.xml spring-boot:run"
start_service "scoring-analytics-service" "${ROOT_DIR}/backend" "mvn -q -f services/scoring-analytics-service/pom.xml spring-boot:run"
start_service "gateway-service" "${ROOT_DIR}/backend" "mvn -q -f gateway-service/pom.xml spring-boot:run"

echo "==> Installing frontend dependencies (if needed)"
if [[ ! -d "${ROOT_DIR}/frontend/node_modules" ]]; then
  (cd "${ROOT_DIR}/frontend" && npm install)
fi

echo "==> Starting frontend apps"
start_service "admin-ui" "${ROOT_DIR}/frontend" "npm run dev:admin"
start_service "candidate-ui" "${ROOT_DIR}/frontend" "npm run dev:candidate"

cat <<EOF

All services started in background.

Logs: ${LOG_DIR}
PIDs: ${PID_DIR}

Useful checks:
  tail -f "${LOG_DIR}/gateway-service.log"
  tail -f "${LOG_DIR}/admin-ui.log"

Stop everything:
  ./stop-all.sh
EOF
