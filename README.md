# GolfGear - Golf Equipment Rental & Booking System


## 1. Project Overview

GolfGear is a web application developed using Java and Spring Boot for managing golf equipment rentals and bookings.

The application allows users to browse equipment, make and manage bookings and view their profiles.
The administrators can manage equipment, bookings and user accounts.

## 2. Main Technologies

- Java 21
- Spring Boot 4.2.0
- Thymeleaf
- Spring Security
- Spring Data JPA
- PostgreSQL
- Maven
- JUnit 5 and Mockito

## 3. Main Features

- Equipment catalogue and management.
- Equipment rental bookings.
- Booking availability and status management.
- USER and ADMIN roles.
- User authentication and profile management.
- REST API for booking operations.
- Data validation and exception handling.

## 4. Database Setup

1. Install PostgreSQL and open pgAdmin.
2. Create a database named `golfgear_db`.
3. Configure the required environment variables:

```powershell
$env:DB_PASSWORD = "YOUR_POSTGRESQL_PASSWORD"
$env:APP_BOOTSTRAP_ADMIN_PASSWORD = "YOUR_ADMIN_PASSWORD"
```

4. Run the application once to allow Hibernate to create the database tables.
5. Execute the SQL script located at `db/init.sql` using pgAdmin Query Tool to insert the initial equipment categories.

Default database configuration:

- Database: `golfgear_db`
- Username: `postgres`
- Host: `localhost`
- Port: `5432`

## 5. Running the Application

Requirements: JDK 21 and PostgreSQL.

From the project root, run:

```powershell
.\mvnw.cmd spring-boot:run
```

Alternatively, run `GolfgearApplication.java` from IntelliJ IDEA.

Then, open the application at:

`http://localhost:8080`

## 6. Test Accounts

The initial administrator username is:

`admin`

The administrator password is configured using `APP_BOOTSTRAP_ADMIN_PASSWORD` during initial account creation.

Additional USER accounts can be created by an administrator through the application.

## 7. Automated Tests

Run the automated tests using:

```powershell
.\mvnw.cmd test
```

The project includes JUnit tests for booking operations and application context loading.

## 8. Project Submission

The project ZIP includes the application source code, Maven build files, database initialisation script and this README.