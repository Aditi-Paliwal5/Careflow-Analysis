#!/usr/bin/env sh
case "${1:-}" in test) exec "$(dirname "$0")/run-tests.sh" ;; *) exec "$(dirname "$0")/run.sh" ;; esac
