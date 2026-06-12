# AI Chatbot Backend

Spring Boot REST API for the AI chatbot.

## Environment variables

- OPENAI_API_KEY: your OpenAI API key
- OPENAI_MODEL: optional model override, defaults to gpt-4o-mini
- DB_URL: defaults to jdbc:postgresql://localhost:5432/chatbot_db
- DB_USERNAME: defaults to postgres
- DB_PASSWORD: defaults to postgres
- CORS_ALLOWED_ORIGINS: defaults to http://localhost:5173

## Run

Make sure PostgreSQL is running and the database exists:

```bash
pg_isready -h localhost -p 5432
psql -h localhost -p 5432 -U postgres -d chatbot_db -c "select 1;"
```

Then start the API:

```bash
./mvnw spring-boot:run
```
