@echo off
title Stop DSMS Servers

echo ==================================================================
echo   Stopping Digital Scholarship Management System (DSMS) Servers
echo ==================================================================
echo.

powershell -NoProfile -ExecutionPolicy Bypass -Command "$ports = @(8080, 5500); foreach ($port in $ports) { $conns = Get-NetTCPConnection -LocalPort $port -ErrorAction SilentlyContinue; if ($conns) { $pids = $conns | Select-Object -ExpandProperty OwningProcess -Unique; foreach ($p in $pids) { if ($p -gt 0) { Write-Host '[*] Terminating process PID' $p 'listening on port' $port '...'; Stop-Process -Id $p -Force -ErrorAction SilentlyContinue } }; Write-Host '[+] Successfully stopped service on port' $port } else { Write-Host '[i] No process currently listening on port' $port } }"

echo.
echo ==================================================================
echo   DSMS Shutdown Complete.
echo ==================================================================
powershell -NoProfile -Command "Start-Sleep -Seconds 2"
exit /b 0
