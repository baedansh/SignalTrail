# Release Checklist

Use this checklist before publishing SignalTrail to GitHub or cutting a release.

## Clone

- [ ] Clone the repository.
- [ ] Confirm the working tree is clean with `git status`.
- [ ] Confirm no generated files are staged.

## Setup

- [ ] Copy `.env.example` to `.env`.
- [ ] Replace placeholder secrets and demo credentials in `.env`.
- [ ] Confirm Docker Desktop is running.

## Environment Variables

- [ ] `POSTGRES_DB`
- [ ] `POSTGRES_USER`
- [ ] `POSTGRES_PASSWORD`
- [ ] `JWT_SECRET`
- [ ] `VITE_API_URL`
- [ ] `SEED_ADMIN_EMAIL`
- [ ] `SEED_ADMIN_PASSWORD`
- [ ] `SEED_USER_EMAIL`
- [ ] `SEED_USER_PASSWORD`
- [ ] Optional: `INDIAN_RAIL_API_KEY`
- [ ] Optional: `TRAIN_API_BASE_URL`

## Database Startup

- [ ] Run `docker compose up -d postgres redis`.
- [ ] Confirm PostgreSQL health check passes.
- [ ] Confirm Redis health check passes.

## Backend Startup

- [ ] Run backend through Docker Compose.
- [ ] Verify `http://localhost:8080/api/trains`.
- [ ] Verify Swagger at `http://localhost:8080/swagger-ui/index.html`.

## Frontend Startup

- [ ] Run frontend through Docker Compose.
- [ ] Verify `http://localhost:5173`.
- [ ] Search a sample train number.
- [ ] Verify map route heatmap renders.

## Testing

- [ ] Run `cd backend && ./mvnw test`.
- [ ] Run `cd frontend && npm install && npm run build`.
- [ ] Test login with `.env` seed credentials.
- [ ] Test admin report/tower flows.
- [ ] Test route heatmap and journey simulation.

## Screenshots

- [ ] Add landing/dashboard screenshot.
- [ ] Add map heatmap screenshot.
- [ ] Add analytics screenshot.
- [ ] Add admin management screenshot.

## GitHub Release

- [ ] Review README.
- [ ] Review `.env.example`.
- [ ] Confirm `.env` is ignored.
- [ ] Commit changes.
- [ ] Push `main`.
- [ ] Create release tag.
- [ ] Add release notes and screenshots.
