#!/usr/bin/env bash
set -e

echo "Starting WireMock..."
docker run -d --rm \
  -p 9001:8080 \
  -v "$(pwd)/wiremock:/home/wiremock" \
  --name wiremock \
  wiremock/wiremock:3.3.1

export CRAZYAIR_URL=http://localhost:9001/crazyair
export TOUGHJET_URL=http://localhost:9001/toughjet

echo "Starting application..."
./gradlew bootRun