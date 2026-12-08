@echo off
cd /d "%~dp0"
echo Initialisation du depot local de configuration...
git init -b main
if errorlevel 1 goto error
git add .
if errorlevel 1 goto error
git -c user.name="Projet Microservices" -c user.email="projet-local@example.invalid" commit -m "Initial configuration"
if errorlevel 1 goto error
echo.
echo TERMINE : depot Git local initialise, branche main.
pause
exit /b 0
:error
echo.
echo ERREUR : verifiez que Git est installe et accessible.
pause
exit /b 1
