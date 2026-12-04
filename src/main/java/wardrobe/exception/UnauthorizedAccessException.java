package wardrobe.exception;

// Custom exception thrown when a user attempts an action outside their role permissions
public class UnauthorizedAccessException extends Exception {
    private final String username;
    private final String requiredRole;
    private final String attemptedAction;

    public UnauthorizedAccessException(String username, String requiredRole, String attemptedAction) {
        super(String.format("Access denied for '%s': requires %s permission to %s.",
                username, requiredRole, attemptedAction));
        this.username = username;
        this.requiredRole = requiredRole;
        this.attemptedAction = attemptedAction;
    }

    public String getUsername() {
        return username;
    }

    public String getRequiredRole() {
        return requiredRole;
    }

    public String getAttemptedAction() {
        return attemptedAction;
    }
}
