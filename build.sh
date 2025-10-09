#!/bin/bash
set -e  # Exit on any error

TAG="v1"
# Build the Docker image for the Spring Boot application
echo "Building Docker image for talk/app..."
docker build talk/app -t ${TAG} .

# Start the application using Docker Compose
echo "Starting services with Docker Compose..."
docker compose up -d

echo "Checking service status..."
docker compose ps

echo "Build and deployment complete!"
echo "Application should be available at: http://localhost:8082"