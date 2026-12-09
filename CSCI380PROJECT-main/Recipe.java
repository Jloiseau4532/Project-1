import java.util.*;

/**
 * Recipe class - Stores all information about a single recipe
 */
public class Recipe {
    // Recipe properties
    private String recipeId;
    private String title;
    private String authorName;
    private List<String> ingredients;
    private List<String> instructions;
    private String category;
    private int servings;
    private double averageRating;
    private int totalRatings;
    private String authorId;  // User ID of author
    private List<Comment> comments;
    private boolean isFlagged;
    private String flagReason;
    private String imagePath;

    // NEW: Filter properties
    private boolean isVegetarian;
    private boolean isVegan;
    private boolean isGlutenFree;
    private boolean isHalal;
    private boolean isDairyFree;
    private Set<String> allergens;  // stores: peanuts, shellfish, tree nuts, eggs, soy, fish
    private int prepTimeMinutes;    // preparation time
    private String difficulty;      // Easy, Medium, Hard

    // Constructor - creates a new recipe
    public Recipe(String title, String authorName) {
        this.recipeId = UUID.randomUUID().toString();
        this.title = title;
        this.authorName = authorName;
        this.ingredients = new ArrayList<>();
        this.instructions = new ArrayList<>();
        this.averageRating = 0.0;
        this.totalRatings = 0;
        this.comments = new ArrayList<>();
        this.isFlagged = false;
        this.flagReason = "";
        this.imagePath = "no_image.jpg";  // Default

        // Initialize filter properties
        this.isVegetarian = false;
        this.isVegan = false;
        this.isGlutenFree = false;
        this.isHalal = false;
        this.isDairyFree = false;
        this.allergens = new HashSet<>();
        this.prepTimeMinutes = 0;
        this.difficulty = "Medium";
    }

    // Existing getters
    public String getRecipeId() {
        return recipeId;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthorName() {
        return authorName;
    }

    public List<String> getIngredients() {
        return ingredients;
    }

    public List<String> getInstructions() {
        return instructions;
    }

    public String getCategory() {
        return category;
    }

    public int getServings() {
        return servings;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public int getTotalRatings() {
        return totalRatings;
    }

    public String getImagePath() {
        return imagePath;
    }

    // NEW: Filter getters
    public boolean isVegetarian() {
        return isVegetarian;
    }

    public boolean isVegan() {
        return isVegan;
    }

    public boolean isGlutenFree() {
        return isGlutenFree;
    }

    public boolean isHalal() {
        return isHalal;
    }

    public boolean isDairyFree() {
        return isDairyFree;
    }

    public Set<String> getAllergens() {
        return allergens;
    }

    public int getPrepTimeMinutes() {
        return prepTimeMinutes;
    }

    public String getDifficulty() {
        return difficulty;
    }

    // Existing setters
    public void setCategory(String category) {
        this.category = category;
    }

    public void setServings(int servings) {
        this.servings = servings;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    // NEW: Filter setters
    public void setVegetarian(boolean vegetarian) {
        this.isVegetarian = vegetarian;
    }

    public void setVegan(boolean vegan) {
        this.isVegan = vegan;
        if (vegan) {
            this.isVegetarian = true; // Vegan is always vegetarian
        }
    }

    public void setGlutenFree(boolean glutenFree) {
        this.isGlutenFree = glutenFree;
    }

    public void setHalal(boolean halal) {
        this.isHalal = halal;
    }

    public void setDairyFree(boolean dairyFree) {
        this.isDairyFree = dairyFree;
    }

    public void addAllergen(String allergen) {
        this.allergens.add(allergen.toLowerCase());
    }

    public void setPrepTimeMinutes(int prepTimeMinutes) {
        this.prepTimeMinutes = prepTimeMinutes;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    // Add an ingredient to the list
    public void addIngredient(String ingredient) {
        this.ingredients.add(ingredient);
    }

    // Add an instruction step to the list
    public void addInstruction(String instruction) {
        this.instructions.add(instruction);
    }

    // Update the rating when someone rates this recipe
    public void updateRating(int newRating) {
        double totalScore = averageRating * totalRatings;
        totalRatings++;
        averageRating = (totalScore + newRating) / totalRatings;
    }

    public String getAuthorId() {
        return authorId;
    }

    public void setAuthorId(String authorId) {
        this.authorId = authorId;
    }

    // Comment methods
    public List<Comment> getComments() {
        return comments;
    }

    public void addComment(Comment comment) {
        comments.add(comment);
    }

    public void removeComment(String commentId) {
        comments.removeIf(c -> c.getCommentId().equals(commentId));
    }

    // Flag methods
    public boolean isFlagged() {
        return isFlagged;
    }

    public void flag(String reason) {
        this.isFlagged = true;
        this.flagReason = reason;
    }

    public void unflag() {
        this.isFlagged = false;
        this.flagReason = "";
    }

    public String getFlagReason() {
        return flagReason;
    }

    // Display recipe as a string
    @Override
    public String toString() {
        return String.format("%s by %s | Rating: %.1f/5 (%d ratings) | %s | %d min",
                title, authorName, averageRating, totalRatings, difficulty, prepTimeMinutes);
    }
}