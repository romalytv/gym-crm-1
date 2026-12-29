# Gym CRM

To start:

```
    ./gradlew test
    ./gradlew run      # demo run
    ./gradlew runRest  # REST API on port 8080
```

Start PostgreSQL locally before running the REST API:

```
    docker compose up -d postgres
```

Run the API with Docker Compose (REST API is exposed on port 8080):

```
    docker compose up --build
```

With the REST API running, open Swagger UI at http://localhost:8080/swagger-ui.html.
The OpenAPI JSON is available at http://localhost:8080/v3/api-docs.
Register a trainee or trainer first, then use **Authorize** with the returned
username and password to call protected endpoints.
