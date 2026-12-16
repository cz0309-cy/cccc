@echo off
chcp 936 >nul
setlocal
echo Stopping cz project services...
for %%P in (8081 5173) do (
  echo Checking port %%P ...
  for /f "tokens=5" %%K in ('netstat -ano ^| findstr ":%%P" ^| findstr "LISTENING"') do (
    echo Killing PID %%K on port %%P
    taskkill /PID %%K /F /T >nul 2>&1
  )
)
echo Done. MySQL service is left running.
endlocal
