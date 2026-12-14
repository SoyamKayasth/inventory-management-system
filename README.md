# Inventory and Production Management System

A single Java 21 Spring Boot 4.2.0 application with PostgreSQL, Flyway, Spring Security, Thymeleaf and JSON endpoints. Start with a **new empty database**. Flyway runs at application startup.

## Local setup on Windows

1. Install a JDK 21 and PostgreSQL. Set JAVA_HOME and verify with `.\mvnw.cmd -v`. Maven downloads dependencies on the first build.
2. In psql as a database administrator create a dedicated local role and database. The password prompt avoids putting credentials in SQL history.

```sql
CREATE ROLE ipms_local LOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE;
\password ipms_local
CREATE DATABASE inventory_db OWNER ipms_local;
```

3. Open Eclipse, choose File → Import → Maven → Existing Maven Projects and select this folder containing pom.xml. Choose Maven → Update Project. Set the project JRE to Java 21. In Run Configurations → Environment provide these variables in a private, unshared run configuration. Spring Boot does not automatically read .env files.

Variable | Value
---|---
DB_URL | jdbc:postgresql://localhost:5432/inventory_db
DB_USERNAME | ipms_local
DB_PASSWORD | The database role password
BOOTSTRAP_USERNAME | New lowercase owner login, 3–50 characters using letters, digits, dot, underscore or hyphen
BOOTSTRAP_PASSWORD | New unique password of at least 12 characters and at most 72 UTF-8 bytes with uppercase, lowercase and a digit
SPRING_PROFILES_ACTIVE | dev
BUSINESS_ZONE | Optional, defaults to Asia/Kolkata
SERVER_PORT | Optional, defaults to 8080

4. Run InventoryManagementSystemApplication via Run As → Java Application or Spring Boot App. For a terminal, set the same environment in the launching process and run `.\mvnw.cmd spring-boot:run`. Visit [the local dashboard](http://localhost:8080). Remove both bootstrap variables from the configuration after first login. Restarting does not reset passwords.
5. Use the [operator walkthrough](docs/USER_GUIDE.md). A connection refusal usually means the server, host or port is wrong. Check role privileges and environment for authentication or schema errors. For an occupied web port set SERVER_PORT to a free port.

## Build and checks

Run `.\mvnw.cmd test` then `.\mvnw.cmd verify`. The Windows test harness uses PostgreSQL 18 binaries under Program Files or IPMS_TEST_PG_BIN. Otherwise Docker and a PostgreSQL 18 image are required. It creates a disposable server and ignores the normal datasource. On Linux use `./mvnw verify`. With the runtime environment set, launch with `java -jar target/inventory-management-system-0.0.1-SNAPSHOT.jar`.

See [status](docs/IMPLEMENTATION_STATUS.md), [tests](docs/TEST_REPORT.md), [scope](docs/SRS.md), [matrix](docs/REQUIREMENTS_MATRIX.md), [API](docs/API.md), [deployment](docs/DEPLOYMENT.md) and [backup](docs/BACKUP_RESTORE.md).
