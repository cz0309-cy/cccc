@echo off
chcp 936 >nul
setlocal
cd /d "%~dp0"

echo ==========================================
echo   cz project - one-click start
echo ==========================================

echo [1/4] Ensure Maven wrapper config exists...
if not exist "springBootTest\.mvn\wrapper\maven-wrapper.properties" (
  mkdir "springBootTest\.mvn\wrapper" 2>nul
  echo distributionUrl=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.9/apache-maven-3.9.9-bin.zip> "springBootTest\.mvn\wrapper\maven-wrapper.properties"
)

echo [2/4] Ensure MySQL database is ready...
call "%~dp0init-db.bat"

echo [3/4] Ensure frontend dependencies (node_modules is rebuilt if missing)...
if not exist "chen\node_modules" (
  echo Installing frontend dependencies via npm ci ...
  pushd "chen"
  call npm ci --no-audit --no-fund
  popd
) else (
  echo node_modules already exists, skip install.
)

echo [4/4] Launching backend and frontend in separate windows...
start "cz-backend" /D "%~dp0springBootTest" cmd /k "call mvnw.cmd spring-boot:run -Dspring-boot.run.arguments=--server.port=8081"
start "cz-frontend" /D "%~dp0chen" cmd /k "call npm run dev"

echo.
echo   Backend : http://localhost:8081
echo   Frontend: http://localhost:5173
echo   Accounts: admin / 123456  ^|  tiga / 123456
echo   Stop    : run stop.bat
echo.
endlocal
