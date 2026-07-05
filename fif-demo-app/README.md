# 🏍️ FIF Demo App v5 — Java 8 Edition

## ✅ Prerequisites
| Tools | Version | Download |
|-------|---------|----------|
| Java | 8 (JDK 1.8) | https://adoptium.net/temurin/releases/?version=8 |
| Maven | 3.8+ | https://maven.apache.org/download.cgi |
| Docker Desktop | 28+ | https://docker.com/products/docker-desktop |
| k6 | Latest | https://k6.io/docs/get-started/installation/ |
| OWASP ZAP | Latest (butuh Java 11+ untuk ZAP sendiri, app target tetap Java 8) | https://zaproxy.org |

⚠️ **PENTING**: Laptop trainee mungkin sudah punya JDK 11/17/21 terinstall.
Cek versi default dengan `java -version`. Kalau bukan Java 8, ada 2 opsi:
1. Install JDK 8 terpisah, lalu set `JAVA_HOME` saat menjalankan `mvn`
2. Gunakan tool seperti SDKMAN/jenv untuk switch versi Java per-project

## 🚀 Cara Jalankan

### Step 1 — Extract ZIP, masuk ke folder backend
```bash
cd fif-demo-app/backend
```

### Step 2 — Cek Java version
```bash
java -version
# Harus muncul: java version "1.8.x"
```

Kalau bukan 1.8, set JAVA_HOME sementara sebelum run:
```bash
# Windows (contoh path, sesuaikan)
set JAVA_HOME=C:\Program Files\Java\jdk1.8.0_xxx
set PATH=%JAVA_HOME%\bin;%PATH%

# Mac/Linux
export JAVA_HOME=$(/usr/libexec/java_home -v 1.8)
```

### Step 3 — Jalankan backend
```bash
mvn spring-boot:run
```
Tunggu sampai:
```
Started FifDemoApplication in X.XXX seconds
```

### Step 4 — Buka browser
```
http://localhost:8080
```

### Step 5 — Verifikasi
```
http://localhost:8080/actuator/health
→ { "status": "UP" }
```

## 🔑 Test Credentials
| Username | Password | Role |
|----------|----------|------|
| budi | password123 | USER (id=1) |
| siti | password123 | USER (id=2) |
| admin | password123 | ADMIN (id=3) |

## 🎯 SQL Injection Payloads
```
' OR '1'='1' --
' OR '1'='1
' OR 1=1--
```

## 🐳 Monitoring (Hari 2)
```bash
cd fif-demo-app
docker-compose up -d
```
- Grafana: http://localhost:3000 (admin / admin123)
- Prometheus: http://localhost:9090

## ⚡ Load Test
```bash
k6 run tests/load/load-test.js
```

## 📌 Technical Notes
- **H2 Database dipin ke versi 1.4.200** (bukan default 2.x dari Spring Boot 2.7.18).
  Alasan: H2 2.x memperkenalkan reserved keyword baru (`YEAR`, `ROLE`, `STATUS`)
  yang akan menyebabkan error saat membuat tabel jika nama kolom memakai kata-kata itu.
  H2 1.4.200 tidak punya masalah ini, sehingga skema database bisa pakai nama kolom asli.
- **Java 8** dipakai sesuai tech stack training (Spring 5.3.24 kompatibel).

## 🛑 Troubleshooting

**Port 8080 dipakai:**
```bash
# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F
# Mac/Linux
lsof -i :8080
kill -9 <PID>
```

**Error UnsupportedClassVersionError:**
Artinya project di-compile dengan Java versi lebih baru tapi dijalankan
dengan JRE Java 8. Jalankan `mvn clean` lalu `mvn spring-boot:run` lagi
dengan JAVA_HOME yang benar-benar mengarah ke JDK 8.
