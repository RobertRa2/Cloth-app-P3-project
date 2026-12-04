package wardrobe.model;

// The 5 main clothing categories for my avatar slots
public enum ClothingCategory {
    TOP("Top (Shirts, T-Shirts, Hoodies, Sweaters)"),
    BOTTOM("Bottom (Pants, Jeans, Shorts, Skirts)"),
    FOOTWEAR("Footwear (Sneakers, Boots, Shoes, Loafers)"),
    OUTERWEAR("Outerwear (Jackets, Coats, Blazers)"),
    ACCESSORY("Accessory (Hats, Watches, Bags, Glasses)");

    private final String description;

    ClothingCategory(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    // Helper so I can parse whatever string or category name is passed in
    public static ClothingCategory fromString(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Clothing category string cannot be null.");
        }
        String clean = text.trim().toUpperCase();
        for (ClothingCategory cat : ClothingCategory.values()) {
            if (cat.name().equals(clean)) {
                return cat;
            }
        }
        throw new IllegalArgumentException("Unknown clothing category: '" + text +
                "'. Allowed: TOP, BOTTOM, FOOTWEAR, OUTERWEAR, ACCESSORY.");
    }
}
