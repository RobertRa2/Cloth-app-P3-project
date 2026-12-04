package wardrobe.network;

import java.io.Serial;
import java.io.Serializable;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

// Request packet sent from client UI/CLI to WardrobeServer over TCP sockets
public class SocketRequest implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    public enum Command {
        PING,
        LOGIN,
        REGISTER,
        GET_AVATAR,
        UPDATE_AVATAR,
        GET_ITEMS,
        GET_ALL_ITEMS,
        ADD_ITEM,
        UPDATE_ITEM,
        DELETE_ITEM,
        GET_OUTFITS,
        GET_ALL_OUTFITS,
        SAVE_OUTFIT,
        TOGGLE_FAVORITE,
        GET_USERS,
        UPDATE_USER_ROLE,
        FIND_BEST_OUTFITS
    }

    private final Command command;
    private final Map<String, Serializable> payload;

    public SocketRequest(Command command) {
        this(command, Map.of());
    }

    public SocketRequest(Command command, Map<String, Serializable> payload) {
        if (command == null) {
            throw new IllegalArgumentException("SocketRequest command cannot be null.");
        }
        this.command = command;
        this.payload = (payload == null) ? new HashMap<>() : new HashMap<>(payload);
    }

    public Command getCommand() {
        return command;
    }

    public Map<String, Serializable> getPayload() {
        return Collections.unmodifiableMap(payload);
    }

    public Object get(String key) {
        return payload.get(key);
    }

    public String getString(String key) {
        Object v = payload.get(key);
        return v == null ? null : v.toString();
    }

    public long getLong(String key, long fallback) {
        Object v = payload.get(key);
        if (v instanceof Number n) {
            return n.longValue();
        }
        return fallback;
    }
}
