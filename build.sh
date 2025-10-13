#!/bin/bash
set -e  # Exit on any error

TAG="1.0.1"
# Build the Docker image for the Spring Boot application
echo "Building Docker image for talk/app..."
docker buildx build \
  --platform linux/amd64,linux/arm64 \
  -t myrepo/myapp:${TAG} \
  --push .

# Start the application using Docker Compose
echo "Starting services with Docker Compose..."
docker compose up -d

echo "Checking service status..."
docker compose ps

echo "Build and deployment complete!"
echo "Application should be available at: http://localhost:8082"