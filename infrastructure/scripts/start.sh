#!/bin/bash

# Script para construir e iniciar la aplicación con Docker Compose

set -e

echo "Building Docker image..."
docker-compose build

echo "Starting services..."
docker-compose up -d

echo "Waiting for MongoDB to be ready..."
sleep 10

echo "Services started successfully!"
echo "API available at: http://localhost:8080"
echo "MongoDB available at: localhost:27017"
