package wardrobe.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.*;

// Represents a combination of clothing pieces worn together.
// Uses an EnumMap to organize items by category slot (TOP, BOTTOM, FOOTWEAR, etc.).
public class Outfit implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private String name;
    private final Map<ClothingCategory, Wearable> items;
    private String occasion; // e.g. "Everyday", "Office", "Party", "Workout"
    private boolean isFavorite;

    public Outfit(String name) {
        this(name, "Everyday");
    }

    public Outfit(String name, String occasion) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Outfit name cannot be empty.");
        }
        this.name = name.trim();
        this.occasion = (occasion == null || occasion.trim().isEmpty()) ? "Everyday" : occasion.trim();
        this.items = new EnumMap<>(ClothingCategory.class);
        this.isFavorite = false;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Outfit name cannot be empty.");
        }
        this.name = name.trim();
    }

    public String getOccasion() {
        return occasion;
    }

    public void setOccasion(String occasion) {
        this.occasion = occasion;
    }

    public boolean isFavorite() {
        return isFavorite;
    }

    public void setFavorite(boolean favorite) {
        isFavorite = favorite;
    }

    // Equip a piece into its corresponding category slot on the avatar
    public void putPiece(Wearable piece) {
        if (piece == null) {
            throw new IllegalArgumentException("Cannot equip a null piece.");
        }
        items.put(piece.getCategory(), piece);
    }

    public Wearable getPiece(ClothingCategory category) {
        return items.get(category);
    }

    public Wearable removePiece(ClothingCategory category) {
        return items.remove(category);
    }

    public boolean hasPiece(ClothingCategory category) {
        return items.containsKey(category);
    }

    // Checks if the outfit contains the basic pieces (top and bottom)
    public boolean hasEssentialPieces() {
        return items.containsKey(ClothingCategory.TOP) && items.containsKey(ClothingCategory.BOTTOM);
    }

    public int getPieceCount() {
        return items.size();
    }

    public Map<ClothingCategory, Wearable> getItems() {
        return Collections.unmodifiableMap(items);
    }

    public List<Wearable> getPiecesList() {
        return new ArrayList<>(items.values());
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Outfit '").append(name).append("' [").append(occasion).append("]");
        if (isFavorite) sb.append(" ⭐ (Favorite)");
        sb.append(":\n");

        for (ClothingCategory cat : ClothingCategory.values()) {
            Wearable w = items.get(cat);
            sb.append(String.format("   - %-10s : %s\n", cat.name(),
                    (w != null) ? w.getName() + " (" + w.getColor() + ", " + w.getStyle() + ") [Photo: " + w.getImagePath() + "]"
                                : "[Empty / None]"));
        }
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Outfit outfit)) return false;
        return Objects.equals(name.toLowerCase(), outfit.name.toLowerCase());
    }

    @Override
    public int hashCode() {
        return Objects.hash(name.toLowerCase());
    }
}
