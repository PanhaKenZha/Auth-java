# Java Account Portal

A reusable starter for account registration, session-based login, role-based permissions and audit logging, built with **Spring Boot 4**, **MySQL** and **Flyway**. The frontend is plain HTML, CSS and JavaScript.

Java code under `src/main/java` runs on the server and handles the API and database access. Spring Boot serves the browser files from `src/main/resources/static`, so the page and API share the same address and can use the same session cookie.

## Project layout

```text
pom.xml                                  Dependencies and build (Maven)
mvnw, mvnw.cmd, .mvn/                    Maven Wrapper: builds without installing Maven
.env.example                             Template for your local database password

src/main/java/com/example/auth/
  AuthApplication.java                   Starts the app
  controller/                            HTTP routes, request validation and error responses
  service/                               Account registration, login and password hashing
  authorization/                         Roles, permissions and permission checks
  audit/                                 Audit events, permission checks, and the SQL repository
  repository/                            Account database access (Spring Data JPA)
  model/                                 Account entity
  exception/                             Account and session errors
  config/                                CSRF header check and security headers

src/main/resources/
  application.properties                 All configuration: database, server, sessions
  db/migration/                          Versioned MySQL migrations, run automatically
  static/                                HTML and CSS, session UI in app.js,
                                         role and audit UI in dashboard.js, HTTP calls in api.js
9* 
src/test/java/                           Tests
```

## One-time setup

1. **Install JDK 21** and set `JAVA_HOME`. If you already have the JDK that comes with Android Studio, run this once and then restart VS Code:

   ```powershell
   setx JAVA_HOME "C:\Program Files\Android\openjdk\jdk-21.0.8"
   ```

2. **Start MySQL** on `127.0.0.1:3306`.

3. **Add your MySQL password.** Copy `.env.example` to `.env` and fill in the password:

   ```powershell
   Copy-Item .env.example .env
   ```

   ```text
   DB_PASSWORD=your-mysql-root-password
   ```

   `.env` is ignored by git, so the password stays on your computer.

You don't need to create the database or its tables. On first start, the app creates the `auth_portal` database and Flyway creates the tables.

## Run

```powershell
.\mvnw.cmd spring-boot:run
```

Open http://127.0.0.1:8080, create an account, then sign out and sign back in. Stop the server with Ctrl+C.

The first run downloads Maven and the libraries, so it takes a minute.

## Test

```powershell
.\mvnw.cmd test
```

The tests don't need MySQL.

## Configuration

All settings are in [src/main/resources/application.properties](src/main/resources/application.properties). The database settings can be overridden in `.env` or as environment variables:

| Setting | Default |
| --- | --- |
| `DB_URL` | `jdbc:mysql://127.0.0.1:3306/auth_portal?createDatabaseIfNotExist=true&sslMode=PREFERRED...` |
| `DB_USERNAME` | `root` |
| `DB_PASSWORD` | none, required |

## Database migrations

Flyway runs at every start and applies any migration files in `src/main/resources/db/migration` that haven't run yet. It records which ones ran in the `flyway_schema_history` table.

To change the database, add a new file and never edit one that has already run:

```text
V3__add_display_name.sql
```

```sql
ALTER TABLE users ADD COLUMN display_name VARCHAR(100);
```

Restart the app and Flyway applies it.

To see the stored accounts in MySQL:

```sql
SELECT email, role, created_at FROM auth_portal.users;
```

## Roles and audit

| Role | Access |
| --- | --- |
| `USER` | Sign in and view their own account |
| `AUDITOR` | User access plus read the audit log |
| `ADMIN` | Auditor access plus assign `USER` or `AUDITOR` to other accounts |

Registration and the migration give accounts the `USER` role. To create your first administrator, register the intended account and have a database administrator run this in Workbench with that account's email:

```sql
UPDATE auth_portal.users SET role = 'ADMIN' WHERE email = 'owner@example.com';
```

Reload the account page to see the administration controls. Administrator grants and removals are database operations and should be tracked through your database administration process. The app checks the stored role on each protected request, so changes apply to existing sessions.

The audit log records successful registrations, successful and failed sign-in attempts with valid form input, logout, and role changes made through the API. Entries include the time, action, actor or attempted email, and role changes when applicable. The application exposes read access to the log through the audit permission. Treat audit data as sensitive because it contains email addresses.

When adding a feature, define its permission in `Permission.java`, grant it to the appropriate roles in `Role.java`, and call `AuthorizationService.require` in the service that performs the operation. The browser uses permissions to show controls, and the server enforces access. For business changes that require auditing, write an audit event in the same transaction as the change.

## API

| Method | Route | Behavior |
| --- | --- | --- |
| POST | `/api/register` | Creates an account and starts a session |
| POST | `/api/login` | Verifies credentials and starts a session |
| GET | `/api/me` | Returns the email for the active session |
| POST | `/api/logout` | Ends the active session |
| GET | `/api/access` | Returns the current account's role and permissions |
| GET | `/api/audit` | Returns up to 50 events, newest first. Pass the last event's ID as `?before=ID` for older entries. Requires `READ_AUDIT`. |
| POST | `/api/admin/roles` | Takes URL-encoded `email` and `role` fields and returns HTTP 204 on success. Requires `MANAGE_ROLES`. |

All POST requests need the header `X-Auth-Request: 1`, which blocks cross-site request forgery. Register and login send `email` and `password` as `application/x-www-form-urlencoded` form fields. API response bodies use JSON.

Sessions are kept on the server and identified by an HttpOnly cookie named `auth_session`. A session ends after one hour without activity, at logout, or when the server restarts.

## Troubleshooting

| Error at startup | Fix |
| --- | --- |
| `Could not resolve placeholder 'DB_PASSWORD'` | Create `.env` with `DB_PASSWORD=...` (see setup step 3). |
| `Access denied for user 'root'@'localhost'` | The password in `.env` is wrong. |
| `Communications link failure` | MySQL isn't running, or isn't on port 3306. |
| `JAVA_HOME not found` | Set `JAVA_HOME` (see setup step 1) and restart the terminal. |
