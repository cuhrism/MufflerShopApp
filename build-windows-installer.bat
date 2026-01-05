@echo off
REM Build Windows Installer for Edmundo's Muffler & Tires
REM Requirements: JDK 19+ with jpackage (included in JDK 14+)

echo ===============================================
echo Building Windows Installer
echo ===============================================

REM Step 1: Build the application
echo Step 1: Building application with Maven...
call mvn clean package -DskipTests
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Maven build failed
    pause
    exit /b 1
)

REM Step 2: Create jpackage input directory
echo Step 2: Preparing jpackage input...
if exist jpackage-input rmdir /s /q jpackage-input
mkdir jpackage-input
copy target\MufflerShopApp-1.0-SNAPSHOT.jar jpackage-input\MufflerShopApp.jar
xcopy /s /y target\lib jpackage-input\lib\

REM Step 3: Run jpackage to create Windows installer
echo Step 3: Creating Windows installer with jpackage...
jpackage ^
  --input jpackage-input ^
  --name "Edmundo's Muffler Shop" ^
  --main-jar MufflerShopApp.jar ^
  --main-class app.mufflershopapp.Launcher ^
  --type exe ^
  --module-path jpackage-input/lib ^
  --add-modules javafx.controls,javafx.fxml ^
  --app-version 1.0 ^
  --vendor "Edmundo's Muffler & Tires" ^
  --description "Inventory Management System for Edmundo's Muffler & Tires" ^
  --win-dir-chooser ^
  --win-menu ^
  --win-shortcut ^
  --icon src/main/resources/app/mufflershopapp/icon.ico

if %ERRORLEVEL% NEQ 0 (
    echo ERROR: jpackage failed
    echo Make sure you have JDK 19+ installed with jpackage
    pause
    exit /b 1
)

echo.
echo ===============================================
echo SUCCESS! Windows installer created
echo ===============================================
echo.
echo The installer is in the current directory:
dir /b *.exe
echo.
echo You can now distribute this .exe file to Windows users
pause
