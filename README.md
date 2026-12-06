# Java Account Portal

A small sign-up and sign-in app built with **Spring Boot 4**, **MySQL** and **Flyway**. The frontend is plain HTML, CSS and JavaScript.

## Project layout

```text
pom.xml                                  Dependencies and build (Maven)
mvnw, mvnw.cmd, .mvn/                    Maven Wrapper: builds without installing Maven
.env.example                             Template for your local database password

src/main/java/com/example/auth/
  AuthApplication.java                   Starts the app
  controller/AuthController.java         API routes: /api/register, /api/login, /api/me, /api/logout
  controller/CredentialsForm.java        The email and password form, with validation rules
  controller/ApiExceptionHandler.java    Turns errors into {"message": "..."} JSON
  exception/                             Errors such as EmailTakenException and InvalidCredentialsException
  service/UserService.java               Register and login logic
  service/PasswordHasher.java            Salted PBKDF2 password hashing
  repository/UserRepository.java         Database access (Spring Data JPA)
  model/User.java                        The users table as a Java class
  config/                                CSRF header check and security headers

src/main/resources/
  application.properties                 All configuration: database, server, sessions
  db/migration/V1__create_users.sql      Database migrations, run automatically
  static/                                index.html, styles.css, app.js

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
V2__add_display_name.sql
```

```sql
ALTER TABLE users ADD COLUMN display_name VARCHAR(100);
```

Restart the app and Flyway applies it.

To see the stored accounts in MySQL:

```sql
SELECT email, created_at FROM auth_portal.users;
```

## API

| Method | Route | Behavior |
| --- | --- | --- |
| POST | `/api/register` | Creates an account and starts a session |
| POST | `/api/login` | Verifies credentials and starts a session |
| GET | `/api/me` | Returns the email for the active session |
| POST | `/api/logout` | Ends the active session |

All POST requests need the header `X-Auth-Request: 1`, which blocks cross-site request forgery. Register and login send `email` and `password` as `application/x-www-form-urlencoded` form fields. Every response is JSON.

Sessions are kept on the server and identified by an HttpOnly cookie named `auth_session`. A session ends after one hour without activity, at logout, or when the server restarts.

## Troubleshooting

| Error at startup | Fix |
| --- | --- |
| `Could not resolve placeholder 'DB_PASSWORD'` | Create `.env` with `DB_PASSWORD=...` (see setup step 3). |
| `Access denied for user 'root'@'localhost'` | The password in `.env` is wrong. |
| `Communications link failure` | MySQL isn't running, or isn't on port 3306. |
| `JAVA_HOME not found` | Set `JAVA_HOME` (see setup step 1) and restart the terminal. |
