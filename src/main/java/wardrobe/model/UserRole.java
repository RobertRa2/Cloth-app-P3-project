package wardrobe.model;

// Access levels controlling what each account can query or change
public enum UserRole {
    CUSTOMER("Standard user: manages own avatar, clothes, and saved outfits."),
    STYLIST("Fashion stylist: can also inspect all users' wardrobes and outfits for advice."),
    ADMIN("Administrator: full access to all wardrobes, outfits, and user role management.");

    private final String description;

    UserRole(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public boolean canInspectAllWardrobes() {
        return this == STYLIST || this == ADMIN;
    }

    public boolean canManageUsers() {
        return this == ADMIN;
    }

    public static UserRole fromString(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("User role cannot be empty.");
        }
        String clean = raw.trim().toUpperCase();
        for (UserRole role : values()) {
            if (role.name().equals(clean)) {
                return role;
            }
        }
        throw new IllegalArgumentException("Unknown role '" + raw + "'. Allowed: CUSTOMER, STYLIST, ADMIN.");
    }
}
