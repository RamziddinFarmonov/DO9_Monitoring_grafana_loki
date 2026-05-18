# Monitoring - Report

## Part 1. Getting metrics and logs

### Vazifa talablari:
1. Docker Swarm sozlash
2. Micrometer yordamida metrika kollektorlarini yozish:
   - RabbitMQ ga yuborilgan xabarlar soni
   - RabbitMQ da qayta ishlangan xabarlar soni
   - Bronlar soni
   - Gateway ga kelgan so'rovlar soni
   - Foydalanuvchi autentifikatsiya so'rovlari soni
3. Loki yordamida loglarni qo'shish
4. Docker Swarm uchun Prometheus, Loki, node_exporter, blackbox_exporter, cAdvisor xizmatlarini o'rnatish

---

### 1. Docker Swarm sozlash

Docker o'rnatildi va Swarm rejimi ishga tushirildi:

```bash
docker swarm init
```

---

### 2. Micrometer metrika kollektorlari

#### 2.1 pom.xml ga Micrometer va Actuator qo'shish

Har bir service ning `pom.xml` fayliga quyidagi dependency lar qo'shildi:

![](screenshots/part1/3.png)

#### 2.2 application.properties sozlamalari

Har bir service ning `application.properties` fayliga qo'shildi:

![](screenshots/part1/2.png)


#### 2.3 Metrika kodlari

**QueueProducer.java** — RabbitMQ metrikalar:

```java
private final Counter messagesSentCounter;
private final Counter messagesProcessedCounter;

public QueueProducer(MeterRegistry meterRegistry) {
    this.messagesSentCounter = Counter.builder("rabbitmq.messages.sent")
            .description("Number of messages sent to RabbitMQ")
            .register(meterRegistry);
    this.messagesProcessedCounter = Counter.builder("rabbitmq.messages.processed")
            .description("Number of messages processed in RabbitMQ")
            .register(meterRegistry);
}
```

**BookingServiceImplementation.java** — bronlar metrikasi:

```java
private final Counter bookingsCounter;

public BookingServiceImplementation(MeterRegistry meterRegistry) {
    this.bookingsCounter = Counter.builder("bookings.total")
            .description("Number of bookings")
            .register(meterRegistry);
}
```

**GatewayController.java** — gateway so'rovlari metrikasi:

```java
private final Counter gatewayRequestsCounter;

public GatewayController(MeterRegistry meterRegistry) {
    this.gatewayRequestsCounter = Counter.builder("gateway.requests.total")
            .description("Number of requests received at the gateway")
            .register(meterRegistry);
}
```

**SessionController.java** — autentifikatsiya so'rovlari metrikasi:

```java
private final Counter authRequestsCounter;

public SessionController(MeterRegistry meterRegistry) {
    this.authRequestsCounter = Counter.builder("auth.requests.total")
            .description("Number of user authorization requests")
            .register(meterRegistry);
}
```

---




### 3. Loki — loglarni yig'ish

#### 3.1 pom.xml ga Loki dependency qo'shish

```xml
<dependency>
    <groupId>com.github.loki4j</groupId>
    <artifactId>loki-logback-appender</artifactId>
    <version>1.4.1</version>
</dependency>
```
    

![](screenshots/part1/5.png)
   


#### 3.2 logback-spring.xml yaratish

Har bir service uchun `src/main/resources/logback-spring.xml` fayli yaratildi:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>
    <appender name="LOKI" class="com.github.loki4j.logback.Loki4jAppender">
        <http>
            <url>http://loki:3100/loki/api/v1/push</url>
        </http>
        <format>
            <label>
                <pattern>app=booking-service,host=${HOSTNAME}</pattern>
            </label>
            <message>
                <pattern>%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n</pattern>
            </message>
        </format>
    </appender>
    <root level="INFO">
        <appender-ref ref="LOKI"/>
        <appender-ref ref="CONSOLE"/>
    </root>
</configuration>
```

---

### 4. Monitoring Stack

#### 4.1 prometheus.yml konfiguratsiyasi

```yaml
global:
  scrape_interval: 15s

scrape_configs:
  - job_name: 'booking-service'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['booking-service:8083']
  - job_name: 'gateway-service'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['gateway-service:8087']
  - job_name: 'session-service'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['session-service:8081']
  - job_name: 'node-exporter'
    static_configs:
      - targets: ['node-exporter:9100']
  - job_name: 'cadvisor'
    static_configs:
      - targets: ['cadvisor:8080']
  - job_name: 'blackbox'
    metrics_path: /probe
    params:
      module: [http_2xx]
    static_configs:
      - targets:
          - https://google.com
```

#### 4.2 Prometheus 9090 portda ishlashi

<!-- SCREENSHOT: localhost:9090/targets - hammasi UP holati -->
![Prometheus Targets](screenshots/part1/image.png)

---

#### 4.3 Actuator/prometheus endpoint

<!-- SCREENSHOT: localhost:8087/actuator/prometheus -->
![Actuator Prometheus](screenshots/part1/4.png)

---


#### 4.4 gateway_requests_total metrikasi Prometheus da

<!-- SCREENSHOT: Prometheus query - bookings_total -->
![Bookings Metric](screenshots/part1/6.png)

---


---



## Part 2. Visualization

### Vazifa talablari:
Grafana ni monitoring stackka qo'shish va barcha metrikalarni dashboard orqali vizualizatsiya qilish.

---

### 1. Grafana ni docker-compose.yml ga qo'shish

`docker-compose.yml` ga quyidagi service qo'shildi:

```yaml
grafana:
  image: grafana/grafana:latest
  ports:
    - "3000:3000"
  environment:
    - GF_SECURITY_ADMIN_USER=admin
    - GF_SECURITY_ADMIN_PASSWORD=admin
  volumes:
    - grafana-data:/var/lib/grafana
  networks:
    - monitoring
```

Ishga tushirish:
```bash
docker compose up -d grafana
```

Grafana `http://localhost:3000` da ishlaydi. Login: `admin` / Parol: `admin`

<!-- SCREENSHOT: Grafana login sahifasi yoki data sources -->
![Grafana Data Sources](screenshots/part2/grafana.png)

---

### 2. Data Source larni ulash

**Connections → Data sources → Add data source** orqali:

- **Prometheus**: URL `http://prometheus:9090`   

- **Loki**: URL `http://loki:3100`

![alt text](screenshots/part2/prometheus_loki.png)

Ikkalasi ham "Successfully queried" natijasi berdi.

---

### 3. Monitoring Dashboard

**Dashboards → New → New dashboard** orqali `Monitoring Dashboard` yaratildi.

Qo'shilgan panellar:

| Panel nomi | Query | Turi |
|---|---|---|
| Auth Requests | `auth_requests_total` | Stat |
| Number of Bookings | `bookings_total` | Stat |
| Messages Sent to RabbitMQ | `rabbitmq_messages_sent_total` | Stat |
| Messages Processed in RabbitMQ | `rabbitmq_messages_processed_total` | Stat |
| Gateway Requests | `gateway_requests_total` | Stat |
| Number of CPUs | `count(node_cpu_seconds_total{mode="idle"})` | Stat |
| Available Memory | `node_memory_MemAvailable_bytes` | Gauge |
| Used Memory | `node_memory_MemTotal_bytes - node_memory_MemAvailable_bytes` | Gauge |
| Google.com Availability | `probe_success{job="blackbox"}` | Stat |
| CPU Usage by Service | `sum(rate(process_cpu_seconds_total[1m])) by (job) * 100` | Time series |
| Number of Nodes | `count(up{job="node-exporter"})` | Stat |
| Number of Containers | `count(container_last_seen{image!=""})` | Stat |
| Number of Stacks | `count(container_last_seen{container_label_com_docker_stack_namespace!=""})` | Stat |
| CPU Usage by Cores and Nodes | `100 - (avg by (cpu) (rate(node_cpu_seconds_total{mode="idle"}[1m])) * 100)` | Time series |
| Application Logs | `{app="booking-service"}` (Loki) | Logs |

<!-- SCREENSHOT: To'liq dashboard -->   
![](screenshots/part2/result.png)

<!-- SCREENSHOT: Application Logs paneli yaqindan -->
![Application Logs](screenshots/part2/logs.png)


---

## Part 3. Critical event monitoring

### Vazifa talablari:
Alert Manager ni deploy qilish, 3 ta critical event qo'shish va email/Telegram bildirishnomalarini sozlash.

---

### 1. Alert Manager ni docker-compose.yml ga qo'shish

```yaml
alertmanager:
  image: prom/alertmanager:latest
  ports:
    - "9093:9093"
  volumes:
    - ./alertmanager.yml:/etc/alertmanager/alertmanager.yml
  command:
    - '--config.file=/etc/alertmanager/alertmanager.yml'
  networks:
    - monitoring
```

Ishga tushirish:
```bash
docker compose up -d alertmanager
```

Alert Manager `http://localhost:9093` da ishlaydi.

---

### 2. alerts.yml — Critical eventlar

```yaml
groups:
  - name: critical_alerts
    rules:
      - alert: LowMemory
        expr: node_memory_MemAvailable_bytes < 100000000
        for: 1m
        labels:
          severity: critical
        annotations:
          summary: "Available memory is less than 100MB"

      - alert: HighRAMUsage
        expr: (node_memory_MemTotal_bytes - node_memory_MemAvailable_bytes) > 1073741824
        for: 1m
        labels:
          severity: critical
        annotations:
          summary: "Used RAM is more than 1GB"

      - alert: HighCPUUsage
        expr: sum(rate(process_cpu_seconds_total[1m])) by (job) * 100 > 10
        for: 1m
        labels:
          severity: critical
        annotations:
          summary: "CPU usage for service exceeds 10%"
```

---

### 3. alertmanager.yml — Bildirishnoma sozlamalari

Telegram va email orqali bildirishnomalar sozlandi:

```yaml
global:
  resolve_timeout: 5m

route:
  group_by: ['alertname']
  group_wait: 10s
  group_interval: 10s
  repeat_interval: 1h
  receiver: 'combined'

receivers:
  - name: 'combined'
    telegram_configs:
      - bot_token: '<BOT_TOKEN>'
        chat_id: <CHAT_ID>
        message: '{{ range .Alerts }}{{ .Annotations.summary }}{{ end }}'
    email_configs:
      - to: '<EMAIL>'
        from: '<EMAIL>'
        smarthost: 'smtp.gmail.com:587'
```

---

### 4. prometheus.yml ga alerting qo'shish

```yaml
alerting:
  alertmanagers:
    - static_configs:
        - targets:
          - alertmanager:9093

rule_files:
  - "alerts.yml"
```

---

### 5. Natijalar

Prometheus da alertlar PENDING → FIRING holatiga o'tdi:

## SCREENSHOT: Prometheus alerts PENDING holati

![Alerts Pending](screenshots/part3/pending.png)

## SCREENSHOT: Prometheus alerts FIRING holati   

![Alerts Firing](screenshots/part3/fring.png)

## SCREENSHOT: Telegram ga kelgan xabarlar 

![Telegram Notifications](screenshots/part3/telegramBot.png)

## SCREENSHOT: Alert Manager localhost:9093

![Alert Manager](screenshots/part3/alertmanager.png)

