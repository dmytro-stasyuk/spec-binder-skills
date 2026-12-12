#!/usr/bin/env sh
# Runs the @smoke scenarios, and the unit tests, before a push.
# Extra arguments go to Maven, e.g. scripts/smoke.sh -o
set -eu

cd "$(dirname "$0")/.."
./mvnw -B test -Dcucumber.filter.tags="@smoke" "$@"
