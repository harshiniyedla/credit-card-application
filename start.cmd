@echo off
rem Starts everything: the website in its own window, then the backend in this one.
start "Royal Finance website" cmd /k ""%~dp0frontend\start.cmd""
call "%~dp0backend\start.cmd"
