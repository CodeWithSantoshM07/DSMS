# PowerShell script to create Desktop shortcut for DSMS launcher
$ErrorActionPreference = 'Stop'

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Definition
$targetBat = Join-Path $scriptDir "start-dsms.bat"
$desktopPath = [System.IO.Path]::Combine([Environment]::GetFolderPath("Desktop"), "Digital Scholarship Management System.lnk")

Write-Host "Creating Desktop shortcut..."
Write-Host "Target: $targetBat"
Write-Host "Shortcut Path: $desktopPath"

$WshShell = New-Object -ComObject WScript.Shell
$Shortcut = $WshShell.CreateShortcut($desktopPath)
$Shortcut.TargetPath = $targetBat
$Shortcut.WorkingDirectory = $scriptDir
$Shortcut.Description = "Launch Digital Scholarship Management System"
$Shortcut.IconLocation = "shell32.dll,14" # Standard desktop display icon
$Shortcut.Save()

Write-Host "[+] Desktop shortcut created successfully!" -ForegroundColor Green
