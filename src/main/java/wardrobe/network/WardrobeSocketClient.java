package wardrobe.network;

import wardrobe.database.WardrobeDatabase;
import wardrobe.exception.DuplicateClothingItemException;
import wardrobe.exception.InvalidOutfitException;
import wardrobe.exception.UnauthorizedAccessException;
import wardrobe.model.*;
import wardrobe.service.OutfitMatchAnalyzer;

import java.io.*;
import java.net.Socket;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// TCP Socket Client connecting the JavaFX desktop interface or CLI to WardrobeServer
public class WardrobeSocketClient implements AutoCloseable {

    private final String host;
    private final int port;
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    public WardrobeSocketClient(String host, int port) {
        if (host == null || host.trim().isEmpty()) {
            throw new IllegalArgumentException("Server host cannot be empty.");
        }
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("Server port must be between 1 and 65535.");
        }
        this.host = host.trim();
        this.port = port;
    }

    public synchronized void connect() throws IOException {
        if (isConnected()) {
            return;
        }
        this.socket = new Socket(host, port);
        // Output stream must be constructed and flushed before InputStream to avoid handshake deadlock
        this.out = new ObjectOutputStream(socket.getOutputStream());
        this.out.flush();
        this.in = new ObjectInputStream(socket.getInputStream());
    }

    public boolean isConnected() {
        return socket != null && socket.isConnected() && !socket.isClosed();
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    public synchronized SocketResponse send(SocketRequest request)
            throws IOException, UnauthorizedAccessException, DuplicateClothingItemException, InvalidOutfitException {
        if (!isConnected()) {
            connect();
        }
        try {
            out.reset();
            out.writeObject(request);
            out.flush();

            Object reply = in.readObject();
            if (!(reply instanceof SocketResponse response)) {
                throw new IOException("Unexpected response object from server.");
            }
            if (!response.isSuccess()) {
                switch (response.getErrorType()) {
                    case "UnauthorizedAccessException" ->
                            throw new UnauthorizedAccessException("currentUser", "Required Role", response.getMessage());
                    case "DuplicateClothingItemException" ->
                            throw new DuplicateClothingItemException("ID", response.getMessage());
                    case "InvalidOutfitException" ->
                            throw new InvalidOutfitException("Outfit", response.getMessage());
                    case "IllegalArgumentException", "SecurityException" ->
                            throw new IllegalArgumentException(response.getMessage());
                    default -> throw new IOException(response.getMessage());
                }
            }
            return response;
        } catch (ClassNotFoundException e) {
            throw new IOException("Failed to deserialize server response: " + e.getMessage(), e);
        }
    }

    public String ping() throws IOException, UnauthorizedAccessException, DuplicateClothingItemException, InvalidOutfitException {
        SocketResponse resp = send(new SocketRequest(SocketRequest.Command.PING));
        return String.valueOf(resp.getData());
    }

    public UserAccount login(String username, String password)
            throws IOException, UnauthorizedAccessException, DuplicateClothingItemException, InvalidOutfitException {
        Map<String, Serializable> payload = new HashMap<>();
        payload.put("username", username);
        payload.put("password", password);
        SocketResponse resp = send(new SocketRequest(SocketRequest.Command.LOGIN, payload));
        return (UserAccount) resp.getData();
    }

    public UserAccount register(String username, String password, String email)
            throws IOException, UnauthorizedAccessException, DuplicateClothingItemException, InvalidOutfitException {
        Map<String, Serializable> payload = new HashMap<>();
        payload.put("username", username);
        payload.put("password", password);
        payload.put("email", email);
        SocketResponse resp = send(new SocketRequest(SocketRequest.Command.REGISTER, payload));
        return (UserAccount) resp.getData();
    }

    public UserAvatar getAvatar(long targetUserId)
            throws IOException, UnauthorizedAccessException, DuplicateClothingItemException, InvalidOutfitException {
        Map<String, Serializable> payload = new HashMap<>();
        payload.put("targetUserId", targetIdOrDefault(targetUserId));
        return (UserAvatar) send(new SocketRequest(SocketRequest.Command.GET_AVATAR, payload)).getData();
    }

    public void updateAvatar(long targetUserId, UserAvatar avatar)
            throws IOException, UnauthorizedAccessException, DuplicateClothingItemException, InvalidOutfitException {
        Map<String, Serializable> payload = new HashMap<>();
        payload.put("targetUserId", targetUserId);
        payload.put("avatar", avatar);
        send(new SocketRequest(SocketRequest.Command.UPDATE_AVATAR, payload));
    }

    @SuppressWarnings("unchecked")
    public List<ClothingItem> getItems(long targetUserId)
            throws IOException, UnauthorizedAccessException, DuplicateClothingItemException, InvalidOutfitException {
        Map<String, Serializable> payload = new HashMap<>();
        payload.put("targetUserId", targetUserId);
        return (List<ClothingItem>) send(new SocketRequest(SocketRequest.Command.GET_ITEMS, payload)).getData();
    }

    @SuppressWarnings("unchecked")
    public List<WardrobeDatabase.ClothingItemRecord> getAllItems()
            throws IOException, UnauthorizedAccessException, DuplicateClothingItemException, InvalidOutfitException {
        return (List<WardrobeDatabase.ClothingItemRecord>) send(new SocketRequest(SocketRequest.Command.GET_ALL_ITEMS)).getData();
    }

    public void addItem(long targetUserId, ClothingItem item)
            throws IOException, UnauthorizedAccessException, DuplicateClothingItemException, InvalidOutfitException {
        Map<String, Serializable> payload = new HashMap<>();
        payload.put("targetUserId", targetUserId);
        payload.put("item", item);
        send(new SocketRequest(SocketRequest.Command.ADD_ITEM, payload));
    }

    public void updateItem(long targetUserId, ClothingItem item)
            throws IOException, UnauthorizedAccessException, DuplicateClothingItemException, InvalidOutfitException {
        Map<String, Serializable> payload = new HashMap<>();
        payload.put("targetUserId", targetUserId);
        payload.put("item", item);
        send(new SocketRequest(SocketRequest.Command.UPDATE_ITEM, payload));
    }

    public void deleteItem(long targetUserId, String itemId)
            throws IOException, UnauthorizedAccessException, DuplicateClothingItemException, InvalidOutfitException {
        Map<String, Serializable> payload = new HashMap<>();
        payload.put("targetUserId", targetUserId);
        payload.put("itemId", itemId);
        send(new SocketRequest(SocketRequest.Command.DELETE_ITEM, payload));
    }

    @SuppressWarnings("unchecked")
    public List<WardrobeDatabase.OutfitRecord> getOutfits(long targetUserId)
            throws IOException, UnauthorizedAccessException, DuplicateClothingItemException, InvalidOutfitException {
        Map<String, Serializable> payload = new HashMap<>();
        payload.put("targetUserId", targetUserId);
        return (List<WardrobeDatabase.OutfitRecord>) send(new SocketRequest(SocketRequest.Command.GET_OUTFITS, payload)).getData();
    }

    @SuppressWarnings("unchecked")
    public List<WardrobeDatabase.OutfitRecord> getAllOutfits()
            throws IOException, UnauthorizedAccessException, DuplicateClothingItemException, InvalidOutfitException {
        return (List<WardrobeDatabase.OutfitRecord>) send(new SocketRequest(SocketRequest.Command.GET_ALL_OUTFITS)).getData();
    }

    public int saveOutfit(long targetUserId, Outfit outfit)
            throws IOException, UnauthorizedAccessException, DuplicateClothingItemException, InvalidOutfitException {
        Map<String, Serializable> payload = new HashMap<>();
        payload.put("targetUserId", targetUserId);
        payload.put("outfit", outfit);
        return (Integer) send(new SocketRequest(SocketRequest.Command.SAVE_OUTFIT, payload)).getData();
    }

    public void toggleFavorite(long targetUserId, String outfitName, boolean favorite)
            throws IOException, UnauthorizedAccessException, DuplicateClothingItemException, InvalidOutfitException {
        Map<String, Serializable> payload = new HashMap<>();
        payload.put("targetUserId", targetUserId);
        payload.put("outfitName", outfitName);
        payload.put("favorite", favorite);
        send(new SocketRequest(SocketRequest.Command.TOGGLE_FAVORITE, payload));
    }

    @SuppressWarnings("unchecked")
    public List<UserAccount> getUsers()
            throws IOException, UnauthorizedAccessException, DuplicateClothingItemException, InvalidOutfitException {
        return (List<UserAccount>) send(new SocketRequest(SocketRequest.Command.GET_USERS)).getData();
    }

    public void updateUserRole(long targetUserId, UserRole newRole)
            throws IOException, UnauthorizedAccessException, DuplicateClothingItemException, InvalidOutfitException {
        Map<String, Serializable> payload = new HashMap<>();
        payload.put("targetUserId", targetUserId);
        payload.put("role", newRole.name());
        send(new SocketRequest(SocketRequest.Command.UPDATE_USER_ROLE, payload));
    }

    @SuppressWarnings("unchecked")
    public List<OutfitMatchAnalyzer.RankedOutfit> findBestOutfits(long targetUserId)
            throws IOException, UnauthorizedAccessException, DuplicateClothingItemException, InvalidOutfitException {
        Map<String, Serializable> payload = new HashMap<>();
        payload.put("targetUserId", targetUserId);
        return (List<OutfitMatchAnalyzer.RankedOutfit>) send(new SocketRequest(SocketRequest.Command.FIND_BEST_OUTFITS, payload)).getData();
    }

    private long targetIdOrDefault(long id) {
        return id;
    }

    @Override
    public synchronized void close() {
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException ignored) {
        }
    }
}
