@echo off
chcp 65001 >nul
setlocal

cd /d "%~dp0frontend"

if not exist "node_modules" (
  echo Installing frontend dependencies, please wait...
  call npm install --no-audit --no-fund
)

echo Starting Vite dev server on http://127.0.0.1:5173
call npm run dev

pause
