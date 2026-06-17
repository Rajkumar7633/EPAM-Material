#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PID_DIR="${ROOT_DIR}/.run/pids"

stop_pid_file() {
  local name="$1"
  local pid_file="${PID_DIR}/${name}.pid"
  if [[ ! -f "${pid_file}" ]]; then
    return
  fi

  local pid
  pid="$(cat "${pid_file}")"
  if kill -0 "${pid}" 2>/dev/null; then
    kill "${pid}" || true
    echo "[ok] stopped ${name} (pid ${pid})"
  fi
  rm -f "${pid_file}"
}

stop_pid_file "admin-ui"
stop_pid_file "candidate-ui"
stop_pid_file "gateway-service"
stop_pid_file "scoring-analytics-service"
stop_pid_file "execution-service"
stop_pid_file "candidate-service"
stop_pid_file "test-management-service"
stop_pid_file "auth-service"

docker compose -f "${ROOT_DIR}/infra/docker/docker-compose.platform.yml" down
echo "All services stopped."
