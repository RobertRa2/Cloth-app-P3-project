package wardrobe.model;

import wardrobe.exception.DuplicateClothingItemException;
import wardrobe.exception.InvalidOutfitException;

import java.io.Serial;
import java.io.Serializable;
import java.util.*;

// Wardrobe container managing all clothes, categorized indexes, and saved outfits.
// Uses multiple collections:
//   - List<ClothingItem> for maintaining sequential inventory
//   - Map<ClothingCategory, List<ClothingItem>> for fast grouping by category
//   - Map<String, Outfit> for storing saved outfits by name
//   - Set<Outfit> for unique favorite outfits
public class Wardrobe implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private String ownerName;
    private final List<ClothingItem> allClothes;
    private final Map<ClothingCategory, List<ClothingItem>> categoryIndex;
    private final Map<String, Outfit> savedOutfits;
    private final Set<Outfit> favoriteOutfits;

    public Wardrobe(String ownerName) {
        this.ownerName = (ownerName == null || ownerName.trim().isEmpty()) ? "My Wardrobe" : ownerName.trim();
        this.allClothes = new ArrayList<>();
        this.categoryIndex = new EnumMap<>(ClothingCategory.class);
        this.savedOutfits = new LinkedHashMap<>();
        this.favoriteOutfits = new LinkedHashSet<>();

        for (ClothingCategory cat : ClothingCategory.values()) {
            this.categoryIndex.put(cat, new ArrayList<>());
        }
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        if (ownerName == null || ownerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Owner name cannot be empty.");
        }
        this.ownerName = ownerName.trim();
    }

    // Add a clothing item to inventory and index. Throws
    // DuplicateClothingItemException if ID exists.
    public void addItem(ClothingItem item) throws DuplicateClothingItemException {
        if (item == null) {
            throw new IllegalArgumentException("Cannot add null clothing item to wardrobe.");
        }
        for (ClothingItem existing : allClothes) {
            if (existing.getId().equalsIgnoreCase(item.getId())) {
                throw new DuplicateClothingItemException(item.getId(), item.getName());
            }
        }
        allClothes.add(item);
        categoryIndex.get(item.getCategory()).add(item);
    }

    // Remove an item by its ID from both the main list and category index
    public boolean removeItem(String id) {
        if (id == null)
            return false;
        ClothingItem target = null;
        for (ClothingItem item : allClothes) {
            if (item.getId().equalsIgnoreCase(id.trim())) {
                target = item;
                break;
            }
        }
        if (target != null) {
            allClothes.remove(target);
            categoryIndex.get(target.getCategory()).remove(target);
            return true;
        }
        return false;
    }

    public Optional<ClothingItem> findItemById(String id) {
        if (id == null)
            return Optional.empty();
        for (ClothingItem item : allClothes) {
            if (item.getId().equalsIgnoreCase(id.trim())) {
                return Optional.of(item);
            }
        }
        return Optional.empty();
    }

    // Returns clothes by category for swipe browsing
    public List<ClothingItem> getItemsByCategory(ClothingCategory category) {
        List<ClothingItem> list = categoryIndex.get(category);
        return (list != null) ? Collections.unmodifiableList(list) : Collections.emptyList();
    }

    // Saves a complete outfit combination to favorites/saved registry
    public void saveOutfit(Outfit outfit) throws InvalidOutfitException {
        if (outfit == null) {
            throw new InvalidOutfitException("Unknown", "Outfit cannot be null.");
        }
        if (outfit.getPieceCount() == 0) {
            throw new InvalidOutfitException(outfit.getName(), "Cannot save an empty outfit with 0 pieces.");
        }
        if (!outfit.hasEssentialPieces()) {
            throw new InvalidOutfitException(outfit.getName(),
                    "An outfit must contain at least a TOP and a BOTTOM to be saved as a complete outfit.");
        }
        savedOutfits.put(outfit.getName().toLowerCase(), outfit);
        if (outfit.isFavorite()) {
            favoriteOutfits.add(outfit);
        }
    }

    public Collection<Outfit> getSavedOutfits() {
        return Collections.unmodifiableCollection(savedOutfits.values());
    }

    public Set<Outfit> getFavoriteOutfits() {
        return Collections.unmodifiableSet(favoriteOutfits);
    }

    public List<ClothingItem> getAllItems() {
        return Collections.unmodifiableList(allClothes);
    }

    // Java 21 Sequenced Collection methods
    public Optional<ClothingItem> getFirstItem() {
        return allClothes.isEmpty() ? Optional.empty() : Optional.of(allClothes.getFirst());
    }

    public Optional<ClothingItem> getLastItem() {
        return allClothes.isEmpty() ? Optional.empty() : Optional.of(allClothes.getLast());
    }

    public List<ClothingItem> getItemsInReverseOrder() {
        return allClothes.reversed();
    }

    public int getTotalItemCount() {
        return allClothes.size();
    }

    public int getSavedOutfitCount() {
        return savedOutfits.size();
    }
}
