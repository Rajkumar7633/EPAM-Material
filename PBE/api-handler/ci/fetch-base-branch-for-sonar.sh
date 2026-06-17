#!/usr/bin/env sh
# Run before `mvn ... sonar:sonar` when GitLab/Kubernetes uses a shallow clone.
# Lets Sonar resolve PR base (develop) for "new code" and SCM changed-lines.
set -e
if git rev-parse --verify origin/develop >/dev/null 2>&1; then
  exit 0
fi
git fetch --no-tags origin develop:refs/remotes/origin/develop || \
  git fetch --no-tags --depth=50 origin develop:refs/remotes/origin/develop || true
