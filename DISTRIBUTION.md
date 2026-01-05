# Edmundo's Muffler & Tires - Distribution Guide

## Recommended: Native Installers (jpackage)

**For the best user experience**, build native installers using jpackage:
- **Windows**: `.exe` installer (~70-100 MB, includes Java runtime)
- **macOS**: `.dmg` installer (~70-100 MB, includes Java runtime)
- Users don't need to install Java
- Professional installation experience

📖 **See `INSTALLER-BUILD-GUIDE.md` for complete instructions**

Build scripts provided:
- `build-windows-installer.bat` (run on Windows with JDK 19+)
- `build-macos-installer.sh` (run on macOS with JDK 19+)

---

## Alternative: JAR Distribution (Cross-Platform)

If you prefer a lighter download or can't build native installers, use the JAR distribution below.

### Distribution Package

The application is packaged as a folder containing the application JAR and its dependencies. This approach ensures JavaFX works properly on all platforms.

**Location**: `dist/` folder

**Contents**:
- `MufflerShopApp.jar` - Main application (78 KB)
- `lib/` folder - All dependencies including JavaFX (17 files, ~20 MB total)
- `run.bat` - Windows launch script
- `run.sh` - Mac/Linux launch script
- `README.txt` - User instructions

## System Requirements

To run the application, users need:
- **Java Runtime Environment (JRE) 19 or higher**
- **Operating System**: Windows, macOS, or Linux

## How to Run the Application

### Option 1: Launch Scripts (Recommended)

**Windows**:
- Double-click `run.bat`
- Or from command prompt: `run.bat`

**Mac/Linux**:
- Double-click `run.sh`
- Or from terminal: `./run.sh`

### Option 2: Command Line

**Windows** (from inside `dist/` folder):
```cmd
java --module-path lib --add-modules javafx.controls,javafx.fxml -cp "MufflerShopApp.jar;lib/*" app.mufflershopapp.Launcher
```

**Mac/Linux** (from inside `dist/` folder):
```bash
java --module-path lib --add-modules javafx.controls,javafx.fxml -cp "MufflerShopApp.jar:lib/*" app.mufflershopapp.Launcher
```

### Option 3: With Specific Java Version
If users have multiple Java versions installed:
```bash
/path/to/java19/bin/java -jar MufflerShopApp.jar
```

## Database

- The application will automatically create a SQLite database file (`mufflershop.db`) in the same directory where it's run
- On first run, it will populate the database with sample data
- The database file contains all customer, vehicle, parts, and work order information

## PDF Receipts

- Receipt PDFs are saved in the same directory where the application is run
- Filename format: `receipt-INV-XXXX-YYYYMMDD-HHMMSS.pdf`

## Distribution Checklist

When distributing the application to others, **distribute the entire `dist/` folder**:

1. ✅ Include `MufflerShopApp.jar`
2. ✅ Include the entire `lib/` folder with all dependency files
3. ✅ Include `run.bat` and `run.sh` launch scripts
4. ✅ Include `README.txt` with user instructions
5. ✅ Inform users they need Java 19 or higher installed

**Important**: The `lib/` folder must stay in the same directory as `MufflerShopApp.jar`. Do not separate them!

## Creating a ZIP for Distribution

To create a distributable ZIP file:
```bash
cd dist
zip -r MufflerShopApp-v1.0.zip .
```

Or simply compress the `dist/` folder using your system's file compression tool.

## Building the Package Yourself

If you need to rebuild the distribution package:
```bash
mvn clean package -DskipTests
```

Then the distribution files will be in:
- `target/MufflerShopApp-1.0-SNAPSHOT.jar` → Copy to `dist/MufflerShopApp.jar`
- `target/lib/` → Copy to `dist/lib/`

## Troubleshooting

**"Unable to access jarfile MufflerShopApp.jar"**
- Make sure you're running the command from inside the `dist/` folder
- Check file permissions

**"Unsupported class file major version"**
- User needs Java 19 or higher
- Check Java version: `java -version`
- Download Java from: https://adoptium.net/

**"Error: Could not find or load main class"**
- Ensure the `lib/` folder is in the same directory as `MufflerShopApp.jar`
- All files in `lib/` must be present

**"JavaFX runtime components are missing"**
- This error shouldn't occur with the new packaging approach
- If it does, ensure all JavaFX JARs are in the `lib/` folder

**Application doesn't start (no error)**
- Try running from command line to see error messages
- Use the launch scripts (`run.bat` or `run.sh`) which show errors

## Technical Details

- **Main Class**: `app.mufflershopapp.Launcher`
- **Java Version**: 19
- **JavaFX Version**: 21.0.6
- **Build Tool**: Maven
- **Packaging**: JAR with external dependencies (lib/ folder)
- **Dependencies**: 17 JAR files including JavaFX modules, SQLite, PDFBox

## Why Not a Single Fat JAR?

JavaFX applications require proper module handling and native libraries. Packaging everything into a single "fat JAR" causes runtime errors. The current approach keeps JavaFX modules separate, ensuring the application works correctly on all platforms.
