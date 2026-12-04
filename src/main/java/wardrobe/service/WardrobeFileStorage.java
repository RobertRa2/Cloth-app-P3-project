package wardrobe.service;

import wardrobe.exception.DuplicateClothingItemException;
import wardrobe.exception.InvalidOutfitException;
import wardrobe.model.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;

// Handles persistent file storage for the wardrobe data, reading and writing
// clothing items, avatar profiles, and saved outfits
public class WardrobeFileStorage {

    // Java 21 record for immutable storage loading result
    public record StorageResult(Wardrobe wardrobe, UserAvatar avatar) {
        public Wardrobe getWardrobe() { return wardrobe; }
        public UserAvatar getAvatar() { return avatar; }
    }

    // Saves avatar traits, wardrobe owner, clothing items, and saved outfits to file
    public void saveToFile(Wardrobe wardrobe, UserAvatar avatar, String filePath) throws IOException {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Target file path cannot be empty.");
        }

        File file = new File(filePath);
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(file), StandardCharsets.UTF_8))) {

            writer.write("# VIRTUAL WARDROBE & AVATAR PERSISTENT DATA FILE");
            writer.newLine();

            // Avatar record: AVATAR|name|skinTone|bodyType|heightCm
            writer.write(String.format("AVATAR|%s|%s|%s|%d",
                    avatar.getAvatarName(),
                    avatar.getSkinTone(),
                    avatar.getBodyType(),
                    avatar.getHeightCm()));
            writer.newLine();

            // Wardrobe owner name
            writer.write(String.format("OWNER|%s", wardrobe.getOwnerName()));
            writer.newLine();

            // Clothes records: ITEM|id|name|category|color|style|season|imagePath
            for (ClothingItem item : wardrobe.getAllItems()) {
                writer.write(String.format("ITEM|%s|%s|%s|%s|%s|%s|%s",
                        item.getId(),
                        item.getName(),
                        item.getCategory().name(),
                        item.getColor(),
                        item.getStyle(),
                        item.getSeason(),
                        item.getImagePath()));
                writer.newLine();
            }

            // Saved outfits: OUTFIT|name|occasion|isFavorite|TOP:id;BOTTOM:id...
            for (Outfit outfit : wardrobe.getSavedOutfits()) {
                StringBuilder piecesStr = new StringBuilder();
                boolean first = true;
                for (Map.Entry<ClothingCategory, Wearable> entry : outfit.getItems().entrySet()) {
                    if (!first) piecesStr.append(";");
                    piecesStr.append(entry.getKey().name()).append(":").append(entry.getValue().getId());
                    first = false;
                }
                writer.write(String.format("OUTFIT|%s|%s|%b|%s",
                        outfit.getName(),
                        outfit.getOccasion(),
                        outfit.isFavorite(),
                        piecesStr.toString()));
                writer.newLine();
            }
        }
    }

    // Reads data back from file, reconstructing the wardrobe and avatar objects
    public StorageResult loadFromFile(String filePath) throws IOException {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new FileNotFoundException("Wardrobe data file not found: " + filePath);
        }

        Wardrobe wardrobe = new Wardrobe("Default Owner");
        UserAvatar avatar = new UserAvatar("Default Avatar", "Neutral", "Average", 175);

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new FileInputStream(file), StandardCharsets.UTF_8))) {

            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                String[] tokens = line.split("\\|", -1);
                String recordType = tokens[0].trim().toUpperCase();

                switch (recordType) {
                    case "AVATAR":
                        if (tokens.length >= 5) {
                            String name = tokens[1].trim();
                            String skin = tokens[2].trim();
                            String body = tokens[3].trim();
                            try {
                                int height = Integer.parseInt(tokens[4].trim());
                                avatar = new UserAvatar(name, skin, body, height);
                            } catch (NumberFormatException e) {
                                avatar = new UserAvatar(name, skin, body, 175);
                            }
                        }
                        break;

                    case "OWNER":
                        if (tokens.length >= 2) {
                            wardrobe.setOwnerName(tokens[1].trim());
                        }
                        break;

                    case "ITEM":
                        // ITEM|id|name|category|color|style|season|imagePath
                        if (tokens.length >= 8) {
                            String id = tokens[1].trim();
                            String name = tokens[2].trim();
                            ClothingCategory category = ClothingCategory.fromString(tokens[3]);
                            String color = tokens[4].trim();
                            String style = tokens[5].trim();
                            String season = tokens[6].trim();
                            String imagePath = tokens[7].trim();

                            ClothingItem item = new ClothingItem(id, name, category, color, style, season, imagePath);
                            try {
                                wardrobe.addItem(item);
                            } catch (DuplicateClothingItemException e) {
                                System.err.printf("Skipping duplicate item during file load (line %d): %s\n",
                                        lineNumber, e.getMessage());
                            }
                        }
                        break;

                    case "OUTFIT":
                        // OUTFIT|name|occasion|isFavorite|TOP:id;BOTTOM:id...
                        if (tokens.length >= 5) {
                            String outfitName = tokens[1].trim();
                            String occasion = tokens[2].trim();
                            boolean fav = Boolean.parseBoolean(tokens[3].trim());
                            Outfit outfit = new Outfit(outfitName, occasion);
                            outfit.setFavorite(fav);

                            String piecesSegment = tokens[4].trim();
                            if (!piecesSegment.isEmpty()) {
                                String[] piecePairs = piecesSegment.split(";");
                                for (String pair : piecePairs) {
                                    String[] kv = pair.split(":");
                                    if (kv.length == 2) {
                                        String itemId = kv[1].trim();
                                        Optional<ClothingItem> found = wardrobe.findItemById(itemId);
                                        found.ifPresent(outfit::putPiece);
                                    }
                                }
                            }

                            try {
                                wardrobe.saveOutfit(outfit);
                            } catch (InvalidOutfitException e) {
                                System.err.printf("Notice on outfit loading (line %d): %s\n",
                                        lineNumber, e.getMessage());
                            }
                        }
                        break;

                    default:
                        break;
                }
            }
        }

        return new StorageResult(wardrobe, avatar);
    }
}
