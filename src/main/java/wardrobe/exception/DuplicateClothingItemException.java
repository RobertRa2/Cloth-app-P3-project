package wardrobe.exception;

// Custom exception thrown when trying to add an item that already exists in the wardrobe (matched by ID)
public class DuplicateClothingItemException extends Exception {
    private final String itemId;
    private final String itemName;

    public DuplicateClothingItemException(String itemId, String itemName) {
        super(String.format("Item with ID '%s' ('%s') already exists in the wardrobe.", itemId, itemName));
        this.itemId = itemId;
        this.itemName = itemName;
    }

    public String getItemId() {
        return itemId;
    }

    public String getItemName() {
        return itemName;
    }
}
