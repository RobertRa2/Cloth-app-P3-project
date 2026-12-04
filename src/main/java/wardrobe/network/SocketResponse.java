package wardrobe.network;

import java.io.Serial;
import java.io.Serializable;

// Response packet sent back by WardrobeServer to connected clients over TCP sockets
public class SocketResponse implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final boolean success;
    private final String message;
    private final String errorType;
    private final Serializable data;

    public SocketResponse(boolean success, String message, String errorType, Serializable data) {
        this.success = success;
        this.message = (message == null) ? "" : message;
        this.errorType = (errorType == null) ? "" : errorType;
        this.data = data;
    }

    public static SocketResponse ok(String message, Serializable data) {
        return new SocketResponse(true, message, "", data);
    }

    public static SocketResponse error(String errorType, String message) {
        return new SocketResponse(false, message, errorType, null);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public String getErrorType() {
        return errorType;
    }

    public Serializable getData() {
        return data;
    }
}
