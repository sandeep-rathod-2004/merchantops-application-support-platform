@echo off
start cmd /k "cd backend && mvnw.cmd spring-boot:run"
timeout /t 5 >nul
start cmd /k "cd frontend && npm install && npm run dev"
