# UML Class Diagram & Architecture Documentation (Java 21 LTS)

## Virtual Wardrobe & Avatar Outfit Matcher

---

### 1. Architecture Overview

- **Language Platform**: **Java 21 (JDK 21 LTS)** utilizing Records, Sequenced Collections (JEP 431), Pattern Matching, Text Blocks, and Enhanced Switch.
- **Domain-Driven Design**: All classes and interfaces represent concrete application concepts (`Wardrobe`, `DressingRoom`, `WardrobeFileStorage`, `UserAvatar`, `Outfit`, `ClothingItem`, `Wearable`, `StyleCoordinator`).
- **Interfaces**:
  1. `Wearable`: Contract for items fitted onto the avatar.
  2. `StyleCoordinator`: Contract for compatibility and outfit harmony evaluation.
- **Domain Classes**:
  1. `ClothingItem` (implements `Wearable`)
  2. `Outfit`
  3. `UserAvatar`
  4. `Wardrobe`
  5. `DressingRoom` (implements `StyleCoordinator`)
  6. `WardrobeFileStorage`
  7. `InputValidator`
  8. `AppConfiguration`
- **Collections in Use**:
  - `List<ClothingItem>`: Sequential inventory of all clothes in `Wardrobe`.
  - `Map<ClothingCategory, List<ClothingItem>>`: Categorized lookup map in `Wardrobe`.
  - `Map<ClothingCategory, Wearable>`: Body slot assignment in `Outfit`.
  - `Set<Outfit>`: Unique favorite outfits in `Wardrobe`.
  - `Map<String, Outfit>`: Key-value registry of saved outfits in `Wardrobe`.
  - `Map<ClothingCategory, Integer>`: Swipe index pointers in `DressingRoom`.

---

### 2. Mermaid Class Diagram

```mermaid
classDiagram
    direction TB

    %% Interfaces
    class Wearable {
        <<interface>>
        +getId() String
        +getName() String
        +getCategory() ClothingCategory
        +getColor() String
        +getStyle() String
        +getSeason() String
        +getImagePath() String
        +getSummary() String
    }

    class StyleCoordinator {
        <<interface>>
        +arePiecesCompatible(piece1 Wearable, piece2 Wearable) boolean
        +calculateOutfitHarmony(outfit Outfit) int
        +generateStyleAdvice(outfit Outfit) String
    }

    %% Enums
    class ClothingCategory {
        <<enumeration>>
        TOP
        BOTTOM
        FOOTWEAR
        OUTERWEAR
        ACCESSORY
        +getDescription() String
        +fromString(text String)$ ClothingCategory
    }

    %% Domain Classes
    class ClothingItem {
        -id: String
        -name: String
        -category: ClothingCategory
        -color: String
        -style: String
        -season: String
        -imagePath: String
        +getId() String
        +getName() String
        +getCategory() ClothingCategory
        +getColor() String
        +getStyle() String
        +getSeason() String
        +getImagePath() String
        +getSummary() String
    }

    class Outfit {
        -name: String
        -occasion: String
        -isFavorite: boolean
        -items: Map~ClothingCategory, Wearable~
        +putPiece(piece Wearable) void
        +getPiece(category ClothingCategory) Wearable
        +removePiece(category ClothingCategory) Wearable
        +hasEssentialPieces() boolean
        +getPieceCount() int
        +getItems() Map~ClothingCategory, Wearable~
        +getPiecesList() List~Wearable~
    }

    class UserAvatar {
        -avatarName: String
        -skinTone: String
        -bodyType: String
        -heightCm: int
        -currentOutfit: Outfit
        +wearPiece(piece Wearable) void
        +removePiece(category ClothingCategory) Wearable
        +renderAvatarView() String
        +getCurrentOutfit() Outfit
        +setCurrentOutfit(outfit Outfit) void
    }

    class Wardrobe {
        -ownerName: String
        -allClothes: List~ClothingItem~
        -categoryIndex: Map~ClothingCategory, List~ClothingItem~~
        -savedOutfits: Map~String, Outfit~
        -favoriteOutfits: Set~Outfit~
        +addItem(item ClothingItem) void
        +removeItem(id String) boolean
        +findItemById(id String) Optional~ClothingItem~
        +getItemsByCategory(category ClothingCategory) List~ClothingItem~
        +saveOutfit(outfit Outfit) void
        +getSavedOutfits() Collection~Outfit~
        +getFavoriteOutfits() Set~Outfit~
        +getAllItems() List~ClothingItem~
        +getTotalItemCount() int
    }

    class DressingRoom {
        -wardrobe: Wardrobe
        -avatar: UserAvatar
        -categoryPointers: Map~ClothingCategory, Integer~
        +swipeNext(category ClothingCategory) ClothingItem
        +swipePrevious(category ClothingCategory) ClothingItem
        +getCurrentItem(category ClothingCategory) ClothingItem
        +equipCurrentPointer(category ClothingCategory) void
        +arePiecesCompatible(piece1 Wearable, piece2 Wearable) boolean
        +calculateOutfitHarmony(outfit Outfit) int
        +generateStyleAdvice(outfit Outfit) String
        +saveCurrentAvatarLook(name String, occasion String, fav boolean) void
    }

    class WardrobeFileStorage {
        +saveToFile(wardrobe Wardrobe, avatar UserAvatar, filePath String) void
        +loadFromFile(filePath String) StorageResult
    }

    class InputValidator {
        +validateMenuOption(rawInput String, min int, max int)$ int
        +validateText(rawInput String, fieldName String, minLen int, maxLen int)$ String
        +validateCategory(rawInput String)$ ClothingCategory
        +validateImagePath(rawInput String)$ String
        +validateHeight(rawInput String)$ int
        +validateYesNo(rawInput String)$ boolean
    }

    class AppConfiguration {
        -mode: AppMode
        -dataFilePath: String
        -configFilePath: String
        +initialize(args String[]) void
        +loadConfigFile(path String) void
        +parseProgramArguments(args String[]) void
        +getMode() AppMode
        +getDataFilePath() String
    }

    %% Custom Exceptions
    class IncompatibleClothingException {
        <<exception>>
        -firstItemName: String
        -secondItemName: String
        -conflictReason: String
    }

    class DuplicateClothingItemException {
        <<exception>>
        -itemId: String
        -itemName: String
    }

    class InvalidOutfitException {
        <<exception>>
        -outfitName: String
        -validationError: String
    }

    %% Relationships
    Wearable <|.. ClothingItem : implements
    StyleCoordinator <|.. DressingRoom : implements

    ClothingItem o-- ClothingCategory : has category
    Outfit o-- "0..*" Wearable : composed of
    Outfit o-- ClothingCategory : mapped by
    UserAvatar *-- "1" Outfit : wears current

    Wardrobe *-- "0..*" ClothingItem : stores in List and Map
    Wardrobe *-- "0..*" Outfit : stores in Map and Set

    DressingRoom --> Wardrobe : manages swipe on
    DressingRoom --> UserAvatar : updates look on
    DressingRoom ..> IncompatibleClothingException : throws
    DressingRoom ..> InvalidOutfitException : throws

    Wardrobe ..> DuplicateClothingItemException : throws
    Wardrobe ..> InvalidOutfitException : throws

    WardrobeFileStorage ..> Wardrobe : serializes / deserializes
    WardrobeFileStorage ..> UserAvatar : serializes / deserializes
```

---

### 3. Detailed Class & Interface Responsibilities

| Component | Type | Responsibility |
| :--- | :--- | :--- |
| `Wearable` | Interface | Contract for any item displayed on the avatar (ID, name, category, color, style, photo path). |
| `StyleCoordinator` | Interface | Contract for evaluating garment compatibility, harmony score (0-100), and styling advice. |
| `ClothingItem` | Class | Concrete clothing piece representing real clothing owned by the user with photo reference. |
| `Outfit` | Class | Represents a multi-piece outfit combination mapped by body category slots (`TOP`, `BOTTOM`, etc.). |
| `UserAvatar` | Class | The personalized digital avatar (skin tone, body build, height) that renders visual previews. |
| `Wardrobe` | Class | Storage and indexing container holding all clothes, categorized collections, and favorite outfits. |
| `DressingRoom` | Class | Interactive virtual dressing room simulating horizontal swipe actions per category and style evaluation. |
| `WardrobeFileStorage` | Class | Reads and writes wardrobe data, outfits, and avatar settings to disk with full exception handling. |
| `InputValidator` | Class | Ensures 100% of user inputs are valid before reaching business logic. |
| `AppConfiguration` | Class | Reads `config/app.properties` and command-line flags (`--dressing-room`, `--inventory`, `--avatar`, `--data=...`). |
