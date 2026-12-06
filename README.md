# Java Account Portal

A plain HTML, CSS, and JavaScript frontend backed by a local Java HTTP API. Requires JDK 21.

## Project layout

```text
pom.xml                                   Maven build configuration
src/main/java/com/example/auth/           Java backend
src/main/resources/static/               HTML, CSS, and JavaScript
run.ps1                                   Windows launcher
data/users/                               Account storage created at runtime
target/                                   Maven build output
```

## Build and run with Maven

From the project folder, with Maven and JDK 21 available on PATH:

```powershell
mvn clean package
java -jar target/auth-portal-1.0.0.jar
```

## Run on Windows without Maven

From the project folder in PowerShell, run:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\run.ps1
```

Open [the account portal](http://127.0.0.1:8080), create an account, then try signing out and signing back in. Stop the server with Ctrl+C.

## API

| Method | Route | Behavior |
| --- | --- | --- |
| POST | `/api/register` | Creates an account and starts a session |
| POST | `/api/login` | Verifies credentials and starts a session |
| GET | `/api/me` | Returns the email for the active session |
| POST | `/api/logout` | Ends the active session and clears the cookie |

All POST requests require the header `X-Auth-Request: 1`. Registration and login send `email` and `password` as `application/x-www-form-urlencoded` fields. The API returns JSON and uses an HttpOnly cookie for the session.

Accounts persist in `data/users` as salted PBKDF2 password hashes. Sessions expire after one hour or when the server restarts. The server listens on IPv4 loopback for local development.
