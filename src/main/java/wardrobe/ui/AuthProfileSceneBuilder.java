package wardrobe.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import wardrobe.model.UserAccount;
import wardrobe.model.UserAvatar;
import wardrobe.network.WardrobeSocketClient;
import wardrobe.validation.InputValidator;

// Scene 1: Account authentication, registration, and live Avatar customization studio
public class AuthProfileSceneBuilder {

    private final WardrobeFxApplication app;

    public AuthProfileSceneBuilder(WardrobeFxApplication app) {
        this.app = app;
    }

    public Scene build() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(18));
        root.setStyle("-fx-background-color: #F1F5F9;");

        // Top Banner
        Label title = new Label("Virtual Wardrobe & Avatar Outfit Matcher");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        Label subtitle = new Label("Scene 1: Account Access & Avatar Studio  |  Connected via TCP Socket + JDBC");
        subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #475569;");

        Label sessionLabel = new Label("Not signed in yet");
        sessionLabel.setStyle("-fx-background-color: #E2E8F0; -fx-padding: 6 12; -fx-background-radius: 14; -fx-font-weight: bold;");

        Button goDressingBtn = new Button("Go to Dressing Room ->");
        Button goCatalogBtn = new Button("Open Wardrobe & Roles ->");
        stylePrimaryButton(goDressingBtn);
        styleSecondaryButton(goCatalogBtn);

        HBox navButtons = new HBox(10, sessionLabel, goDressingBtn, goCatalogBtn);
        navButtons.setAlignment(Pos.CENTER_RIGHT);

        BorderPane header = new BorderPane();
        header.setLeft(new VBox(3, title, subtitle));
        header.setRight(navButtons);
        header.setPadding(new Insets(0, 0, 14, 0));
        root.setTop(header);

        // Left Column: Login & Registration Card
        VBox authCard = new VBox(12);
        authCard.setPadding(new Insets(18));
        authCard.setPrefWidth(380);
        authCard.setStyle(cardStyle());

        Label authHeader = new Label("1. Sign In or Create Account");
        authHeader.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1E3A8A;");

        TabPane authTabs = new TabPane();
        authTabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        // Login Tab
        GridPane loginGrid = new GridPane();
        loginGrid.setHgap(10);
        loginGrid.setVgap(10);
        loginGrid.setPadding(new Insets(12, 4, 4, 4));

        TextField loginUser = new TextField();
        loginUser.setPromptText("e.g. robert, stylist, admin");
        PasswordField loginPass = new PasswordField();
        loginPass.setPromptText("Password");
        Button loginBtn = new Button("Sign In via Socket");
        stylePrimaryButton(loginBtn);
        loginBtn.setMaxWidth(Double.MAX_VALUE);

        Label roleHint = new Label(
                "Seeded roles in database:\n" +
                "• CUSTOMER: robert / pass123 (own wardrobe)\n" +
                "• STYLIST: stylist / style123 (inspect all closets)\n" +
                "• ADMIN: admin / admin123 (manage users & roles)");
        roleHint.setStyle("-fx-font-size: 11px; -fx-text-fill: #475569; -fx-background-color: #F8FAFC; -fx-padding: 8; -fx-background-radius: 6;");

        loginGrid.add(new Label("Username:"), 0, 0);
        loginGrid.add(loginUser, 1, 0);
        loginGrid.add(new Label("Password:"), 0, 1);
        loginGrid.add(loginPass, 1, 1);
        loginGrid.add(loginBtn, 0, 2, 2, 1);
        loginGrid.add(roleHint, 0, 3, 2, 1);
        ColumnConstraints c1 = new ColumnConstraints(90);
        ColumnConstraints c2 = new ColumnConstraints(230);
        loginGrid.getColumnConstraints().addAll(c1, c2);

        // Register Tab
        GridPane regGrid = new GridPane();
        regGrid.setHgap(10);
        regGrid.setVgap(10);
        regGrid.setPadding(new Insets(12, 4, 4, 4));

        TextField regUser = new TextField();
        regUser.setPromptText("3-24 characters");
        TextField regEmail = new TextField();
        regEmail.setPromptText("user@example.com");
        PasswordField regPass = new PasswordField();
        regPass.setPromptText("Min 4 characters");
        Button regBtn = new Button("Register New Account (CUSTOMER)");
        stylePrimaryButton(regBtn);
        regBtn.setMaxWidth(Double.MAX_VALUE);

        regGrid.add(new Label("Username:"), 0, 0);
        regGrid.add(regUser, 1, 0);
        regGrid.add(new Label("Email:"), 0, 1);
        regGrid.add(regEmail, 1, 1);
        regGrid.add(new Label("Password:"), 0, 2);
        regGrid.add(regPass, 1, 2);
        regGrid.add(regBtn, 0, 3, 2, 1);
        regGrid.getColumnConstraints().addAll(new ColumnConstraints(90), new ColumnConstraints(230));

        authTabs.getTabs().addAll(new Tab("Login", loginGrid), new Tab("Register", regGrid));

        Label statusMsg = new Label("Enter credentials to load your personal wardrobe & avatar.");
        statusMsg.setWrapText(true);
        statusMsg.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");

        authCard.getChildren().addAll(authHeader, authTabs, statusMsg);

        // Right Column: Avatar Personalizer Card
        VBox avatarCard = new VBox(12);
        avatarCard.setPadding(new Insets(18));
        avatarCard.setStyle(cardStyle());

        Label avatarHeader = new Label("2. Customize Your Personal Avatar");
        avatarHeader.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1E3A8A;");

        HBox avatarLayout = new HBox(20);
        GridPane formGrid = new GridPane();
        formGrid.setHgap(10);
        formGrid.setVgap(12);

        TextField avatarNameField = new TextField();
        avatarNameField.setPromptText("Avatar display name");

        ComboBox<String> skinCombo = new ComboBox<>();
        skinCombo.getItems().addAll("Fair", "Neutral", "Tan", "Deep");
        skinCombo.setValue("Neutral");

        ComboBox<String> bodyCombo = new ComboBox<>();
        bodyCombo.getItems().addAll("Slim", "Average", "Athletic", "Curvy");
        bodyCombo.setValue("Athletic");

        Slider heightSlider = new Slider(100, 230, 180);
        heightSlider.setShowTickLabels(true);
        heightSlider.setShowTickMarks(true);
        heightSlider.setMajorTickUnit(30);
        Label heightValueLabel = new Label("180 cm");
        heightSlider.valueProperty().addListener((obs, o, n) ->
                heightValueLabel.setText(n.intValue() + " cm"));

        Button saveAvatarBtn = new Button("Save Avatar Profile to Database");
        stylePrimaryButton(saveAvatarBtn);

        formGrid.add(new Label("Avatar Name:"), 0, 0);
        formGrid.add(avatarNameField, 1, 0);
        formGrid.add(new Label("Skin Tone:"), 0, 1);
        formGrid.add(skinCombo, 1, 1);
        formGrid.add(new Label("Body Build:"), 0, 2);
        formGrid.add(bodyCombo, 1, 2);
        formGrid.add(new Label("Height (cm):"), 0, 3);
        formGrid.add(new VBox(4, heightSlider, heightValueLabel), 1, 3);
        formGrid.add(saveAvatarBtn, 0, 4, 2, 1);

        AvatarCanvasRenderer previewCanvas = new AvatarCanvasRenderer(260, 340);
        avatarLayout.getChildren().addAll(formGrid, previewCanvas);
        avatarCard.getChildren().addAll(avatarHeader, avatarLayout);

        HBox centerBox = new HBox(18, authCard, avatarCard);
        HBox.setHgrow(avatarCard, Priority.ALWAYS);
        root.setCenter(centerBox);

        Runnable refreshSessionUI = () -> {
            UserAccount user = app.getCurrentUser();
            UserAvatar av = app.getCurrentAvatar();
            if (user == null) {
                sessionLabel.setText("Not signed in");
                goDressingBtn.setDisable(true);
                goCatalogBtn.setDisable(true);
                saveAvatarBtn.setDisable(true);
                previewCanvas.render(null);
            } else {
                sessionLabel.setText(user.getUsername() + " (" + user.getRole().name() + ")");
                sessionLabel.setStyle("-fx-background-color: #DBEAFE; -fx-text-fill: #1E3A8A; -fx-padding: 6 12; -fx-background-radius: 14; -fx-font-weight: bold;");
                goDressingBtn.setDisable(false);
                goCatalogBtn.setDisable(false);
                saveAvatarBtn.setDisable(false);
                if (av != null) {
                    avatarNameField.setText(av.getAvatarName());
                    skinCombo.setValue(av.getSkinTone());
                    bodyCombo.setValue(av.getBodyType());
                    heightSlider.setValue(av.getHeightCm());
                    previewCanvas.render(av);
                }
            }
        };

        // Live preview updates as user changes traits
        Runnable updateLivePreview = () -> {
            UserAvatar av = app.getCurrentAvatar();
            if (av != null) {
                try {
                    String nm = avatarNameField.getText().trim().isEmpty() ? av.getAvatarName() : avatarNameField.getText().trim();
                    UserAvatar preview = new UserAvatar(nm, skinCombo.getValue(), bodyCombo.getValue(), (int) heightSlider.getValue());
                    preview.setCurrentOutfit(av.getCurrentOutfit());
                    previewCanvas.render(preview);
                } catch (IllegalArgumentException ignored) {
                }
            }
        };
        skinCombo.setOnAction(e -> updateLivePreview.run());
        bodyCombo.setOnAction(e -> updateLivePreview.run());
        heightSlider.valueProperty().addListener((o, oldV, newV) -> updateLivePreview.run());

        loginBtn.setOnAction(e -> {
            try {
                String u = InputValidator.validateUsername(loginUser.getText());
                String p = InputValidator.validatePassword(loginPass.getText());
                WardrobeSocketClient client = app.getClient();
                UserAccount logged = client.login(u, p);
                app.loadSessionData(logged);
                statusMsg.setText("Signed in as " + logged.getUsername() + " [" + logged.getRole() + "]. Data loaded from JDBC!");
                statusMsg.setStyle("-fx-text-fill: #15803D; -fx-font-weight: bold;");
                refreshSessionUI.run();
            } catch (Exception ex) {
                statusMsg.setText("Login failed: " + ex.getMessage());
                statusMsg.setStyle("-fx-text-fill: #DC2626;");
            }
        });

        regBtn.setOnAction(e -> {
            try {
                String u = InputValidator.validateUsername(regUser.getText());
                String em = InputValidator.validateEmail(regEmail.getText());
                String p = InputValidator.validatePassword(regPass.getText());
                UserAccount registered = app.getClient().register(u, p, em);
                app.loadSessionData(registered);
                statusMsg.setText("Registered account '" + registered.getUsername() + "' as CUSTOMER!");
                statusMsg.setStyle("-fx-text-fill: #15803D; -fx-font-weight: bold;");
                refreshSessionUI.run();
            } catch (Exception ex) {
                statusMsg.setText("Registration failed: " + ex.getMessage());
                statusMsg.setStyle("-fx-text-fill: #DC2626;");
            }
        });

        saveAvatarBtn.setOnAction(e -> {
            if (app.getCurrentUser() == null || app.getCurrentAvatar() == null) return;
            try {
                String name = InputValidator.validateText(avatarNameField.getText(), "Avatar Name", 2, 40);
                String skin = InputValidator.validateText(skinCombo.getValue(), "Skin Tone", 2, 25);
                String body = InputValidator.validateText(bodyCombo.getValue(), "Body Type", 2, 25);
                int hCm = InputValidator.validateHeight(String.valueOf((int) heightSlider.getValue()));

                UserAvatar av = app.getCurrentAvatar();
                av.setAvatarName(name);
                av.setSkinTone(skin);
                av.setBodyType(body);
                av.setHeightCm(hCm);

                app.getClient().updateAvatar(app.getCurrentUser().getId(), av);
                previewCanvas.render(av);
                statusMsg.setText("Avatar saved to database via JDBC!");
                statusMsg.setStyle("-fx-text-fill: #15803D; -fx-font-weight: bold;");
            } catch (Exception ex) {
                statusMsg.setText("Could not save avatar: " + ex.getMessage());
                statusMsg.setStyle("-fx-text-fill: #DC2626;");
            }
        });

        goDressingBtn.setOnAction(e -> app.showDressingRoomScene());
        goCatalogBtn.setOnAction(e -> app.showCatalogAdminScene());

        refreshSessionUI.run();
        return new Scene(root, 1080, 680);
    }

    static String cardStyle() {
        return "-fx-background-color: #FFFFFF; -fx-border-color: #CBD5E1; -fx-border-radius: 10; -fx-background-radius: 10;";
    }

    static void stylePrimaryButton(Button btn) {
        btn.setStyle("-fx-background-color: #1E40AF; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 14; -fx-background-radius: 6; -fx-cursor: hand;");
    }

    static void styleSecondaryButton(Button btn) {
        btn.setStyle("-fx-background-color: #E2E8F0; -fx-text-fill: #0F172A; -fx-font-weight: bold; -fx-padding: 8 14; -fx-background-radius: 6; -fx-cursor: hand;");
    }
}
