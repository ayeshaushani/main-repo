#!/bin/bash
# ============================================================
# ECA Shop - GCP VM Setup Script
# Run this on each GCP VM after SSH-ing in
# ============================================================

set -e
echo "=========================================="
echo "  ECA Shop - VM Setup Script"
echo "=========================================="

# ── 1. System Update ─────────────────────────────────────────
echo "[1/7] Updating system packages..."
sudo apt-get update -y && sudo apt-get upgrade -y

# ── 2. Install Java 21 ───────────────────────────────────────
echo "[2/7] Installing Java 21..."
sudo apt-get install -y openjdk-21-jdk
java -version

# ── 3. Install Node.js + PM2 ────────────────────────────────
echo "[3/7] Installing Node.js and PM2..."
curl -fsSL https://deb.nodesource.com/setup_20.x | sudo -E bash -
sudo apt-get install -y nodejs
sudo npm install -g pm2

# ── 4. Create App Directories ───────────────────────────────
echo "[4/7] Creating application directories..."
sudo mkdir -p /opt/eca/{config-server,eureka-server,api-gateway,user-service,product-service,order-service}
sudo mkdir -p /var/log/eca
sudo chown -R $USER:$USER /opt/eca /var/log/eca

# ── 5. Install MySQL (for user-service + product-service VMs)
echo "[5/7] Installing MySQL..."
sudo apt-get install -y mysql-server
sudo systemctl start mysql
sudo systemctl enable mysql

# Create databases
sudo mysql -e "CREATE DATABASE IF NOT EXISTS user_db;"
sudo mysql -e "CREATE DATABASE IF NOT EXISTS product_db;"
sudo mysql -e "ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY 'root';"
sudo mysql -e "FLUSH PRIVILEGES;"
echo "MySQL databases created."

# ── 6. Install MongoDB (for order-service VM) ───────────────
echo "[6/7] Installing MongoDB..."
curl -fsSL https://www.mongodb.org/static/pgp/server-7.0.asc | sudo gpg -o /usr/share/keyrings/mongodb-server-7.0.gpg --dearmor
echo "deb [ arch=amd64,arm64 signed-by=/usr/share/keyrings/mongodb-server-7.0.gpg ] https://repo.mongodb.org/apt/ubuntu jammy/mongodb-org/7.0 multiverse" | sudo tee /etc/apt/sources.list.d/mongodb-org-7.0.list
sudo apt-get update -y
sudo apt-get install -y mongodb-org
sudo systemctl start mongod
sudo systemctl enable mongod
echo "MongoDB installed and started."

# ── 7. PM2 Startup ──────────────────────────────────────────
echo "[7/7] Configuring PM2 startup..."
pm2 startup systemd -u $USER --hp $HOME | tail -1 | sudo bash

echo ""
echo "=========================================="
echo "  Setup Complete!"
echo "  Next steps:"
echo "  1. Copy JAR files to /opt/eca/<service>/"
echo "  2. Copy ecosystem.config.js to /opt/eca/"
echo "  3. Run: pm2 start /opt/eca/ecosystem.config.js"
echo "  4. Run: pm2 save"
echo "  5. Verify: pm2 monit"
echo "=========================================="
