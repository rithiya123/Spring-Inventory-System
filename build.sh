#!/bin/bash

echo "Building Service Recovery System..."

# Build Auth Service
echo "Building Auth Service..."
cd auth-service
mvn clean package -DskipTests
cd ..

# Build Inventory Service
echo "Building Inventory Service..."
cd inventory-service
mvn clean package -DskipTests
cd ..

# Build Recovery Service
echo "Building Recovery Service..."
cd recovery-service
mvn clean package -DskipTests
cd ..

# Build Frontend
echo "Building Frontend..."
cd inventory-frontend
npm install
npm run build
cd ..

echo "Build completed successfully!"