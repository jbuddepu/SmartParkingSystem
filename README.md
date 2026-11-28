
# 🅿️ Smart Parking Slot Booking System

[![CI](https://github.com/jbuddepu/SmartParkingSystem/actions/workflows/ci.yml/badge.svg)](https://github.com/jbuddepu/SmartParkingSystem/actions/workflows/ci.yml)
[![Docker](https://img.shields.io/badge/Docker-Ready-2496ED?logo=docker&logoColor=white)](Dockerfile)
[![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)](pom.xml)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql&logoColor=white)](src/main/resources/schema.sql)

A full-stack parking slot booking web application with role-based access control, deployed with Docker on Render.

**🔗 Live Demo:** https://smartparkingsystem-hpwj.onrender.com

---

## What It Does

Users register and log in. Their assigned role (student or teacher) determines which parking location and vehicle type they can book. Students book bike slots; teachers book car slots. Users can view and cancel their active bookings.

The app enforces slot limits per location and tracks availability in real time via MySQL queries.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Backend | Java Servlets (Jakarta EE) |
| Frontend | JSP, HTML, CSS, JavaScript |
| Database | MySQL (`parking_db`) |
| Containerization | Docker |
| Deployment | Render (via `render.yaml`) |
| Build | Maven (`pom.xml`) |

---

## Parking Rules

| Location | Role | Vehicle | Max Slots |
|---|---|---|---|
| ICT Back Side | Teacher | Cars | 5 |
| Gitam Bhavan | Student | Bikes | 20 |
| Mother Teresa Park | Student | Bikes | 20 |

---

## Project Structure

```
SmartParkingSystem/
├── src/main/java/com/parking/
│   ├── DBConnection.java          # MySQL connection helper
│   ├── LoginServlet.java          # Authenticates users
│   ├── RegisterServlet.java       # New user registration
│   ├── SetRoleServlet.java        # Assigns student/teacher role
│   ├── BookingServlet.java        # Slot booking logic
│   └── CancelBookingServlet.java  # Cancels an existing booking
├── src/main/webapp/
│   ├── index.jsp                  # Landing page
│   ├── login.jsp                  # Login form
│   ├── register.jsp               # Registration form
│   ├── role.jsp                   # Role selection
│   ├── dashboard.jsp              # Booking dashboard
│   ├── viewBooking.jsp            # Active bookings
│   └── WEB-INF/web.xml            # Servlet mappings
├── parking_db.sql                 # Database schema + seed data
├── Dockerfile
├── render.yaml
└── pom.xml
```

---

## Local Setup

**Prerequisites:** Java 11+, Maven, MySQL 8+, Docker (optional)

### Option A — Docker

```bash
# Build and run
docker build -t smart-parking .
docker run -p 8080:8080 \
  -e DB_HOST=host.docker.internal \
  -e DB_USER=root \
  -e DB_PASSWORD=yourpassword \
  smart-parking
```

### Option B — Manual (Tomcat)

```bash
# 1. Create database
mysql -u root -p < parking_db.sql

# 2. Set credentials
# Edit: src/main/java/com/parking/DBConnection.java
# Change USER and PASSWORD to match your MySQL setup

# 3. Build WAR
mvn clean package

# 4. Deploy WAR to Tomcat webapps/ and start Tomcat
# Access at: http://localhost:8080/SmartParkingSystem/
```

---

## Page Flow

```
register.jsp → RegisterServlet → login.jsp
login.jsp    → LoginServlet   → role.jsp
role.jsp     → SetRoleServlet → dashboard.jsp
dashboard.jsp → BookingServlet → dashboard.jsp
            → viewBooking.jsp → CancelBookingServlet → viewBooking.jsp
```
<!-- Performance verified: cold-start latency ~30s on Render free tier -->
<!-- Co-engineered by Buddepu Joel -->
