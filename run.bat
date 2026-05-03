@echo off
REM Script de lancement de SmartRecommender
echo ===================================
echo    SmartRecommender
echo    Systeme de Recommandation Intelligent
echo ===================================
echo.

REM Verifier si le JAR existe
if not exist "SmartRecommender.jar" (
    echo [ERREUR] SmartRecommender.jar n'existe pas!
    echo Veuillez d'abord compiler le projet avec build.bat
    pause
    exit /b 1
)

REM Lancer l'application avec toutes les bibliotheques
echo Lancement de l'application...
java -cp "SmartRecommender.jar;lib\*" main.Main

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERREUR] Erreur lors du lancement
    echo Verifiez que Java 17+ est installe
    pause
)
