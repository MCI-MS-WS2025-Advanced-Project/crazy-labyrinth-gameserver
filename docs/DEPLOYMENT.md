# Deployment Guide

This guide covers deploying The Amazing Labyrinth game server to various environments, from local development to production.

## Deployment Overview

The game server is a Spring Boot application packaged as an executable JAR file. It can be deployed to:
- Local machines (development/testing)
- Virtual Machines (VMs)
- Cloud platforms (AWS, Azure, GCP)
- Container orchestration (Docker, Kubernetes)
- Platform-as-a-Service (Heroku, Cloud Foundry)

## Building for Production

### Creating an Executable JAR

```bash
# Clean build with tests
./mvnw clean package

# Skip tests (not recommended for production)
./mvnw clean package -DskipTests
```

The executable JAR will be created at:
```
target/gameserver-0.0.1.jar
```

### Verifying the Build

```bash
# Check JAR contents
jar tf target/gameserver-0.0.1.jar | head

# Verify main class
jar xf target/gameserver-0.0.1.jar META-INF/MANIFEST.MF
cat META-INF/MANIFEST.MF
```

## Running the Application

### Basic Execution

```bash
java -jar target/gameserver-0.0.1.jar
```

### With Custom Configuration

```bash
# Using external properties file
java -jar target/gameserver-0.0.1.jar \
  --spring.config.location=file:/path/to/application.properties

# Using environment-specific profile
java -jar target/gameserver-0.0.1.jar \
  --spring.profiles.active=prod

# Override specific properties
java -jar target/gameserver-0.0.1.jar \
  --game.server.websocket.port=8080 \
  --game.player-timeout.seconds=45
```

### Production JVM Options

```bash
java -Xms512m -Xmx1024m \
  -XX:+UseG1GC \
  -XX:MaxGCPauseMillis=200 \
  -Dfile.encoding=UTF-8 \
  -Djava.awt.headless=true \
  -jar target/gameserver-0.0.1.jar
```

**JVM Options Explained**:
- `-Xms512m`: Initial heap size
- `-Xmx1024m`: Maximum heap size
- `-XX:+UseG1GC`: Use G1 garbage collector (recommended for low-latency)
- `-XX:MaxGCPauseMillis=200`: Target max GC pause time
- `-Dfile.encoding=UTF-8`: Ensure UTF-8 encoding
- `-Djava.awt.headless=true`: Disable GUI subsystems

## Deployment Scenarios

### 1. Local Development

Already covered in main README. Use:
```bash
./mvnw spring-boot:run
```

### 2. Linux Server (Systemd)

#### Create Systemd Service

Create `/etc/systemd/system/labyrinth-gameserver.service`:

```ini
[Unit]
Description=Amazing Labyrinth Game Server
After=network.target

[Service]
Type=simple
User=gameserver
WorkingDirectory=/opt/labyrinth-gameserver
ExecStart=/usr/bin/java -jar /opt/labyrinth-gameserver/gameserver-0.0.1.jar
Restart=on-failure
RestartSec=10
StandardOutput=journal
StandardError=journal
SyslogIdentifier=labyrinth-gameserver

# Environment variables
Environment="JAVA_OPTS=-Xms512m -Xmx1024m -XX:+UseG1GC"
Environment="SPRING_PROFILES_ACTIVE=prod"

[Install]
WantedBy=multi-user.target
```

#### Deploy Steps

```bash
# Create user
sudo useradd -r -s /bin/false gameserver

# Create directory
sudo mkdir -p /opt/labyrinth-gameserver
sudo chown gameserver:gameserver /opt/labyrinth-gameserver

# Copy JAR and config
sudo cp target/gameserver-0.0.1.jar /opt/labyrinth-gameserver/
sudo cp application-prod.properties /opt/labyrinth-gameserver/
sudo chown gameserver:gameserver /opt/labyrinth-gameserver/*

# Install and start service
sudo systemctl daemon-reload
sudo systemctl enable labyrinth-gameserver
sudo systemctl start labyrinth-gameserver

# Check status
sudo systemctl status labyrinth-gameserver

# View logs
sudo journalctl -u labyrinth-gameserver -f
```

### 3. Docker Deployment

#### Create Dockerfile

Create `Dockerfile` in project root:

```dockerfile
# Multi-stage build
FROM eclipse-temurin:25-jdk-alpine AS builder

WORKDIR /app
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .
COPY src src

# Build application
RUN ./mvnw clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:25-jre-alpine

WORKDIR /app

# Create non-root user
RUN addgroup -S gameserver && adduser -S gameserver -G gameserver

# Copy JAR from builder
COPY --from=builder /app/target/gameserver-0.0.1.jar app.jar

# Copy configuration (optional)
COPY application-prod.properties /app/config/application.properties

# Switch to non-root user
USER gameserver

# Expose port
EXPOSE 9000

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
  CMD wget --quiet --tries=1 --spider http://localhost:9000/actuator/health || exit 1

# Run application
ENTRYPOINT ["java", "-jar", "app.jar"]
CMD ["--spring.config.additional-location=/app/config/"]
```

#### Build and Run Docker Image

```bash
# Build image
docker build -t labyrinth-gameserver:1.0.0 .

# Run container
docker run -d \
  --name labyrinth-gameserver \
  -p 9000:9000 \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e GAME_PLAYER_TIMEOUT_SECONDS=30 \
  --restart unless-stopped \
  labyrinth-gameserver:1.0.0

# View logs
docker logs -f labyrinth-gameserver

# Stop container
docker stop labyrinth-gameserver

# Remove container
docker rm labyrinth-gameserver
```

#### Docker Compose

Create `docker-compose.yml`:

```yaml
version: '3.8'

services:
  gameserver:
    build: .
    image: labyrinth-gameserver:1.0.0
    container_name: labyrinth-gameserver
    ports:
      - "9000:9000"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - GAME_SERVER_WEBSOCKET_PORT=9000
      - GAME_PLAYER_TIMEOUT_SECONDS=30
      - LOGGING_LEVEL_MCI_DIBSE_CRAZYLABYRINTH=INFO
    restart: unless-stopped
    healthcheck:
      test: ["CMD", "wget", "--quiet", "--tries=1", "--spider", "http://localhost:9000/actuator/health"]
      interval: 30s
      timeout: 3s
      retries: 3
      start_period: 40s
    networks:
      - gameserver-network

networks:
  gameserver-network:
    driver: bridge
```

Run with Docker Compose:
```bash
docker-compose up -d
docker-compose logs -f
docker-compose down
```

### 4. Kubernetes Deployment

#### Create Kubernetes Manifests

**Deployment** (`k8s-deployment.yaml`):

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: labyrinth-gameserver
  labels:
    app: labyrinth-gameserver
spec:
  replicas: 1
  selector:
    matchLabels:
      app: labyrinth-gameserver
  template:
    metadata:
      labels:
        app: labyrinth-gameserver
    spec:
      containers:
      - name: gameserver
        image: labyrinth-gameserver:1.0.0
        ports:
        - containerPort: 9000
          name: websocket
        env:
        - name: SPRING_PROFILES_ACTIVE
          value: "prod"
        - name: GAME_PLAYER_TIMEOUT_SECONDS
          value: "30"
        resources:
          requests:
            memory: "512Mi"
            cpu: "500m"
          limits:
            memory: "1Gi"
            cpu: "1000m"
        livenessProbe:
          httpGet:
            path: /actuator/health
            port: 9000
          initialDelaySeconds: 60
          periodSeconds: 10
        readinessProbe:
          httpGet:
            path: /actuator/health
            port: 9000
          initialDelaySeconds: 30
          periodSeconds: 5
```

**Service** (`k8s-service.yaml`):

```yaml
apiVersion: v1
kind: Service
metadata:
  name: labyrinth-gameserver
spec:
  type: LoadBalancer
  selector:
    app: labyrinth-gameserver
  ports:
  - protocol: TCP
    port: 9000
    targetPort: 9000
    name: websocket
```

**ConfigMap** (`k8s-configmap.yaml`):

```yaml
apiVersion: v1
kind: ConfigMap
metadata:
  name: gameserver-config
data:
  application.properties: |
    game.server.websocket.port=9000
    game.player-timeout.seconds=30
    logging.level.mci.dibse.crazylabyrinth=INFO
```

#### Deploy to Kubernetes

```bash
# Apply manifests
kubectl apply -f k8s-configmap.yaml
kubectl apply -f k8s-deployment.yaml
kubectl apply -f k8s-service.yaml

# Check status
kubectl get pods
kubectl get services

# View logs
kubectl logs -f deployment/labyrinth-gameserver

# Scale (if supporting multiple games in future)
kubectl scale deployment labyrinth-gameserver --replicas=3

# Delete deployment
kubectl delete -f k8s-deployment.yaml
```

### 5. Cloud Platform Deployments

#### AWS EC2

1. Launch EC2 instance (Ubuntu 22.04 LTS)
2. Install Java 25
3. Follow "Linux Server (Systemd)" instructions above
4. Configure Security Group to allow port 9000

#### AWS ECS (Fargate)

1. Build and push Docker image to ECR
2. Create ECS Task Definition with container
3. Create ECS Service with Load Balancer
4. Configure security groups and target groups

#### Azure App Service

```bash
# Login to Azure
az login

# Create resource group
az group create --name labyrinth-rg --location eastus

# Create App Service plan
az appservice plan create \
  --name labyrinth-plan \
  --resource-group labyrinth-rg \
  --is-linux \
  --sku B1

# Create web app
az webapp create \
  --resource-group labyrinth-rg \
  --plan labyrinth-plan \
  --name labyrinth-gameserver \
  --runtime "JAVA:25-java25"

# Deploy JAR
az webapp deploy \
  --resource-group labyrinth-rg \
  --name labyrinth-gameserver \
  --src-path target/gameserver-0.0.1.jar \
  --type jar
```

#### Google Cloud Run

```bash
# Build and push to Container Registry
gcloud builds submit --tag gcr.io/PROJECT_ID/labyrinth-gameserver

# Deploy to Cloud Run
gcloud run deploy labyrinth-gameserver \
  --image gcr.io/PROJECT_ID/labyrinth-gameserver \
  --platform managed \
  --region us-central1 \
  --allow-unauthenticated \
  --port 9000
```

#### Heroku

Create `Procfile`:
```
web: java -jar target/gameserver-0.0.1.jar --server.port=$PORT
```

Deploy:
```bash
heroku create labyrinth-gameserver
git push heroku main
heroku logs --tail
```

## Reverse Proxy Setup

### Nginx Configuration

For production, use Nginx as reverse proxy for:
- SSL/TLS termination
- Load balancing
- WebSocket upgrades

Create `/etc/nginx/sites-available/labyrinth`:

```nginx
upstream gameserver {
    server 127.0.0.1:9000;
}

server {
    listen 80;
    server_name game.yourdomain.com;

    # Redirect to HTTPS
    return 301 https://$server_name$request_uri;
}

server {
    listen 443 ssl http2;
    server_name game.yourdomain.com;

    ssl_certificate /etc/letsencrypt/live/game.yourdomain.com/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/game.yourdomain.com/privkey.pem;

    # WebSocket proxy
    location /game {
        proxy_pass http://gameserver;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_read_timeout 86400;
    }
}
```

Enable and restart:
```bash
sudo ln -s /etc/nginx/sites-available/labyrinth /etc/nginx/sites-enabled/
sudo nginx -t
sudo systemctl restart nginx
```

### Apache Configuration

```apache
<VirtualHost *:443>
    ServerName game.yourdomain.com

    SSLEngine on
    SSLCertificateFile /etc/letsencrypt/live/game.yourdomain.com/fullchain.pem
    SSLCertificateKeyFile /etc/letsencrypt/live/game.yourdomain.com/privkey.pem

    ProxyPreserveHost On
    ProxyPass /game ws://localhost:9000/game
    ProxyPassReverse /game ws://localhost:9000/game
</VirtualHost>
```

## SSL/TLS Configuration

### Using Let's Encrypt

```bash
# Install certbot
sudo apt-get install certbot python3-certbot-nginx

# Obtain certificate
sudo certbot --nginx -d game.yourdomain.com

# Auto-renewal (crontab)
0 0 * * * certbot renew --quiet
```

### WebSocket Secure (WSS)

Update client connection to:
```
wss://game.yourdomain.com/game
```

Update configuration:
```properties
management.server.uri=wss://game.yourdomain.com/game
```

## Monitoring and Logging

### Centralized Logging

#### Logstash/Elasticsearch/Kibana (ELK)

Configure logback to send logs:

Create `logback-spring.xml`:
```xml
<configuration>
    <appender name="LOGSTASH" class="net.logstash.logback.appender.LogstashTcpSocketAppender">
        <destination>logstash.yourdomain.com:5000</destination>
        <encoder class="net.logstash.logback.encoder.LogstashEncoder"/>
    </appender>

    <root level="INFO">
        <appender-ref ref="LOGSTASH"/>
    </root>
</configuration>
```

#### Syslog

```properties
logging.pattern.console=%d{yyyy-MM-dd HH:mm:ss} - %msg%n
logging.file.name=/var/log/labyrinth-gameserver/application.log
```

Configure log rotation in `/etc/logrotate.d/labyrinth-gameserver`:
```
/var/log/labyrinth-gameserver/*.log {
    daily
    rotate 7
    compress
    delaycompress
    missingok
    notifempty
    create 0644 gameserver gameserver
}
```

### Application Monitoring

#### Spring Boot Actuator

Add dependency to `pom.xml`:
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
```

Configure in `application-prod.properties`:
```properties
management.endpoints.web.exposure.include=health,info,metrics
management.endpoint.health.show-details=when-authorized
```

#### Prometheus + Grafana

Add Micrometer dependency:
```xml
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-registry-prometheus</artifactId>
</dependency>
```

Configure:
```properties
management.endpoints.web.exposure.include=prometheus
management.metrics.export.prometheus.enabled=true
```

## Backup and Recovery

### State Backup

Current implementation uses in-memory storage (no persistence). For production:

1. **Implement persistence layer**
2. **Regular backups** of game state
3. **Disaster recovery plan**

### Configuration Backup

```bash
# Backup configuration
cp /opt/labyrinth-gameserver/application.properties \
   /opt/labyrinth-gameserver/application.properties.bak

# Version control
git add application-prod.properties
git commit -m "Production config backup"
```

## Performance Tuning

### JVM Tuning

```bash
# Large heap for many concurrent games
-Xms2g -Xmx4g

# Low-latency GC
-XX:+UseZGC
-XX:MaxGCPauseMillis=50

# GC logging
-Xlog:gc*:file=/var/log/gameserver/gc.log:time,uptime:filecount=5,filesize=100M
```

### Connection Limits

```properties
# Increase max connections (if needed)
server.tomcat.max-connections=1000
server.tomcat.threads.max=200
```

### WebSocket Tuning

```properties
# Larger message buffer for big game states
spring.websocket.message-size-limit=1048576
spring.websocket.send-buffer-size=524288
```

## Security Hardening

### Production Checklist

- [ ] Use HTTPS/WSS only
- [ ] Set specific CORS origins
- [ ] Enable firewall (only 80, 443, 22)
- [ ] Run as non-root user
- [ ] Keep Java updated
- [ ] Limit resource usage
- [ ] Enable audit logging
- [ ] Use secrets management (Vault, AWS Secrets Manager)
- [ ] Implement rate limiting
- [ ] Regular security scans

### Firewall Configuration (UFW)

```bash
sudo ufw default deny incoming
sudo ufw default allow outgoing
sudo ufw allow 22/tcp
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp
sudo ufw enable
```

## Troubleshooting Deployment

### Common Issues

**Port already in use**:
```bash
# Find process
sudo lsof -i :9000
# Kill process
sudo kill -9 PID
```

**Out of memory**:
```bash
# Increase heap size
-Xmx2048m
```

**WebSocket connection refused**:
- Check firewall rules
- Verify proxy configuration
- Check SSL certificates

**Slow performance**:
- Monitor GC logs
- Check CPU/memory usage
- Review application logs
- Enable profiling

### Health Check Endpoint

Once Actuator is added:
```bash
curl http://localhost:9000/actuator/health
```

## Rollback Procedure

```bash
# Stop current version
sudo systemctl stop labyrinth-gameserver

# Restore previous JAR
sudo cp /opt/labyrinth-gameserver/gameserver-0.0.1.jar.bak \
       /opt/labyrinth-gameserver/gameserver-0.0.1.jar

# Restore configuration
sudo cp /opt/labyrinth-gameserver/application.properties.bak \
       /opt/labyrinth-gameserver/application.properties

# Start service
sudo systemctl start labyrinth-gameserver
```

## Production Deployment Checklist

- [ ] Build tested on staging environment
- [ ] All tests passing
- [ ] Configuration reviewed and updated
- [ ] Secrets properly managed
- [ ] Monitoring configured
- [ ] Logging configured
- [ ] Backup strategy in place
- [ ] SSL certificates valid
- [ ] Firewall rules configured
- [ ] Health checks working
- [ ] Rollback procedure documented
- [ ] Team notified of deployment window

## Further Reading

- [Spring Boot Production-Ready Features](https://docs.spring.io/spring-boot/reference/actuator/index.html)
- [Docker Best Practices](https://docs.docker.com/develop/dev-best-practices/)
- [Kubernetes Production Best Practices](https://kubernetes.io/docs/setup/best-practices/)
- [WebSocket Security](https://owasp.org/www-community/vulnerabilities/WebSocket_Security)

