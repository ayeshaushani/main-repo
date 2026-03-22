


---

## 🔗 Live Links

| Resource | URL |
|---|---|
| **Eureka Dashboard** | `http://<YOUR-EUREKA-VM-IP>:8761` |
| **API Gateway** | `http://<YOUR-LOAD-BALANCER-IP>:8080` |
| **Frontend** | `http://<YOUR-FRONTEND-IP>` |

> Replace `<YOUR-EUREKA-VM-IP>` and `<YOUR-LOAD-BALANCER-IP>` with your actual GCP IPs after deployment.

---

## 🏗️ Architecture

```
                        ┌─────────────────────────────────────────┐
                        │         Google Cloud Platform           │
                        │                                         │
  Browser  ─────────▶  │  Load Balancer  ─────▶  API Gateway    │
                        │                         (Port 8080)     │
                        │                              │           │
                        │              ┌───────────────┼──────────┤
                        │              ▼               ▼          │
                        │        User Service    Product Service  │
                        │        (MySQL 8081)    (MySQL + GCS     │
                        │                         8082)           │
                        │              ▼                          │
                        │         Order Service                   │
                        │         (MongoDB 8083)                  │
                        │                                         │
                        │  Config Server (8888)                   │
                        │  Eureka Server (8761)                   │
                        └─────────────────────────────────────────┘
```

---

## 📦 Microservices

| Service | Port | Database | Description |
|---|---|---|---|
| `config-server` | 8888 | — | Centralized configuration (Spring Cloud Config) |
| `eureka-server` | 8761 | — | Service discovery & registry (Netflix Eureka) |
| `api-gateway` | 8080 | — | Single entry point, routing, load balancing |
| `user-service` | 8081 | MySQL (`user_db`) | User registration & management |
| `product-service` | 8082 | MySQL (`product_db`) + GCS | Product catalog + image upload |
| `order-service` | 8083 | MongoDB (`order_db`) | Order placement & tracking |

---

## 🛠️ Tech Stack

- **Java 21** — All microservices
- **Spring Boot 3.2.4** — Application framework
- **Spring Cloud 2023.0.1** — Config, Eureka, Gateway
- **Spring Data JPA** — MySQL ORM
- **Spring Data MongoDB** — MongoDB ODM
- **Google Cloud Storage** — Product image storage
- **PM2** — Process management & auto-restart
- **GCP** — Cloud infrastructure

---

## 📁 Repository Structure (Polyrepo with Git Submodules)

This is the **main repository**. Each service is its own GitHub repo added as a submodule.

```
eca-shop/                          ← Main repo (this one)
├── README.md
├── ecosystem.config.js            ← PM2 process config
├── scripts/
│   ├── setup-vm.sh                ← GCP VM setup script
│   ├── build-all.sh               ← Build all JARs
│   └── deploy.sh                  ← Deploy to VM
├── config-server/                 ← Submodule
├── eureka-server/                 ← Submodule
├── api-gateway/                   ← Submodule
├── user-service/                  ← Submodule
├── product-service/               ← Submodule
├── order-service/                 ← Submodule
└── frontend/                      ← Submodule
```

### Setting Up Submodules

```bash
# Clone main repo with all submodules
git clone --recurse-submodules https://github.com/<your-username>/eca-shop.git

# If already cloned, init submodules
git submodule update --init --recursive
```

### Adding Each Service as a Submodule

```bash
git submodule add https://github.com/<your-username>/eca-config-server.git config-server
git submodule add https://github.com/<your-username>/eca-eureka-server.git eureka-server
git submodule add https://github.com/<your-username>/eca-api-gateway.git api-gateway
git submodule add https://github.com/<your-username>/eca-user-service.git user-service
git submodule add https://github.com/<your-username>/eca-product-service.git product-service
git submodule add https://github.com/<your-username>/eca-order-service.git order-service
git submodule add https://github.com/<your-username>/eca-frontend.git frontend
git commit -m "Add all service submodules"
git push
```

---

## 🚀 Local Development Setup

### Prerequisites
- Java 21+
- Maven 3.8+
- MySQL 8+
- MongoDB 7+

### Step 1 — Start Databases

```bash
# MySQL — create databases
mysql -u root -p -e "CREATE DATABASE user_db; CREATE DATABASE product_db;"

# MongoDB — starts automatically
sudo systemctl start mongod
```

### Step 2 — Start Services in Order

Always start in this order (each service depends on the previous):

```bash
# 1. Config Server
cd config-server && mvn spring-boot:run

# 2. Eureka Server (new terminal)
cd eureka-server && mvn spring-boot:run

# 3. API Gateway (new terminal)
cd api-gateway && mvn spring-boot:run

# 4. Microservices (new terminals each)
cd user-service && mvn spring-boot:run
cd product-service && mvn spring-boot:run
cd order-service && mvn spring-boot:run
```

### Step 3 — Open Frontend

```bash
# Just open in browser
open frontend/index.html
# Or serve with any static server:
cd frontend && npx serve .
```

---

## ☁️ GCP Deployment Guide

### GCP Resources Required

| Resource | Purpose |
|---|---|
| VM Instance Groups | Auto-scaling microservice VMs |
| VM Instance Templates | Template for scaling new VMs |
| Disk Images | Custom images with Java + app |
| Health Checks | Monitor service health |
| Cloud DNS | Domain name resolution |
| Load Balancer | Distribute traffic to VMs |
| Cloud NAT Gateway | Outbound internet for private VMs |
| Cloud SQL | Managed MySQL for production |
| Firestore / MongoDB | Order data storage |
| Cloud Storage Buckets | Product image storage |
| Cloud Router | VPC routing |
| VPC Network | Isolated network |
| Firewall Rules | Port access control |

### Step 1 — Create VPC Network

```bash
gcloud compute networks create eca-vpc --subnet-mode=custom
gcloud compute networks subnets create eca-subnet \
  --network=eca-vpc --region=us-central1 --range=10.0.0.0/24
```

### Step 2 — Firewall Rules

```bash
# Allow health checks
gcloud compute firewall-rules create eca-allow-health-check \
  --network=eca-vpc --allow=tcp:8080,tcp:8081,tcp:8082,tcp:8083,tcp:8761,tcp:8888 \
  --source-ranges=130.211.0.0/22,35.191.0.0/16

# Allow internal traffic
gcloud compute firewall-rules create eca-allow-internal \
  --network=eca-vpc --allow=all --source-ranges=10.0.0.0/24
```

### Step 3 — Create VM Instance Template

```bash
gcloud compute instance-templates create eca-template \
  --machine-type=e2-medium \
  --image-family=debian-11 \
  --image-project=debian-cloud \
  --network=eca-vpc \
  --subnet=eca-subnet \
  --tags=eca-service \
  --metadata-from-file=startup-script=scripts/setup-vm.sh
```

### Step 4 — Create Instance Groups

```bash
# Platform services (Config + Eureka) — 2 instances for HA
gcloud compute instance-groups managed create eca-platform-group \
  --template=eca-template --size=2 --zone=us-central1-a

# Microservices group — auto-scaling
gcloud compute instance-groups managed create eca-services-group \
  --template=eca-template --size=2 --zone=us-central1-a

# Configure autoscaling
gcloud compute instance-groups managed set-autoscaling eca-services-group \
  --max-num-replicas=5 --min-num-replicas=2 \
  --target-cpu-utilization=0.6 --zone=us-central1-a
```

### Step 5 — Cloud SQL (MySQL)

```bash
gcloud sql instances create eca-mysql \
  --database-version=MYSQL_8_0 \
  --tier=db-f1-micro \
  --region=us-central1

gcloud sql databases create user_db --instance=eca-mysql
gcloud sql databases create product_db --instance=eca-mysql
```

Update `user-service.yml` and `product-service.yml` in config-server with Cloud SQL IP.

### Step 6 — Cloud Storage Bucket

```bash
gsutil mb -l us-central1 gs://eca-product-images
gsutil iam ch allUsers:objectViewer gs://eca-product-images
```

Update `product-service.yml`:
```yaml
spring.cloud.gcp.storage.bucket-name: eca-product-images
```

### Step 7 — Build and Deploy

```bash
# Build all JARs
chmod +x scripts/build-all.sh
./scripts/build-all.sh

# SSH into VM and run setup
gcloud compute ssh <vm-name> --zone=us-central1-a

# On the VM:
bash /tmp/setup-vm.sh

# Copy JARs (from local)
gcloud compute scp --recurse */target/*.jar <vm-name>:/opt/eca/ --zone=us-central1-a

# On VM — start with PM2
cp ecosystem.config.js /opt/eca/
pm2 start /opt/eca/ecosystem.config.js
pm2 save

# Verify
pm2 monit
```

### Step 8 — Load Balancer + Health Checks

```bash
# Create health check
gcloud compute health-checks create http eca-health-check \
  --port=8080 --request-path=/actuator/health

# Create backend service
gcloud compute backend-services create eca-backend \
  --health-checks=eca-health-check --global

# Add instance group
gcloud compute backend-services add-backend eca-backend \
  --instance-group=eca-services-group \
  --instance-group-zone=us-central1-a --global

# Create URL map and forwarding rule
gcloud compute url-maps create eca-url-map --default-service=eca-backend
gcloud compute target-http-proxies create eca-proxy --url-map=eca-url-map
gcloud compute forwarding-rules create eca-frontend-rule \
  --global --target-http-proxy=eca-proxy --ports=80
```

---

## 🔌 API Reference

### User Service (`/api/users`)

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/users` | Get all users |
| `GET` | `/api/users/{id}` | Get user by ID |
| `POST` | `/api/users` | Create new user |
| `PUT` | `/api/users/{id}` | Update user |
| `DELETE` | `/api/users/{id}` | Delete user |

### Product Service (`/api/products`)

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/products` | Get all products |
| `GET` | `/api/products/{id}` | Get product by ID |
| `GET` | `/api/products?category=X` | Filter by category |
| `GET` | `/api/products?search=X` | Search by name |
| `POST` | `/api/products` | Create product (JSON) |
| `POST` | `/api/products/with-image` | Create with GCS image upload |
| `PUT` | `/api/products/{id}` | Update product |
| `DELETE` | `/api/products/{id}` | Delete product |

### Order Service (`/api/orders`)

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/orders` | Get all orders |
| `GET` | `/api/orders/{id}` | Get order by ID |
| `GET` | `/api/orders?userId=X` | Get orders by user |
| `GET` | `/api/orders?status=PENDING` | Filter by status |
| `POST` | `/api/orders` | Place new order |
| `PATCH` | `/api/orders/{id}/status` | Update order status |
| `DELETE` | `/api/orders/{id}` | Delete order |

---

## 📋 PM2 Commands

```bash
pm2 start ecosystem.config.js     # Start all services
pm2 stop all                       # Stop all services
pm2 restart all                    # Restart all services
pm2 reload all                     # Zero-downtime reload
pm2 monit                          # Live monitoring dashboard
pm2 logs                           # View all logs
pm2 logs user-service              # View specific service logs
pm2 list                           # List all processes
pm2 save                           # Save process list (survives reboot)
pm2 startup                        # Generate startup script
```

---

## 👨‍💻 Author

