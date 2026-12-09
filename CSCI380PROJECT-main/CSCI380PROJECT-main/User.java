// Replace or merge with your existing User.java
public class User {
    private String userId;
    private String username;
    private UserRole role; // assumes you have an enum UserRole with roles like ADMIN, MODERATOR, USER

    public User() { }

    public User(String userId, String username, UserRole role) {
        this.userId = userId;
        this.username = username;
        this.role = role;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String id) {
        this.userId = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String name) {
        this.username = name;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole r) {
        this.role = r;
    }

    /**
     * Returns true if this user is allowed to moderate content.
     * Adjust logic if you have different roles or permissions.
     */
    public boolean canModerate() {
        if (role == null) return false;
        // assume UserRole has values ADMIN, MODERATOR, USER
        return role == UserRole.ADMIN || role == UserRole.MODERATOR;
    }

    @Override
    public String toString() {
        return "User{" +
                "userId='" + userId + '\'' +
                ", username='" + username + '\'' +
                ", role=" + role +
                '}';
    }
}
