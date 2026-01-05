# Muffler Shop Inventory Management System

## Overview
A JavaFX desktop application for managing a muffler shop's inventory, customers, vehicles, and work orders. Built with Java 19, JavaFX, and SQLite database.

## Recent Changes
**Date:** November 12, 2025

**Latest Session:**
- **Native Installer Build Scripts:** Created jpackage build scripts for professional installers
  * `build-windows-installer.bat` - Creates Windows .exe installer (self-contained, ~70-100MB)
  * `build-macos-installer.sh` - Creates macOS .dmg installer (self-contained, ~70-100MB)
  * Installers bundle Java runtime - end users don't need Java installed
  * Must build on target platform (Windows for .exe, macOS for .dmg)
  * See INSTALLER-BUILD-GUIDE.md for complete instructions
- **JAR Distribution (Fallback):** Configured proper JavaFX distribution with external dependencies
  * Distribution folder (`dist/`) contains:
    - MufflerShopApp.jar (78KB - application code)
    - lib/ folder (17 dependency JARs including JavaFX, ~20MB total)
    - run.bat and run.sh launch scripts with proper module configuration
    - README.txt with user instructions
  * Must distribute entire `dist/` folder (JAR + lib/ folder together)
  * Requires users to have Java 19+ installed
  * See DISTRIBUTION.md for JAR distribution details
- **UI Dialog Improvements:** Fixed Add Work Order dialog layout
  * Dialog width set to 600px for optimal readability
  * Parts table reduced to 120px height for compact display
  * Parts selector organized in two rows with proper spacing

**Previous Session:**
- **Branding Updates:** Updated application to display business name throughout
  * Window title: "Edmundo's Muffler & Tires - Inventory Management"
  * Application header: "🔧 Edmundo's Muffler & Tires"
  * Replaced all generic placeholder text with actual business name
- **PDF Receipt Generation Feature:** Implemented professional PDF receipt generation for work orders
  * Uses Apache PDFBox 3.0.3 library (free, open-source)
  * Right-click on any work order → "Print Receipt" to generate PDF
  * Receipts saved to project directory with unique timestamped filenames (receipt-INV-XXXX-YYYYMMDD-HHMMSS.pdf)
  * Includes shop header ("Edmundo's Muffler & Tires" at 300 N Elm St, Waxahachie, TX 75165)
  * Customer info, vehicle details, parts list with pricing, subtotal, 8% tax, and total
  * Professional formatting with proper alignment, separators, and layout matching receipt standards
- **Bug Fixes:** Fixed customer ComboBox issues across all dialogs:
  * Removed excess information display - now shows clean "FirstName LastName" format
  * Fixed ClassCastException error when adding work orders
  * Implemented proper StringConverter for type-safe searchable customer selection
  * Fixed WorkOrderItem quantity column to use lambda instead of PropertyValueFactory for record compatibility
  * Restored real-time search/filter functionality with FilteredList
- **Customer Selection UX:** Improved customer selection with proper editable ComboBox that safely filters by name, phone, or ID while maintaining type safety
- **Data Refresh Improvements:** Fixed all data update issues:
  * Vehicles tab now updates immediately after work order creation, editing, deletion, or status changes
  * All tabs now properly refresh after any data modification
  * No app reboot required to see changes
- **UI Improvements in Add Work Order Dialog:**
  * Fixed ComboBox size changes - customer and vehicle dropdowns now maintain consistent width (300px)
  * Made description and date labels bold and clearly visible
  * Improved overall dialog layout and consistency
  * Reorganized parts selector - Part and Qty fields on one row, buttons on separate row below
  * Increased part selector width to 280px and quantity spinner to 100px
  * Reduced parts table height to 120px for more compact layout
  * Dialog width optimized at 600px with proper padding
  * Labels no longer cut off, all controls clearly visible

**Previous Session:**
- **Three-Stage Work Order Status System:** Migrated from boolean 'completed' field to three-stage status workflow: "In Progress" (Orange) → "Complete" (Red) → "Paid" (Green)
- **Complete Add Work Order Dialog:** Fully functional dialog with customer selection, vehicle selection, description, date picker, parts selection with stock validation, and real-time cost calculation
- **Complete Edit Work Order Dialog:** Edit all work order fields including description, date, and status; delete work orders with automatic inventory restoration
- **Searchable Customer ComboBox:** Implemented real-time filtering in Add/Edit Vehicle dialogs - search by name, phone, or ID as you type
- **Status Progression:** Right-click context menu on work orders to advance through workflow stages (In Progress → Complete → Paid)
- **Date Picker Integration:** Work order creation date now properly saved from user selection instead of defaulting to current date

**Previous Sessions:**
- Converted from GitHub import to fully functional Replit project
- Fixed database initialization issues with foreign key constraints
- Created complete JavaFX GUI with 4 tabs: Vehicles, Parts Inventory, Customers, and Work Orders
- Implemented full CRUD operations for all entities with edit/delete dialogs
- Implemented real-time search functionality across all tabs that persists after data modifications
- Added proper input validation with user-friendly error messages for all add/edit dialogs
- Implemented work order cost calculation (quantity × $50 per part placeholder)
- Added VIN length validation to prevent crashes on short VINs
- Styled interface to match modern management system design
- Database now persists between runs (doesn't delete existing data on startup)
- Installed X11 libraries for JavaFX VNC compatibility

## Project Architecture

### Technology Stack
- **Language:** Java 19
- **UI Framework:** JavaFX 21.0.6
- **Database:** SQLite 3.45.3
- **Build Tool:** Maven
- **Additional Libraries:** ControlsFX, Ikonli

### Database Schema
- **CUSTOMER:** Customer information (ID, name, contact, address)
- **VEHICLE:** Vehicle registry (VIN, customer FK, make, model, color, year, mileage)
- **PRODUCT:** Parts inventory (ID, name, quantity, supplier, category, min count, description)
- **WORKORDER:** Service work orders (ID, customer FK, vehicle FK, description, date, status: "In Progress"/"Complete"/"Paid")
- **WORKORDERITEM:** Line items for work orders (order FK, line number, product FK, quantity)

### Application Structure
```
src/
├── main/
│   ├── java/
│   │   └── app/mufflershopapp/
│   │       ├── controller/          # UI Controllers and View Models
│   │       │   ├── MainApplication.java
│   │       │   ├── MainController.java
│   │       │   ├── VehicleView.java
│   │       │   ├── PartView.java
│   │       │   ├── CustomerView.java
│   │       │   └── WorkOrderView.java
│   │       ├── db/                  # Data Access Layer
│   │       │   ├── BaseDao.java
│   │       │   ├── DataSource.java
│   │       │   ├── CustomerDao.java
│   │       │   ├── VehicleDao.java
│   │       │   ├── ProductDao.java
│   │       │   ├── WorkOrderDao.java
│   │       │   └── WorkOrderItemDao.java
│   │       ├── model/               # Data Models
│   │       │   ├── Customer.java
│   │       │   ├── Vehicle.java
│   │       │   ├── Product.java
│   │       │   ├── WorkOrder.java
│   │       │   └── WorkOrderItem.java
│   │       ├── service/             # Business Logic
│   │       │   └── WorkOrderService.java
│   │       └── Launcher.java        # Application Entry Point
│   └── resources/
│       ├── app/mufflershopapp/
│       │   ├── main-view.fxml       # Main UI Layout
│       │   └── styles.css
│       └── db/
│           ├── schema.sql           # Database Schema
│           └── seed.sql             # Sample Data
```

## Features

### Implemented
1. **Vehicles Tab**
   - View all customer vehicles with details (make, model, year, color, VIN, mileage)
   - See associated customer and last service information
   - Real-time search filtering by VIN, vehicle name, or customer
   - Add new vehicles with **searchable customer dropdown** (filter by name/phone/ID)
   - Edit existing vehicle information with **searchable customer selection** (double-click to edit)
   - Delete vehicles with confirmation prompt

2. **Parts Inventory Tab**
   - View all parts with stock levels
   - Color-coded stock status (green for in stock, red for low stock)
   - View part details (ID, description, category, supplier, min count)
   - Real-time search filtering by part name, category, or supplier
   - Add new parts with field validation
   - Edit part information (double-click to edit)
   - Delete parts with confirmation prompt
   - Low stock count displayed in header

3. **Customers Tab**
   - View customer directory with contact information
   - Display vehicle count per customer
   - Track last visit dates
   - Real-time search filtering by name, contact, or address
   - Add new customers with required field validation
   - Edit customer information (double-click to edit)
   - Delete customers with confirmation prompt

4. **Work Orders Tab**
   - View all service work orders with cost calculations
   - See vehicle and customer information
   - Display parts used with quantities and prices
   - Real-time search filtering by vehicle, customer, or parts
   - **Three-stage status workflow** with color-coded display:
     * Orange (#FF8C00) = "In Progress"
     * Red (#DC3545) = "Complete"
     * Green (#28A745) = "Paid"
   - **Right-click context menu** to progress work order to next status
   - Track order dates and descriptions
   - Statistics: total orders, by status counts
   - Total cost computed from parts (quantity × $50 placeholder per part)
   - **Complete Add Work Order Dialog:**
     * Searchable customer selection
     * Vehicle selection (filtered by customer)
     * Description with multi-line text area
     * Date picker for order creation date
     * Parts selection with stock validation
     * Add/remove parts with quantity tracking
     * Real-time cost calculation
     * Automatic inventory decrement
   - **Complete Edit Work Order Dialog:**
     * Edit description, date, and status
     * Delete work order with inventory restoration
     * Full transactional integrity via WorkOrderService

### To Be Implemented
- Product pricing field (currently using $50 placeholder)
- Labor cost tracking for work orders
- Report generation and analytics dashboard
- Advanced filtering and sorting options
- Data export (CSV)
- User authentication and access control
- Backup/restore functionality

## Running the Application

The application runs automatically in VNC mode (GUI desktop application). The workflow is configured to:
1. Clean build with Maven
2. Launch JavaFX application
3. Initialize SQLite database (if not exists)
4. Load sample data (if new database)

### Database
- Location: `mufflershop.db` in project root
- The database persists between runs
- Sample data is only loaded on first run
- Includes 5 customers, 6 vehicles, 8 products, and 6 work orders

## Development Notes

### Database Access
All database operations use the DAO pattern with exception handling. SQL exceptions are caught and displayed to users via error dialogs.

### JavaFX Structure
- Main controller handles all tab logic
- View models (VehicleView, PartView, etc.) format data for display
- Dialogs use GridPane layouts for consistent form styling
- TableViews with custom cell factories for colored status badges

### Styling
- Modern clean interface with white backgrounds
- Black action buttons with white text
- Color-coded status indicators (green = good/completed, red/orange = warning/in-progress)
- Responsive layouts with HBox and VBox containers

## Future Enhancements
- Add product pricing field to replace $50 placeholder
- Implement labor cost tracking and calculation
- Generate printable invoices and work order PDFs
- Add reporting dashboard with charts and analytics
- Implement data export (CSV, PDF)
- Add user authentication and role-based access
- Backup/restore functionality
- Email notifications for completed work orders
- Customer portal for viewing work order status
