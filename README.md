# Virtual Wardrobe & Avatar Outfit Matcher (Java 21 LTS)

A modern Java 21 client-server desktop application for managing a personal wardrobe and visualizing outfit combinations on a customized avatar. Built with **Java 21**, **JavaFX (3 interactive scenes)**, **multi-threaded TCP Sockets**, **JDBC relational database persistence (H2 / MySQL)**, **role-based access control**, **JUnit 5 tests**, and **CLI startup modes**.

---

## ☕ Architecture & Technical Highlights

- **Java 21 LTS Features:** Records (`StorageResult`, `RankedOutfit`, `ClothingItemRecord`, `OutfitRecord`), Sequenced Collections (`getFirst()`, `getLast()`, `reversed()`), Pattern Matching for `instanceof`, Enhanced Switch Expressions, Text Blocks, and `AutoCloseable` `ExecutorService`.
- **Three-Scene JavaFX Desktop Interface:**
  1. **Login, Registration & Avatar Studio (`AuthProfileSceneBuilder`):** Sign in or create an account and customize avatar traits (skin tone, body type, height) with a live graphical `Canvas` preview.
  2. **Virtual Dressing Room & Swipe Matcher (`DressingRoomSceneBuilder`):** Swipe across `TOP`, `BOTTOM`, `FOOTWEAR`, `OUTERWEAR`, and `ACCESSORY` slots with photo thumbnails, live avatar preview, style harmony scoring, parallel match suggestions, and outfit saving.
  3. **Wardrobe Catalog, Outfits & Role Administration (`CatalogAdminSceneBuilder`):** Searchable wardrobe `TableView` with `FileChooser` photo selection, JDBC insert/update/delete, saved outfits lookbook, Stylist multi-user wardrobe review, and Admin user role management.
- **Multi-Threaded TCP Sockets (`WardrobeServer` & `WardrobeSocketClient`):** `ServerSocket` backed by a worker thread pool (`Executors.newCachedThreadPool()`) serves multiple concurrent clients simultaneously.
- **Parallel Outfit Analysis (`OutfitMatchAnalyzer`):** Evaluates candidate outfit combinations concurrently across worker threads to rank top harmonious looks.
- **JDBC Relational Database (`WardrobeDatabase` & `sql/schema.sql`):** Parameterized `PreparedStatement` queries, inserts, updates, and transactions across `users`, `avatars`, `clothing_items`, `outfits`, and `outfit_items`. Configured for embedded H2 (`MODE=MySQL`) by default and easily switched to MySQL via `config/app.properties`.
- **Role-Based Access Control (`UserRole`):**
  - `CUSTOMER`: Manages own avatar, clothes, and outfits.
  - `STYLIST`: Inspects all users' wardrobes and outfits in addition to personal closet management.
  - `ADMIN`: Full access including querying all users and updating user roles in JDBC.
- **Strict Input Validation (`InputValidator`) & Custom Exceptions:** Validates usernames, passwords, emails, roles, categories, photo paths, heights, ports, and SQL-safe strings prior to domain logic or database calls.

---

## 🚀 Quickstart: Build, Test & Run

### 1. Compile & Sync Dependencies
```cmd
.\compile.bat
```

### 2. Run JUnit 5 Unit Test Suite
Runs all constructor tests and behavior tests (swiping, style conflicts, file persistence, JDBC queries/updates, role permissions, parallel threads, and multi-client TCP sockets):
```cmd
.\test.bat
```

### 3. Launch Desktop UI (JavaFX - 3 Scenes)
```cmd
.\run-fx.bat
```
*(Connects to a running `WardrobeServer`, or automatically boots a local server thread on port `9090` if none is running yet.)*

### 4. Launch Standalone Multi-Threaded Server + Multiple Clients
In Terminal 1 (Server):
```cmd
.\run-server.bat
```
In Terminals 2 & 3 (Concurrent JavaFX or Socket CLI Clients):
```cmd
.\run-fx.bat
.\run.bat --client
```

### 5. Classic CLI Startup Modes
- **Main Menu:** `.\run.bat`
- **Virtual Dressing Room:** `.\run.bat --dressing-room`
- **Wardrobe Inventory:** `.\run.bat --inventory`
- **Avatar Customizer:** `.\run.bat --avatar`
- **Command-Line Help:** `.\run.bat --help`

---

## 📁 Project Structure

```
P3/
├── pom.xml                                    (Maven Java 21 configuration)
├── sql/schema.sql                             (Relational SQL schema for MySQL / H2)
├── config/app.properties                      (Startup mode, DB URL, server port)
├── data/wardrobe_data.txt                     (Local text storage file)
├── images/                                    (Folder holding clothing photos)
├── compile.bat / test.bat / run.bat / run-server.bat / run-fx.bat
├── src/
│   ├── main/java/wardrobe/
│   │   ├── Main.java                          (Unified entry point)
│   │   ├── config/AppConfiguration.java       (Properties & CLI flag loader)
│   │   ├── database/WardrobeDatabase.java     (JDBC queries, inserts, updates & role guards)
│   │   ├── exception/                         (Custom domain & authorization exceptions)
│   │   ├── model/                             (Interfaces, enums, entities, user accounts)
│   │   ├── network/                           (WardrobeServer, WardrobeSocketClient, DTOs)
│   │   ├── service/                           (DressingRoom, OutfitMatchAnalyzer, WardrobeFileStorage)
│   │   ├── ui/                                (WardrobeFxApplication + 3 Scene builders + AvatarCanvasRenderer)
│   │   └── validation/InputValidator.java     (Input & DB sanitization layer)
│   └── test/java/wardrobe/
│       ├── ConstructorCoverageTest.java       (Unit tests covering every constructor)
│       ├── WardrobeBehaviorTest.java          (Swiping, harmony, validation, file persistence)
│       ├── DatabaseAndRolesTest.java          (JDBC query/insert/update & role access)
│       └── SocketServerThreadsTest.java       (Multi-client TCP sockets & parallel threads)
├── DIAGRAM.md
└── PRESENTATION.md
```
