#!/bin/bash
# ============================================================
# ECA Shop - Build All Services
# Run from the root of the project
# ============================================================

set -e

SERVICES=("config-server" "eureka-server" "api-gateway" "user-service" "product-service" "order-service")

echo "=========================================="
echo "  ECA Shop - Building All Services"
echo "=========================================="

for svc in "${SERVICES[@]}"; do
    echo ""
    echo "Building $svc..."
    cd "$svc"
    mvn clean package -DskipTests -q
    echo "  ✓ $svc built successfully"
    cd ..
done

echo ""
echo "=========================================="
echo "  All services built successfully!"
echo "  JARs are in each service's target/ folder"
echo "=========================================="
