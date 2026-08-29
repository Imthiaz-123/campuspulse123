# CampusPulse Web Edition

This project now runs as a browser application using Spring Boot + HTML/CSS/JavaScript. The original JavaFX source is retained as legacy code but is not part of the web build.

## Run locally from VS Code / PowerShell

From the project folder:

```powershell
& "C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.1\plugins\maven-plugin\lib\maven3\bin\mvn.cmd" clean package
& "C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.1\plugins\maven-plugin\lib\maven3\bin\mvn.cmd" spring-boot:run
```

Open:

`http://localhost:8080`

The application listens on `0.0.0.0` and uses the `PORT` environment variable when deployed.

## Demo credentials

- admin / admin123 / ADMIN
- staff / staff123 / STAFF
- student / student123 / STUDENT

These are demo in-memory credentials. For a real public production deployment, replace the authentication and data stores with a database and real password hashing before exposing the app publicly.

## Deploy publicly

The repository includes `Dockerfile` and `render.yaml`. Push the project to GitHub and create a Render Web Service from the repository using the Docker runtime. Render will provide a public HTTPS URL such as `https://<your-service>.onrender.com`.

The current application stores data in memory, so a restart resets the demo data. This is intentional for this conversion and should be replaced with a database for production use.
