/**
 * UserRole - Defines different user permission levels
 */
public enum UserRole {
    GUEST,           // Can view and search only
    REGISTERED_USER, // Can post, rate, comment, bookmark
    MODERATOR,       // Can moderate content
    ADMIN            // Full system access
}