#!/bin/bash
# Build macOS Installer for Edmundo's Muffler & Tires
# Requirements: JDK 19+ with jpackage (included in JDK 14+)

set -e  # Exit on error

echo "==============================================="
echo "Building macOS Installer"
echo "==============================================="

# Step 1: Build the application
echo "Step 1: Building application with Maven..."
mvn clean package -DskipTests

# Step 2: Create jpackage input directory
echo "Step 2: Preparing jpackage input..."
rm -rf jpackage-input
mkdir -p jpackage-input
cp target/MufflerShopApp-1.0-SNAPSHOT.jar jpackage-input/MufflerShopApp.jar
cp -r target/lib jpackage-input/

# Step 3: Run jpackage to create macOS installer
echo "Step 3: Creating macOS installer with jpackage..."
jpackage \
  --input jpackage-input \
  --name "Edmundo's Muffler Shop" \
  --main-jar MufflerShopApp.jar \
  --main-class app.mufflershopapp.Launcher \
  --type dmg \
  --module-path jpackage-input/lib \
  --add-modules javafx.controls,javafx.fxml \
  --app-version 1.0 \
  --vendor "Edmundo's Muffler & Tires" \
  --description "Inventory Management System for Edmundo's Muffler & Tires" \
  --mac-package-name "MufflerShop"

echo ""
echo "==============================================="
echo "SUCCESS! macOS installer created"
echo "==============================================="
echo ""
echo "The installer is in the current directory:"
ls -lh *.dmg
echo ""
echo "You can now distribute this .dmg file to macOS users"
