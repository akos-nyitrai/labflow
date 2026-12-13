# LabFlow

LabFlow is a learning project for laboratory administration. The Spring Boot backend currently exposes a health endpoint. Configurable records and reporting are planned.

## Run locally

Install JDK 25 and set JAVA_HOME to the JDK directory. The Maven wrapper downloads Maven 3.9.16 and the project dependencies on first use.

From the repository root in PowerShell, run

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

On macOS or Linux, run `cd backend` followed by `sh mvnw spring-boot:run`.

In IntelliJ IDEA, open the repository root and link `backend/pom.xml` as a Maven project if it is not detected automatically. Use JDK 25.

## Check the API

Open [GET /api/health](http://localhost:8080/api/health). A successful response has HTTP status 200 and a UTC timestamp generated for that request.

```json
{
  "status": "UP",
  "application": "LabFlow",
  "version": "0.0.1",
  "timestamp": "2026-12-13T20:43:15Z"
}
```

The root URL has no handler and returns 404.

## Tests

From `backend`, run `.\mvnw.cmd test` in PowerShell or `sh mvnw test` on macOS or Linux. The suite checks that the Spring application context loads and verifies the health controller response fields.
