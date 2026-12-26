# MerchantOps — Application Support & Monitoring Platform

A demo application for practicing the responsibilities of an L1 Application Support Engineer:
merchant onboarding, simulated payment transactions, log investigation, incident escalation,
shift handover, health monitoring, and daily reporting.

## Stack
- Frontend: React 18, Vite, TypeScript, Tailwind CSS
- Backend: Java 17, Spring Boot 3.3, Spring Data JPA, Spring Security-free demo API
- Local database: H2 (zero-install, persistent file database)
- Optional database: Oracle profile (schema and configuration template included)
- Linux scripts: Bash health check, log analysis, daily report

> All merchants, transactions, and payment activity are simulated. Do not connect this demo to real payment rails or use real credentials.

## Requirements
- Java 17+
- Maven 3.9+
- Node.js 20+
- npm 10+
- (Optional) Oracle Database for the Oracle profile

## Run locally (Windows PowerShell)
### 1. Backend
```powershell
cd backend
.\mvnw.cmd spring-boot:run
```
Backend: http://localhost:8080
Health: http://localhost:8080/api/health

The included `mvnw` / `mvnw.cmd` launchers are lightweight convenience shims that call your installed Maven; they do not bundle Maven. If they report that Maven is missing, install Maven 3.9+ and run:
```powershell
mvn spring-boot:run
```

### 2. Frontend
Open a second terminal:
```powershell
cd frontend
npm install
npm run dev
```
Frontend: http://localhost:5173

The frontend proxies `/api` to `http://localhost:8080`.

## Linux/macOS
```bash
cd backend && chmod +x mvnw && ./mvnw spring-boot:run
# second terminal
cd frontend && npm install && npm run dev
```

## Build for production
```bash
cd frontend && npm install && npm run build
cd ../backend && ./mvnw clean package
```
Backend JAR: `backend/target/merchantops-1.0.0.jar`
Frontend static files: `frontend/dist/`

## Database
The default H2 database is stored at `backend/data/merchantops`. It is ideal for local demo runs.

Oracle configuration is provided as a profile template:
1. Create an Oracle schema/user.
2. Run `database/oracle-schema.sql`.
3. Set environment variables:
   - `ORACLE_URL=jdbc:oracle:thin:@//HOST:1521/SERVICE`
   - `ORACLE_USERNAME=YOUR_SCHEMA`
   - `ORACLE_PASSWORD=YOUR_PASSWORD`
4. Run backend:
```bash
SPRING_PROFILES_ACTIVE=oracle ./mvnw spring-boot:run
```
On PowerShell:
```powershell
$env:SPRING_PROFILES_ACTIVE="oracle"
$env:ORACLE_URL="jdbc:oracle:thin:@//HOST:1521/SERVICE"
$env:ORACLE_USERNAME="YOUR_SCHEMA"
$env:ORACLE_PASSWORD="YOUR_PASSWORD"
.\mvnw.cmd spring-boot:run
```
The included Oracle profile uses Hibernate `ddl-auto=update` for this demo. For production, use versioned migrations and a least-privilege database account.

## Main API endpoints
- `GET /api/health`
- `GET /api/dashboard`
- `GET/POST /api/merchants`
- `POST /api/merchants/{id}/toggle`
- `GET/POST /api/transactions`
- `POST /api/transactions/simulate`
- `GET /api/logs?severity=ERROR&search=`
- `GET/POST /api/incidents`
- `POST /api/incidents/{id}/escalate`
- `POST /api/incidents/{id}/resolve`
- `GET/POST /api/shifts`
- `GET /api/reports/daily`

## Demo login / access
This is a local portfolio demo with no authentication enabled. Do not expose it publicly with sensitive data.
For a public deployment, add authentication, rate limiting, HTTPS, CORS restrictions, secret management, and audit controls before using it beyond a demo.

## Deployment overview
- Frontend: Vercel (Root Directory `frontend`, Build `npm run build`, Output `dist`)
- Backend: Render/Railway (Root Directory `backend`, Build `./mvnw clean package`, Start `java -jar target/merchantops-1.0.0.jar`)
- Database: use Oracle Cloud Autonomous Database with the Oracle profile, or use a managed PostgreSQL adaptation if your hosting provider does not support Oracle connectivity.
- Set `VITE_API_BASE_URL` to your deployed backend URL if frontend and backend are on separate domains. Configure backend CORS to allow only your frontend domain before deployment.

The backend currently enables localhost CORS for development only. Update `app.cors.allowed-origin` in the production environment before public deployment.

## Project structure
```text
merchantops/
  backend/       Spring Boot REST API
  frontend/      React operations console
  database/      Oracle schema reference
  linux-scripts/ Operational shell scripts
  docs/          SOP and troubleshooting runbooks
```

## Known demo limitations
- Payment transactions are simulated; there is no real acquiring/banking integration.
- Email and meeting modules are represented as support records rather than sending real emails or creating calendar events.
- Alerts are generated from demo thresholds and seeded data, not an external observability platform.
- H2 is the default local database. Oracle requires a reachable Oracle instance and valid credentials.
