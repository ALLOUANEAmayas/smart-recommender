@echo off
REM Script de compilation et creation du JAR pour SmartRecommender (Windows)
echo ===================================
echo SmartRecommender - Build Script
echo ===================================

REM Creer les dossiers necessaires
echo Creation des dossiers...
if not exist "bin" mkdir bin
if not exist "data" mkdir data
if not exist "lib" mkdir lib

REM Telecharger SQLite JDBC si necessaire
if not exist "lib\sqlite-jdbc-3.46.0.0.jar" (
    echo Telechargement de SQLite JDBC...
    powershell -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.46.0.0/sqlite-jdbc-3.46.0.0.jar' -OutFile 'lib\sqlite-jdbc-3.46.0.0.jar'"
    if %ERRORLEVEL% EQU 0 (
        echo [OK] SQLite JDBC telecharge
    ) else (
        echo [ERREUR] Erreur lors du telechargement de SQLite JDBC
        pause
        exit /b 1
    )
)

REM Compiler le projet
echo Compilation du projet...
javac -d bin -cp "lib\*" -sourcepath src src\main\Main.java

if %ERRORLEVEL% EQU 0 (
    echo [OK] Compilation reussie
) else (
    echo [ERREUR] Erreur de compilation
    pause
    exit /b 1
)

REM Copier les ressources
echo Copie des ressources...
xcopy /E /I /Y resources bin\resources

REM Creer le JAR
echo Creation du fichier JAR...
cd bin
jar cfm ..\SmartRecommender.jar ..\MANIFEST.MF .
cd ..

if %ERRORLEVEL% EQU 0 (
    echo [OK] JAR cree avec succes: SmartRecommender.jar
) else (
    echo [ERREUR] Erreur lors de la creation du JAR
    pause
    exit /b 1
)

echo.
echo ===================================
echo Build termine avec succes!
echo ===================================
echo.
echo Pour lancer l'application:
echo   java -jar SmartRecommender.jar
echo.
pause
