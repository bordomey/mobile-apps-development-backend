@echo off
echo Starting Swagger UI for Vacancy Management API...
echo =================================================
echo.
powershell -ExecutionPolicy Bypass -File "%~dp0host-swagger.ps1"
pause