package wardrobe.service;

import wardrobe.exception.IncompatibleClothingException;
import wardrobe.exception.InvalidOutfitException;
import wardrobe.model.*;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

// Virtual fitting room that handles category swipe navigation, avatar fitting, and style coordination
public class DressingRoom implements StyleCoordinator {
    private final Wardrobe wardrobe;
    private final UserAvatar avatar;
    private final Map<ClothingCategory, Integer> categoryPointers;

    public DressingRoom(Wardrobe wardrobe, UserAvatar avatar) {
        if (wardrobe == null) {
            throw new IllegalArgumentException("Wardrobe cannot be null.");
        }
        if (avatar == null) {
            throw new IllegalArgumentException("UserAvatar cannot be null.");
        }
        this.wardrobe = wardrobe;
        this.avatar = avatar;
        this.categoryPointers = new EnumMap<>(ClothingCategory.class);

        for (ClothingCategory cat : ClothingCategory.values()) {
            categoryPointers.put(cat, 0);
            equipCurrentPointer(cat);
        }
    }

    public Wardrobe getWardrobe() {
        return wardrobe;
    }

    public UserAvatar getAvatar() {
        return avatar;
    }

    // Swipe next (swipe right): moves pointer forward, wraps around at the end
    public ClothingItem swipeNext(ClothingCategory category) {
        List<ClothingItem> items = wardrobe.getItemsByCategory(category);
        if (items.isEmpty()) {
            return null;
        }
        int current = categoryPointers.getOrDefault(category, 0);
        int next = (current + 1) % items.size();
        categoryPointers.put(category, next);
        ClothingItem selected = items.get(next);
        avatar.wearPiece(selected);
        return selected;
    }

    // Swipe previous (swipe left): moves pointer backward, wraps around at the beginning
    public ClothingItem swipePrevious(ClothingCategory category) {
        List<ClothingItem> items = wardrobe.getItemsByCategory(category);
        if (items.isEmpty()) {
            return null;
        }
        int current = categoryPointers.getOrDefault(category, 0);
        int prev = (current - 1 + items.size()) % items.size();
        categoryPointers.put(category, prev);
        ClothingItem selected = items.get(prev);
        avatar.wearPiece(selected);
        return selected;
    }

    // Equips the item at the current pointer on the avatar
    public void equipCurrentPointer(ClothingCategory category) {
        List<ClothingItem> items = wardrobe.getItemsByCategory(category);
        if (items.isEmpty()) {
            avatar.removePiece(category);
            return;
        }
        int idx = categoryPointers.getOrDefault(category, 0);
        if (idx >= items.size()) {
            idx = 0;
            categoryPointers.put(category, 0);
        }
        avatar.wearPiece(items.get(idx));
    }

    public ClothingItem getCurrentItem(ClothingCategory category) {
        List<ClothingItem> items = wardrobe.getItemsByCategory(category);
        if (items.isEmpty()) {
            return null;
        }
        int idx = categoryPointers.getOrDefault(category, 0);
        if (idx >= items.size()) idx = 0;
        return items.get(idx);
    }

    public int getCurrentIndex(ClothingCategory category) {
        return categoryPointers.getOrDefault(category, 0);
    }

    public int getCategorySize(ClothingCategory category) {
        return wardrobe.getItemsByCategory(category).size();
    }

    // Style conflict check: Throws IncompatibleClothingException if pieces clash in style or season
    @Override
    public boolean arePiecesCompatible(Wearable piece1, Wearable piece2) throws IncompatibleClothingException {
        if (piece1 == null || piece2 == null) {
            return true;
        }

        String s1 = piece1.getStyle().toLowerCase();
        String s2 = piece2.getStyle().toLowerCase();

        // Style clash: Formal with Beachwear
        if ((s1.contains("formal") && s2.contains("beach")) ||
            (s1.contains("beach") && s2.contains("formal"))) {
            throw new IncompatibleClothingException(piece1.getName(), piece2.getName(),
                    "Cannot pair Formal attire with Beachwear!");
        }

        // Seasonal clash: Winter heavy with Summer item
        String sea1 = piece1.getSeason().toLowerCase();
        String sea2 = piece2.getSeason().toLowerCase();
        if ((sea1.contains("winter") && sea2.contains("summer")) ||
            (sea1.contains("summer") && sea2.contains("winter"))) {
            throw new IncompatibleClothingException(piece1.getName(), piece2.getName(),
                    "Clashing seasons: combining Winter heavy piece with Summer item!");
        }

        return true;
    }

    // Calculates harmony score (0 to 100) based on completeness and style matching
    @Override
    public int calculateOutfitHarmony(Outfit outfit) {
        if (outfit == null || outfit.getPieceCount() == 0) return 0;

        int score = 50;

        if (outfit.hasEssentialPieces()) {
            score += 20;
        }

        if (outfit.hasPiece(ClothingCategory.FOOTWEAR)) {
            score += 10;
        }

        List<Wearable> pieces = outfit.getPiecesList();
        long distinctStyles = pieces.stream().map(p -> p.getStyle().toLowerCase()).distinct().count();
        if (distinctStyles == 1) {
            score += 15;
        } else if (distinctStyles <= 2) {
            score += 10;
        }

        for (int i = 0; i < pieces.size(); i++) {
            for (int j = i + 1; j < pieces.size(); j++) {
                try {
                    arePiecesCompatible(pieces.get(i), pieces.get(j));
                } catch (IncompatibleClothingException e) {
                    score -= 30;
                }
            }
        }

        return Math.max(0, Math.min(100, score));
    }

    @Override
    public String generateStyleAdvice(Outfit outfit) {
        if (outfit == null || outfit.getPieceCount() == 0) {
            return "The avatar is currently undressed. Swipe to choose clothes!";
        }
        StringBuilder advice = new StringBuilder();
        int score = calculateOutfitHarmony(outfit);
        advice.append(String.format("Outfit Score: %d/100 -> ", score));

        if (!outfit.hasEssentialPieces()) {
            advice.append("Incomplete look! Missing either a Top or a Bottom. ");
        } else if (score >= 80) {
            advice.append("Excellent aesthetic! The colors, style, and layering look great together. ");
        } else if (score >= 60) {
            advice.append("Good everyday outfit. Consider adding an accessory or outer layer for more depth. ");
        } else {
            advice.append("Some pieces may clash in style or season. Try swiping to adjust! ");
        }

        return advice.toString();
    }

    // Saves the outfit currently shown on the avatar into the wardrobe
    public void saveCurrentAvatarLook(String outfitName, String occasion, boolean isFavorite)
            throws InvalidOutfitException {
        Outfit outfitToSave = new Outfit(outfitName, occasion);
        outfitToSave.setFavorite(isFavorite);
        for (Map.Entry<ClothingCategory, Wearable> entry : avatar.getCurrentOutfit().getItems().entrySet()) {
            outfitToSave.putPiece(entry.getValue());
        }
        wardrobe.saveOutfit(outfitToSave);
    }
}
