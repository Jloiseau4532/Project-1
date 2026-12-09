import java.util.*;

/**
 * User class - Stores information about a registered user
 */
public class User {
    private String userId;
    private String email;
    private String username;
    private String role;  // "GUEST", "REGISTERED_USER", "MODERATOR", "ADMIN"
    private List<String> myRecipeIds;        // IDs of recipes I posted
    private Map<String, Integer> myRatings;  // Recipes I've rated: recipeId -> rating value
    private Set<String> bookmarkedRecipeIds; // Bookmarked recipes
    private Set<String> dietaryPreferences;  // User's dietary preferences
    private Set<String> allergens;           // User's allergens to avoid

    // Constructor - creates a new user
    public User(String userId, String email, String username) {
        this.userId = userId;
        this.email = email;
        this.username = username;
        this.role = "REGISTERED_USER";  // Default role
        this.myRecipeIds = new ArrayList<>();
        this.myRatings = new HashMap<>();
        this.bookmarkedRecipeIds = new HashSet<>();
        this.dietaryPreferences = new HashSet<>();
        this.allergens = new HashSet<>();
    }

    // Basic Getters
    public String getUserId() {
        return userId;
    }

    public String getEmail() {
        return email;
    }

    public String getUsername() {
        return username;
    }

    public List<String> getMyRecipeIds() {
        return myRecipeIds;
    }

    public Map<String, Integer> getMyRatings() {
        return myRatings;
    }

    // Role-related methods
    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean canPost() {
        return !role.equals("GUEST");
    }

    public boolean canModerate() {
        return role.equals("MODERATOR") || role.equals("ADMIN");
    }

    public boolean isAdmin() {
        return role.equals("ADMIN");
    }

    // Recipe management
    public void addMyRecipe(String recipeId) {
        this.myRecipeIds.add(recipeId);
    }

    // Rating methods
    public void rateRecipe(String recipeId, int rating) {
        this.myRatings.put(recipeId, rating);
    }

    public boolean hasRated(String recipeId) {
        return this.myRatings.containsKey(recipeId);
    }

    public Integer getMyRating(String recipeId) {
        return this.myRatings.get(recipeId);
    }

    // Bookmark methods
    public void addBookmark(String recipeId) {
        bookmarkedRecipeIds.add(recipeId);
    }

    public void removeBookmark(String recipeId) {
        bookmarkedRecipeIds.remove(recipeId);
    }

    public boolean hasBookmarked(String recipeId) {
        return bookmarkedRecipeIds.contains(recipeId);
    }

    public Set<String> getBookmarkedRecipeIds() {
        return bookmarkedRecipeIds;
    }

    // Dietary preference methods
    public void addDietaryPreference(String preference) {
        dietaryPreferences.add(preference.toLowerCase());
    }

    public Set<String> getDietaryPreferences() {
        return dietaryPreferences;
    }

    // Allergen methods
    public void addAllergen(String allergen) {
        allergens.add(allergen.toLowerCase());
    }

    public Set<String> getAllergens() {
        return allergens;
    }
}