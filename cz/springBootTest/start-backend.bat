@echo off
chcp 936 >nul
cd /d "%~dp0"
echo Starting Spring Boot backend on http://localhost:8081 ...
call mvnw.cmd spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
pause
