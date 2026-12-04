package wardrobe.model;

import java.io.Serial;
import java.io.Serializable;

// Digital avatar that models clothes combinations.
// Stores personal appearance traits (skin tone, body build, height) and current outfit.
public class UserAvatar implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private String avatarName;
    private String skinTone;    // e.g. "Fair", "Neutral", "Tan", "Deep"
    private String bodyType;    // e.g. "Athletic", "Slim", "Curvy", "Average"
    private int heightCm;       // e.g. 180
    private Outfit currentOutfit;

    public UserAvatar(String avatarName, String skinTone, String bodyType, int heightCm) {
        setAvatarName(avatarName);
        this.skinTone = (skinTone == null || skinTone.trim().isEmpty()) ? "Neutral" : skinTone.trim();
        this.bodyType = (bodyType == null || bodyType.trim().isEmpty()) ? "Average" : bodyType.trim();
        setHeightCm(heightCm);
        this.currentOutfit = new Outfit("Current Avatar Look", "Casual");
    }

    public String getAvatarName() {
        return avatarName;
    }

    public void setAvatarName(String avatarName) {
        if (avatarName == null || avatarName.trim().isEmpty()) {
            throw new IllegalArgumentException("Avatar name cannot be empty.");
        }
        this.avatarName = avatarName.trim();
    }

    public String getSkinTone() {
        return skinTone;
    }

    public void setSkinTone(String skinTone) {
        if (skinTone == null || skinTone.trim().isEmpty()) {
            throw new IllegalArgumentException("Skin tone cannot be empty.");
        }
        this.skinTone = skinTone.trim();
    }

    public String getBodyType() {
        return bodyType;
    }

    public void setBodyType(String bodyType) {
        if (bodyType == null || bodyType.trim().isEmpty()) {
            throw new IllegalArgumentException("Body type cannot be empty.");
        }
        this.bodyType = bodyType.trim();
    }

    public int getHeightCm() {
        return heightCm;
    }

    public void setHeightCm(int heightCm) {
        if (heightCm < 100 || heightCm > 230) {
            throw new IllegalArgumentException("Avatar height must be between 100 cm and 230 cm. Received: " + heightCm);
        }
        this.heightCm = heightCm;
    }

    public Outfit getCurrentOutfit() {
        return currentOutfit;
    }

    public void setCurrentOutfit(Outfit outfit) {
        if (outfit == null) {
            throw new IllegalArgumentException("Cannot assign a null outfit to the avatar.");
        }
        this.currentOutfit = outfit;
    }

    public void wearPiece(Wearable piece) {
        if (piece == null) {
            throw new IllegalArgumentException("Cannot wear null piece.");
        }
        this.currentOutfit.putPiece(piece);
    }

    public Wearable removePiece(ClothingCategory category) {
        return this.currentOutfit.removePiece(category);
    }

    // ASCII art render of the avatar wearing the currently equipped items with photo paths (Java 21 Text Block)
    public String renderAvatarView() {
        Wearable acc = currentOutfit.getPiece(ClothingCategory.ACCESSORY);
        Wearable out = currentOutfit.getPiece(ClothingCategory.OUTERWEAR);
        Wearable top = currentOutfit.getPiece(ClothingCategory.TOP);
        Wearable bot = currentOutfit.getPiece(ClothingCategory.BOTTOM);
        Wearable shoe = currentOutfit.getPiece(ClothingCategory.FOOTWEAR);

        String accLabel = (acc != null) ? acc.getName() + " [" + acc.getImagePath() + "]" : "(none)";
        String topLabel = (top != null) ? top.getName() + " (" + top.getColor() + ") [" + top.getImagePath() + "]" : "(bare/none)";
        String outLabel = (out != null) ? " + Layered: " + out.getName() + " [" + out.getImagePath() + "]" : "";
        String botLabel = (bot != null) ? bot.getName() + " (" + bot.getColor() + ") [" + bot.getImagePath() + "]" : "(bare/none)";
        String shoeLabel = (shoe != null) ? shoe.getName() + " (" + shoe.getColor() + ") [" + shoe.getImagePath() + "]" : "(barefoot)";

        return """
        ======================================================================
           AVATAR PREVIEW: %s | %s Skin | %s Build | %d cm
        ======================================================================
                     ( o _ o )          [ACCESSORY] %s
                    /|       |\\         
                   / | [TOP] | \\        [TOP] %s%s
                  /  |_______|  \\       
                     |       |          
                     | [BOT] |          [BOTTOM] %s
                     | |   | |          
                     |_|   |_|          
                    [___] [___]         [FOOTWEAR] %s
        ======================================================================
        """.formatted(avatarName, skinTone, bodyType, heightCm, accLabel, topLabel, outLabel, botLabel, shoeLabel);
    }

    @Override
    public String toString() {
        return String.format("UserAvatar[Name='%s', Skin='%s', Body='%s', Height=%dcm, Wearing=%d pieces]",
                avatarName, skinTone, bodyType, heightCm, currentOutfit.getPieceCount());
    }
}
