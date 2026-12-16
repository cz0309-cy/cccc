@echo off
chcp 936 >nul
cd /d "%~dp0springBootTest"
echo Starting backend on http://localhost:8081 ...
echo (target folder is regenerated from source; no old target needed)
call mvnw.cmd spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
