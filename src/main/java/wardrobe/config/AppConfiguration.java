package wardrobe.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

// Handles application configuration from app.properties and command-line arguments
public class AppConfiguration {

    public enum AppMode {
        INTERACTIVE,      // CLI main menu
        DRESSING_ROOM,    // Direct CLI dressing room swipe interface
        INVENTORY,        // Direct CLI wardrobe inventory
        AVATAR,           // Direct CLI avatar customizer
        JAVAFX,           // Desktop JavaFX graphical interface (3 scenes)
        SERVER,           // Dedicated multi-threaded TCP Socket + JDBC Server
        SOCKET_CLI        // CLI client connecting to remote/local WardrobeServer via sockets
    }

    private AppMode mode = AppMode.INTERACTIVE;
    private String dataFilePath = "data/wardrobe_data.txt";
    private String configFilePath = "config/app.properties";
    private String defaultOwner = "Robert";
    private String defaultSkinTone = "Neutral";
    private String defaultBodyType = "Athletic";
    private int defaultHeight = 180;
    private boolean strictImageValidation = true;

    // Database (JDBC) and TCP Socket settings
    private String dbUrl = "jdbc:h2:file:./data/wardrobe_db;MODE=MySQL;AUTO_SERVER=TRUE";
    private String dbUser = "sa";
    private String dbPassword = "";
    private String serverHost = "localhost";
    private int serverPort = 9090;

    public AppConfiguration() {
    }

    // Loads configuration file and applies command-line argument overrides
    public void initialize(String[] args) {
        if (args != null) {
            for (String arg : args) {
                if (arg.startsWith("--config=")) {
                    this.configFilePath = arg.substring("--config=".length()).trim();
                }
            }
        }

        loadConfigFile(this.configFilePath);
        parseProgramArguments(args);
    }

    // Loads settings from properties file, falling back to defaults if not found
    public void loadConfigFile(String path) {
        File configFile = new File(path);
        if (!configFile.exists()) {
            System.out.printf("[Config Info] Configuration file '%s' not found. Using default built-in configuration.\n", path);
            return;
        }

        Properties props = new Properties();
        try (InputStream in = new FileInputStream(configFile)) {
            props.load(in);

            if (props.containsKey("app.mode")) {
                try {
                    this.mode = AppMode.valueOf(props.getProperty("app.mode").trim().toUpperCase());
                } catch (IllegalArgumentException e) {
                    System.err.printf("[Config Warning] Invalid mode in config: '%s'. Keeping %s.\n",
                            props.getProperty("app.mode"), this.mode);
                }
            }

            if (props.containsKey("data.file")) {
                this.dataFilePath = props.getProperty("data.file").trim();
            }
            if (props.containsKey("user.defaultOwner")) {
                this.defaultOwner = props.getProperty("user.defaultOwner").trim();
            }
            if (props.containsKey("avatar.defaultSkin")) {
                this.defaultSkinTone = props.getProperty("avatar.defaultSkin").trim();
            }
            if (props.containsKey("avatar.defaultBody")) {
                this.defaultBodyType = props.getProperty("avatar.defaultBody").trim();
            }
            if (props.containsKey("avatar.defaultHeight")) {
                try {
                    this.defaultHeight = Integer.parseInt(props.getProperty("avatar.defaultHeight").trim());
                } catch (NumberFormatException e) {
                    System.err.printf("[Config Warning] Invalid default height in config: '%s'. Keeping %d cm.\n",
                            props.getProperty("avatar.defaultHeight"), this.defaultHeight);
                }
            }
            if (props.containsKey("validation.strictImage")) {
                this.strictImageValidation = Boolean.parseBoolean(props.getProperty("validation.strictImage").trim());
            }
            if (props.containsKey("db.url")) {
                this.dbUrl = props.getProperty("db.url").trim();
            }
            if (props.containsKey("db.user")) {
                this.dbUser = props.getProperty("db.user").trim();
            }
            if (props.containsKey("db.password")) {
                this.dbPassword = props.getProperty("db.password");
            }
            if (props.containsKey("server.host")) {
                this.serverHost = props.getProperty("server.host").trim();
            }
            if (props.containsKey("server.port")) {
                try {
                    this.serverPort = Integer.parseInt(props.getProperty("server.port").trim());
                } catch (NumberFormatException e) {
                    System.err.printf("[Config Warning] Invalid server port in config: '%s'. Keeping %d.\n",
                            props.getProperty("server.port"), this.serverPort);
                }
            }

            System.out.printf("[Config Info] Successfully loaded configuration from '%s'.\n", path);

        } catch (IOException e) {
            System.err.printf("[Config Error] Could not read configuration file '%s' (%s). Continuing with defaults.\n",
                    path, e.getMessage());
        }
    }

    // Parses CLI flags so the app can launch in CLI, JavaFX UI, Server, or Socket Client mode
    public void parseProgramArguments(String[] args) {
        if (args == null || args.length == 0) return;

        for (String arg : args) {
            String clean = arg.trim();
            if (clean.equalsIgnoreCase("--dressing-room") || clean.equalsIgnoreCase("-d")) {
                this.mode = AppMode.DRESSING_ROOM;
            } else if (clean.equalsIgnoreCase("--inventory") || clean.equalsIgnoreCase("-i")) {
                this.mode = AppMode.INVENTORY;
            } else if (clean.equalsIgnoreCase("--avatar") || clean.equalsIgnoreCase("-a")) {
                this.mode = AppMode.AVATAR;
            } else if (clean.equalsIgnoreCase("--interactive")) {
                this.mode = AppMode.INTERACTIVE;
            } else if (clean.equalsIgnoreCase("--fx") || clean.equalsIgnoreCase("--gui")) {
                this.mode = AppMode.JAVAFX;
            } else if (clean.equalsIgnoreCase("--server")) {
                this.mode = AppMode.SERVER;
            } else if (clean.equalsIgnoreCase("--client")) {
                this.mode = AppMode.SOCKET_CLI;
            } else if (clean.startsWith("--mode=")) {
                String modeStr = clean.substring("--mode=".length()).trim().toUpperCase();
                try {
                    this.mode = AppMode.valueOf(modeStr);
                } catch (IllegalArgumentException e) {
                    System.err.printf("[Arg Warning] Unknown mode '%s'.\n", modeStr);
                }
            } else if (clean.startsWith("--data=")) {
                this.dataFilePath = clean.substring("--data=".length()).trim();
            } else if (clean.startsWith("--user=")) {
                this.defaultOwner = clean.substring("--user=".length()).trim();
            } else if (clean.startsWith("--db-url=")) {
                this.dbUrl = clean.substring("--db-url=".length()).trim();
            } else if (clean.startsWith("--host=")) {
                this.serverHost = clean.substring("--host=".length()).trim();
            } else if (clean.startsWith("--port=")) {
                try {
                    this.serverPort = Integer.parseInt(clean.substring("--port=".length()).trim());
                } catch (NumberFormatException e) {
                    System.err.printf("[Arg Warning] Invalid port '%s'. Keeping %d.\n", clean, this.serverPort);
                }
            } else if (clean.equalsIgnoreCase("--help") || clean.equalsIgnoreCase("-h")) {
                printHelp();
                System.exit(0);
            }
        }
    }

    public static void printHelp() {
        System.out.print("""
        ===============================================================================
          VIRTUAL WARDROBE & AVATAR OUTFIT MATCHER - COMMAND LINE OPTIONS (JAVA 21)
        ===============================================================================
          --fx / --gui          Launch the JavaFX Graphical Desktop UI (3 scenes).
          --server              Start the multi-threaded TCP Socket & JDBC Server.
          --client              Start the CLI client connected via TCP Sockets.
          --dressing-room / -d  Start directly in the CLI Virtual Dressing Room.
          --inventory / -i      Start directly showing the CLI Wardrobe Inventory.
          --avatar / -a         Start directly in the CLI Avatar Customizer.
          --interactive         Start at the CLI Main Menu (default).
          --mode=<MODE>         INTERACTIVE, DRESSING_ROOM, INVENTORY, AVATAR, JAVAFX, SERVER, SOCKET_CLI.
          --config=<FILE>       Path to properties configuration file (default: config/app.properties).
          --data=<FILE>         Path to wardrobe data file (default: data/wardrobe_data.txt).
          --db-url=<JDBC_URL>   Override JDBC connection URL (H2 or MySQL).
          --host=<HOST>         Socket server host (default: localhost).
          --port=<PORT>         Socket server port (default: 9090).
          --user=<NAME>         Override avatar/wardrobe owner name.
          --help / -h           Display this help message.
        ===============================================================================
        """);
    }

    public AppMode getMode() {
        return mode;
    }

    public String getDataFilePath() {
        return dataFilePath;
    }

    public String getConfigFilePath() {
        return configFilePath;
    }

    public String getDefaultOwner() {
        return defaultOwner;
    }

    public String getDefaultSkinTone() {
        return defaultSkinTone;
    }

    public String getDefaultBodyType() {
        return defaultBodyType;
    }

    public int getDefaultHeight() {
        return defaultHeight;
    }

    public boolean isStrictImageValidation() {
        return strictImageValidation;
    }

    public String getDbUrl() {
        return dbUrl;
    }

    public String getDbUser() {
        return dbUser;
    }

    public String getDbPassword() {
        return dbPassword;
    }

    public String getServerHost() {
        return serverHost;
    }

    public int getServerPort() {
        return serverPort;
    }
}
