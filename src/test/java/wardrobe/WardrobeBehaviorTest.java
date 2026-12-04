package wardrobe;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import wardrobe.config.AppConfiguration;
import wardrobe.exception.DuplicateClothingItemException;
import wardrobe.exception.IncompatibleClothingException;
import wardrobe.exception.InvalidOutfitException;
import wardrobe.model.*;
import wardrobe.service.DressingRoom;
import wardrobe.service.WardrobeFileStorage;
import wardrobe.validation.InputValidator;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

// Tests core wardrobe swiping, style scoring, validation, configuration, and file persistence
class WardrobeBehaviorTest {

    @Test
    void testSwipeNavigationWrapsAround() throws DuplicateClothingItemException {
        Wardrobe wardrobe = new Wardrobe("Robert");
        ClothingItem t1 = new ClothingItem("TOP-01", "White Tee", ClothingCategory.TOP, "White", "Casual", "Summer", "images/t1.jpg");
        ClothingItem t2 = new ClothingItem("TOP-02", "Navy Sweater", ClothingCategory.TOP, "Navy", "Casual", "Winter", "images/t2.jpg");
        wardrobe.addItem(t1);
        wardrobe.addItem(t2);

        UserAvatar avatar = new UserAvatar("Robert", "Neutral", "Athletic", 180);
        DressingRoom room = new DressingRoom(wardrobe, avatar);

        assertEquals(t1, room.getCurrentItem(ClothingCategory.TOP));
        assertEquals(t2, room.swipeNext(ClothingCategory.TOP));
        assertEquals(t1, room.swipeNext(ClothingCategory.TOP)); // wraps back to start
        assertEquals(t2, room.swipePrevious(ClothingCategory.TOP)); // wraps backward
    }

    @Test
    void testCompatibilityConflictsAndHarmonyScore() throws DuplicateClothingItemException {
        Wardrobe wardrobe = new Wardrobe("Robert");
        ClothingItem winterSweater = new ClothingItem("TOP-W", "Wool Sweater", ClothingCategory.TOP, "Navy", "Casual", "Winter", "images/w.png");
        ClothingItem summerShorts = new ClothingItem("BOT-S", "Linen Shorts", ClothingCategory.BOTTOM, "Beige", "Casual", "Summer", "images/s.png");
        ClothingItem formalShirt = new ClothingItem("TOP-F", "Silk Shirt", ClothingCategory.TOP, "Black", "Formal", "All-Season", "images/f.jpg");
        ClothingItem formalPants = new ClothingItem("BOT-F", "Trousers", ClothingCategory.BOTTOM, "Charcoal", "Formal", "All-Season", "images/p.jpg");
        ClothingItem formalShoes = new ClothingItem("SHO-F", "Oxford Shoes", ClothingCategory.FOOTWEAR, "Black", "Formal", "All-Season", "images/o.jpg");

        wardrobe.addItem(winterSweater);
        wardrobe.addItem(summerShorts);
        wardrobe.addItem(formalShirt);
        wardrobe.addItem(formalPants);
        wardrobe.addItem(formalShoes);

        DressingRoom room = new DressingRoom(wardrobe, new UserAvatar("Robert", "Neutral", "Athletic", 180));

        assertThrows(IncompatibleClothingException.class,
                () -> room.arePiecesCompatible(winterSweater, summerShorts));

        Outfit harmonious = new Outfit("Evening Formal", "Formal");
        harmonious.putPiece(formalShirt);
        harmonious.putPiece(formalPants);
        harmonious.putPiece(formalShoes);

        int highScore = room.calculateOutfitHarmony(harmonious);
        assertTrue(highScore >= 85, "Matching formal outfit should score at least 85, got: " + highScore);

        Outfit clashing = new Outfit("Seasonal Clash", "Everyday");
        clashing.putPiece(winterSweater);
        clashing.putPiece(summerShorts);
        int lowScore = room.calculateOutfitHarmony(clashing);
        assertTrue(lowScore < highScore);
    }

    @Test
    void testDuplicateItemAndInvalidOutfitExceptions() throws DuplicateClothingItemException {
        Wardrobe wardrobe = new Wardrobe("Robert");
        ClothingItem tee = new ClothingItem("TOP-01", "White Tee", ClothingCategory.TOP, "White", "Casual", "Summer", "images/tee.jpg");
        wardrobe.addItem(tee);

        assertThrows(DuplicateClothingItemException.class, () -> wardrobe.addItem(
                new ClothingItem("top-01", "Another Tee", ClothingCategory.TOP, "Red", "Casual", "Summer", "images/tee2.jpg")));

        Outfit incomplete = new Outfit("Top Only", "Casual");
        incomplete.putPiece(tee);
        assertThrows(InvalidOutfitException.class, () -> wardrobe.saveOutfit(incomplete));
    }

    @Test
    void testFileStorageRoundTripAndSequencedCollections(@TempDir Path tempDir) throws Exception {
        Wardrobe wardrobe = new Wardrobe("Robert");
        ClothingItem top = new ClothingItem("TOP-01", "White Tee", ClothingCategory.TOP, "White", "Casual", "Summer", "images/top.jpg");
        ClothingItem bot = new ClothingItem("BOT-01", "Blue Jeans", ClothingCategory.BOTTOM, "Blue", "Casual", "All-Season", "images/bot.jpg");
        wardrobe.addItem(top);
        wardrobe.addItem(bot);

        assertEquals(top, wardrobe.getFirstItem().orElseThrow());
        assertEquals(bot, wardrobe.getLastItem().orElseThrow());
        assertEquals(bot, wardrobe.getItemsInReverseOrder().getFirst());

        Outfit outfit = new Outfit("Daily Denim", "Everyday");
        outfit.setFavorite(true);
        outfit.putPiece(top);
        outfit.putPiece(bot);
        wardrobe.saveOutfit(outfit);

        UserAvatar avatar = new UserAvatar("Robert", "Tan", "Athletic", 182);
        Path target = tempDir.resolve("wardrobe_backup.txt");

        WardrobeFileStorage storage = new WardrobeFileStorage();
        storage.saveToFile(wardrobe, avatar, target.toString());
        WardrobeFileStorage.StorageResult loaded = storage.loadFromFile(target.toString());

        assertEquals("Robert", loaded.getWardrobe().getOwnerName());
        assertEquals(2, loaded.getWardrobe().getTotalItemCount());
        assertEquals(1, loaded.getWardrobe().getSavedOutfitCount());
        assertEquals(182, loaded.getAvatar().getHeightCm());
    }

    @Test
    void testInputValidationAndConfigurationOverrides() {
        assertEquals("robert_21", InputValidator.validateUsername(" robert_21 "));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.validateUsername("ab"));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.validateUsername("robert; DROP TABLE"));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.validateText("test--comment", "Name", 2, 30));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.validateImagePath("malware.exe"));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.validateImagePath("../secret.jpg"));
        assertEquals("images/shirt.png", InputValidator.validateImagePath("images/shirt.png"));
        assertEquals(180, InputValidator.validateHeight("180"));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.validateHeight("50"));
        assertEquals(9095, InputValidator.validatePort("9095"));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.validatePort("80"));

        AppConfiguration cfg = new AppConfiguration();
        cfg.parseProgramArguments(new String[]{"--fx", "--port=9191", "--user=Elena"});
        assertEquals(AppConfiguration.AppMode.JAVAFX, cfg.getMode());
        assertEquals(9191, cfg.getServerPort());
        assertEquals("Elena", cfg.getDefaultOwner());
    }
}
