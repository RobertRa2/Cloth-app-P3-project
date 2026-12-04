package wardrobe.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import wardrobe.config.AppConfiguration;
import wardrobe.database.WardrobeDatabase;
import wardrobe.model.*;
import wardrobe.network.WardrobeServer;
import wardrobe.network.WardrobeSocketClient;
import wardrobe.service.DressingRoom;

import java.io.IOException;
import java.util.List;

// JavaFX Desktop Application managing the 3 interactive scenes over a TCP socket session
public class WardrobeFxApplication extends Application {

    private static AppConfiguration sharedConfig = new AppConfiguration();

    private Stage primaryStage;
    private WardrobeServer embeddedServer;
    private WardrobeSocketClient client;

    private UserAccount currentUser;
    private UserAvatar currentAvatar;
    private Wardrobe currentWardrobe;
    private DressingRoom dressingRoom;

    public WardrobeFxApplication() {
    }

    public static void launchWithConfig(AppConfiguration config, String[] args) {
        if (config != null) {
            sharedConfig = config;
        }
        Application.launch(WardrobeFxApplication.class, args);
    }

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        stage.setTitle("Virtual Wardrobe & Avatar Outfit Matcher");

        try {
            connectOrStartServer();
        } catch (Exception e) {
            System.err.println("[JavaFX Startup Error] " + e.getMessage());
        }

        showAuthProfileScene();
        stage.show();
    }

    private void connectOrStartServer() throws Exception {
        String host = sharedConfig.getServerHost();
        int port = sharedConfig.getServerPort();

        WardrobeSocketClient candidate = new WardrobeSocketClient(host, port);
        try {
            candidate.connect();
            this.client = candidate;
            System.out.printf("[JavaFX Client] Connected to running WardrobeServer at %s:%d\n", host, port);
        } catch (IOException connectFailed) {
            // No standalone server detected on that port; start a local threaded WardrobeServer
            WardrobeDatabase db = new WardrobeDatabase(
                    sharedConfig.getDbUrl(), sharedConfig.getDbUser(), sharedConfig.getDbPassword());
            this.embeddedServer = new WardrobeServer(port, db);
            this.embeddedServer.startInBackground();

            this.client = new WardrobeSocketClient("localhost", embeddedServer.getActualPort());
            this.client.connect();
            System.out.printf("[JavaFX Client] Connected to local WardrobeServer on port %d\n", embeddedServer.getActualPort());
        }
    }

    public void loadSessionData(UserAccount user) throws Exception {
        this.currentUser = user;
        this.currentAvatar = client.getAvatar(user.getId());
        List<ClothingItem> items = client.getItems(user.getId());
        reloadWardrobeModel(items);
    }

    public void reloadWardrobeModel(List<ClothingItem> items) throws Exception {
        Wardrobe w = new Wardrobe(currentUser != null ? currentUser.getUsername() : "Wardrobe");
        for (ClothingItem item : items) {
            w.addItem(item);
        }
        this.currentWardrobe = w;
        if (currentAvatar == null) {
            currentAvatar = new UserAvatar(w.getOwnerName(), "Neutral", "Athletic", 175);
        }
        this.dressingRoom = new DressingRoom(currentWardrobe, currentAvatar);
    }

    public void showAuthProfileScene() {
        Scene scene = new AuthProfileSceneBuilder(this).build();
        primaryStage.setScene(scene);
    }

    public void showDressingRoomScene() {
        Scene scene = new DressingRoomSceneBuilder(this).build();
        primaryStage.setScene(scene);
    }

    public void showCatalogAdminScene() {
        Scene scene = new CatalogAdminSceneBuilder(this).build();
        primaryStage.setScene(scene);
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }

    public WardrobeSocketClient getClient() {
        return client;
    }

    public UserAccount getCurrentUser() {
        return currentUser;
    }

    public UserAvatar getCurrentAvatar() {
        return currentAvatar;
    }

    public Wardrobe getCurrentWardrobe() {
        return currentWardrobe;
    }

    public DressingRoom getDressingRoom() {
        return dressingRoom;
    }

    @Override
    public void stop() {
        if (client != null) {
            client.close();
        }
        if (embeddedServer != null) {
            embeddedServer.stop();
        }
    }
}
