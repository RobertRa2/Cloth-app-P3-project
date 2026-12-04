package wardrobe.ui;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import wardrobe.model.*;

import java.io.File;
import java.util.Locale;

// Renders a customizable avatar silhouette and overlays equipped clothing colors/styles
public class AvatarCanvasRenderer extends Canvas {

    public AvatarCanvasRenderer(double width, double height) {
        super(width, height);
    }

    public void render(UserAvatar avatar) {
        GraphicsContext gc = getGraphicsContext2D();
        double w = getWidth();
        double h = getHeight();

        // Background studio backdrop
        gc.setFill(Color.web("#F8FAFC"));
        gc.fillRect(0, 0, w, h);
        gc.setStroke(Color.web("#CBD5E1"));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(2, 2, w - 4, h - 4, 12, 12);

        if (avatar == null) {
            gc.setFill(Color.web("#64748B"));
            gc.fillText("Sign in to preview your avatar", w / 2 - 80, h / 2);
            return;
        }

        // Map user physical traits to graphical proportions
        Color skin = mapSkinTone(avatar.getSkinTone());
        double widthFactor = mapBodyWidthFactor(avatar.getBodyType());
        double heightScale = 0.82 + ((avatar.getHeightCm() - 100) / 130.0) * 0.24;

        double cx = w / 2.0;
        double topMargin = h * (1.0 - heightScale) * 0.65 + 22;

        Outfit outfit = avatar.getCurrentOutfit();
        Wearable top = outfit.getPiece(ClothingCategory.TOP);
        Wearable bottom = outfit.getPiece(ClothingCategory.BOTTOM);
        Wearable footwear = outfit.getPiece(ClothingCategory.FOOTWEAR);
        Wearable outerwear = outfit.getPiece(ClothingCategory.OUTERWEAR);
        Wearable accessory = outfit.getPiece(ClothingCategory.ACCESSORY);

        // Floor shadow
        gc.setFill(Color.web("#E2E8F0"));
        gc.fillOval(cx - 58, h - 38, 116, 16);

        // Head & Neck
        double headRadius = 23;
        gc.setFill(skin);
        gc.setStroke(Color.web("#334155"));
        gc.setLineWidth(1.4);
        gc.fillRect(cx - 8, topMargin + headRadius * 1.85, 16, 14);
        gc.fillOval(cx - headRadius, topMargin, headRadius * 2, headRadius * 2.15);
        gc.strokeOval(cx - headRadius, topMargin, headRadius * 2, headRadius * 2.15);

        // Eyes & subtle smile
        gc.setFill(Color.web("#1E293B"));
        gc.fillOval(cx - 9, topMargin + 20, 4, 4);
        gc.fillOval(cx + 5, topMargin + 20, 4, 4);
        gc.strokeArc(cx - 7, topMargin + 26, 14, 9, 195, 150, javafx.scene.shape.ArcType.OPEN);

        // Glasses if accessory looks like eyewear
        if (accessory != null && accessory.getName().toLowerCase(Locale.ROOT).contains("glass")) {
            gc.setFill(Color.web("#1E293B", 0.72));
            gc.fillRoundRect(cx - 16, topMargin + 17, 13, 9, 4, 4);
            gc.fillRoundRect(cx + 3, topMargin + 17, 13, 9, 4, 4);
            gc.strokeLine(cx - 3, topMargin + 21, cx + 3, topMargin + 21);
        }

        double shoulderHalf = 38 * widthFactor;
        double torsoTop = topMargin + 58;
        double torsoHeight = 82 * heightScale;
        double hipHalf = 30 * widthFactor;

        // Arms
        gc.setFill(skin);
        gc.fillRoundRect(cx - shoulderHalf - 16, torsoTop + 4, 14, torsoHeight * 0.92, 8, 8);
        gc.fillRoundRect(cx + shoulderHalf + 2, torsoTop + 4, 14, torsoHeight * 0.92, 8, 8);

        // Watch / wrist accessory
        if (accessory != null && accessory.getName().toLowerCase(Locale.ROOT).contains("watch")) {
            gc.setFill(mapColor(accessory.getColor(), Color.SILVER));
            gc.fillRect(cx + shoulderHalf + 2, torsoTop + torsoHeight * 0.78, 14, 6);
        }

        // Legs (skin base)
        double legTop = torsoTop + torsoHeight;
        double legHeight = 96 * heightScale;
        double legWidth = 19 * widthFactor;
        gc.setFill(skin);
        gc.fillRoundRect(cx - hipHalf + 4, legTop, legWidth, legHeight, 8, 8);
        gc.fillRoundRect(cx + hipHalf - legWidth - 4, legTop, legWidth, legHeight, 8, 8);

        // Top Garment
        Color topColor = (top != null) ? mapColor(top.getColor(), Color.web("#3B82F6")) : Color.web("#CBD5E1");
        gc.setFill(topColor);
        gc.fillRoundRect(cx - shoulderHalf, torsoTop, shoulderHalf * 2, torsoHeight, 12, 12);
        gc.strokeRoundRect(cx - shoulderHalf, torsoTop, shoulderHalf * 2, torsoHeight, 12, 12);
        // Sleeves if top is equipped
        if (top != null) {
            gc.fillRoundRect(cx - shoulderHalf - 16, torsoTop + 2, 18, torsoHeight * 0.45, 8, 8);
            gc.fillRoundRect(cx + shoulderHalf - 2, torsoTop + 2, 18, torsoHeight * 0.45, 8, 8);
        }

        // Outerwear Layer (open jacket panels)
        if (outerwear != null) {
            Color outColor = mapColor(outerwear.getColor(), Color.web("#1F2937"));
            gc.setFill(outColor);
            double jacketWidth = shoulderHalf * 0.68;
            gc.fillRoundRect(cx - shoulderHalf - 3, torsoTop - 2, jacketWidth, torsoHeight + 10, 10, 10);
            gc.fillRoundRect(cx + shoulderHalf - jacketWidth + 3, torsoTop - 2, jacketWidth, torsoHeight + 10, 10, 10);
            // Long sleeves for jacket
            gc.fillRoundRect(cx - shoulderHalf - 17, torsoTop + 2, 16, torsoHeight * 0.82, 8, 8);
            gc.fillRoundRect(cx + shoulderHalf + 1, torsoTop + 2, 16, torsoHeight * 0.82, 8, 8);
            gc.setStroke(Color.web("#0F172A"));
            gc.strokeRoundRect(cx - shoulderHalf - 3, torsoTop - 2, jacketWidth, torsoHeight + 10, 10, 10);
            gc.strokeRoundRect(cx + shoulderHalf - jacketWidth + 3, torsoTop - 2, jacketWidth, torsoHeight + 10, 10, 10);
        }

        // Bottom Garment (shorts vs full pants)
        Color botColor = (bottom != null) ? mapColor(bottom.getColor(), Color.web("#1D4ED8")) : Color.web("#94A3B8");
        boolean isShorts = bottom != null && bottom.getName().toLowerCase(Locale.ROOT).contains("short");
        double bottomCoverHeight = isShorts ? legHeight * 0.46 : legHeight * 0.94;
        gc.setFill(botColor);
        gc.fillRoundRect(cx - hipHalf + 2, legTop - 2, legWidth + 4, bottomCoverHeight, 8, 8);
        gc.fillRoundRect(cx + hipHalf - legWidth - 6, legTop - 2, legWidth + 4, bottomCoverHeight, 8, 8);
        gc.fillRect(cx - hipHalf + 4, legTop - 2, hipHalf * 2 - 8, 22);
        gc.setStroke(Color.web("#1E293B"));
        gc.strokeRoundRect(cx - hipHalf + 2, legTop - 2, legWidth + 4, bottomCoverHeight, 8, 8);
        gc.strokeRoundRect(cx + hipHalf - legWidth - 6, legTop - 2, legWidth + 4, bottomCoverHeight, 8, 8);

        // Footwear
        double shoeTop = legTop + legHeight - 8;
        Color shoeColor = (footwear != null) ? mapColor(footwear.getColor(), Color.web("#0F172A")) : skin;
        gc.setFill(shoeColor);
        gc.fillRoundRect(cx - hipHalf - 2, shoeTop, legWidth + 10, 16, 8, 8);
        gc.fillRoundRect(cx + hipHalf - legWidth - 8, shoeTop, legWidth + 10, 16, 8, 8);
        gc.strokeRoundRect(cx - hipHalf - 2, shoeTop, legWidth + 10, 16, 8, 8);
        gc.strokeRoundRect(cx + hipHalf - legWidth - 8, shoeTop, legWidth + 10, 16, 8, 8);

        // Avatar profile caption at top
        gc.setFill(Color.web("#0F172A"));
        gc.setFont(Font.font("System", FontWeight.BOLD, 12));
        gc.fillText(String.format("%s (%s | %s | %dcm)",
                avatar.getAvatarName(), avatar.getSkinTone(), avatar.getBodyType(), avatar.getHeightCm()),
                14, h - 10);
    }

    // Loads a local photo file safely when present on disk, returning null if unavailable
    public static Image loadItemImageOrNull(String imagePath) {
        if (imagePath == null || imagePath.trim().isEmpty()) {
            return null;
        }
        File file = new File(imagePath.trim());
        if (file.exists() && file.isFile()) {
            return new Image(file.toURI().toString(), 90, 90, true, true);
        }
        return null;
    }

    public static Color mapSkinTone(String tone) {
        if (tone == null) return Color.web("#E8BE9E");
        String t = tone.toLowerCase(Locale.ROOT);
        if (t.contains("fair") || t.contains("light")) return Color.web("#F7D7C4");
        if (t.contains("tan") || t.contains("olive") || t.contains("warm")) return Color.web("#C68B59");
        if (t.contains("deep") || t.contains("dark")) return Color.web("#7B4B2A");
        return Color.web("#E0AC8B");
    }

    private double mapBodyWidthFactor(String bodyType) {
        if (bodyType == null) return 1.0;
        String b = bodyType.toLowerCase(Locale.ROOT);
        if (b.contains("slim")) return 0.86;
        if (b.contains("athletic")) return 1.10;
        if (b.contains("curvy")) return 1.12;
        return 1.0;
    }

    public static Color mapColor(String colorName, Color fallback) {
        if (colorName == null) return fallback;
        String c = colorName.toLowerCase(Locale.ROOT);
        if (c.contains("white") || c.contains("ivory") || c.contains("cream")) return Color.web("#F1F5F9");
        if (c.contains("black") || c.contains("charcoal")) return Color.web("#1E293B");
        if (c.contains("navy")) return Color.web("#1E3A8A");
        if (c.contains("blue") || c.contains("denim")) return Color.web("#2563EB");
        if (c.contains("beige") || c.contains("camel") || c.contains("khaki")) return Color.web("#D2B48C");
        if (c.contains("brown") || c.contains("tortoise")) return Color.web("#78350F");
        if (c.contains("red") || c.contains("burgundy")) return Color.web("#DC2626");
        if (c.contains("green") || c.contains("olive")) return Color.web("#15803D");
        if (c.contains("silver") || c.contains("grey") || c.contains("gray")) return Color.web("#94A3B8");
        if (c.contains("pink") || c.contains("rose")) return Color.web("#EC4899");
        if (c.contains("yellow") || c.contains("gold")) return Color.web("#EAB308");
        return fallback;
    }
}
