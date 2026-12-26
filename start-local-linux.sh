#!/usr/bin/env bash
set -e
(cd backend && ./mvnw spring-boot:run) &
BACK_PID=$!
(cd frontend && npm install && npm run dev) &
FRONT_PID=$!
trap 'kill $BACK_PID $FRONT_PID 2>/dev/null || true' EXIT
wait
