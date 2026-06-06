# Contributing to SignalTrail

Thanks for taking time to improve SignalTrail. This project is a resume-grade full-stack MVP, so contributions should keep the code easy to run, review, and explain.

## Development Workflow

1. Fork the repository.
2. Create a feature branch:

```bash
git checkout -b feature/your-change
```

3. Copy the environment template:

```bash
cp .env.example .env
```

4. Run the stack:

```bash
docker compose up --build -d
```

5. Run verification before opening a pull request:

```bash
cd backend
./mvnw test
```

```bash
cd frontend
npm install
npm run build
```

## Pull Request Checklist

- Keep changes scoped to a clear problem.
- Avoid committing `.env`, build outputs, logs, `node_modules`, or `target`.
- Update the README if setup, routes, APIs, or demo behavior changes.
- Include screenshots for UI changes when possible.
- Mention any known limitations or follow-up work.

## Code Style

- Backend: keep controllers thin and business logic in services.
- Frontend: keep API contracts typed in `src/types`.
- Prefer environment variables for runtime configuration.
- Do not commit real API keys, passwords, tokens, or private data.
