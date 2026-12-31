@echo off
rem Starts the website. The first time, it also downloads the libraries.
cd /d "%~dp0"
if not exist node_modules\.bin\vite.cmd call npm ci || exit /b 1
call npm run dev
