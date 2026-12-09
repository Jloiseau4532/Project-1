import java.util.*;

/**
 * FirebaseService - Handles all database and authentication operations
 * Your UI team will connect this to actual Firebase
 * For now, it stores data in memory (ArrayList) for testing
 */
public class FirebaseService {
    private User loggedInUser;              // Currently logged in user
    private List<Recipe> allRecipes;        // All recipes in the system

    // Constructor
    public FirebaseService() {
        this.allRecipes = new ArrayList<>();
    }

    // ===== LOGIN & REGISTRATION =====

    /**
     * Login a user with email and password
     * TODO: Connect to Firebase Authentication
     */
    public boolean login(String email, String password) {
        System.out.println("[Firebase] Logging in: " + email);

        // For testing: create a demo user
        User demoUser = new User("user123", email, "DemoUser");
        this.loggedInUser = demoUser;
        return true;

        // Your UI team will replace with actual Firebase code:
        // return firebaseAuth.signInWithEmailAndPassword(email, password);
    }

    /**
     * Register a new user
     * TODO: Connect to Firebase Authentication
     */
    public boolean register(String email, String password, String username) {
        System.out.println("[Firebase] Registering: " + email);
        return true;

        // Your UI team will replace with actual Firebase code:
        // return firebaseAuth.createUserWithEmailAndPassword(email, password);
    }

    /**
     * Logout the current user
     */
    public void logout() {
        this.loggedInUser = null;
        System.out.println("[Firebase] User logged out");
    }

    /**
     * Get the currently logged in user
     */
    public User getCurrentUser() {
        return loggedInUser;
    }

    // RECIPE OPERATIONS

    /**
     * Save a new recipe to database
     * TODO: Connect to Firebase Database
     */
    public boolean saveRecipe(Recipe recipe) {
        allRecipes.add(recipe);
        System.out.println("[Firebase] Recipe saved: " + recipe.getTitle());
        return true;

        // Your UI team will replace with actual Firebase code:
        // database.child("recipes").child(recipe.getRecipeId()).setValue(recipe);
    }

    /**
     * Get a recipe by its ID
     */
    public Recipe getRecipeById(String recipeId) {
        for (Recipe recipe : allRecipes) {
            if (recipe.getRecipeId().equals(recipeId)) {
                return recipe;
            }
        }
        return null;
    }

    /**
     * Get all recipes from database
     */
    public List<Recipe> getAllRecipes() {
        return new ArrayList<>(allRecipes);
    }

    /**
     * Get recipes posted by a specific user
     */
    public List<Recipe> getMyRecipes(String userId) {
        List<Recipe> myRecipes = new ArrayList<>();

        for (Recipe recipe : allRecipes) {
            // BUG FIX: Should check authorId, not recipeId
            if (recipe.getAuthorId().equals(userId)) {
                myRecipes.add(recipe);
            }
        }

        return myRecipes;
    }
    /**
     * Search recipes by keyword in title or category
     */
    public List<Recipe> searchRecipes(String keyword) {
        List<Recipe> results = new ArrayList<>();
        String searchTerm = keyword.toLowerCase();

        for (Recipe recipe : allRecipes) {
            String title = recipe.getTitle().toLowerCase();
            String category = recipe.getCategory().toLowerCase();

            if (title.contains(searchTerm) || category.contains(searchTerm)) {
                results.add(recipe);
            }
        }

        return results;
    }

    /**
     * Search recipes by category
     */
    public List<Recipe> searchByCategory(String category) {
        List<Recipe> results = new ArrayList<>();

        for (Recipe recipe : allRecipes) {
            if (recipe.getCategory().equalsIgnoreCase(category)) {
                results.add(recipe);
            }
        }

        return results;
    }

    /**
     * Update a recipe in the database
     * TODO: Connect to Firebase Database
     */
    public void updateRecipe(Recipe recipe) {
        System.out.println("[Firebase] Recipe updated: " + recipe.getTitle());

        // Your UI team will replace with actual Firebase code:
        // database.child("recipes").child(recipe.getRecipeId()).setValue(recipe);
    }

    /**
     * Update user data in the database
     * TODO: Connect to Firebase Database
     */
    public void updateUser(User user) {
        System.out.println("[Firebase] User updated: " + user.getUsername());

        // Your UI team will replace with actual Firebase code:
        // database.child("users").child(user.getUserId()).setValue(user);
    }

    /**
     * Guest login
     */
    public boolean guestLogin() {
        User guest = new User("guest", "guest@temp.com", "Guest");
        guest.setRole("GUEST");
        this.loggedInUser = guest;
        return true;
    }

    /**
     * Get a random recipe
     */
    public Recipe getRandomRecipe() {
        if (allRecipes.isEmpty()) {
            return null;
        }
        Random rand = new Random();
        return allRecipes.get(rand.nextInt(allRecipes.size()));
    }

    /**
     * Get all flagged recipes
     */
    public List<Recipe> getFlaggedRecipes() {
        List<Recipe> flagged = new ArrayList<>();
        for (Recipe recipe : allRecipes) {
            if (recipe.isFlagged()) {
                flagged.add(recipe);
            }
        }
        return flagged;
    }

    /**
     * Delete a recipe
     */
    public void deleteRecipe(String recipeId) {
        allRecipes.removeIf(r -> r.getRecipeId().equals(recipeId));
        System.out.println("[Firebase] Recipe deleted: " + recipeId);
    }
}