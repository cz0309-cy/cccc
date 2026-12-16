@echo off
chcp 936 >nul
setlocal
cd /d "%~dp0springBootTest"

set "MYSQL_EXE="
if exist "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" set "MYSQL_EXE=C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
if exist "C:\Program Files (x86)\MySQL\MySQL Server 8.0\bin\mysql.exe" set "MYSQL_EXE=C:\Program Files (x86)\MySQL\MySQL Server 8.0\bin\mysql.exe"
if not defined MYSQL_EXE (
  for /f "delims=" %%I in ('where mysql 2^>nul') do set "MYSQL_EXE=%%I"
)
if not defined MYSQL_EXE (
  echo [WARN] mysql.exe not found, skip database init.
  endlocal & exit /b 0
)

"%MYSQL_EXE%" -uroot -p123456 --default-character-set=utf8mb4 -e "SELECT 1" >nul 2>&1
if errorlevel 1 (
  echo MySQL not reachable. Trying to start MySQL80 service...
  net start MySQL80 >nul 2>&1
  net start MySQL >nul 2>&1
  "%MYSQL_EXE%" -uroot -p123456 --default-character-set=utf8mb4 -e "SELECT 1" >nul 2>&1
)

"%MYSQL_EXE%" -uroot -p123456 --default-character-set=utf8mb4 -e "USE arena_breakout_db" >nul 2>&1
if errorlevel 1 (
  echo Initializing database arena_breakout_db from sql\init.sql ...
  "%MYSQL_EXE%" -uroot -p123456 --default-character-set=utf8mb4 < "sql\init.sql"
  if errorlevel 1 (
    echo [ERROR] Database init failed. Check MySQL service and root/123456.
  ) else (
    echo Database ready.
  )
) else (
  echo Database already exists, skip init.
)
endlocal
