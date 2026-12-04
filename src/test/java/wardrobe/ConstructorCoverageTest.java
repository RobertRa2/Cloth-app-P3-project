package wardrobe;

import org.junit.jupiter.api.Test;
import wardrobe.config.AppConfiguration;
import wardrobe.database.WardrobeDatabase;
import wardrobe.exception.*;
import wardrobe.model.*;
import wardrobe.network.SocketRequest;
import wardrobe.network.SocketResponse;
import wardrobe.network.WardrobeServer;
import wardrobe.network.WardrobeSocketClient;
import wardrobe.service.DressingRoom;
import wardrobe.service.OutfitMatchAnalyzer;
import wardrobe.service.WardrobeFileStorage;
import wardrobe.ui.*;
import wardrobe.validation.InputValidator;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

// Ensures every constructor across all application classes works and validates its inputs
class ConstructorCoverageTest {

    @Test
    void testModelConstructors() {
        ClothingItem item = new ClothingItem(
                "TOP-99", "Linen Shirt", ClothingCategory.TOP,
                "White", "Casual", "Summer", "images/linen.jpg");
        assertEquals("TOP-99", item.getId());
        assertEquals(ClothingCategory.TOP, item.getCategory());

        Outfit outfitSingleArg = new Outfit("Minimal Look");
        assertEquals("Minimal Look", outfitSingleArg.getName());
        assertEquals("Everyday", outfitSingleArg.getOccasion());

        Outfit outfitTwoArgs = new Outfit("Office Look", "Business");
        assertEquals("Office Look", outfitTwoArgs.getName());
        assertEquals("Business", outfitTwoArgs.getOccasion());

        UserAvatar avatar = new UserAvatar("Alex", "Tan", "Slim", 178);
        assertEquals("Alex", avatar.getAvatarName());
        assertEquals(178, avatar.getHeightCm());

        Wardrobe wardrobe = new Wardrobe("Alex");
        assertEquals("Alex", wardrobe.getOwnerName());

        String hash = UserAccount.hashPassword("secret123");
        UserAccount shortUser = new UserAccount("alex_1", hash, UserRole.CUSTOMER, "alex@mail.com");
        assertEquals("alex_1", shortUser.getUsername());
        assertEquals(UserRole.CUSTOMER, shortUser.getRole());

        UserAccount fullUser = new UserAccount(42L, "stylist1", hash, UserRole.STYLIST,
                "stylist@mail.com", "2026-01-01T10:00:00Z");
        assertEquals(42L, fullUser.getId());
        assertEquals("2026-01-01T10:00:00Z", fullUser.getCreatedAt());
    }

    @Test
    void testExceptionConstructors() {
        DuplicateClothingItemException dup = new DuplicateClothingItemException("TOP-01", "White Tee");
        assertEquals("TOP-01", dup.getItemId());
        assertEquals("White Tee", dup.getItemName());

        IncompatibleClothingException inc = new IncompatibleClothingException("Parka", "Swim Shorts", "Season clash");
        assertEquals("Parka", inc.getFirstItemName());
        assertEquals("Swim Shorts", inc.getSecondItemName());
        assertEquals("Season clash", inc.getConflictReason());

        InvalidOutfitException inv = new InvalidOutfitException("Beach Look", "Missing bottom");
        assertEquals("Beach Look", inv.getOutfitName());
        assertEquals("Missing bottom", inv.getValidationError());

        UnauthorizedAccessException unauth = new UnauthorizedAccessException("bob", "ADMIN", "change user role");
        assertEquals("bob", unauth.getUsername());
        assertEquals("ADMIN", unauth.getRequiredRole());
        assertEquals("change user role", unauth.getAttemptedAction());
    }

    @Test
    void testServiceConfigAndValidationConstructors() {
        Wardrobe wardrobe = new Wardrobe("Tester");
        UserAvatar avatar = new UserAvatar("Tester", "Fair", "Average", 172);
        DressingRoom room = new DressingRoom(wardrobe, avatar);
        assertSame(wardrobe, room.getWardrobe());
        assertSame(avatar, room.getAvatar());

        WardrobeFileStorage storage = new WardrobeFileStorage();
        assertNotNull(storage);

        WardrobeFileStorage.StorageResult result = new WardrobeFileStorage.StorageResult(wardrobe, avatar);
        assertSame(wardrobe, result.getWardrobe());
        assertSame(avatar, result.getAvatar());

        OutfitMatchAnalyzer defaultAnalyzer = new OutfitMatchAnalyzer();
        assertTrue(defaultAnalyzer.getThreadCount() >= 2);

        OutfitMatchAnalyzer customAnalyzer = new OutfitMatchAnalyzer(4);
        assertEquals(4, customAnalyzer.getThreadCount());

        Outfit outfit = new Outfit("Ranked");
        OutfitMatchAnalyzer.RankedOutfit ranked = new OutfitMatchAnalyzer.RankedOutfit(outfit, 90, "Great look");
        assertEquals(90, ranked.harmonyScore());
        assertEquals("Great look", ranked.advice());

        AppConfiguration config = new AppConfiguration();
        assertEquals(AppConfiguration.AppMode.INTERACTIVE, config.getMode());

        InputValidator validator = new InputValidator();
        assertNotNull(validator);

        Main mainEntry = new Main();
        assertNotNull(mainEntry);
    }

    @Test
    void testDatabaseAndNetworkConstructors() {
        WardrobeDatabase db = new WardrobeDatabase("jdbc:h2:mem:ctor_test;MODE=MySQL", "sa", "");
        assertTrue(db.getJdbcUrl().startsWith("jdbc:h2"));

        ClothingItem item = new ClothingItem("ID-1", "Black Tee", ClothingCategory.TOP,
                "Black", "Casual", "All-Season", "images/tee.png");
        WardrobeDatabase.ClothingItemRecord itemRec = new WardrobeDatabase.ClothingItemRecord(item, 1L, "robert");
        assertEquals("robert", itemRec.ownerUsername());

        Outfit outfit = new Outfit("Daily", "Casual");
        WardrobeDatabase.OutfitRecord outfitRec = new WardrobeDatabase.OutfitRecord(outfit, 1L, "robert", 85);
        assertEquals(85, outfitRec.harmonyScore());

        SocketRequest req1 = new SocketRequest(SocketRequest.Command.PING);
        assertEquals(SocketRequest.Command.PING, req1.getCommand());

        SocketRequest req2 = new SocketRequest(SocketRequest.Command.LOGIN, Map.of("username", "robert"));
        assertEquals("robert", req2.getString("username"));

        SocketResponse resp = new SocketResponse(true, "OK", "", "payload");
        assertTrue(resp.isSuccess());
        assertEquals("payload", resp.getData());

        WardrobeServer server = new WardrobeServer(0, db);
        assertFalse(server.isRunning());

        try (WardrobeSocketClient client = new WardrobeSocketClient("localhost", 9090)) {
            assertEquals("localhost", client.getHost());
            assertEquals(9090, client.getPort());
        }
    }

    @Test
    void testUiConstructors() {
        WardrobeFxApplication fxApp = new WardrobeFxApplication();
        assertNotNull(fxApp);

        AuthProfileSceneBuilder authBuilder = new AuthProfileSceneBuilder(fxApp);
        assertNotNull(authBuilder);

        DressingRoomSceneBuilder roomBuilder = new DressingRoomSceneBuilder(fxApp);
        assertNotNull(roomBuilder);

        CatalogAdminSceneBuilder catalogBuilder = new CatalogAdminSceneBuilder(fxApp);
        assertNotNull(catalogBuilder);

        AvatarCanvasRenderer canvas = new AvatarCanvasRenderer(250, 350);
        assertEquals(250.0, canvas.getWidth());
        assertEquals(350.0, canvas.getHeight());
    }
}
