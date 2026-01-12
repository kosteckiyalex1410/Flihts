# Deblock Flights – How to Run

This guide explains how to build, run, and test the Deblock Flights service.

Prerequisites
•	Java 21
•	Docker
•	Gradle Wrapper (included in the project)

## Make all helper scripts executable (required once):
```bash
chmod +x scripts/*.sh 
```

## Running Tests
```bash
 ./scripts/run-tests.sh
```

## Running the Service Locally
```bash
./scripts/run-local.sh
```
Example API Request:
GET http://localhost:8080/flights?origin=LHR&destination=AMS&departureDate=2025-01-10&returnDate=2025-01-20&numberOfPassengers=1