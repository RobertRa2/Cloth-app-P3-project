package wardrobe.database;

import wardrobe.exception.DuplicateClothingItemException;
import wardrobe.exception.InvalidOutfitException;
import wardrobe.exception.UnauthorizedAccessException;
import wardrobe.model.*;
import wardrobe.service.DressingRoom;
import wardrobe.validation.InputValidator;

import java.io.Serial;
import java.io.Serializable;
import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// Manages relational persistence over JDBC (H2 embedded MySQL-mode or external MySQL)
// and enforces role-based access rules across users, avatars, clothes, and outfits.
public class WardrobeDatabase {

    public record ClothingItemRecord(ClothingItem item, long ownerId, String ownerUsername) implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;
    }

    public record OutfitRecord(Outfit outfit, long ownerId, String ownerUsername, int harmonyScore) implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;
    }

    private final String jdbcUrl;
    private final String dbUser;
    private final String dbPassword;

    public WardrobeDatabase(String jdbcUrl, String dbUser, String dbPassword) {
        this.jdbcUrl = InputValidator.validateJdbcUrl(jdbcUrl);
        this.dbUser = (dbUser == null) ? "" : dbUser.trim();
        this.dbPassword = (dbPassword == null) ? "" : dbPassword;
    }

    public Connection openConnection() throws SQLException {
        return DriverManager.getConnection(jdbcUrl, dbUser, dbPassword);
    }

    public String getJdbcUrl() {
        return jdbcUrl;
    }

    // Creates all tables for the wardrobe data model if they don't exist yet
    public void initSchema() throws SQLException {
        try (Connection conn = openConnection(); Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS users (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    username VARCHAR(50) NOT NULL UNIQUE,
                    password_hash VARCHAR(128) NOT NULL,
                    role VARCHAR(20) NOT NULL,
                    email VARCHAR(100) NOT NULL,
                    created_at VARCHAR(40) NOT NULL
                )
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS avatars (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    user_id BIGINT NOT NULL UNIQUE,
                    avatar_name VARCHAR(60) NOT NULL,
                    skin_tone VARCHAR(30) NOT NULL,
                    body_type VARCHAR(30) NOT NULL,
                    height_cm INT NOT NULL,
                    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
                )
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS clothing_items (
                    id VARCHAR(30) PRIMARY KEY,
                    user_id BIGINT NOT NULL,
                    name VARCHAR(80) NOT NULL,
                    category VARCHAR(30) NOT NULL,
                    color VARCHAR(40) NOT NULL,
                    style VARCHAR(40) NOT NULL,
                    season VARCHAR(40) NOT NULL,
                    image_path VARCHAR(255) NOT NULL,
                    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
                )
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS outfits (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    user_id BIGINT NOT NULL,
                    name VARCHAR(80) NOT NULL,
                    occasion VARCHAR(40) NOT NULL,
                    is_favorite BOOLEAN NOT NULL,
                    harmony_score INT NOT NULL,
                    UNIQUE (user_id, name),
                    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
                )
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS outfit_items (
                    outfit_id BIGINT NOT NULL,
                    category VARCHAR(30) NOT NULL,
                    item_id VARCHAR(30) NOT NULL,
                    PRIMARY KEY (outfit_id, category),
                    FOREIGN KEY (outfit_id) REFERENCES outfits(id) ON DELETE CASCADE,
                    FOREIGN KEY (item_id) REFERENCES clothing_items(id) ON DELETE CASCADE
                )
            """);
        }
    }

    // Populates initial user accounts and starter wardrobe entries on an empty database
    public void seedInitialDataIfEmpty() throws SQLException {
        try (Connection conn = openConnection();
             PreparedStatement countPs = conn.prepareStatement("SELECT COUNT(*) FROM users");
             ResultSet rs = countPs.executeQuery()) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }

        UserAccount robert = registerUser("robert", "pass123", "robert@wardrobe.local", UserRole.CUSTOMER);
        UserAccount stylist = registerUser("stylist", "style123", "stylist@wardrobe.local", UserRole.STYLIST);
        registerUser("admin", "admin123", "admin@wardrobe.local", UserRole.ADMIN);

        try {
            upsertAvatar(robert, robert.getId(), new UserAvatar("Robert", "Neutral", "Athletic", 180));
            upsertAvatar(stylist, stylist.getId(), new UserAvatar("Elena", "Fair", "Slim", 170));

            ClothingItem[] robertItems = {
                    new ClothingItem("TOP-01", "White Oversized Tee", ClothingCategory.TOP, "White", "Casual", "Summer", "images/white_tee.jpg"),
                    new ClothingItem("TOP-02", "Navy Blue Wool Sweater", ClothingCategory.TOP, "Navy Blue", "Casual", "Winter", "images/navy_sweater.png"),
                    new ClothingItem("TOP-03", "Black Silk Button-Up Shirt", ClothingCategory.TOP, "Black", "Formal", "All-Season", "images/black_silk_shirt.jpg"),
                    new ClothingItem("BOT-01", "Vintage Blue Denim Jeans", ClothingCategory.BOTTOM, "Blue", "Casual", "All-Season", "images/vintage_jeans.jpg"),
                    new ClothingItem("BOT-02", "Tailored Charcoal Trousers", ClothingCategory.BOTTOM, "Charcoal", "Formal", "All-Season", "images/charcoal_trousers.jpg"),
                    new ClothingItem("BOT-03", "Beige Summer Chino Shorts", ClothingCategory.BOTTOM, "Beige", "Casual", "Summer", "images/beige_shorts.jpg"),
                    new ClothingItem("SHO-01", "Classic White Leather Sneakers", ClothingCategory.FOOTWEAR, "White", "Casual", "All-Season", "images/white_sneakers.png"),
                    new ClothingItem("SHO-02", "Black Leather Oxford Shoes", ClothingCategory.FOOTWEAR, "Black", "Formal", "All-Season", "images/black_oxfords.jpg"),
                    new ClothingItem("SHO-03", "Waterproof Winter Hiking Boots", ClothingCategory.FOOTWEAR, "Brown", "Casual", "Winter", "images/winter_boots.jpg"),
                    new ClothingItem("OUT-01", "Black Leather Biker Jacket", ClothingCategory.OUTERWEAR, "Black", "Streetwear", "Spring/Fall", "images/leather_jacket.jpg"),
                    new ClothingItem("OUT-02", "Camel Double-Breasted Trench Coat", ClothingCategory.OUTERWEAR, "Camel", "Formal", "Spring/Fall", "images/camel_coat.jpg"),
                    new ClothingItem("ACC-01", "Classic Silver Wristwatch", ClothingCategory.ACCESSORY, "Silver", "Formal", "All-Season", "images/silver_watch.jpg"),
                    new ClothingItem("ACC-02", "Dark Tortoise Sunglasses", ClothingCategory.ACCESSORY, "Brown", "Casual", "Summer", "images/sunglasses.png")
            };

            for (ClothingItem item : robertItems) {
                insertClothingItem(robert, robert.getId(), item);
            }

            Outfit starterOutfit = new Outfit("City Smart Look", "Everyday");
            starterOutfit.setFavorite(true);
            starterOutfit.putPiece(robertItems[0]);
            starterOutfit.putPiece(robertItems[3]);
            starterOutfit.putPiece(robertItems[6]);
            starterOutfit.putPiece(robertItems[9]);

            Wardrobe tempWardrobe = new Wardrobe(robert.getUsername());
            for (ClothingItem item : robertItems) {
                tempWardrobe.addItem(item);
            }
            DressingRoom analyzer = new DressingRoom(tempWardrobe, new UserAvatar("Robert", "Neutral", "Athletic", 180));
            saveOutfit(robert, robert.getId(), starterOutfit, analyzer.calculateOutfitHarmony(starterOutfit));

            // Seed two items for stylist account so multi-user inspection is meaningful
            insertClothingItem(stylist, stylist.getId(),
                    new ClothingItem("STY-01", "Ivory Linen Blazer", ClothingCategory.TOP, "Ivory", "Formal", "Spring/Fall", "images/ivory_blazer.jpg"));
            insertClothingItem(stylist, stylist.getId(),
                    new ClothingItem("STY-02", "Cream Wide-Leg Trousers", ClothingCategory.BOTTOM, "Cream", "Formal", "Spring/Fall", "images/cream_trousers.jpg"));

        } catch (UnauthorizedAccessException | DuplicateClothingItemException | InvalidOutfitException e) {
            throw new SQLException("Failed to seed initial wardrobe database: " + e.getMessage(), e);
        }
    }

    // -------------------------------------------------------------------------
    // User Authentication & Account Management (JDBC Query + Insert/Update)
    // -------------------------------------------------------------------------

    public Optional<UserAccount> authenticate(String rawUsername, String rawPassword) throws SQLException {
        String username = InputValidator.validateUsername(rawUsername);
        String password = InputValidator.validatePassword(rawPassword);

        String sql = "SELECT id, username, password_hash, role, email, created_at FROM users WHERE LOWER(username) = LOWER(?)";
        try (Connection conn = openConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    UserAccount account = mapUserRow(rs);
                    if (account.matchesPassword(password)) {
                        return Optional.of(account);
                    }
                }
            }
        }
        return Optional.empty();
    }

    public UserAccount registerUser(String rawUsername, String rawPassword, String rawEmail, UserRole role) throws SQLException {
        String username = InputValidator.validateUsername(rawUsername);
        String password = InputValidator.validatePassword(rawPassword);
        String email = InputValidator.validateEmail(rawEmail);
        if (role == null) {
            throw new IllegalArgumentException("User role cannot be null.");
        }

        String passwordHash = UserAccount.hashPassword(password);
        String createdAt = Instant.now().toString();

        try (Connection conn = openConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement checkPs = conn.prepareStatement("SELECT id FROM users WHERE LOWER(username) = LOWER(?)")) {
                    checkPs.setString(1, username);
                    try (ResultSet checkRs = checkPs.executeQuery()) {
                        if (checkRs.next()) {
                            throw new IllegalArgumentException("Username '" + username + "' is already taken.");
                        }
                    }
                }

                long userId;
                String insertUserSql = "INSERT INTO users (username, password_hash, role, email, created_at) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertUserSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, username);
                    ps.setString(2, passwordHash);
                    ps.setString(3, role.name());
                    ps.setString(4, email);
                    ps.setString(5, createdAt);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Failed to retrieve generated user ID.");
                        }
                        userId = keys.getLong(1);
                    }
                }

                String insertAvatarSql = "INSERT INTO avatars (user_id, avatar_name, skin_tone, body_type, height_cm) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement avatarPs = conn.prepareStatement(insertAvatarSql)) {
                    avatarPs.setLong(1, userId);
                    avatarPs.setString(2, username + "'s Avatar");
                    avatarPs.setString(3, "Neutral");
                    avatarPs.setString(4, "Average");
                    avatarPs.setInt(5, 175);
                    avatarPs.executeUpdate();
                }

                conn.commit();
                return new UserAccount(userId, username, passwordHash, role, email, createdAt);
            } catch (SQLException | RuntimeException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<UserAccount> findAllUsers(UserAccount actor) throws SQLException, UnauthorizedAccessException {
        requireAdmin(actor, "list all user accounts");
        String sql = "SELECT id, username, password_hash, role, email, created_at FROM users ORDER BY id ASC";
        List<UserAccount> users = new ArrayList<>();
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                users.add(mapUserRow(rs));
            }
        }
        return users;
    }

    public void updateUserRole(UserAccount actor, long targetUserId, UserRole newRole)
            throws SQLException, UnauthorizedAccessException {
        requireAdmin(actor, "update user role");
        if (newRole == null) {
            throw new IllegalArgumentException("New role cannot be null.");
        }
        String sql = "UPDATE users SET role = ? WHERE id = ?";
        try (Connection conn = openConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newRole.name());
            ps.setLong(2, targetUserId);
            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new IllegalArgumentException("Target user ID " + targetUserId + " does not exist.");
            }
        }
    }

    // -------------------------------------------------------------------------
    // Avatar Profile Operations (JDBC Query + Insert/Update)
    // -------------------------------------------------------------------------

    public UserAvatar findAvatarForUser(UserAccount actor, long targetUserId)
            throws SQLException, UnauthorizedAccessException {
        requireReadPermission(actor, targetUserId, "view avatar profile");
        String sql = "SELECT avatar_name, skin_tone, body_type, height_cm FROM avatars WHERE user_id = ?";
        try (Connection conn = openConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, targetUserId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new UserAvatar(
                            rs.getString("avatar_name"),
                            rs.getString("skin_tone"),
                            rs.getString("body_type"),
                            rs.getInt("height_cm")
                    );
                }
            }
        }
        return new UserAvatar("Default Avatar", "Neutral", "Average", 175);
    }

    public void upsertAvatar(UserAccount actor, long targetUserId, UserAvatar avatar)
            throws SQLException, UnauthorizedAccessException {
        requireWritePermission(actor, targetUserId, "update avatar profile");
        if (avatar == null) {
            throw new IllegalArgumentException("Avatar cannot be null.");
        }

        String avatarName = InputValidator.validateText(avatar.getAvatarName(), "Avatar Name", 2, 40);
        String skinTone = InputValidator.validateText(avatar.getSkinTone(), "Skin Tone", 2, 25);
        String bodyType = InputValidator.validateText(avatar.getBodyType(), "Body Type", 2, 25);
        int heightCm = InputValidator.validateHeight(String.valueOf(avatar.getHeightCm()));

        try (Connection conn = openConnection()) {
            conn.setAutoCommit(false);
            try {
                boolean exists;
                try (PreparedStatement checkPs = conn.prepareStatement("SELECT id FROM avatars WHERE user_id = ?")) {
                    checkPs.setLong(1, targetUserId);
                    try (ResultSet rs = checkPs.executeQuery()) {
                        exists = rs.next();
                    }
                }

                if (exists) {
                    String updateSql = "UPDATE avatars SET avatar_name = ?, skin_tone = ?, body_type = ?, height_cm = ? WHERE user_id = ?";
                    try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                        ps.setString(1, avatarName);
                        ps.setString(2, skinTone);
                        ps.setString(3, bodyType);
                        ps.setInt(4, heightCm);
                        ps.setLong(5, targetUserId);
                        ps.executeUpdate();
                    }
                } else {
                    String insertSql = "INSERT INTO avatars (user_id, avatar_name, skin_tone, body_type, height_cm) VALUES (?, ?, ?, ?, ?)";
                    try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                        ps.setLong(1, targetUserId);
                        ps.setString(2, avatarName);
                        ps.setString(3, skinTone);
                        ps.setString(4, bodyType);
                        ps.setInt(5, heightCm);
                        ps.executeUpdate();
                    }
                }
                conn.commit();
            } catch (SQLException | RuntimeException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // -------------------------------------------------------------------------
    // Clothing Items Operations (JDBC Query + Insert/Update/Delete)
    // -------------------------------------------------------------------------

    public List<ClothingItem> findItemsForUser(UserAccount actor, long targetUserId)
            throws SQLException, UnauthorizedAccessException {
        requireReadPermission(actor, targetUserId, "view wardrobe items");
        String sql = "SELECT id, name, category, color, style, season, image_path FROM clothing_items WHERE user_id = ? ORDER BY category, id";
        List<ClothingItem> items = new ArrayList<>();
        try (Connection conn = openConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, targetUserId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapClothingItemRow(rs));
                }
            }
        }
        return items;
    }

    public List<ClothingItemRecord> findAllItems(UserAccount actor)
            throws SQLException, UnauthorizedAccessException {
        if (actor == null || !actor.getRole().canInspectAllWardrobes()) {
            throw new UnauthorizedAccessException(
                    actor != null ? actor.getUsername() : "anonymous",
                    "STYLIST or ADMIN",
                    "inspect all users' wardrobes");
        }
        String sql = """
            SELECT c.id, c.name, c.category, c.color, c.style, c.season, c.image_path, c.user_id, u.username
            FROM clothing_items c
            JOIN users u ON c.user_id = u.id
            ORDER BY u.username, c.category, c.id
        """;
        List<ClothingItemRecord> records = new ArrayList<>();
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                records.add(new ClothingItemRecord(
                        mapClothingItemRow(rs),
                        rs.getLong("user_id"),
                        rs.getString("username")
                ));
            }
        }
        return records;
    }

    public void insertClothingItem(UserAccount actor, long targetUserId, ClothingItem item)
            throws SQLException, UnauthorizedAccessException, DuplicateClothingItemException {
        requireWritePermission(actor, targetUserId, "add clothing item");
        if (item == null) {
            throw new IllegalArgumentException("Clothing item cannot be null.");
        }

        // Validate all fields right before touching the database
        String id = InputValidator.validateItemId(item.getId());
        String name = InputValidator.validateText(item.getName(), "Item Name", 2, 60);
        ClothingCategory category = InputValidator.validateCategory(item.getCategory().name());
        String color = InputValidator.validateText(item.getColor(), "Color", 2, 30);
        String style = InputValidator.validateText(item.getStyle(), "Style", 2, 30);
        String season = InputValidator.validateText(item.getSeason(), "Season", 2, 30);
        String imagePath = InputValidator.validateImagePath(item.getImagePath());

        try (Connection conn = openConnection()) {
            try (PreparedStatement checkPs = conn.prepareStatement("SELECT name FROM clothing_items WHERE LOWER(id) = LOWER(?)")) {
                checkPs.setString(1, id);
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (rs.next()) {
                        throw new DuplicateClothingItemException(id, rs.getString("name"));
                    }
                }
            }

            String sql = "INSERT INTO clothing_items (id, user_id, name, category, color, style, season, image_path) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, id);
                ps.setLong(2, targetUserId);
                ps.setString(3, name);
                ps.setString(4, category.name());
                ps.setString(5, color);
                ps.setString(6, style);
                ps.setString(7, season);
                ps.setString(8, imagePath);
                ps.executeUpdate();
            }
        }
    }

    public void updateClothingItem(UserAccount actor, long targetUserId, ClothingItem item)
            throws SQLException, UnauthorizedAccessException {
        requireWritePermission(actor, targetUserId, "update clothing item");
        if (item == null) {
            throw new IllegalArgumentException("Clothing item cannot be null.");
        }

        String id = InputValidator.validateItemId(item.getId());
        String name = InputValidator.validateText(item.getName(), "Item Name", 2, 60);
        ClothingCategory category = InputValidator.validateCategory(item.getCategory().name());
        String color = InputValidator.validateText(item.getColor(), "Color", 2, 30);
        String style = InputValidator.validateText(item.getStyle(), "Style", 2, 30);
        String season = InputValidator.validateText(item.getSeason(), "Season", 2, 30);
        String imagePath = InputValidator.validateImagePath(item.getImagePath());

        String sql = "UPDATE clothing_items SET name = ?, category = ?, color = ?, style = ?, season = ?, image_path = ? WHERE LOWER(id) = LOWER(?) AND user_id = ?";
        try (Connection conn = openConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, category.name());
            ps.setString(3, color);
            ps.setString(4, style);
            ps.setString(5, season);
            ps.setString(6, imagePath);
            ps.setString(7, id);
            ps.setLong(8, targetUserId);
            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new IllegalArgumentException("Clothing item '" + id + "' not found for target user.");
            }
        }
    }

    public void deleteClothingItem(UserAccount actor, long targetUserId, String rawItemId)
            throws SQLException, UnauthorizedAccessException {
        requireWritePermission(actor, targetUserId, "delete clothing item");
        String id = InputValidator.validateItemId(rawItemId);
        String sql = "DELETE FROM clothing_items WHERE LOWER(id) = LOWER(?) AND user_id = ?";
        try (Connection conn = openConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setLong(2, targetUserId);
            ps.executeUpdate();
        }
    }

    // -------------------------------------------------------------------------
    // Outfit Lookbook Operations (JDBC Query + Transactional Insert/Update)
    // -------------------------------------------------------------------------

    public void saveOutfit(UserAccount actor, long targetUserId, Outfit outfit, int harmonyScore)
            throws SQLException, UnauthorizedAccessException, InvalidOutfitException {
        requireWritePermission(actor, targetUserId, "save outfit");
        if (outfit == null) {
            throw new InvalidOutfitException("Unknown", "Outfit cannot be null.");
        }
        String outfitName = InputValidator.validateText(outfit.getName(), "Outfit Name", 2, 50);
        String occasion = InputValidator.validateText(outfit.getOccasion(), "Occasion", 2, 30);

        if (!outfit.hasEssentialPieces()) {
            throw new InvalidOutfitException(outfitName,
                    "An outfit must include at least a TOP and a BOTTOM before saving.");
        }

        try (Connection conn = openConnection()) {
            conn.setAutoCommit(false);
            try {
                Long existingOutfitId = null;
                String findSql = "SELECT id FROM outfits WHERE user_id = ? AND LOWER(name) = LOWER(?)";
                try (PreparedStatement findPs = conn.prepareStatement(findSql)) {
                    findPs.setLong(1, targetUserId);
                    findPs.setString(2, outfitName);
                    try (ResultSet rs = findPs.executeQuery()) {
                        if (rs.next()) {
                            existingOutfitId = rs.getLong("id");
                        }
                    }
                }

                long outfitId;
                if (existingOutfitId != null) {
                    outfitId = existingOutfitId;
                    String updateSql = "UPDATE outfits SET occasion = ?, is_favorite = ?, harmony_score = ? WHERE id = ?";
                    try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                        ps.setString(1, occasion);
                        ps.setBoolean(2, outfit.isFavorite());
                        ps.setInt(3, harmonyScore);
                        ps.setLong(4, outfitId);
                        ps.executeUpdate();
                    }
                    try (PreparedStatement delPs = conn.prepareStatement("DELETE FROM outfit_items WHERE outfit_id = ?")) {
                        delPs.setLong(1, outfitId);
                        delPs.executeUpdate();
                    }
                } else {
                    String insertSql = "INSERT INTO outfits (user_id, name, occasion, is_favorite, harmony_score) VALUES (?, ?, ?, ?, ?)";
                    try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                        ps.setLong(1, targetUserId);
                        ps.setString(2, outfitName);
                        ps.setString(3, occasion);
                        ps.setBoolean(4, outfit.isFavorite());
                        ps.setInt(5, harmonyScore);
                        ps.executeUpdate();
                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            if (!keys.next()) {
                                throw new SQLException("Failed to retrieve generated outfit ID.");
                            }
                            outfitId = keys.getLong(1);
                        }
                    }
                }

                String itemSql = "INSERT INTO outfit_items (outfit_id, category, item_id) VALUES (?, ?, ?)";
                try (PreparedStatement itemPs = conn.prepareStatement(itemSql)) {
                    for (Map.Entry<ClothingCategory, Wearable> entry : outfit.getItems().entrySet()) {
                        itemPs.setLong(1, outfitId);
                        itemPs.setString(2, entry.getKey().name());
                        itemPs.setString(3, entry.getValue().getId());
                        itemPs.addBatch();
                    }
                    itemPs.executeBatch();
                }

                conn.commit();
            } catch (SQLException | RuntimeException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<OutfitRecord> findOutfitsForUser(UserAccount actor, long targetUserId)
            throws SQLException, UnauthorizedAccessException {
        requireReadPermission(actor, targetUserId, "view saved outfits");
        String sql = """
            SELECT o.id, o.user_id, u.username, o.name, o.occasion, o.is_favorite, o.harmony_score
            FROM outfits o
            JOIN users u ON o.user_id = u.id
            WHERE o.user_id = ?
            ORDER BY o.is_favorite DESC, o.id DESC
        """;
        List<OutfitRecord> list = new ArrayList<>();
        try (Connection conn = openConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, targetUserId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(readOutfitRecord(conn, rs));
                }
            }
        }
        return list;
    }

    public List<OutfitRecord> findAllOutfits(UserAccount actor)
            throws SQLException, UnauthorizedAccessException {
        if (actor == null || !actor.getRole().canInspectAllWardrobes()) {
            throw new UnauthorizedAccessException(
                    actor != null ? actor.getUsername() : "anonymous",
                    "STYLIST or ADMIN",
                    "inspect all users' outfits");
        }
        String sql = """
            SELECT o.id, o.user_id, u.username, o.name, o.occasion, o.is_favorite, o.harmony_score
            FROM outfits o
            JOIN users u ON o.user_id = u.id
            ORDER BY u.username, o.id DESC
        """;
        List<OutfitRecord> list = new ArrayList<>();
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(readOutfitRecord(conn, rs));
            }
        }
        return list;
    }

    public void updateOutfitFavorite(UserAccount actor, long targetUserId, String rawOutfitName, boolean favorite)
            throws SQLException, UnauthorizedAccessException {
        requireWritePermission(actor, targetUserId, "update outfit favorite flag");
        String outfitName = InputValidator.validateText(rawOutfitName, "Outfit Name", 2, 50);
        String sql = "UPDATE outfits SET is_favorite = ? WHERE user_id = ? AND LOWER(name) = LOWER(?)";
        try (Connection conn = openConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, favorite);
            ps.setLong(2, targetUserId);
            ps.setString(3, outfitName);
            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new IllegalArgumentException("Outfit '" + outfitName + "' was not found.");
            }
        }
    }

    // -------------------------------------------------------------------------
    // Internal Helpers & Permission Guards
    // -------------------------------------------------------------------------

    private void requireAdmin(UserAccount actor, String action) throws UnauthorizedAccessException {
        if (actor == null || !actor.getRole().canManageUsers()) {
            throw new UnauthorizedAccessException(
                    actor != null ? actor.getUsername() : "anonymous",
                    "ADMIN",
                    action);
        }
    }

    private void requireReadPermission(UserAccount actor, long targetUserId, String action)
            throws UnauthorizedAccessException {
        if (actor == null) {
            throw new UnauthorizedAccessException("anonymous", "AUTHENTICATED USER", action);
        }
        if (actor.getId() != targetUserId && !actor.getRole().canInspectAllWardrobes()) {
            throw new UnauthorizedAccessException(actor.getUsername(), "STYLIST or ADMIN", action);
        }
    }

    private void requireWritePermission(UserAccount actor, long targetUserId, String action)
            throws UnauthorizedAccessException {
        if (actor == null) {
            throw new UnauthorizedAccessException("anonymous", "AUTHENTICATED USER", action);
        }
        if (actor.getId() != targetUserId && actor.getRole() != UserRole.ADMIN) {
            throw new UnauthorizedAccessException(actor.getUsername(), "OWNER or ADMIN", action);
        }
    }

    private UserAccount mapUserRow(ResultSet rs) throws SQLException {
        return new UserAccount(
                rs.getLong("id"),
                rs.getString("username"),
                rs.getString("password_hash"),
                UserRole.fromString(rs.getString("role")),
                rs.getString("email"),
                rs.getString("created_at")
        );
    }

    private ClothingItem mapClothingItemRow(ResultSet rs) throws SQLException {
        return new ClothingItem(
                rs.getString("id"),
                rs.getString("name"),
                ClothingCategory.fromString(rs.getString("category")),
                rs.getString("color"),
                rs.getString("style"),
                rs.getString("season"),
                rs.getString("image_path")
        );
    }

    private OutfitRecord readOutfitRecord(Connection conn, ResultSet rs) throws SQLException {
        long outfitId = rs.getLong("id");
        long ownerId = rs.getLong("user_id");
        String ownerUsername = rs.getString("username");
        Outfit outfit = new Outfit(rs.getString("name"), rs.getString("occasion"));
        outfit.setFavorite(rs.getBoolean("is_favorite"));
        int harmonyScore = rs.getInt("harmony_score");

        String pieceSql = """
            SELECT ci.id, ci.name, ci.category, ci.color, ci.style, ci.season, ci.image_path
            FROM outfit_items oi
            JOIN clothing_items ci ON oi.item_id = ci.id
            WHERE oi.outfit_id = ?
        """;
        try (PreparedStatement piecePs = conn.prepareStatement(pieceSql)) {
            piecePs.setLong(1, outfitId);
            try (ResultSet pieceRs = piecePs.executeQuery()) {
                while (pieceRs.next()) {
                    outfit.putPiece(mapClothingItemRow(pieceRs));
                }
            }
        }
        return new OutfitRecord(outfit, ownerId, ownerUsername, harmonyScore);
    }
}
