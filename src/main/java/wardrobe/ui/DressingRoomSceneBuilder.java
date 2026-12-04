package wardrobe.ui;

import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import wardrobe.exception.IncompatibleClothingException;
import wardrobe.model.*;
import wardrobe.service.DressingRoom;
import wardrobe.service.OutfitMatchAnalyzer;
import wardrobe.validation.InputValidator;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

// Scene 2: Virtual Dressing Room where users swipe categories and preview outfits on their avatar
public class DressingRoomSceneBuilder {

    private final WardrobeFxApplication app;

    public DressingRoomSceneBuilder(WardrobeFxApplication app) {
        this.app = app;
    }

    public Scene build() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(16));
        root.setStyle("-fx-background-color: #F1F5F9;");

        DressingRoom room = app.getDressingRoom();
        UserAvatar avatar = app.getCurrentAvatar();
        UserAccount user = app.getCurrentUser();

        // Top Navigation Bar
        Label title = new Label("Virtual Dressing Room & Swipe Matcher");
        title.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        Label roleLabel = new Label(user != null ? "User: " + user.getUsername() + " [" + user.getRole() + "]" : "");
        roleLabel.setStyle("-fx-text-fill: #1E40AF; -fx-font-weight: bold;");

        Button backAuthBtn = new Button("<- Profile & Login");
        Button openCatalogBtn = new Button("Wardrobe & Outfits ->");
        AuthProfileSceneBuilder.styleSecondaryButton(backAuthBtn);
        AuthProfileSceneBuilder.stylePrimaryButton(openCatalogBtn);

        HBox navRight = new HBox(10, roleLabel, backAuthBtn, openCatalogBtn);
        navRight.setAlignment(Pos.CENTER_RIGHT);

        BorderPane header = new BorderPane();
        header.setLeft(title);
        header.setRight(navRight);
        header.setPadding(new Insets(0, 0, 12, 0));
        root.setTop(header);

        // Center: Graphical Avatar Canvas + Category Swipe Cards
        AvatarCanvasRenderer avatarCanvas = new AvatarCanvasRenderer(310, 410);
        VBox avatarContainer = new VBox(10, new Label("Live Avatar Look"), avatarCanvas);
        avatarContainer.setAlignment(Pos.TOP_CENTER);
        avatarContainer.setPadding(new Insets(14));
        avatarContainer.setStyle(AuthProfileSceneBuilder.cardStyle());

        VBox swipeColumn = new VBox(8);
        swipeColumn.setPrefWidth(400);

        // Harmony & Save Panel on the Right
        VBox rightPanel = new VBox(12);
        rightPanel.setPrefWidth(320);
        rightPanel.setPadding(new Insets(14));
        rightPanel.setStyle(AuthProfileSceneBuilder.cardStyle());

        Label harmonyTitle = new Label("Style Harmony & Compatibility");
        harmonyTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1E3A8A;");
        ProgressBar harmonyBar = new ProgressBar(0);
        harmonyBar.setMaxWidth(Double.MAX_VALUE);
        Label harmonyScoreLbl = new Label("Score: 0/100");
        harmonyScoreLbl.setStyle("-fx-font-weight: bold;");
        Label adviceLbl = new Label("");
        adviceLbl.setWrapText(true);
        Label conflictLbl = new Label("");
        conflictLbl.setWrapText(true);
        conflictLbl.setStyle("-fx-text-fill: #DC2626; -fx-font-weight: bold;");

        // Save Look Form
        Separator sep1 = new Separator();
        Label saveTitle = new Label("Save Current Combination");
        saveTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1E3A8A;");
        TextField outfitNameField = new TextField();
        outfitNameField.setPromptText("Outfit name (e.g. Weekend Casual)");
        TextField occasionField = new TextField("Everyday");
        occasionField.setPromptText("Occasion (Casual, Formal, Office...)");
        CheckBox favCheck = new CheckBox("Mark as Favorite");
        Button saveLookBtn = new Button("Save Outfit to Database");
        AuthProfileSceneBuilder.stylePrimaryButton(saveLookBtn);
        saveLookBtn.setMaxWidth(Double.MAX_VALUE);
        Label saveStatusLbl = new Label("");
        saveStatusLbl.setWrapText(true);

        // Multi-threaded Parallel Best Match Finder
        Separator sep2 = new Separator();
        Label matchTitle = new Label("Parallel Outfit Suggestions (Worker Threads)");
        matchTitle.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #1E3A8A;");
        Button analyzeBtn = new Button("Find Top Matches via Threads");
        AuthProfileSceneBuilder.styleSecondaryButton(analyzeBtn);
        analyzeBtn.setMaxWidth(Double.MAX_VALUE);
        ListView<OutfitMatchAnalyzer.RankedOutfit> matchesList = new ListView<>();
        matchesList.setPrefHeight(165);
        matchesList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(OutfitMatchAnalyzer.RankedOutfit item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    Wearable t = item.outfit().getPiece(ClothingCategory.TOP);
                    Wearable b = item.outfit().getPiece(ClothingCategory.BOTTOM);
                    setText(String.format("[%d/100] %s + %s",
                            item.harmonyScore(),
                            t != null ? t.getName() : "-",
                            b != null ? b.getName() : "-"));
                }
            }
        });

        rightPanel.getChildren().addAll(
                harmonyTitle, harmonyBar, harmonyScoreLbl, adviceLbl, conflictLbl,
                sep1, saveTitle, outfitNameField, occasionField, favCheck, saveLookBtn, saveStatusLbl,
                sep2, matchTitle, analyzeBtn, matchesList
        );

        Map<ClothingCategory, Label> cardTitleLabels = new EnumMap<>(ClothingCategory.class);
        Map<ClothingCategory, Label> cardMetaLabels = new EnumMap<>(ClothingCategory.class);
        Map<ClothingCategory, StackPane> cardPhotoPanes = new EnumMap<>(ClothingCategory.class);

        Runnable refreshVisuals = () -> {
            avatarCanvas.render(avatar);
            Outfit current = avatar.getCurrentOutfit();
            int score = room.calculateOutfitHarmony(current);
            harmonyBar.setProgress(score / 100.0);
            harmonyScoreLbl.setText("Harmony Score: " + score + " / 100");
            adviceLbl.setText(room.generateStyleAdvice(current));

            StringBuilder conflicts = new StringBuilder();
            List<Wearable> pieces = current.getPiecesList();
            for (int i = 0; i < pieces.size(); i++) {
                for (int j = i + 1; j < pieces.size(); j++) {
                    try {
                        room.arePiecesCompatible(pieces.get(i), pieces.get(j));
                    } catch (IncompatibleClothingException ex) {
                        conflicts.append("Conflict: ").append(ex.getMessage()).append("\n");
                    }
                }
            }
            conflictLbl.setText(conflicts.toString().trim());

            for (ClothingCategory cat : ClothingCategory.values()) {
                Wearable equipped = current.getPiece(cat);
                int idx = room.getCurrentIndex(cat) + 1;
                int total = room.getCategorySize(cat);
                Label titleLbl = cardTitleLabels.get(cat);
                Label metaLbl = cardMetaLabels.get(cat);
                StackPane photoPane = cardPhotoPanes.get(cat);

                if (equipped != null) {
                    titleLbl.setText(String.format("%s (%d/%d): %s", cat.name(), Math.min(idx, Math.max(total, 1)), total, equipped.getName()));
                    metaLbl.setText(String.format("%s | %s | %s | Photo: %s",
                            equipped.getColor(), equipped.getStyle(), equipped.getSeason(), equipped.getImagePath()));
                    photoPane.getChildren().clear();
                    Image realImg = AvatarCanvasRenderer.loadItemImageOrNull(equipped.getImagePath());
                    if (realImg != null) {
                        ImageView iv = new ImageView(realImg);
                        iv.setFitWidth(58);
                        iv.setFitHeight(58);
                        iv.setPreserveRatio(true);
                        photoPane.getChildren().add(iv);
                    } else {
                        Rectangle swatch = new Rectangle(54, 54, AvatarCanvasRenderer.mapColor(equipped.getColor(), Color.LIGHTGRAY));
                        swatch.setArcWidth(8);
                        swatch.setArcHeight(8);
                        swatch.setStroke(Color.web("#334155"));
                        Label tag = new Label(cat.name().substring(0, 3));
                        tag.setFont(Font.font("System", FontWeight.BOLD, 10));
                        photoPane.getChildren().addAll(swatch, tag);
                    }
                } else {
                    titleLbl.setText(cat.name() + " (0 items)");
                    metaLbl.setText("No garments registered in this category yet.");
                    photoPane.getChildren().clear();
                }
            }
        };

        for (ClothingCategory cat : ClothingCategory.values()) {
            HBox card = new HBox(10);
            card.setAlignment(Pos.CENTER_LEFT);
            card.setPadding(new Insets(8, 10, 8, 10));
            card.setStyle(AuthProfileSceneBuilder.cardStyle());

            StackPane photoBox = new StackPane();
            photoBox.setPrefSize(60, 60);
            photoBox.setMinSize(60, 60);

            Label nameLbl = new Label();
            nameLbl.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #0F172A;");
            Label metaLbl = new Label();
            metaLbl.setStyle("-fx-font-size: 11px; -fx-text-fill: #475569;");
            metaLbl.setWrapText(true);
            VBox infoBox = new VBox(3, nameLbl, metaLbl);
            HBox.setHgrow(infoBox, Priority.ALWAYS);

            Button prevBtn = new Button("<");
            Button nextBtn = new Button(">");
            AuthProfileSceneBuilder.styleSecondaryButton(prevBtn);
            AuthProfileSceneBuilder.stylePrimaryButton(nextBtn);

            prevBtn.setOnAction(e -> {
                room.swipePrevious(cat);
                refreshVisuals.run();
            });
            nextBtn.setOnAction(e -> {
                room.swipeNext(cat);
                refreshVisuals.run();
            });

            cardTitleLabels.put(cat, nameLbl);
            cardMetaLabels.put(cat, metaLbl);
            cardPhotoPanes.put(cat, photoBox);

            card.getChildren().addAll(photoBox, infoBox, prevBtn, nextBtn);
            swipeColumn.getChildren().add(card);
        }

        saveLookBtn.setOnAction(e -> {
            try {
                String name = InputValidator.validateText(outfitNameField.getText(), "Outfit Name", 2, 50);
                String occ = InputValidator.validateText(occasionField.getText(), "Occasion", 2, 30);

                Outfit outfitToSave = new Outfit(name, occ);
                outfitToSave.setFavorite(favCheck.isSelected());
                for (Wearable w : avatar.getCurrentOutfit().getPiecesList()) {
                    outfitToSave.putPiece(w);
                }

                int savedScore = app.getClient().saveOutfit(user.getId(), outfitToSave);
                saveStatusLbl.setText("Saved '" + name + "' to DB (Score: " + savedScore + "/100)!");
                saveStatusLbl.setStyle("-fx-text-fill: #15803D; -fx-font-weight: bold;");
                outfitNameField.clear();
            } catch (Exception ex) {
                saveStatusLbl.setText("Save failed: " + ex.getMessage());
                saveStatusLbl.setStyle("-fx-text-fill: #DC2626;");
            }
        });

        analyzeBtn.setOnAction(e -> {
            analyzeBtn.setDisable(true);
            Task<List<OutfitMatchAnalyzer.RankedOutfit>> task = new Task<>() {
                @Override
                protected List<OutfitMatchAnalyzer.RankedOutfit> call() throws Exception {
                    return app.getClient().findBestOutfits(user.getId());
                }
            };
            task.setOnSucceeded(ev -> {
                matchesList.getItems().setAll(task.getValue());
                analyzeBtn.setDisable(false);
            });
            task.setOnFailed(ev -> {
                saveStatusLbl.setText("Analysis error: " + task.getException().getMessage());
                analyzeBtn.setDisable(false);
            });
            Thread worker = new Thread(task, "FX-MatchAnalyzer-Worker");
            worker.setDaemon(true);
            worker.start();
        });

        matchesList.setOnMouseClicked(e -> {
            OutfitMatchAnalyzer.RankedOutfit chosen = matchesList.getSelectionModel().getSelectedItem();
            if (chosen != null) {
                for (Wearable piece : chosen.outfit().getPiecesList()) {
                    avatar.wearPiece(piece);
                }
                refreshVisuals.run();
            }
        });

        HBox body = new HBox(14, swipeColumn, avatarContainer, rightPanel);
        HBox.setHgrow(avatarContainer, Priority.ALWAYS);
        root.setCenter(body);

        backAuthBtn.setOnAction(e -> app.showAuthProfileScene());
        openCatalogBtn.setOnAction(e -> app.showCatalogAdminScene());

        refreshVisuals.run();
        return new Scene(root, 1120, 690);
    }
}
