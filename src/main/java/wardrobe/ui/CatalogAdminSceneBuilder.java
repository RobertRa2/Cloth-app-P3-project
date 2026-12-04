package wardrobe.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import wardrobe.database.WardrobeDatabase;
import wardrobe.model.*;
import wardrobe.validation.InputValidator;

import java.io.File;
import java.util.List;

// Scene 3: Wardrobe Inventory Management, Saved Outfits Lookbook, Stylist Review, and Admin Role Panel
public class CatalogAdminSceneBuilder {

    private final WardrobeFxApplication app;

    public CatalogAdminSceneBuilder(WardrobeFxApplication app) {
        this.app = app;
    }

    public Scene build() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(16));
        root.setStyle("-fx-background-color: #F1F5F9;");

        UserAccount user = app.getCurrentUser();

        Label title = new Label("Wardrobe Catalog, Saved Outfits & Role Access");
        title.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        Label rolePill = new Label("Signed in as: " + user.getUsername() + " [" + user.getRole() + "]");
        rolePill.setStyle("-fx-background-color: #DBEAFE; -fx-text-fill: #1E3A8A; -fx-padding: 6 12; -fx-background-radius: 14; -fx-font-weight: bold;");

        Button backProfileBtn = new Button("<- Profile");
        Button backRoomBtn = new Button("<- Dressing Room");
        AuthProfileSceneBuilder.styleSecondaryButton(backProfileBtn);
        AuthProfileSceneBuilder.stylePrimaryButton(backRoomBtn);

        HBox nav = new HBox(10, rolePill, backProfileBtn, backRoomBtn);
        nav.setAlignment(Pos.CENTER_RIGHT);

        BorderPane header = new BorderPane();
        header.setLeft(title);
        header.setRight(nav);
        header.setPadding(new Insets(0, 0, 12, 0));
        root.setTop(header);

        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        tabs.getTabs().add(buildInventoryTab());
        tabs.getTabs().add(buildOutfitsTab());
        tabs.getTabs().add(buildStylistTab());
        tabs.getTabs().add(buildAdminUsersTab());

        root.setCenter(tabs);

        backProfileBtn.setOnAction(e -> app.showAuthProfileScene());
        backRoomBtn.setOnAction(e -> app.showDressingRoomScene());

        return new Scene(root, 1120, 690);
    }

    private Tab buildInventoryTab() {
        UserAccount user = app.getCurrentUser();
        HBox container = new HBox(14);
        container.setPadding(new Insets(12));

        // Left: Table + Filter
        VBox tableBox = new VBox(10);
        HBox filterBar = new HBox(10);
        ComboBox<String> categoryFilter = new ComboBox<>();
        categoryFilter.getItems().add("ALL");
        for (ClothingCategory c : ClothingCategory.values()) {
            categoryFilter.getItems().add(c.name());
        }
        categoryFilter.setValue("ALL");
        Button refreshBtn = new Button("Refresh from DB");
        AuthProfileSceneBuilder.styleSecondaryButton(refreshBtn);
        filterBar.getChildren().addAll(new Label("Filter Category:"), categoryFilter, refreshBtn);
        filterBar.setAlignment(Pos.CENTER_LEFT);

        TableView<ClothingItem> table = new TableView<>();
        TableColumn<ClothingItem, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getId()));
        colId.setPrefWidth(75);

        TableColumn<ClothingItem, String> colName = new TableColumn<>("Name");
        colName.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        colName.setPrefWidth(190);

        TableColumn<ClothingItem, String> colCat = new TableColumn<>("Category");
        colCat.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCategory().name()));
        colCat.setPrefWidth(95);

        TableColumn<ClothingItem, String> colColor = new TableColumn<>("Color");
        colColor.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getColor()));
        colColor.setPrefWidth(80);

        TableColumn<ClothingItem, String> colStyle = new TableColumn<>("Style");
        colStyle.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStyle()));
        colStyle.setPrefWidth(85);

        TableColumn<ClothingItem, String> colSeason = new TableColumn<>("Season");
        colSeason.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getSeason()));
        colSeason.setPrefWidth(85);

        table.getColumns().setAll(List.of(colId, colName, colCat, colColor, colStyle, colSeason));
        VBox.setVgrow(table, Priority.ALWAYS);
        tableBox.getChildren().addAll(filterBar, table);
        HBox.setHgrow(tableBox, Priority.ALWAYS);

        // Right: Add / Update Item Form with Photo Picker
        VBox formBox = new VBox(8);
        formBox.setPrefWidth(340);
        formBox.setPadding(new Insets(14));
        formBox.setStyle(AuthProfileSceneBuilder.cardStyle());

        Label formTitle = new Label("Add or Update Clothing Item");
        formTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #1E3A8A;");

        TextField idField = new TextField();
        idField.setPromptText("e.g. TOP-10");
        TextField nameField = new TextField();
        nameField.setPromptText("Item name");
        ComboBox<ClothingCategory> catCombo = new ComboBox<>();
        catCombo.getItems().addAll(ClothingCategory.values());
        catCombo.setValue(ClothingCategory.TOP);
        TextField colorField = new TextField();
        colorField.setPromptText("Color (e.g. Black, Navy)");
        TextField styleField = new TextField("Casual");
        TextField seasonField = new TextField("All-Season");
        TextField photoField = new TextField();
        photoField.setPromptText("images/my_item.jpg");

        Button browsePhotoBtn = new Button("Browse Photo...");
        AuthProfileSceneBuilder.styleSecondaryButton(browsePhotoBtn);
        HBox photoRow = new HBox(6, photoField, browsePhotoBtn);
        HBox.setHgrow(photoField, Priority.ALWAYS);

        ImageView previewImg = new ImageView();
        previewImg.setFitWidth(90);
        previewImg.setFitHeight(90);
        previewImg.setPreserveRatio(true);

        Button addBtn = new Button("Insert Item to DB");
        Button updateBtn = new Button("Update Selected");
        Button deleteBtn = new Button("Delete Selected");
        AuthProfileSceneBuilder.stylePrimaryButton(addBtn);
        AuthProfileSceneBuilder.styleSecondaryButton(updateBtn);
        deleteBtn.setStyle("-fx-background-color: #FEE2E2; -fx-text-fill: #991B1B; -fx-font-weight: bold; -fx-padding: 8 10; -fx-background-radius: 6;");

        HBox actionRow = new HBox(8, addBtn, updateBtn, deleteBtn);
        Label feedback = new Label("");
        feedback.setWrapText(true);

        formBox.getChildren().addAll(
                formTitle,
                new Label("Item ID:"), idField,
                new Label("Name:"), nameField,
                new Label("Category:"), catCombo,
                new Label("Color:"), colorField,
                new Label("Style:"), styleField,
                new Label("Season:"), seasonField,
                new Label("Photo Path:"), photoRow,
                previewImg,
                actionRow, feedback
        );

        Runnable reloadItems = () -> {
            try {
                List<ClothingItem> items = app.getClient().getItems(user.getId());
                app.reloadWardrobeModel(items);
                String selectedCat = categoryFilter.getValue();
                table.getItems().setAll(items.stream()
                        .filter(i -> "ALL".equals(selectedCat) || i.getCategory().name().equals(selectedCat))
                        .toList());
            } catch (Exception ex) {
                feedback.setText("Error loading items: " + ex.getMessage());
            }
        };

        table.getSelectionModel().selectedItemProperty().addListener((obs, o, sel) -> {
            if (sel != null) {
                idField.setText(sel.getId());
                nameField.setText(sel.getName());
                catCombo.setValue(sel.getCategory());
                colorField.setText(sel.getColor());
                styleField.setText(sel.getStyle());
                seasonField.setText(sel.getSeason());
                photoField.setText(sel.getImagePath());
                Image img = AvatarCanvasRenderer.loadItemImageOrNull(sel.getImagePath());
                previewImg.setImage(img);
            }
        });

        browsePhotoBtn.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Select Clothing Item Photo");
            chooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.webp", "*.gif", "*.bmp"));
            File picked = chooser.showOpenDialog(app.getPrimaryStage());
            if (picked != null) {
                photoField.setText(picked.getAbsolutePath());
                previewImg.setImage(new Image(picked.toURI().toString(), 90, 90, true, true));
            }
        });

        addBtn.setOnAction(e -> {
            try {
                ClothingItem item = buildValidatedItem(idField, nameField, catCombo, colorField, styleField, seasonField, photoField);
                app.getClient().addItem(user.getId(), item);
                feedback.setText("Inserted '" + item.getName() + "' into database!");
                feedback.setStyle("-fx-text-fill: #15803D; -fx-font-weight: bold;");
                reloadItems.run();
            } catch (Exception ex) {
                feedback.setText("Insert error: " + ex.getMessage());
                feedback.setStyle("-fx-text-fill: #DC2626;");
            }
        });

        updateBtn.setOnAction(e -> {
            try {
                ClothingItem item = buildValidatedItem(idField, nameField, catCombo, colorField, styleField, seasonField, photoField);
                app.getClient().updateItem(user.getId(), item);
                feedback.setText("Updated '" + item.getId() + "' in database!");
                feedback.setStyle("-fx-text-fill: #15803D; -fx-font-weight: bold;");
                reloadItems.run();
            } catch (Exception ex) {
                feedback.setText("Update error: " + ex.getMessage());
                feedback.setStyle("-fx-text-fill: #DC2626;");
            }
        });

        deleteBtn.setOnAction(e -> {
            try {
                String id = InputValidator.validateItemId(idField.getText());
                app.getClient().deleteItem(user.getId(), id);
                feedback.setText("Deleted '" + id + "' from database.");
                feedback.setStyle("-fx-text-fill: #15803D;");
                reloadItems.run();
            } catch (Exception ex) {
                feedback.setText("Delete error: " + ex.getMessage());
                feedback.setStyle("-fx-text-fill: #DC2626;");
            }
        });

        categoryFilter.setOnAction(e -> reloadItems.run());
        refreshBtn.setOnAction(e -> reloadItems.run());

        reloadItems.run();
        container.getChildren().addAll(tableBox, formBox);
        return new Tab("My Wardrobe Items", container);
    }

    private Tab buildOutfitsTab() {
        UserAccount user = app.getCurrentUser();
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));

        TableView<WardrobeDatabase.OutfitRecord> table = new TableView<>();
        TableColumn<WardrobeDatabase.OutfitRecord, String> colName = new TableColumn<>("Outfit Name");
        colName.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().outfit().getName()));
        colName.setPrefWidth(180);

        TableColumn<WardrobeDatabase.OutfitRecord, String> colOcc = new TableColumn<>("Occasion");
        colOcc.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().outfit().getOccasion()));
        colOcc.setPrefWidth(110);

        TableColumn<WardrobeDatabase.OutfitRecord, String> colFav = new TableColumn<>("Favorite");
        colFav.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().outfit().isFavorite() ? "YES" : "No"));
        colFav.setPrefWidth(80);

        TableColumn<WardrobeDatabase.OutfitRecord, String> colScore = new TableColumn<>("Harmony Score");
        colScore.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().harmonyScore() + " / 100"));
        colScore.setPrefWidth(110);

        TableColumn<WardrobeDatabase.OutfitRecord, String> colPieces = new TableColumn<>("Pieces");
        colPieces.setCellValueFactory(d -> {
            String summary = d.getValue().outfit().getPiecesList().stream()
                    .map(Wearable::getName)
                    .reduce((a, b) -> a + ", " + b)
                    .orElse("");
            return new SimpleStringProperty(summary);
        });
        colPieces.setPrefWidth(460);

        table.getColumns().setAll(List.of(colName, colOcc, colFav, colScore, colPieces));
        VBox.setVgrow(table, Priority.ALWAYS);

        Button toggleFavBtn = new Button("Toggle Favorite (JDBC UPDATE)");
        Button equipBtn = new Button("Try On Selected in Dressing Room");
        Button refreshBtn = new Button("Reload Outfits");
        AuthProfileSceneBuilder.styleSecondaryButton(toggleFavBtn);
        AuthProfileSceneBuilder.stylePrimaryButton(equipBtn);
        AuthProfileSceneBuilder.styleSecondaryButton(refreshBtn);
        Label status = new Label("");

        Runnable reload = () -> {
            try {
                table.getItems().setAll(app.getClient().getOutfits(user.getId()));
            } catch (Exception ex) {
                status.setText("Error loading outfits: " + ex.getMessage());
            }
        };

        toggleFavBtn.setOnAction(e -> {
            WardrobeDatabase.OutfitRecord sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) return;
            try {
                boolean next = !sel.outfit().isFavorite();
                app.getClient().toggleFavorite(user.getId(), sel.outfit().getName(), next);
                status.setText("Updated favorite status in DB.");
                reload.run();
            } catch (Exception ex) {
                status.setText("Update failed: " + ex.getMessage());
            }
        });

        equipBtn.setOnAction(e -> {
            WardrobeDatabase.OutfitRecord sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) return;
            for (Wearable w : sel.outfit().getPiecesList()) {
                app.getCurrentAvatar().wearPiece(w);
            }
            app.showDressingRoomScene();
        });

        refreshBtn.setOnAction(e -> reload.run());
        reload.run();

        HBox bar = new HBox(10, toggleFavBtn, equipBtn, refreshBtn, status);
        bar.setAlignment(Pos.CENTER_LEFT);
        box.getChildren().addAll(bar, table);
        return new Tab("Saved Outfits", box);
    }

    private Tab buildStylistTab() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));

        Button queryAllBtn = new Button("Query All Users' Wardrobes (STYLIST / ADMIN)");
        AuthProfileSceneBuilder.stylePrimaryButton(queryAllBtn);
        Label status = new Label("Access check: requires STYLIST or ADMIN role.");

        TableView<WardrobeDatabase.ClothingItemRecord> table = new TableView<>();
        TableColumn<WardrobeDatabase.ClothingItemRecord, String> colOwner = new TableColumn<>("Owner");
        colOwner.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().ownerUsername()));
        colOwner.setPrefWidth(120);

        TableColumn<WardrobeDatabase.ClothingItemRecord, String> colItem = new TableColumn<>("Clothing Item");
        colItem.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().item().getName()));
        colItem.setPrefWidth(250);

        TableColumn<WardrobeDatabase.ClothingItemRecord, String> colCat = new TableColumn<>("Category");
        colCat.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().item().getCategory().name()));
        colCat.setPrefWidth(110);

        TableColumn<WardrobeDatabase.ClothingItemRecord, String> colStyle = new TableColumn<>("Style / Season");
        colStyle.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().item().getStyle() + " / " + d.getValue().item().getSeason()));
        colStyle.setPrefWidth(180);

        table.getColumns().setAll(List.of(colOwner, colItem, colCat, colStyle));
        VBox.setVgrow(table, Priority.ALWAYS);

        Runnable loadAll = () -> {
            try {
                List<WardrobeDatabase.ClothingItemRecord> all = app.getClient().getAllItems();
                table.getItems().setAll(all);
                status.setText("Loaded " + all.size() + " garments across all users.");
                status.setStyle("-fx-text-fill: #15803D; -fx-font-weight: bold;");
            } catch (Exception ex) {
                table.getItems().clear();
                status.setText(ex.getMessage());
                status.setStyle("-fx-text-fill: #DC2626; -fx-font-weight: bold;");
            }
        };

        queryAllBtn.setOnAction(e -> loadAll.run());
        if (app.getCurrentUser().getRole().canInspectAllWardrobes()) {
            loadAll.run();
        }

        box.getChildren().addAll(new HBox(12, queryAllBtn, status), table);
        return new Tab("Stylist All-Wardrobes View", box);
    }

    private Tab buildAdminUsersTab() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));

        Button loadUsersBtn = new Button("Load All User Accounts (ADMIN Only)");
        AuthProfileSceneBuilder.stylePrimaryButton(loadUsersBtn);
        ComboBox<UserRole> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll(UserRole.values());
        roleCombo.setValue(UserRole.CUSTOMER);
        Button applyRoleBtn = new Button("Update Selected User Role (JDBC UPDATE)");
        AuthProfileSceneBuilder.styleSecondaryButton(applyRoleBtn);
        Label status = new Label("Access check: requires ADMIN role.");

        TableView<UserAccount> table = new TableView<>();
        TableColumn<UserAccount, String> colId = new TableColumn<>("User ID");
        colId.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getId())));
        colId.setPrefWidth(70);

        TableColumn<UserAccount, String> colUser = new TableColumn<>("Username");
        colUser.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getUsername()));
        colUser.setPrefWidth(140);

        TableColumn<UserAccount, String> colRole = new TableColumn<>("Role");
        colRole.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRole().name()));
        colRole.setPrefWidth(110);

        TableColumn<UserAccount, String> colEmail = new TableColumn<>("Email");
        colEmail.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEmail()));
        colEmail.setPrefWidth(220);

        table.getColumns().setAll(List.of(colId, colUser, colRole, colEmail));
        VBox.setVgrow(table, Priority.ALWAYS);

        Runnable loadUsers = () -> {
            try {
                List<UserAccount> users = app.getClient().getUsers();
                table.getItems().setAll(users);
                status.setText("Loaded " + users.size() + " user accounts.");
                status.setStyle("-fx-text-fill: #15803D; -fx-font-weight: bold;");
            } catch (Exception ex) {
                table.getItems().clear();
                status.setText(ex.getMessage());
                status.setStyle("-fx-text-fill: #DC2626; -fx-font-weight: bold;");
            }
        };

        loadUsersBtn.setOnAction(e -> loadUsers.run());
        applyRoleBtn.setOnAction(e -> {
            UserAccount sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) return;
            try {
                app.getClient().updateUserRole(sel.getId(), roleCombo.getValue());
                status.setText("Updated role for '" + sel.getUsername() + "' to " + roleCombo.getValue());
                status.setStyle("-fx-text-fill: #15803D; -fx-font-weight: bold;");
                loadUsers.run();
            } catch (Exception ex) {
                status.setText(ex.getMessage());
                status.setStyle("-fx-text-fill: #DC2626; -fx-font-weight: bold;");
            }
        });

        if (app.getCurrentUser().getRole().canManageUsers()) {
            loadUsers.run();
        }

        HBox controls = new HBox(10, loadUsersBtn, new Label("New Role:"), roleCombo, applyRoleBtn);
        controls.setAlignment(Pos.CENTER_LEFT);
        box.getChildren().addAll(controls, status, table);
        return new Tab("Admin User & Roles", box);
    }

    private ClothingItem buildValidatedItem(TextField idField, TextField nameField, ComboBox<ClothingCategory> catCombo,
                                            TextField colorField, TextField styleField, TextField seasonField,
                                            TextField photoField) {
        String id = InputValidator.validateItemId(idField.getText());
        String name = InputValidator.validateText(nameField.getText(), "Item Name", 2, 60);
        ClothingCategory cat = catCombo.getValue();
        String color = InputValidator.validateText(colorField.getText(), "Color", 2, 30);
        String style = InputValidator.validateText(styleField.getText(), "Style", 2, 30);
        String season = InputValidator.validateText(seasonField.getText(), "Season", 2, 30);
        String photo = InputValidator.validateImagePath(photoField.getText());
        return new ClothingItem(id, name, cat, color, style, season, photo);
    }
}
