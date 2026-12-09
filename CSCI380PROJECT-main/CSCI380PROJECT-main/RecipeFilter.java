import java.util.*;

/**
 * RecipeFilter - Stores filter preferences and applies them to recipes
 */
public class RecipeFilter {
    // Dietary restrictions
    private boolean requireVegetarian;
    private boolean requireVegan;
    private boolean requireGlutenFree;
    private boolean requireHalal;
    private boolean requireDairyFree;

    // Allergen exclusions (recipes with these allergens will be excluded)
    private Set<String> excludedAllergens;

    // Time and difficulty filters
    private int maxPrepTime;  // 0 means no limit
    private String difficulty; // "Any", "Easy", "Medium", "Hard"

    // Rating filter
    private double minRating;  // minimum average rating (0-5)

    /**
     * Constructor - initializes with no filters
     */
    public RecipeFilter() {
        this.requireVegetarian = false;
        this.requireVegan = false;
        this.requireGlutenFree = false;
        this.requireHalal = false;
        this.requireDairyFree = false;
        this.excludedAllergens = new HashSet<>();
        this.maxPrepTime = 0;
        this.difficulty = "Any";
        this.minRating = 0.0;
    }

    // Setters for dietary restrictions
    public void setRequireVegetarian(boolean require) {
        this.requireVegetarian = require;
    }

    public void setRequireVegan(boolean require) {
        this.requireVegan = require;
    }

    public void setRequireGlutenFree(boolean require) {
        this.requireGlutenFree = require;
    }

    public void setRequireHalal(boolean require) {
        this.requireHalal = require;
    }

    public void setRequireDairyFree(boolean require) {
        this.requireDairyFree = require;
    }

    // Add an allergen to exclude
    public void addExcludedAllergen(String allergen) {
        this.excludedAllergens.add(allergen.toLowerCase());
    }

    // Set time limit
    public void setMaxPrepTime(int minutes) {
        this.maxPrepTime = minutes;
    }

    // Set difficulty
    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    // Set minimum rating
    public void setMinRating(double rating) {
        this.minRating = rating;
    }

    /**
     * Check if a recipe passes all active filters
     * Returns true if recipe matches all filter criteria
     */
    public boolean matches(Recipe recipe) {
        // Check dietary restrictions
        if (requireVegetarian && !recipe.isVegetarian()) {
            return false;
        }

        if (requireVegan && !recipe.isVegan()) {
            return false;
        }

        if (requireGlutenFree && !recipe.isGlutenFree()) {
            return false;
        }

        if (requireHalal && !recipe.isHalal()) {
            return false;
        }

        if (requireDairyFree && !recipe.isDairyFree()) {
            return false;
        }

        // Check allergen exclusions
        for (String allergen : excludedAllergens) {
            if (recipe.getAllergens().contains(allergen)) {
                return false; // Recipe contains an excluded allergen
            }
        }

        // Check prep time
        if (maxPrepTime > 0 && recipe.getPrepTimeMinutes() > maxPrepTime) {
            return false;
        }

        // Check difficulty
        if (!difficulty.equals("Any") && !recipe.getDifficulty().equalsIgnoreCase(difficulty)) {
            return false;
        }

        // Check minimum rating
        if (recipe.getAverageRating() < minRating) {
            return false;
        }

        // Passed all filters
        return true;
    }

    /**
     * Apply this filter to a list of recipes
     * Returns only recipes that match all criteria
     */
    public List<Recipe> applyTo(List<Recipe> recipes) {
        List<Recipe> filtered = new ArrayList<>();

        for (Recipe recipe : recipes) {
            if (matches(recipe)) {
                filtered.add(recipe);
            }
        }

        return filtered;
    }

    /**
     * Reset all filters to default (no filtering)
     */
    public void reset() {
        this.requireVegetarian = false;
        this.requireVegan = false;
        this.requireGlutenFree = false;
        this.requireHalal = false;
        this.requireDairyFree = false;
        this.excludedAllergens.clear();
        this.maxPrepTime = 0;
        this.difficulty = "Any";
        this.minRating = 0.0;
    }

    /**
     * Check if any filters are active
     */
    public boolean hasActiveFilters() {
        return requireVegetarian || requireVegan || requireGlutenFree ||
                requireHalal || requireDairyFree || !excludedAllergens.isEmpty() ||
                maxPrepTime > 0 || !difficulty.equals("Any") || minRating > 0.0;
    }

    /**
     * Get a summary of active filters
     */
    public String getSummary() {
        if (!hasActiveFilters()) {
            return "No filters active";
        }

        List<String> activeFilters = new ArrayList<>();

        if (requireVegetarian) activeFilters.add("Vegetarian");
        if (requireVegan) activeFilters.add("Vegan");
        if (requireGlutenFree) activeFilters.add("Gluten-Free");
        if (requireHalal) activeFilters.add("Halal");
        if (requireDairyFree) activeFilters.add("Dairy-Free");

        if (!excludedAllergens.isEmpty()) {
            activeFilters.add("Excluding: " + String.join(", ", excludedAllergens));
        }

        if (maxPrepTime > 0) {
            activeFilters.add("Max time: " + maxPrepTime + " min");
        }

        if (!difficulty.equals("Any")) {
            activeFilters.add("Difficulty: " + difficulty);
        }

        if (minRating > 0) {
            activeFilters.add("Min rating: " + minRating);
        }

        return "Active filters: " + String.join(" | ", activeFilters);
    }
}