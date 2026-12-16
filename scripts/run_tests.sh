#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."
echo "=== Running Tetris '80 Automated Test Suite ==="
./gradlew testDebugUnitTest --rerun-tasks --no-daemon
echo ""
echo "HTML report available at: app/build/reports/tests/testDebugUnitTest/index.html"
