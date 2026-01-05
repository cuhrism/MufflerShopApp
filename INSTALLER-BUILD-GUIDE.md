# Native Installer Build Guide
## Edmundo's Muffler & Tires - Inventory Management System

This guide explains how to create native installers for Windows and macOS using jpackage.

## Overview

**jpackage** is the official Java tool (included in JDK 14+) that creates:
- **Windows**: `.exe` installer (self-contained, no Java required for end users)
- **macOS**: `.dmg` installer (self-contained, no Java required for end users)

## Important Notes

⚠️ **Platform-Specific Building**: You must build on the target platform:
- Build Windows `.exe` installer on a Windows machine
- Build macOS `.dmg` installer on a Mac

This is because jpackage bundles platform-specific Java runtime and native libraries.

## Prerequisites

### For Both Platforms:
1. **JDK 19 or higher** (includes jpackage)
   - Download from: https://adoptium.net/
   - Verify installation: `java -version` and `jpackage --version`

2. **Maven**
   - Windows: Download from https://maven.apache.org/download.cgi
   - macOS: Install with Homebrew: `brew install maven`
   - Verify: `mvn -version`

3. **Source Code**
   - Download the entire project source code from Replit
   - Extract to a folder on your build machine

## Building on Windows

### Steps:

1. **Open Command Prompt** in the project directory

2. **Run the build script**:
   ```cmd
   build-windows-installer.bat
   ```

3. **Wait for completion** (may take 2-5 minutes)

4. **Find your installer**:
   - File: `Edmundo's Muffler Shop-1.0.exe` (approximately 70-100 MB)
   - Location: Project root directory

### Manual Build (if script doesn't work):

```cmd
REM Build the application
mvn clean package -DskipTests

REM Prepare input
mkdir jpackage-input
copy target\MufflerShopApp-1.0-SNAPSHOT.jar jpackage-input\MufflerShopApp.jar
xcopy /s /y target\lib jpackage-input\lib\

REM Create installer
jpackage --input jpackage-input --name "Edmundo's Muffler Shop" --main-jar MufflerShopApp.jar --main-class app.mufflershopapp.Launcher --type exe --module-path jpackage-input/lib --add-modules javafx.controls,javafx.fxml --app-version 1.0 --vendor "Edmundo's Muffler & Tires" --win-dir-chooser --win-menu --win-shortcut
```

## Building on macOS

### Steps:

1. **Open Terminal** in the project directory

2. **Run the build script**:
   ```bash
   chmod +x build-macos-installer.sh
   ./build-macos-installer.sh
   ```

3. **Wait for completion** (may take 2-5 minutes)

4. **Find your installer**:
   - File: `Edmundo's Muffler Shop-1.0.dmg` (approximately 70-100 MB)
   - Location: Project root directory

### Manual Build (if script doesn't work):

```bash
# Build the application
mvn clean package -DskipTests

# Prepare input
rm -rf jpackage-input
mkdir -p jpackage-input
cp target/MufflerShopApp-1.0-SNAPSHOT.jar jpackage-input/MufflerShopApp.jar
cp -r target/lib jpackage-input/

# Create installer
jpackage \
  --input jpackage-input \
  --name "Edmundo's Muffler Shop" \
  --main-jar MufflerShopApp.jar \
  --main-class app.mufflershopapp.Launcher \
  --type dmg \
  --module-path jpackage-input/lib \
  --add-modules javafx.controls,javafx.fxml \
  --app-version 1.0 \
  --vendor "Edmundo's Muffler & Tires"
```

## What the Installers Include

✅ **Self-Contained**: Includes Java runtime - users don't need Java installed
✅ **All Dependencies**: JavaFX, SQLite, PDFBox bundled automatically
✅ **Desktop Integration**: 
   - Windows: Start Menu shortcut, Desktop icon
   - macOS: Applications folder integration
✅ **Professional**: Looks like any other native application

## Distribution

### Windows Installer (`.exe`):
- Users double-click to install
- Installs to `C:\Program Files\Edmundo's Muffler Shop\` by default
- Creates Start Menu and Desktop shortcuts
- Uninstaller included in Control Panel

### macOS Installer (`.dmg`):
- Users double-click and drag to Applications folder
- Appears like any Mac app
- Can be uninstalled by dragging to Trash

## File Sizes

- **Windows .exe installer**: ~70-100 MB
- **macOS .dmg installer**: ~70-100 MB
- **Installed size**: ~150-200 MB (includes embedded Java runtime)

## Troubleshooting

### "jpackage: command not found"
- Make sure you have JDK 14+ (not just JRE)
- Check PATH includes JDK bin folder
- Verify: `jpackage --version`

### "Maven build failed"
- Ensure Maven is installed: `mvn -version`
- Check internet connection (Maven downloads dependencies)

### Build succeeds but installer doesn't work
- Make sure you built on the correct platform (Windows for .exe, Mac for .dmg)
- Try running from command line to see error messages

### App doesn't start after installation
- Check that you used JDK 19+ to build
- Ensure all source files were included in the build

## Alternative: JAR Distribution (Cross-Platform)

If you can't build native installers, the `dist/` folder provides a cross-platform JAR solution:
- Smaller download (~26 MB)
- Works on Windows, macOS, Linux
- Requires users to have Java 19+ installed
- See `DISTRIBUTION.md` for details

## Recommended Approach

For professional distribution to business users:
1. **Primary**: Build native installers (.exe for Windows, .dmg for macOS)
2. **Fallback**: Provide JAR distribution for users who prefer it or use Linux

## Questions?

Contact: Edmundo's Muffler & Tires
Location: 300 N Elm St, Waxahachie, TX 75165
