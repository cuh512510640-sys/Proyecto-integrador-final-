@echo off
REM Instala el sistema desde el codigo fuente en Windows.
REM Requisitos: Java 17+ y Maven 3.8+. Ejecutar desde la carpeta 03_Software.
cd /d "%~dp0\.."

echo 1) Verificando Java y Maven...
java -version || goto error
call mvn -version || goto error

echo 2) Compilando y ejecutando pruebas...
call mvn -B -ntp clean verify || goto error

echo 3) Preparando configuracion...
if not exist config\app.properties copy config\app.properties.example config\app.properties

echo 4) Listo. Ejecuta:
echo    java -jar target\sistema-pedidos-1.0.0.jar
goto fin

:error
echo [!] La instalacion fallo. Revisa el mensaje de arriba.
exit /b 1

:fin
