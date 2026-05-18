# Monitoring Loyihasi

## Loyiha nima haqida?

Bu loyihada mavjud Spring Boot mikroservislar uchun **monitoring tizimi** 

Monitoring — bu ilovaning ishlash holatini real vaqtda kuzatib borish tizimi.

---

## Loyiha qanday ishlaydi?

```
Spring Boot Servicelar  →  Prometheus  →  Grafana (vizualizatsiya)
                                      →  AlertManager (bildirishnomalar)
Loglar  →  Loki  →  Grafana (loglarni ko'rish)
```

**Qisqacha:**
- Servicelar o'z metrikalarini (`/actuator/prometheus`) endpoint orqali chiqaradi
- Prometheus har 15 soniyada shu metrikalarni yig'ib saqlaydi
- Grafana Prometheus dan ma'lumot olib grafiklar ko'rsatadi
- Loki esa loglarni yig'adi
- AlertManager shartlar bajarilganda Telegram/Email ga xabar yuboradi

---

## Loyihada ishlatiladigan texnologiyalar

| Texnologiya | Vazifasi |
|---|---|
| **Docker Compose** | Barcha servicelarni birgalikda boshqarish |
| **Prometheus** | Metrikalarni yig'ish va saqlash |
| **Grafana** | Metrikalarni grafik ko'rinishida ko'rsatish |
| **Loki** | Loglarni yig'ish |
| **AlertManager** | Kritik hodisalar haqida xabar yuborish |
| **Micrometer** | Spring Boot da metrika yozish kutubxonasi |
| **node_exporter** | Server (CPU, RAM) metrikalarini yig'ish |
| **cAdvisor** | Docker container metrikalarini yig'ish |
| **blackbox_exporter** | Tashqi saytlar (google.com) mavjudligini tekshirish |

---

## Men nima o'rgandim?

**Docker bo'yicha:**
- Docker Swarm nima va uni qanday ishga tushirish
- Docker Compose bilan ko'p service deploy qilish
- Dockerfile yozish va Spring Boot ilovalarni containerga solish

**Monitoring bo'yicha:**
- Prometheus qanday ishlashi va metrikalarni qanday yig'ishi
- Grafana da dashboard va panellar yaratish
- Loki bilan loglarni yig'ish va Grafana da ko'rish
- AlertManager orqali Telegram va Email bildirishnomalarini sozlash

**Spring Boot bo'yicha:**
- Micrometer kutubxonasi bilan custom metrikalar (`Counter`) yozish
- Spring Actuator orqali metrikalarni expose qilish
- Logback va Loki integratsiyasi

---

## Loyiha tarkibi

```
src/
├── services/
│   ├── gateway-service      # Asosiy kirish nuqtasi
│   ├── booking-service      # Bronlash servisi
│   ├── session-service      # Autentifikatsiya
│   ├── hotel-service        # Mehmonxona ma'lumotlari
│   ├── loyalty-service      # Sodiqlik tizimi
│   ├── payment-service      # To'lov tizimi
│   └── report-service       # Hisobotlar
└── monitoring/
    ├── docker-compose.yml   # Barcha servicelar konfiguratsiyasi
    ├── prometheus.yml       # Prometheus konfiguratsiyasi
    ├── alerts.yml           # Alert qoidalari
    └── alertmanager.yml     # Bildirishnoma konfiguratsiyasi
```