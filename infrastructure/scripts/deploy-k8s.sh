#!/bin/bash

# Script para aplicar configuración de Kubernetes

NAMESPACE="franchises"

echo "Applying Kubernetes configuration..."
kubectl apply -f infrastructure/k8s/deployment.yaml

echo "Waiting for MongoDB to be ready..."
kubectl wait --for=condition=ready pod -l app=mongodb -n $NAMESPACE --timeout=300s

echo "Waiting for API deployment..."
kubectl rollout status deployment/franchises-api -n $NAMESPACE

echo "Getting services..."
kubectl get services -n $NAMESPACE

echo "Kubernetes deployment completed successfully!"
