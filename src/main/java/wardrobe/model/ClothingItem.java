package wardrobe.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

// Represents a real piece of clothing with its photo path, category, color, style, and season
public class ClothingItem implements Wearable, Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private final String id;
    private String name;
    private ClothingCategory category;
    private String color;
    private String style;     // e.g. "Casual", "Formal", "Streetwear", "Vintage"
    private String season;    // e.g. "All-Season", "Summer", "Winter", "Spring/Fall"
    private String imagePath; // Path or filename for the photo of this garment

    public ClothingItem(String id, String name, ClothingCategory category,
                        String color, String style, String season, String imagePath) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ClothingItem ID cannot be empty.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("ClothingItem name cannot be empty.");
        }
        if (category == null) {
            throw new IllegalArgumentException("ClothingItem category cannot be null.");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.category = category;
        this.color = (color == null || color.trim().isEmpty()) ? "Unspecified" : color.trim();
        this.style = (style == null || style.trim().isEmpty()) ? "Casual" : style.trim();
        this.season = (season == null || season.trim().isEmpty()) ? "All-Season" : season.trim();
        this.imagePath = (imagePath == null) ? "" : imagePath.trim();
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        this.name = name.trim();
    }

    @Override
    public ClothingCategory getCategory() {
        return category;
    }

    public void setCategory(ClothingCategory category) {
        if (category == null) {
            throw new IllegalArgumentException("Category cannot be null.");
        }
        this.category = category;
    }

    @Override
    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    @Override
    public String getStyle() {
        return style;
    }

    public void setStyle(String style) {
        this.style = style;
    }

    @Override
    public String getSeason() {
        return season;
    }

    public void setSeason(String season) {
        this.season = season;
    }

    @Override
    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    @Override
    public String getSummary() {
        return String.format("[%s] %s (%s, %s, Season: %s) [Photo: %s]",
                category, name, color, style, season,
                (imagePath == null || imagePath.isEmpty()) ? "none" : imagePath);
    }

    @Override
    public String toString() {
        return getSummary();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ClothingItem that)) return false;
        return id.equalsIgnoreCase(that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id.toLowerCase());
    }
}
