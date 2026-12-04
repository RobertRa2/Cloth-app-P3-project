package wardrobe.model;

// Common interface for any wearable piece or accessory that can be displayed and styled on the avatar
public interface Wearable {
    String getId();
    String getName();
    ClothingCategory getCategory();
    String getColor();
    String getStyle();
    String getSeason();
    String getImagePath();
    String getSummary();
}
