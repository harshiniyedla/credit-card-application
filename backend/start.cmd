@echo off
rem Builds Royal Finance, then starts PostgreSQL, Kafka and all services.
cd /d "%~dp0"
call "%~dp0mvnw.cmd" -q -B package -DskipTests || exit /b 1
java -Xmx256m -jar local-runner\target\local-runner.jar
