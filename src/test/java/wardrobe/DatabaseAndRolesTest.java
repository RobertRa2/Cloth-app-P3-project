package wardrobe;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import wardrobe.database.WardrobeDatabase;
import wardrobe.exception.DuplicateClothingItemException;
import wardrobe.exception.UnauthorizedAccessException;
import wardrobe.model.*;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

// Tests JDBC queries, inserts, updates, transactions, validation, and role-based permissions
class DatabaseAndRolesTest {

    private WardrobeDatabase db;
    private UserAccount customer;
    private UserAccount stylist;
    private UserAccount admin;

    @BeforeEach
    void setUpDatabase() throws SQLException {
        String dbName = "wardrobe_test_" + UUID.randomUUID().toString().replace("-", "");
        db = new WardrobeDatabase("jdbc:h2:mem:" + dbName + ";MODE=MySQL;DB_CLOSE_DELAY=-1", "sa", "");
        db.initSchema();
        db.seedInitialDataIfEmpty();

        customer = db.authenticate("robert", "pass123").orElseThrow();
        stylist = db.authenticate("stylist", "style123").orElseThrow();
        admin = db.authenticate("admin", "admin123").orElseThrow();
    }

    @Test
    void testJdbcQueryAndInsertUpdateFlow() throws Exception {
        // Query seeded clothes
        List<ClothingItem> initial = db.findItemsForUser(customer, customer.getId());
        assertTrue(initial.size() >= 10);

        // Insert new clothing item
        ClothingItem jacket = new ClothingItem("OUT-99", "Denim Trucker Jacket", ClothingCategory.OUTERWEAR,
                "Blue", "Casual", "Spring/Fall", "images/trucker.jpg");
        db.insertClothingItem(customer, customer.getId(), jacket);

        // Duplicate item ID blocked
        assertThrows(DuplicateClothingItemException.class,
                () -> db.insertClothingItem(customer, customer.getId(), jacket));

        // Update item via JDBC
        jacket.setColor("Indigo");
        jacket.setName("Vintage Indigo Jacket");
        db.updateClothingItem(customer, customer.getId(), jacket);

        List<ClothingItem> updated = db.findItemsForUser(customer, customer.getId());
        ClothingItem fetched = updated.stream()
                .filter(i -> i.getId().equals("OUT-99"))
                .findFirst()
                .orElseThrow();
        assertEquals("Indigo", fetched.getColor());
        assertEquals("Vintage Indigo Jacket", fetched.getName());

        // Update avatar via JDBC
        UserAvatar newAvatar = new UserAvatar("Robert", "Tan", "Athletic", 183);
        db.upsertAvatar(customer, customer.getId(), newAvatar);
        UserAvatar fetchedAvatar = db.findAvatarForUser(customer, customer.getId());
        assertEquals("Tan", fetchedAvatar.getSkinTone());
        assertEquals(183, fetchedAvatar.getHeightCm());

        // Insert outfit & update favorite flag
        Outfit outfit = new Outfit("Spring Denim", "Casual");
        outfit.putPiece(initial.stream().filter(i -> i.getCategory() == ClothingCategory.TOP).findFirst().orElseThrow());
        outfit.putPiece(initial.stream().filter(i -> i.getCategory() == ClothingCategory.BOTTOM).findFirst().orElseThrow());
        outfit.putPiece(fetched);
        db.saveOutfit(customer, customer.getId(), outfit, 90);
        db.updateOutfitFavorite(customer, customer.getId(), "Spring Denim", true);

        List<WardrobeDatabase.OutfitRecord> outfits = db.findOutfitsForUser(customer, customer.getId());
        assertTrue(outfits.stream().anyMatch(r -> r.outfit().getName().equals("Spring Denim") && r.outfit().isFavorite()));
    }

    @Test
    void testRoleBasedAccessLevels() throws Exception {
        // CUSTOMER cannot read other users' wardrobes, inspect all closets, or list/modify roles
        assertThrows(UnauthorizedAccessException.class, () -> db.findItemsForUser(customer, stylist.getId()));
        assertThrows(UnauthorizedAccessException.class, () -> db.findAllItems(customer));
        assertThrows(UnauthorizedAccessException.class, () -> db.findAllUsers(customer));
        assertThrows(UnauthorizedAccessException.class, () -> db.updateUserRole(customer, stylist.getId(), UserRole.ADMIN));

        // STYLIST can inspect all wardrobes and outfits across users, but cannot manage user roles
        List<WardrobeDatabase.ClothingItemRecord> allItems = db.findAllItems(stylist);
        assertTrue(allItems.stream().anyMatch(r -> r.ownerUsername().equals("robert")));
        assertTrue(allItems.stream().anyMatch(r -> r.ownerUsername().equals("stylist")));
        assertThrows(UnauthorizedAccessException.class, () -> db.findAllUsers(stylist));
        assertThrows(UnauthorizedAccessException.class, () -> db.updateUserRole(stylist, customer.getId(), UserRole.STYLIST));

        // ADMIN can query all users and promote/update roles in JDBC
        List<UserAccount> users = db.findAllUsers(admin);
        assertEquals(3, users.size());
        db.updateUserRole(admin, customer.getId(), UserRole.STYLIST);
        UserAccount updatedRobert = db.authenticate("robert", "pass123").orElseThrow();
        assertEquals(UserRole.STYLIST, updatedRobert.getRole());
    }

    @Test
    void testInputValidationBeforeDatabaseWrite() {
        assertThrows(IllegalArgumentException.class,
                () -> db.registerUser("bad;user", "pass123", "bad@mail.com", UserRole.CUSTOMER));
        assertThrows(IllegalArgumentException.class,
                () -> db.registerUser("good_user", "12", "good@mail.com", UserRole.CUSTOMER));
        assertThrows(IllegalArgumentException.class,
                () -> db.registerUser("good_user", "pass123", "not-an-email", UserRole.CUSTOMER));
        assertThrows(IllegalArgumentException.class,
                () -> db.insertClothingItem(customer, customer.getId(),
                        new ClothingItem("BAD;ID", "Name", ClothingCategory.TOP, "Black", "Casual", "Summer", "images/a.jpg")));
    }
}
