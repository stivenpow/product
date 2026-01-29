#!/bin/bash

# Script para detener la aplicación

set -e

echo "Stopping services..."
docker-compose down

echo "Services stopped successfully!"
