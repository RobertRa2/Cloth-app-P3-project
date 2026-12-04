package wardrobe.network;

import wardrobe.database.WardrobeDatabase;
import wardrobe.exception.DuplicateClothingItemException;
import wardrobe.exception.InvalidOutfitException;
import wardrobe.exception.UnauthorizedAccessException;
import wardrobe.model.*;
import wardrobe.service.DressingRoom;
import wardrobe.service.OutfitMatchAnalyzer;
import wardrobe.validation.InputValidator;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

// Multi-threaded TCP Socket Server backed by JDBC persistence.
// Each connected client runs inside a worker thread from the server pool.
public class WardrobeServer {

    private final int port;
    private final WardrobeDatabase database;
    private final ExecutorService clientPool;
    private final OutfitMatchAnalyzer matchAnalyzer;
    private final AtomicInteger activeClients = new AtomicInteger(0);

    private volatile boolean running = false;
    private ServerSocket serverSocket;
    private Thread acceptThread;

    public WardrobeServer(int port, WardrobeDatabase database) {
        if (port < 0 || port > 65535) {
            throw new IllegalArgumentException("Port must be between 0 and 65535.");
        }
        if (database == null) {
            throw new IllegalArgumentException("WardrobeDatabase cannot be null.");
        }
        this.port = port;
        this.database = database;
        this.clientPool = Executors.newCachedThreadPool();
        this.matchAnalyzer = new OutfitMatchAnalyzer();
    }

    // Starts the socket listener in the current thread (blocking accept loop)
    public void start() throws IOException, SQLException {
        database.initSchema();
        database.seedInitialDataIfEmpty();

        serverSocket = new ServerSocket(port);
        running = true;
        System.out.printf("[Server] WardrobeServer listening on port %d (DB: %s)\n",
                getActualPort(), database.getJdbcUrl());

        while (running) {
            try {
                Socket clientSocket = serverSocket.accept();
                clientPool.submit(() -> handleClient(clientSocket));
            } catch (SocketException e) {
                if (running) {
                    System.err.printf("[Server Error] Socket accept failed: %s\n", e.getMessage());
                }
            }
        }
    }

    // Starts the socket listener on a dedicated background daemon thread
    public void startInBackground() throws IOException, SQLException {
        database.initSchema();
        database.seedInitialDataIfEmpty();

        serverSocket = new ServerSocket(port);
        running = true;
        acceptThread = new Thread(() -> {
            while (running) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    clientPool.submit(() -> handleClient(clientSocket));
                } catch (SocketException ignored) {
                    // Normal shutdown when serverSocket.close() is called
                } catch (IOException e) {
                    if (running) {
                        System.err.printf("[Server Error] Accept loop error: %s\n", e.getMessage());
                    }
                }
            }
        }, "WardrobeServer-Accept");
        acceptThread.setDaemon(true);
        acceptThread.start();
        System.out.printf("[Server] Background server listening on port %d\n", getActualPort());
    }

    public void stop() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException ignored) {
        }
        clientPool.shutdownNow();
    }

    public boolean isRunning() {
        return running;
    }

    public int getActualPort() {
        return (serverSocket != null) ? serverSocket.getLocalPort() : port;
    }

    public int getActiveClientCount() {
        return activeClients.get();
    }

    private void handleClient(Socket socket) {
        int count = activeClients.incrementAndGet();
        String clientLabel = socket.getRemoteSocketAddress() + " (" + Thread.currentThread().getName() + ")";
        System.out.printf("[Server] Client connected: %s | Active clients: %d\n", clientLabel, count);

        UserAccount sessionUser = null;

        try (Socket s = socket;
             ObjectOutputStream out = new ObjectOutputStream(s.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(s.getInputStream())) {

            out.flush();

            while (running) {
                Object obj = in.readObject();
                if (!(obj instanceof SocketRequest request)) {
                    out.writeObject(SocketResponse.error("IllegalArgumentException", "Invalid request packet."));
                    out.flush();
                    continue;
                }

                SocketResponse response;
                try {
                    if (request.getCommand() == SocketRequest.Command.LOGIN) {
                        Optional<UserAccount> logged = handleLogin(request);
                        if (logged.isPresent()) {
                            sessionUser = logged.get();
                            response = SocketResponse.ok("Login successful.", sessionUser);
                        } else {
                            response = SocketResponse.error("SecurityException", "Invalid username or password.");
                        }
                    } else if (request.getCommand() == SocketRequest.Command.REGISTER) {
                        UserAccount registered = handleRegister(request);
                        sessionUser = registered;
                        response = SocketResponse.ok("Account registered.", registered);
                    } else {
                        response = dispatchCommand(request, sessionUser);
                    }
                } catch (UnauthorizedAccessException e) {
                    response = SocketResponse.error("UnauthorizedAccessException", e.getMessage());
                } catch (DuplicateClothingItemException e) {
                    response = SocketResponse.error("DuplicateClothingItemException", e.getMessage());
                } catch (InvalidOutfitException e) {
                    response = SocketResponse.error("InvalidOutfitException", e.getMessage());
                } catch (IllegalArgumentException e) {
                    response = SocketResponse.error("IllegalArgumentException", e.getMessage());
                } catch (Exception e) {
                    response = SocketResponse.error("ServerException", e.getMessage());
                }

                out.reset();
                out.writeObject(response);
                out.flush();
            }
        } catch (EOFException | SocketException ignored) {
            // Client closed connection cleanly
        } catch (IOException | ClassNotFoundException e) {
            System.err.printf("[Server] Connection error for %s: %s\n", clientLabel, e.getMessage());
        } finally {
            int remaining = activeClients.decrementAndGet();
            System.out.printf("[Server] Client disconnected: %s | Active clients: %d\n", clientLabel, remaining);
        }
    }

    private Optional<UserAccount> handleLogin(SocketRequest req) throws SQLException {
        String username = InputValidator.validateUsername(req.getString("username"));
        String password = InputValidator.validatePassword(req.getString("password"));
        return database.authenticate(username, password);
    }

    private UserAccount handleRegister(SocketRequest req) throws SQLException {
        String username = InputValidator.validateUsername(req.getString("username"));
        String password = InputValidator.validatePassword(req.getString("password"));
        String email = InputValidator.validateEmail(req.getString("email"));
        // Self-registration always creates a standard CUSTOMER role
        return database.registerUser(username, password, email, UserRole.CUSTOMER);
    }

    private SocketResponse dispatchCommand(SocketRequest req, UserAccount sessionUser)
            throws Exception {
        switch (req.getCommand()) {
            case PING -> {
                return SocketResponse.ok("PONG", "WardrobeServer ready (active clients: " + activeClients.get() + ")");
            }
            case GET_AVATAR -> {
                long targetId = req.getLong("targetUserId", sessionUser != null ? sessionUser.getId() : -1);
                UserAvatar avatar = database.findAvatarForUser(sessionUser, targetId);
                return SocketResponse.ok("Avatar loaded.", avatar);
            }
            case UPDATE_AVATAR -> {
                long targetId = req.getLong("targetUserId", sessionUser != null ? sessionUser.getId() : -1);
                UserAvatar avatar = (UserAvatar) req.get("avatar");
                database.upsertAvatar(sessionUser, targetId, avatar);
                return SocketResponse.ok("Avatar updated in database.", avatar);
            }
            case GET_ITEMS -> {
                long targetId = req.getLong("targetUserId", sessionUser != null ? sessionUser.getId() : -1);
                ArrayList<ClothingItem> items = new ArrayList<>(database.findItemsForUser(sessionUser, targetId));
                return SocketResponse.ok("Clothing items loaded.", items);
            }
            case GET_ALL_ITEMS -> {
                ArrayList<WardrobeDatabase.ClothingItemRecord> all = new ArrayList<>(database.findAllItems(sessionUser));
                return SocketResponse.ok("All wardrobe items loaded.", all);
            }
            case ADD_ITEM -> {
                long targetId = req.getLong("targetUserId", sessionUser != null ? sessionUser.getId() : -1);
                ClothingItem item = (ClothingItem) req.get("item");
                database.insertClothingItem(sessionUser, targetId, item);
                return SocketResponse.ok("Clothing item added to database.", item);
            }
            case UPDATE_ITEM -> {
                long targetId = req.getLong("targetUserId", sessionUser != null ? sessionUser.getId() : -1);
                ClothingItem item = (ClothingItem) req.get("item");
                database.updateClothingItem(sessionUser, targetId, item);
                return SocketResponse.ok("Clothing item updated in database.", item);
            }
            case DELETE_ITEM -> {
                long targetId = req.getLong("targetUserId", sessionUser != null ? sessionUser.getId() : -1);
                String itemId = InputValidator.validateItemId(req.getString("itemId"));
                database.deleteClothingItem(sessionUser, targetId, itemId);
                return SocketResponse.ok("Clothing item deleted.", itemId);
            }
            case GET_OUTFITS -> {
                long targetId = req.getLong("targetUserId", sessionUser != null ? sessionUser.getId() : -1);
                ArrayList<WardrobeDatabase.OutfitRecord> outfits = new ArrayList<>(database.findOutfitsForUser(sessionUser, targetId));
                return SocketResponse.ok("Outfits loaded.", outfits);
            }
            case GET_ALL_OUTFITS -> {
                ArrayList<WardrobeDatabase.OutfitRecord> all = new ArrayList<>(database.findAllOutfits(sessionUser));
                return SocketResponse.ok("All outfits loaded.", all);
            }
            case SAVE_OUTFIT -> {
                long targetId = req.getLong("targetUserId", sessionUser != null ? sessionUser.getId() : -1);
                Outfit outfit = (Outfit) req.get("outfit");
                List<ClothingItem> userItems = database.findItemsForUser(sessionUser, targetId);
                Wardrobe w = new Wardrobe(sessionUser != null ? sessionUser.getUsername() : "User");
                for (ClothingItem ci : userItems) {
                    w.addItem(ci);
                }
                UserAvatar avatar = database.findAvatarForUser(sessionUser, targetId);
                DressingRoom coordinator = new DressingRoom(w, avatar);
                int score = coordinator.calculateOutfitHarmony(outfit);
                database.saveOutfit(sessionUser, targetId, outfit, score);
                return SocketResponse.ok("Outfit saved to database (Harmony Score: " + score + "/100).", score);
            }
            case TOGGLE_FAVORITE -> {
                long targetId = req.getLong("targetUserId", sessionUser != null ? sessionUser.getId() : -1);
                String outfitName = InputValidator.validateText(req.getString("outfitName"), "Outfit Name", 2, 50);
                boolean favorite = Boolean.TRUE.equals(req.get("favorite"));
                database.updateOutfitFavorite(sessionUser, targetId, outfitName, favorite);
                return SocketResponse.ok("Outfit favorite status updated.", favorite);
            }
            case GET_USERS -> {
                ArrayList<UserAccount> users = new ArrayList<>(database.findAllUsers(sessionUser));
                return SocketResponse.ok("Users loaded.", users);
            }
            case UPDATE_USER_ROLE -> {
                long targetId = req.getLong("targetUserId", -1);
                UserRole newRole = InputValidator.validateRole(req.getString("role"));
                database.updateUserRole(sessionUser, targetId, newRole);
                return SocketResponse.ok("User role updated to " + newRole.name() + ".", newRole);
            }
            case FIND_BEST_OUTFITS -> {
                long targetId = req.getLong("targetUserId", sessionUser != null ? sessionUser.getId() : -1);
                List<ClothingItem> items = database.findItemsForUser(sessionUser, targetId);
                Wardrobe w = new Wardrobe(sessionUser != null ? sessionUser.getUsername() : "User");
                for (ClothingItem ci : items) {
                    w.addItem(ci);
                }
                UserAvatar avatar = database.findAvatarForUser(sessionUser, targetId);
                ArrayList<OutfitMatchAnalyzer.RankedOutfit> matches =
                        new ArrayList<>(matchAnalyzer.findBestCombinations(w, avatar, 5));
                return SocketResponse.ok("Parallel outfit analysis finished.", matches);
            }
            default -> {
                return SocketResponse.error("IllegalArgumentException", "Unsupported command: " + req.getCommand());
            }
        }
    }
}
