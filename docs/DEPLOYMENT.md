# Deployment checklist
- Build frontend and backend locally.
- Set a persistent managed database and verify backup/restore.
- Configure `ORACLE_URL`, `ORACLE_USERNAME`, `ORACLE_PASSWORD` as platform secrets.
- Set `CORS_ALLOWED_ORIGIN` to the exact deployed frontend origin.
- Configure frontend `VITE_API_BASE_URL` if using a separate backend domain.
- Enable HTTPS, authentication, rate limiting, audit logging and monitoring before public exposure.
- Never commit `.env`, API keys, database passwords or real merchant information.
