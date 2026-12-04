package wardrobe;

import wardrobe.config.AppConfiguration;
import wardrobe.database.WardrobeDatabase;
import wardrobe.exception.DuplicateClothingItemException;
import wardrobe.exception.IncompatibleClothingException;
import wardrobe.exception.InvalidOutfitException;
import wardrobe.exception.UnauthorizedAccessException;
import wardrobe.model.*;
import wardrobe.network.WardrobeServer;
import wardrobe.network.WardrobeSocketClient;
import wardrobe.service.DressingRoom;
import wardrobe.service.WardrobeFileStorage;
import wardrobe.ui.WardrobeFxApplication;
import wardrobe.validation.InputValidator;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

// Main application entry point for the Virtual Wardrobe & Avatar Outfit Matcher
public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static AppConfiguration config;
    private static Wardrobe wardrobe;
    private static UserAvatar avatar;
    private static DressingRoom dressingRoom;
    private static WardrobeFileStorage storage;

    public static void main(String[] args) {
        config = new AppConfiguration();
        config.initialize(args);

        if (config.getMode() == AppConfiguration.AppMode.JAVAFX) {
            WardrobeFxApplication.launchWithConfig(config, args);
            return;
        }

        if (config.getMode() == AppConfiguration.AppMode.SERVER) {
            runSocketServer();
            return;
        }

        if (config.getMode() == AppConfiguration.AppMode.SOCKET_CLI) {
            runSocketCliClient();
            return;
        }

        System.out.println("===============================================================================");
        System.out.println("                    VIRTUAL WARDROBE & AVATAR OUTFIT MATCHER");
        System.out.println("===============================================================================");

        storage = new WardrobeFileStorage();

        // Load wardrobe and avatar data from file
        initializeData();

        // Start in the requested mode based on CLI arguments or config (Java 21 Enhanced Switch)
        switch (config.getMode()) {
            case DRESSING_ROOM -> {
                System.out.println("\n>>> STARTING DIRECTLY IN VIRTUAL DRESSING ROOM <<<\n");
                handleVirtualDressingRoom();
                runInteractiveMenu();
            }
            case INVENTORY -> {
                System.out.println("\n>>> STARTING DIRECTLY IN WARDROBE INVENTORY <<<\n");
                handleViewWardrobeInventory();
                runInteractiveMenu();
            }
            case AVATAR -> {
                System.out.println("\n>>> STARTING DIRECTLY IN AVATAR CUSTOMIZER <<<\n");
                handleCustomizeAvatar();
                runInteractiveMenu();
            }
            case INTERACTIVE -> runInteractiveMenu();
            default -> runInteractiveMenu();
        }

        System.out.println("\nApplication closed gracefully. Have a great day!");
    }

    private static void runSocketServer() {
        System.out.println("=== STARTING MULTI-THREADED WARDROBE TCP SERVER ===");
        try {
            WardrobeDatabase db = new WardrobeDatabase(
                    config.getDbUrl(), config.getDbUser(), config.getDbPassword());
            WardrobeServer server = new WardrobeServer(config.getServerPort(), db);
            Runtime.getRuntime().addShutdownHook(new Thread(server::stop));
            server.start();
        } catch (IOException | SQLException e) {
            System.err.printf("[Server Fatal Error] %s\n", e.getMessage());
        }
    }

    private static void runSocketCliClient() {
        System.out.printf("=== CONNECTING SOCKET CLI CLIENT TO %s:%d ===\n",
                config.getServerHost(), config.getServerPort());
        try (WardrobeSocketClient client = new WardrobeSocketClient(config.getServerHost(), config.getServerPort())) {
            client.connect();
            System.out.println("[Client] " + client.ping());

            System.out.print("Username: ");
            String username = InputValidator.validateUsername(scanner.nextLine());
            System.out.print("Password: ");
            String password = InputValidator.validatePassword(scanner.nextLine());

            UserAccount account = client.login(username, password);
            System.out.printf("[Client] Signed in as %s (Role: %s)\n", account.getUsername(), account.getRole());

            List<ClothingItem> items = client.getItems(account.getId());
            System.out.printf("[Client] Retrieved %d items from DB via Socket:\n", items.size());
            for (ClothingItem item : items) {
                System.out.println("  - " + item.getSummary());
            }
        } catch (IOException | UnauthorizedAccessException | DuplicateClothingItemException
                 | InvalidOutfitException | IllegalArgumentException e) {
            System.err.printf("[Socket Client Error] %s\n", e.getMessage());
        }
    }

    // Loads wardrobe from file, or seeds realistic default clothes if first time running
    private static void initializeData() {
        File dataFile = new File(config.getDataFilePath());
        if (dataFile.exists()) {
            try {
                System.out.printf("[Storage] Loading existing data from '%s'...\n", config.getDataFilePath());
                WardrobeFileStorage.StorageResult result = storage.loadFromFile(config.getDataFilePath());
                wardrobe = result.getWardrobe();
                avatar = result.getAvatar();
                dressingRoom = new DressingRoom(wardrobe, avatar);
                System.out.printf("[Storage] Success: Loaded %d clothing items and %d saved outfits.\n",
                        wardrobe.getTotalItemCount(), wardrobe.getSavedOutfitCount());
                return;
            } catch (FileNotFoundException e) {
                System.err.printf("[Storage Error] File not found: %s. Creating new wardrobe.\n", e.getMessage());
            } catch (IOException e) {
                System.err.printf("[Storage Error] Failed to read '%s': %s. Initializing fresh wardrobe.\n",
                        config.getDataFilePath(), e.getMessage());
            } catch (IllegalArgumentException e) {
                System.err.printf("[Data Error] Corrupted data record in file: %s.\n", e.getMessage());
            }
        }

        // If file doesn't exist yet, seed initial items so the app is immediately usable
        System.out.println("[Storage] No existing data file found. Seeding initial wardrobe & avatar...");
        wardrobe = new Wardrobe(config.getDefaultOwner());
        avatar = new UserAvatar(config.getDefaultOwner() + "'s Avatar",
                config.getDefaultSkinTone(), config.getDefaultBodyType(), config.getDefaultHeight());

        seedSampleWardrobe(wardrobe);
        dressingRoom = new DressingRoom(wardrobe, avatar);

        // Save seed data to disk
        try {
            storage.saveToFile(wardrobe, avatar, config.getDataFilePath());
            System.out.printf("[Storage] Seed data saved to '%s'.\n", config.getDataFilePath());
        } catch (IOException e) {
            System.err.printf("[Storage Warning] Could not write seed file: %s\n", e.getMessage());
        }
    }

    // Populates the wardrobe with initial clothes across different categories
    private static void seedSampleWardrobe(Wardrobe w) {
        try {
            w.addItem(new ClothingItem("TOP-01", "White Oversized Tee", ClothingCategory.TOP,
                    "White", "Casual", "Summer", "images/white_tee.jpg"));
            w.addItem(new ClothingItem("TOP-02", "Navy Blue Wool Sweater", ClothingCategory.TOP,
                    "Navy Blue", "Casual", "Winter", "images/navy_sweater.png"));
            w.addItem(new ClothingItem("TOP-03", "Black Silk Button-Up Shirt", ClothingCategory.TOP,
                    "Black", "Formal", "All-Season", "images/black_silk_shirt.jpg"));

            w.addItem(new ClothingItem("BOT-01", "Vintage Blue Denim Jeans", ClothingCategory.BOTTOM,
                    "Blue", "Casual", "All-Season", "images/vintage_jeans.jpg"));
            w.addItem(new ClothingItem("BOT-02", "Tailored Charcoal Trousers", ClothingCategory.BOTTOM,
                    "Charcoal", "Formal", "All-Season", "images/charcoal_trousers.jpg"));
            w.addItem(new ClothingItem("BOT-03", "Beige Summer Chino Shorts", ClothingCategory.BOTTOM,
                    "Beige", "Casual", "Summer", "images/beige_shorts.jpg"));

            w.addItem(new ClothingItem("SHO-01", "Classic White Leather Sneakers", ClothingCategory.FOOTWEAR,
                    "White", "Casual", "All-Season", "images/white_sneakers.png"));
            w.addItem(new ClothingItem("SHO-02", "Black Leather Oxford Shoes", ClothingCategory.FOOTWEAR,
                    "Black", "Formal", "All-Season", "images/black_oxfords.jpg"));
            w.addItem(new ClothingItem("SHO-03", "Waterproof Winter Hiking Boots", ClothingCategory.FOOTWEAR,
                    "Brown", "Casual", "Winter", "images/winter_boots.jpg"));

            w.addItem(new ClothingItem("OUT-01", "Black Leather Biker Jacket", ClothingCategory.OUTERWEAR,
                    "Black", "Streetwear", "Spring/Fall", "images/leather_jacket.jpg"));
            w.addItem(new ClothingItem("OUT-02", "Camel Double-Breasted Trench Coat", ClothingCategory.OUTERWEAR,
                    "Camel", "Formal", "Spring/Fall", "images/camel_coat.jpg"));

            w.addItem(new ClothingItem("ACC-01", "Classic Silver Wristwatch", ClothingCategory.ACCESSORY,
                    "Silver", "Formal", "All-Season", "images/silver_watch.jpg"));
            w.addItem(new ClothingItem("ACC-02", "Dark Tortoise Sunglasses", ClothingCategory.ACCESSORY,
                    "Brown", "Casual", "Summer", "images/sunglasses.png"));

        } catch (DuplicateClothingItemException e) {
            System.err.println("Seed duplicate error: " + e.getMessage());
        }
    }

    // Main interactive menu loop
    private static void runInteractiveMenu() {
        boolean running = true;
        while (running) {
            printMainMenu();
            try {
                System.out.print("Select an option (0-7): ");
                String input = scanner.nextLine();
                int choice = InputValidator.validateMenuOption(input, 0, 7);

                switch (choice) {
                    case 1 -> handleVirtualDressingRoom();
                    case 2 -> handleAddNewClothingItem();
                    case 3 -> handleViewWardrobeInventory();
                    case 4 -> handleSavedOutfits();
                    case 5 -> handleCustomizeAvatar();
                    case 6 -> handleSaveDataToFile();
                    case 7 -> handleReloadDataFromFile();
                    case 0 -> running = false;
                }
            } catch (IllegalArgumentException e) {
                System.out.printf("\n[Validation Error] %s\n", e.getMessage());
            }
        }
    }

    private static void printMainMenu() {
        System.out.print("""
        -------------------------------------------------------------------------------
                                   MAIN APPLICATION MENU
        -------------------------------------------------------------------------------
          1. Enter Virtual Dressing Room (Swipe clothes & View Avatar)
          2. Add New Clothing Item (With photo path & attributes)
          3. View Wardrobe Inventory (Grouped by category)
          4. View Saved Outfits & Favorites
          5. Customize Your Avatar (Skin, body type, height)
          6. Save All Data to File
          7. Reload Data from File
          0. Exit
        -------------------------------------------------------------------------------
        """);
    }

    // Interactive dressing room screen where the user swipes through categories on the avatar
    private static void handleVirtualDressingRoom() {
        boolean inside = true;
        while (inside) {
            System.out.println(avatar.renderAvatarView());
            System.out.println("CURRENT SWIPE SELECTION:");
            for (ClothingCategory cat : ClothingCategory.values()) {
                ClothingItem item = dressingRoom.getCurrentItem(cat);
                int idx = dressingRoom.getCurrentIndex(cat) + 1;
                int total = dressingRoom.getCategorySize(cat);
                System.out.printf("   [%s] (%d/%d): %s\n",
                        cat.name(), idx, total, (item != null ? item.getName() + " - " + item.getImagePath() : "None"));
            }

            System.out.println("\nSWIPE CONTROLS:");
            System.out.println("  1. Swipe TOP       [< A | D >]    4. Swipe OUTERWEAR   [< J | L >]");
            System.out.println("  2. Swipe BOTTOM    [< S | F >]    5. Swipe ACCESSORY   [< U | O >]");
            System.out.println("  3. Swipe FOOTWEAR  [< Z | C >]    6. Check Style Harmony & Conflicts");
            System.out.println("  7. Save Current Look as Outfit    0. Return to Main Menu");
            System.out.print("Action: ");

            String cmd = scanner.nextLine().trim();
            if (cmd.equals("0")) {
                inside = false;
                break;
            }

            try {
                switch (cmd.toUpperCase()) {
                    // Swipe tops
                    case "1", "D" -> {
                        ClothingItem tNext = dressingRoom.swipeNext(ClothingCategory.TOP);
                        System.out.println(">> Swiped Next TOP: " + (tNext != null ? tNext.getName() : "None"));
                        checkStyleConflictAlert(tNext);
                    }
                    case "A" -> {
                        ClothingItem tPrev = dressingRoom.swipePrevious(ClothingCategory.TOP);
                        System.out.println(">> Swiped Prev TOP: " + (tPrev != null ? tPrev.getName() : "None"));
                        checkStyleConflictAlert(tPrev);
                    }

                    // Swipe bottoms
                    case "2", "F" -> {
                        ClothingItem bNext = dressingRoom.swipeNext(ClothingCategory.BOTTOM);
                        System.out.println(">> Swiped Next BOTTOM: " + (bNext != null ? bNext.getName() : "None"));
                        checkStyleConflictAlert(bNext);
                    }
                    case "S" -> {
                        ClothingItem bPrev = dressingRoom.swipePrevious(ClothingCategory.BOTTOM);
                        System.out.println(">> Swiped Prev BOTTOM: " + (bPrev != null ? bPrev.getName() : "None"));
                        checkStyleConflictAlert(bPrev);
                    }

                    // Swipe footwear
                    case "3", "C" -> {
                        ClothingItem sNext = dressingRoom.swipeNext(ClothingCategory.FOOTWEAR);
                        System.out.println(">> Swiped Next FOOTWEAR: " + (sNext != null ? sNext.getName() : "None"));
                        checkStyleConflictAlert(sNext);
                    }
                    case "Z" -> {
                        ClothingItem sPrev = dressingRoom.swipePrevious(ClothingCategory.FOOTWEAR);
                        System.out.println(">> Swiped Prev FOOTWEAR: " + (sPrev != null ? sPrev.getName() : "None"));
                        checkStyleConflictAlert(sPrev);
                    }

                    // Swipe outerwear
                    case "4", "L" -> {
                        ClothingItem oNext = dressingRoom.swipeNext(ClothingCategory.OUTERWEAR);
                        System.out.println(">> Swiped Next OUTERWEAR: " + (oNext != null ? oNext.getName() : "None"));
                        checkStyleConflictAlert(oNext);
                    }
                    case "J" -> {
                        ClothingItem oPrev = dressingRoom.swipePrevious(ClothingCategory.OUTERWEAR);
                        System.out.println(">> Swiped Prev OUTERWEAR: " + (oPrev != null ? oPrev.getName() : "None"));
                        checkStyleConflictAlert(oPrev);
                    }

                    // Swipe accessory
                    case "5", "O" -> {
                        ClothingItem aNext = dressingRoom.swipeNext(ClothingCategory.ACCESSORY);
                        System.out.println(">> Swiped Next ACCESSORY: " + (aNext != null ? aNext.getName() : "None"));
                        checkStyleConflictAlert(aNext);
                    }
                    case "U" -> {
                        ClothingItem aPrev = dressingRoom.swipePrevious(ClothingCategory.ACCESSORY);
                        System.out.println(">> Swiped Prev ACCESSORY: " + (aPrev != null ? aPrev.getName() : "None"));
                        checkStyleConflictAlert(aPrev);
                    }

                    // Style harmony check
                    case "6" -> performStyleCheck();

                    // Save the look currently on the avatar
                    case "7" -> handleSaveCurrentLook();

                    default -> System.out.println("[Notice] Unknown command. Use 1-7 or swipe shortcuts (A/D, S/F, Z/C, J/L, U/O).");
                }
            } catch (IllegalArgumentException e) {
                System.out.printf("[Error] %s\n", e.getMessage());
            }
        }
    }

    // Checks if a newly selected item conflicts with any other currently equipped garment
    private static void checkStyleConflictAlert(ClothingItem item) {
        if (item == null) return;
        for (Wearable piece : avatar.getCurrentOutfit().getPiecesList()) {
            if (piece.equals(item)) continue;
            try {
                dressingRoom.arePiecesCompatible(item, piece);
            } catch (IncompatibleClothingException e) {
                System.out.printf("\n⚠️ [STYLE CONFLICT WARNING]: %s (Reason: %s)\n",
                        e.getMessage(), e.getConflictReason());
            }
        }
    }

    // Evaluates the full outfit score and reports any compatibility issues
    private static void performStyleCheck() {
        Outfit outfit = avatar.getCurrentOutfit();
        List<Wearable> pieces = outfit.getPiecesList();
        int score = dressingRoom.calculateOutfitHarmony(outfit);
        String advice = dressingRoom.generateStyleAdvice(outfit);

        System.out.println("\n---------------------------------------------------------------");
        System.out.printf("STYLE HARMONY SCORE: %d / 100\n", score);
        System.out.printf("STYLIST ADVICE: %s\n", advice);

        boolean hasConflict = false;
        for (int i = 0; i < pieces.size(); i++) {
            for (int j = i + 1; j < pieces.size(); j++) {
                try {
                    dressingRoom.arePiecesCompatible(pieces.get(i), pieces.get(j));
                } catch (IncompatibleClothingException e) {
                    hasConflict = true;
                    System.out.printf("  [Conflict Detected]: %s\n", e.getMessage());
                }
            }
        }
        if (!hasConflict && pieces.size() >= 2) {
            System.out.println("  [Compatibility]: All currently equipped pieces match harmoniously!");
        }
        System.out.println("---------------------------------------------------------------");
    }

    // Prompts user for name/occasion and saves the outfit to the wardrobe
    private static void handleSaveCurrentLook() {
        try {
            System.out.print("Enter a name for this outfit (e.g. 'Date Night', 'Casual Friday'): ");
            String outfitName = InputValidator.validateText(scanner.nextLine(), "Outfit Name", 2, 40);

            System.out.print("Occasion (e.g. Casual, Formal, Sport, Party): ");
            String occasion = InputValidator.validateText(scanner.nextLine(), "Occasion", 2, 20);

            System.out.print("Mark as favorite? (Y/N): ");
            boolean fav = InputValidator.validateYesNo(scanner.nextLine());

            dressingRoom.saveCurrentAvatarLook(outfitName, occasion, fav);
            System.out.printf(">>> Outfit '%s' saved successfully!\n", outfitName);

            storage.saveToFile(wardrobe, avatar, config.getDataFilePath());
        } catch (InvalidOutfitException e) {
            System.out.printf("[Outfit Error] %s\n", e.getMessage());
        } catch (IOException e) {
            System.out.printf("[Save Warning] Could not persist to file: %s\n", e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.printf("[Validation Error] %s\n", e.getMessage());
        }
    }

    // Adds a new clothing item with full validation on all fields
    private static void handleAddNewClothingItem() {
        System.out.println("\n=== ADD NEW CLOTHING ITEM ===");
        try {
            System.out.print("Enter Item ID (e.g. TOP-04, BOT-05): ");
            String id = InputValidator.validateText(scanner.nextLine(), "Item ID", 2, 15);

            System.out.print("Enter Item Name (e.g. Floral Summer Dress): ");
            String name = InputValidator.validateText(scanner.nextLine(), "Item Name", 2, 50);

            System.out.println("Categories: 1. TOP | 2. BOTTOM | 3. FOOTWEAR | 4. OUTERWEAR | 5. ACCESSORY");
            System.out.print("Choose category (1-5 or name): ");
            ClothingCategory category = InputValidator.validateCategory(scanner.nextLine());

            System.out.print("Enter Color (e.g. Navy, White, Olive): ");
            String color = InputValidator.validateText(scanner.nextLine(), "Color", 2, 20);

            System.out.print("Enter Style (e.g. Casual, Formal, Streetwear, Vintage, Sporty): ");
            String style = InputValidator.validateText(scanner.nextLine(), "Style", 2, 20);

            System.out.print("Enter Season (e.g. All-Season, Summer, Winter, Spring/Fall): ");
            String season = InputValidator.validateText(scanner.nextLine(), "Season", 2, 20);

            System.out.print("Enter Photo image path (e.g. images/my_jacket.jpg): ");
            String imagePath = InputValidator.validateImagePath(scanner.nextLine());

            ClothingItem newItem = new ClothingItem(id, name, category, color, style, season, imagePath);

            wardrobe.addItem(newItem);
            System.out.printf(">>> Success! Added '%s' to %s category.\n", newItem.getName(), category.name());

            storage.saveToFile(wardrobe, avatar, config.getDataFilePath());

        } catch (DuplicateClothingItemException e) {
            System.out.printf("[Wardrobe Error] %s\n", e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.printf("[Validation Error] %s\n", e.getMessage());
        } catch (IOException e) {
            System.out.printf("[Storage Error] Could not save item to disk: %s\n", e.getMessage());
        }
    }

    // Prints all items in the wardrobe grouped by category
    private static void handleViewWardrobeInventory() {
        System.out.println("\n===============================================================================");
        System.out.printf("                   WARDROBE INVENTORY (%s)\n", wardrobe.getOwnerName());
        System.out.println("===============================================================================");
        if (wardrobe.getTotalItemCount() == 0) {
            System.out.println("Your wardrobe is currently empty.");
            return;
        }

        for (ClothingCategory cat : ClothingCategory.values()) {
            List<ClothingItem> items = wardrobe.getItemsByCategory(cat);
            System.out.printf("\n--- %s (%d items) ---\n", cat.getDescription(), items.size());
            if (items.isEmpty()) {
                System.out.println("    (No items registered in this category)");
            } else {
                for (int i = 0; i < items.size(); i++) {
                    ClothingItem it = items.get(i);
                    System.out.printf("    %2d. [%s] %-25s | Color: %-10s | Style: %-10s | Photo: %s\n",
                            i + 1, it.getId(), it.getName(), it.getColor(), it.getStyle(), it.getImagePath());
                }
            }
        }
    }

    // Displays all saved outfits
    private static void handleSavedOutfits() {
        System.out.println("\n=== SAVED OUTFITS & FAVORITES ===");
        if (wardrobe.getSavedOutfitCount() == 0) {
            System.out.println("No saved outfits yet. Build a look in the Dressing Room and save it!");
            return;
        }

        for (Outfit outfit : wardrobe.getSavedOutfits()) {
            System.out.println("---------------------------------------------------------------");
            System.out.println(outfit);
        }
    }

    // Allows modifying avatar physical traits (height, skin tone, build, name)
    private static void handleCustomizeAvatar() {
        System.out.println("\n=== CUSTOMIZE AVATAR ===");
        System.out.printf("Current: %s\n", avatar);
        try {
            System.out.print("New Avatar Name (blank to keep): ");
            String nameInput = scanner.nextLine().trim();
            if (!nameInput.isEmpty()) {
                avatar.setAvatarName(InputValidator.validateText(nameInput, "Avatar Name", 2, 30));
            }

            System.out.print("Skin Tone (e.g. Fair, Neutral, Tan, Deep): ");
            String skin = scanner.nextLine().trim();
            if (!skin.isEmpty()) {
                avatar.setSkinTone(InputValidator.validateText(skin, "Skin Tone", 2, 20));
            }

            System.out.print("Body Type (e.g. Slim, Athletic, Average, Curvy): ");
            String body = scanner.nextLine().trim();
            if (!body.isEmpty()) {
                avatar.setBodyType(InputValidator.validateText(body, "Body Type", 2, 20));
            }

            System.out.print("Height in cm (100-230): ");
            String heightInput = scanner.nextLine().trim();
            if (!heightInput.isEmpty()) {
                avatar.setHeightCm(InputValidator.validateHeight(heightInput));
            }

            System.out.println(">>> Avatar updated successfully!");
            storage.saveToFile(wardrobe, avatar, config.getDataFilePath());

        } catch (IllegalArgumentException e) {
            System.out.printf("[Validation Error] %s\n", e.getMessage());
        } catch (IOException e) {
            System.out.printf("[Storage Error] %s\n", e.getMessage());
        }
    }

    // Manual save option from main menu
    private static void handleSaveDataToFile() {
        try {
            storage.saveToFile(wardrobe, avatar, config.getDataFilePath());
            System.out.printf(">>> Successfully saved wardrobe & avatar to '%s'!\n", config.getDataFilePath());
        } catch (IOException e) {
            System.out.printf("[Storage Error] Failed to write data: %s\n", e.getMessage());
        }
    }

    // Manual reload from file option from main menu
    private static void handleReloadDataFromFile() {
        try {
            WardrobeFileStorage.StorageResult result = storage.loadFromFile(config.getDataFilePath());
            wardrobe = result.getWardrobe();
            avatar = result.getAvatar();
            dressingRoom = new DressingRoom(wardrobe, avatar);
            System.out.printf(">>> Successfully reloaded data from '%s'!\n", config.getDataFilePath());
        } catch (FileNotFoundException e) {
            System.out.printf("[Storage Error] File not found: %s\n", e.getMessage());
        } catch (IOException e) {
            System.out.printf("[Storage Error] Could not read file: %s\n", e.getMessage());
        }
    }
}
