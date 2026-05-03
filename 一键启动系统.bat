@echo off
powershell.exe -ExecutionPolicy Bypass -File "%~dp0start_services_hidden.ps1"
start http://127.0.0.1:8081/
start http://localhost:8085/map.html
pause
