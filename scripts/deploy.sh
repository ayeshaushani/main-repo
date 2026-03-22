#!/bin/bash
# ============================================================
# ECA Shop - Deploy Script
# Run after building all JARs with: mvn clean package -DskipTests
# ============================================================

set -e

SERVICES=("config-server" "eureka-server" "api-gateway" "user-service" "product-service" "order-service")
BUILD_DIR="."
DEPLOY_DIR="/opt/eca"

echo "=========================================="
echo "  ECA Shop - Deploying Services"
echo "=========================================="

# Copy JARs
for svc in "${SERVICES[@]}"; do
    JAR=$(find "$BUILD_DIR/$svc/target" -name "*.jar" 2>/dev/null | head -1)
    if [ -z "$JAR" ]; then
        echo "[WARN] No JAR found for $svc - skipping"
        continue
    fi
    echo "Deploying $svc..."
    cp "$JAR" "$DEPLOY_DIR/$svc/"
    echo "  Copied: $JAR → $DEPLOY_DIR/$svc/"
done

# Copy ecosystem config
cp ecosystem.config.js "$DEPLOY_DIR/"

# Start or reload PM2
if pm2 list | grep -q "config-server"; then
    echo "Reloading PM2..."
    pm2 reload "$DEPLOY_DIR/ecosystem.config.js"
else
    echo "Starting PM2..."
    pm2 start "$DEPLOY_DIR/ecosystem.config.js"
fi

pm2 save
echo ""
echo "Services deployed. Checking status..."
pm2 list
echo ""
echo "Run 'pm2 monit' to monitor live logs."
