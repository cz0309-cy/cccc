@echo off
chcp 936 >nul
cd /d "%~dp0chen"
echo Starting frontend on http://localhost:5173 ...
call npm run dev
