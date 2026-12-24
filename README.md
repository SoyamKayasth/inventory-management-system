# Inventory and Production Management System (IPMS)

IPMS tracks finished goods from a planned production batch through inventory, sale and return. It supports one business, one stock location, whole units and INR. The web interface and JSON API run in the same Spring Boot application.

[Local setup](#local-setup) · [First login](#first-login) · [Build and test](#build-and-test) · [Troubleshooting](#troubleshooting) · [Documentation](#documentation)

## How stock changes

| Operation | Effect on available stock |
| --- | --- |
| Plan or start a batch | No change. Only started, unfinished work counts toward work in progress. |
| Record production | Accepted units increase stock. Rejected units reduce the unfinished quantity. |
| Save a sales draft | No change. Drafts do not reserve stock. |
| Confirm a sale | All lines are deducted together. If any line has insufficient stock, the entire confirmation rolls back. |
| Approve a return | Resellable units go back into stock. Damaged returns enter the damage register. |
| Record on-hand damage | Damaged units leave available stock. |

For example, start a batch of 100 units, accept 60 and reject 5. **60 units are available and 35 remain in production.** Accept the remaining 35 and confirm a sale of 40. You now have 55 units available.

The dashboard separates current balances from activity during the selected period. Administrators can also review costs, expenses and estimated profit. Receipts are for internal use. The system does not issue statutory GST invoices.

## Local setup

Use **JDK 21** and PostgreSQL. This project uses Spring Boot 4.2.0, Spring Security, Flyway, Spring Data JPA and JDBC. Thymeleaf serves the interface with Bootstrap and Chart.js packaged locally. The Maven wrapper downloads dependencies on the first build.

Run commands from the directory containing `pom.xml`. Check the JDK used by Maven with `.\mvnw.cmd -v` on Windows or `./mvnw -v` on Linux.

### 1. Prepare PostgreSQL

For a fresh installation, run the following in **psql** as a PostgreSQL administrator. The `\password` command prompts for the database password.

```sql
CREATE ROLE ipms_local LOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE;
\password ipms_local
CREATE DATABASE inventory_db OWNER ipms_local;
```

If you already have an IPMS database, skip creation and confirm the connection details before starting. Flyway applies pending migrations automatically at startup. [Back up existing data](docs/BACKUP_RESTORE.md) before an upgrade.

### 2. Configure the application

**PostgreSQL and IPMS use separate accounts.** The application uses the database role to connect to PostgreSQL. You use the IPMS administrator account to sign in through the browser.

| Environment variable | Value | When needed |
| --- | --- | --- |
| `SPRING_DATASOURCE_USERNAME` | `ipms_local` or your database role | Every launch |
| `SPRING_DATASOURCE_PASSWORD` | Password for that database role | Every launch |
| `BOOTSTRAP_USERNAME` | First administrator login, for example `owner` | Until the first administrator exists |
| `BOOTSTRAP_PASSWORD` | A unique password meeting the rules below | Until the first administrator exists |
| `DB_URL` | Defaults to `jdbc:postgresql://localhost:5432/inventory_db` | When using another database, host or port |
| `SPRING_PROFILES_ACTIVE` | `dev` for local development, `prod` for HTTPS deployment | Choose for your environment |
| `SERVER_PORT` | Defaults to `8080` | When changing the web port |
| `BUSINESS_ZONE` | Defaults to `Asia/Kolkata` | When changing reporting time zones |

Choose a username of 3–50 characters using lowercase letters, digits, dots, underscores or hyphens. The password must contain at least 12 characters, including an uppercase letter, a lowercase letter and a digit. Its UTF-8 encoding must fit within 72 bytes.

Use a private run configuration or process environment. The `SPRING_DATASOURCE_*` variables override the database credentials in [application.properties](src/main/resources/application.properties). This checkout does not map `DB_USERNAME` or `DB_PASSWORD` to those properties. A standalone `.env` file is not loaded automatically.

> **Before sharing the repository or JAR**, remove any credentials stored in configuration files and rotate any password already shared. Runtime overrides leave the packaged configuration unchanged.

### 3. Start the application

#### Eclipse on Windows

1. Select **File → Import → Maven → Existing Maven Projects** and choose the folder containing `pom.xml`.
2. Set the project JRE to JDK 21. If dependencies are unresolved, select **Maven → Update Project**.
3. Open **Run → Run Configurations**. Select or create a **Java Application** or **Spring Boot App** configuration for `com.business.inventory.InventoryManagementSystemApplication`.
4. In **Environment**, use **New** to add each variable from step 2. Include both bootstrap variables on the first launch.
5. Select **Apply → Run**.

#### PowerShell

For a fresh local database created in step 1, run the following in a private PowerShell session. The prompts keep passwords out of command history.

```powershell
$env:SPRING_PROFILES_ACTIVE = 'dev'
$env:SPRING_DATASOURCE_USERNAME = 'ipms_local'
$env:SPRING_DATASOURCE_PASSWORD = (Get-Credential -UserName 'ipms_local' -Message 'PostgreSQL password').GetNetworkCredential().Password
$env:BOOTSTRAP_USERNAME = 'owner'
$env:BOOTSTRAP_PASSWORD = (Get-Credential -UserName 'owner' -Message 'Choose your IPMS administrator password').GetNetworkCredential().Password
.\mvnw.cmd spring-boot:run
```

## First login

1. Open [localhost:8080/login](http://localhost:8080/login) and sign in with the bootstrap username and password.
2. After a successful login, remove both bootstrap variables from the Eclipse configuration. In PowerShell, stop the application with **Ctrl+C** and run `Remove-Item Env:BOOTSTRAP_USERNAME, Env:BOOTSTRAP_PASSWORD`. Omit both bootstrap assignments on later launches.
3. Restart with the database settings in place. Your administrator account persists in PostgreSQL. Changing bootstrap values will not reset its password.
4. Create a category and a product. New products start at zero. Use **Inventory → Adjust stock** for existing opening stock or **Production → New batch** to manufacture new units.

See the [operator walkthrough](docs/USER_GUIDE.md) for sales, payments, returns, staff accounts and reporting.

## Build and test

| Task | Windows PowerShell | Linux |
| --- | --- | --- |
| Run tests | `.\mvnw.cmd test` | `./mvnw test` |
| Run tests and package the application | `.\mvnw.cmd verify` | `./mvnw verify` |

Integration tests start disposable PostgreSQL instances. On Windows, the harness looks for `initdb.exe` in `C:\Program Files\PostgreSQL\18\bin` or the directory specified by `IPMS_TEST_PG_BIN`. Otherwise, it uses Testcontainers with Docker and the `postgres:18` image. Test reports are written to `target/surefire-reports/`.

To run the packaged application, set the same environment variables as above and start the JAR.

```sh
java -jar target/inventory-management-system-0.0.1-SNAPSHOT.jar
```

## Troubleshooting

| Symptom | What to check |
| --- | --- |
| `Set BOOTSTRAP_USERNAME and BOOTSTRAP_PASSWORD for first launch` | No administrator exists in the selected database. Set both variables in the exact configuration used to launch the application. If you expected an existing account, check `DB_URL` first. |
| `Started InventoryManagementSystemApplication` followed by `Application run failed` | The administrator setup runs after the startup message. Read the exception following the failure and check the username and password rules. |
| PostgreSQL refuses the connection | Check that PostgreSQL is running and that the host, port and database in `DB_URL` are correct. |
| PostgreSQL reports authentication failure | Check the database role and `SPRING_DATASOURCE_PASSWORD` in the launching process. |
| Port 8080 is occupied | Set `SERVER_PORT` to a free port and use that port in the browser. |
| Tests cannot start PostgreSQL | Check the PostgreSQL binary path on Windows or start Docker for Testcontainers. |

## Documentation

| Topic | Resources |
| --- | --- |
| Daily operations | [User guide](docs/USER_GUIDE.md) · [Backup and restore](docs/BACKUP_RESTORE.md) |
| API integration | [Session authentication and endpoints](docs/API.md) · [Postman collection](postman/IPMS.postman_collection.json) |
| Architecture | [Database design](docs/DATABASE.md) · [Implementation decisions](docs/DECISIONS.md) |
| Requirements | [SRS](docs/SRS.md) · [Traceability matrix](docs/REQUIREMENTS_MATRIX.md) · [Implementation plan](docs/IMPLEMENTATION_PLAN.md) |
| Release readiness | [Implementation status](docs/IMPLEMENTATION_STATUS.md) · [Test report](docs/TEST_REPORT.md) · [Deployment guide](docs/DEPLOYMENT.md) |
