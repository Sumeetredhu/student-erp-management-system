# Student ERP Management System

A desktop Student ERP (academic management) application built with **Java Swing** and **MySQL**, developed as the final project for the Advanced Programming course at IIIT-Delhi. It supports role-based access for administrators, instructors, and students, covering course management, enrollments, grading, and reporting.

## Features

**Admin**
- Manage user accounts (create, activate/deactivate, reset passwords)
- Manage students, instructors, courses, and sections
- View system-wide reports and notifications
- Application settings, including maintenance mode
- Database backup

**Instructor**
- View assigned sections and rosters
- Enter and update grades via an interactive gradebook
- Import grades in bulk
- Post notifications to students

**Student**
- View enrollments, timetable, and transcript
- View grades per course
- Manage account/password

**Shared**
- Secure login with bcrypt password hashing (`jBCrypt`)
- Role-based dashboards (Admin / Instructor / Student)
- In-app notifications

## Tech Stack

| Layer       | Technology                                   |
|-------------|-----------------------------------------------|
| UI          | Java Swing                                    |
| Language    | Java 17                                       |
| Database    | MySQL 8                                       |
| Connection pooling | HikariCP                               |
| DB driver   | MySQL Connector/J                             |
| Password hashing | jBCrypt                                  |
| Build tool  | Maven                                         |
| Logging     | SLF4J (simple binding)                        |

## Project Structure

```
AP FINAL PROJECT/
├── docs/                          # Project report and test plan
├── src/main/java/com/example/
│   ├── data/                      # DB connection pooling + per-entity DB access (DAO-style)
│   ├── domain/                    # Plain data objects (getters/setters) for each entity
│   ├── service/                   # Business logic layered on top of data access
│   ├── ui/                        # Swing screens (login, dashboards, CRUD forms)
│   ├── Main.java                  # Application entry point
│   ├── PasswordHelpingService.java
│   └── UserSession.java
├── src/main/resources/
│   ├── auth.sql                   # Schema + seed data for the Auth database
│   ├── student.sql                # Schema + seed data for the Student (ERP) database
│   └── db.properties.example      # Template for local DB credentials
└── pom.xml
```

## Prerequisites

- JDK 17+
- Maven 3.6+
- MySQL Server 8.x running locally (or reachable over the network)

## Setup

1. **Clone the repo**

   ```bash
   git clone https://github.com/sumeetredhu17/student-erp-management-system.git
   cd student-erp-management-system
   ```

2. **Configure database credentials**

   Copy the example properties file and fill in your local MySQL credentials:

   ```bash
   cp src/main/resources/db.properties.example src/main/resources/db.properties
   ```

   Edit `src/main/resources/db.properties`:

   ```properties
   db.host=localhost
   db.port=3306
   db.user=root
   db.password=your_mysql_password_here
   ```

   This file is git-ignored and must have `CREATE DATABASE` privileges — on first run, the app automatically creates and seeds the `Auth` and `Student` databases from `auth.sql` / `student.sql` if they don't already exist.

3. **Build**

   ```bash
   mvn clean compile
   ```

## Running the App

**Via Maven:**

```bash
mvn compile exec:java
```

**Via an IDE (IntelliJ IDEA, etc.):** open the project as a Maven project and run `com.example.Main`.

## Documentation

- [Project Report](docs/Project%20Report.pdf)
- [Test Plan](docs/Test%20Plan.pdf)

## Contributors

- Sumeet Redhu (2024569)
- Vasu Mehta (2024610)
