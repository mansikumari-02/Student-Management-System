# 🎓 Student Management System (SMS)
> A modern, premium full-stack enterprise-grade student administration platform engineered with **Java 17**, **Spring Boot 3**, **Spring Security**, and **Thymeleaf**. Designed with a beautiful custom neon-dark dashboard theme.

---

## 🌟 Key Highlights
* **Beautiful custom theme**: Breathtaking dark-neon UI customized with smooth gradients and glassmorphism elements.
* **Full CRUD Management**: Fully interactive dashboard to add, view, update, search, and delete student profiles.
* **Attendance Management**: Daily attendance tracking with built-in instant percentage calculations.
* **Subject Performance Tracking**: Integrated student gradebook supporting subject-wise mark entries, totals, averages, and dynamic academic report generation.
* **Secured Architecture**: Robust security context utilizing Spring Security, complete with salted BCrypt password hashing and custom UserDetailsService authentication.
* **Production-Ready Ops**: Fully containerized with a highly optimized `Dockerfile` and automated Jenkins pipeline configurations.

---

## 🛠️ Technology Stack & Architecture

```mermaid
graph TD
    A[Bootstrap 5 + Vanilla CSS Theme] -->|Thymeleaf Engine| B[Spring MVC Controllers]
    B -->|Spring Security Authentication| C[Spring Service Layer]
    C -->|Spring Data JPA| D[SQLite Embedded Database]
    E[Docker Container] --> F[Jenkins CI/CD Automation]
```

* **Backend Framework**: Spring Boot 3.2.0 (Java 17)
* **Security & Auth**: Spring Security 6 (Custom UserDetailsService, BCrypt hashing)
* **Persistence Layer**: Spring Data JPA & Hibernate
* **Database**: SQLite (Highly portable, file-based SQL storage)
* **Frontend Template Engine**: Thymeleaf & Bootstrap 5
* **DevOps / Deployment**: Docker & Jenkins CI/CD Pipelines

---

## 📸 Interface Showcases

### 💻 1. Main Admin Dashboard
Features dynamic real-time administrative metrics counters, custom neon icons, system technology stack cards, and quick actions menus.
![Admin Dashboard](https://raw.githubusercontent.com/mansikumari-02/Student-Management-System/main/src/main/resources/static/images/dashboard_preview.png)

### 👥 2. Active Students Directory
Features instant searches, paginated records list, and custom status indicators rendered on our custom-tailored dark glassmorphic table grids.
![Students Directory](https://raw.githubusercontent.com/mansikumari-02/Student-Management-System/main/src/main/resources/static/images/students_preview.png)

---

## 🚀 Quick Start Guide

### Prerequisites
* **Java**: SE Development Kit 17 or higher
* **Maven**: Version 3.8+
* **Docker**: (Optional, for containerized execution)

### 1. Build and Run Locally
Clone this repository and compile the source artifacts:

```bash
# Clone the repository
git clone https://github.com/mansikumari-02/Student-Management-System.git
cd Student-Management-System

# Compile and package the WAR file
mvn clean package

# Run the Spring Boot application
mvn spring-boot:run
```

Once started, navigate to [http://localhost:8080](http://localhost:8080) in your web browser.

---

### 2. Run Containerized (Docker)
This repository includes a multi-stage `Dockerfile` and `docker-compose.yml` for zero-configuration deployments:

```bash
# Build the Docker image
docker build -t student-management-system .

# Start the application using Docker Compose
docker-compose up -d
```

---

## 📂 Project Structure
```text
student-management-system/
├── src/
│   ├── main/
│   │   ├── java/com/sms/               # Application source code
│   │   │   ├── controller/             # Spring MVC controllers
│   │   │   ├── entity/                 # JPA database entities
│   │   │   ├── repository/             # Data access interfaces
│   │   │   ├── service/                # Business logic services
│   │   │   └── security/               # Spring Security configuration
│   │   └── resources/
│   │       ├── static/                 # Static assets (custom CSS, JS)
│   │       └── templates/              # Dynamic Thymeleaf views
├── Dockerfile                          # Multi-stage production container setup
├── docker-compose.yml                  # Local development orchestration setup
├── Jenkinsfile                         # Automated CI/CD pipeline script
├── schema.sql                          # Database schema & sample seed data
└── pom.xml                             # Maven project dependencies
```

---

## 🔒 Security Configuration
* Custom administration logins are securely verified against the database.
* Passwords are never stored in cleartext and are securely protected with **BCrypt salting**.
* Log statements and login interfaces are secured to hide sensitive administrator credentials.

---

## 📄 License
This project is open-source and available under the [MIT License](LICENSE). Developed with ❤️ by Mansi Kumari.
