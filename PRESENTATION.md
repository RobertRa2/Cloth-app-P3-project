# Presentation Guide

## Virtual Wardrobe & Avatar Outfit Matcher

This document provides the walkthrough structure, talking points, interactive workflow steps, and technical answers for presenting the application.

---

### 1. Presentation Structure (5 minutes)

#### Step 1: Introduction & Concept (45 seconds)
> *"My project is a **Virtual Wardrobe & Avatar Outfit Matcher** built in **Java 21**. It helps users organize the clothes they own (including real photo files, categories, colors, styles, and seasons), personalize a digital avatar matching their physical appearance (skin tone, body type, and height), and swipe through garment combinations in a virtual dressing room to preview outfits visually and evaluate style harmony."*

#### Step 2: Architecture & Technical Stack (1 minute)
> *"The project is structured as a modular client-server application:*
> - ***Domain & Collections:*** Built around domain-specific interfaces (`Wearable`, `StyleCoordinator`) and entities (`UserAccount`, `UserAvatar`, `ClothingItem`, `Outfit`, `Wardrobe`), utilizing `List`, `Map`, `EnumMap`, `Set`, and Java 21 Sequenced Collections.
> - ***Database (JDBC):*** `WardrobeDatabase` manages relational tables (`users`, `avatars`, `clothing_items`, `outfits`, `outfit_items`) via parameterized `PreparedStatement` queries, inserts, updates, and transactions (configured with H2 in MySQL mode and compatible with MySQL).
> - ***Role-Based Access Control:*** Accounts hold roles (`CUSTOMER`, `STYLIST`, `ADMIN`) enforced on both the database/server boundary (`UnauthorizedAccessException`) and the UI.
> - ***TCP Sockets & Threads:*** `WardrobeServer` accepts multiple concurrent `Socket` connections using a worker thread pool, while `OutfitMatchAnalyzer` evaluates candidate outfit combinations in parallel across worker threads.
> - ***JavaFX Desktop Interface (3 Scenes):*** Login & Avatar Studio, Virtual Dressing Room & Swipe Matcher, and Wardrobe Catalog & Role Admin Panel.*"

#### Step 3: Live Walkthrough Steps (2.5 minutes)

1. **Run the Unit Test Suite:**
   ```cmd
   .\test.bat
   ```
   Show JUnit 5 running tests for every constructor across all classes plus behavioral tests (swiping, style conflicts, file persistence, JDBC queries/updates, role enforcement, parallel threads, and multi-client TCP sockets).

2. **Start the Multi-Threaded Socket Server:**
   ```cmd
   .\run-server.bat
   ```

3. **Open Two Concurrent JavaFX Desktop Clients:**
   ```cmd
   .\run-fx.bat
   ```
   - **Scene 1 (Login & Avatar Studio):** Sign in as `robert` (`pass123`, `CUSTOMER`), adjust avatar height/skin tone/body build, observe the live `Canvas` update, and save to JDBC.
   - **Scene 2 (Virtual Dressing Room):** Click `<` / `>` buttons to swipe `TOP`, `BOTTOM`, `FOOTWEAR`, `OUTERWEAR`, `ACCESSORY`, see the avatar re-dress and photo thumbnails update, click **Find Top Matches via Threads** (runs parallel worker threads on the server), and save a new outfit to JDBC.
   - **Scene 3 (Catalog & Roles):** Browse or filter items queried from JDBC, add or update an item with `FileChooser` photo selection, toggle favorite outfits (JDBC `UPDATE`), and show role restrictions (`CUSTOMER` cannot view other users' closets or admin user table).
   - Launch a second client (`.\run-fx.bat`) and sign in as `admin` (`admin123`, `ADMIN`) to show concurrent server worker threads and full access to **Stylist All-Wardrobes View** and **Admin User & Roles** management.

---

### 2. Quick Account Reference

| Username | Password | Role | Access Scope |
| :--- | :--- | :--- | :--- |
| `robert` | `pass123` | `CUSTOMER` | Own avatar, wardrobe items, and saved outfits |
| `stylist` | `style123` | `STYLIST` | Own closet + read/inspect access across all users' wardrobes & outfits |
| `admin` | `admin123` | `ADMIN` | Full access to all data + user role management in JDBC |

---

### 3. Expected Technical Questions

- **How does client-server communication work?**
  `WardrobeSocketClient` connects over TCP `Socket` to `WardrobeServer` (`ServerSocket`), exchanging serialized `SocketRequest` and `SocketResponse` packets. Each client runs in its own thread from a cached thread pool.
- **How are SQL injection and invalid inputs prevented?**
  Every input passes through `InputValidator` (regex checks, length bounds, image extension & traversal checks, SQL-unsafe token rejection) both in the UI/CLI and again on the server before reaching `WardrobeDatabase`, where every SQL query uses parameterized `PreparedStatement` bindings.
- **How are threads used?**
  Two ways: (1) `WardrobeServer` handles multiple concurrent connected clients in separate worker threads, and (2) `OutfitMatchAnalyzer` uses a fixed `ExecutorService` thread pool (`invokeAll` + `Future`) to score candidate outfit combinations in parallel.
