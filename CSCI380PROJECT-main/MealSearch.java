import java.util.*;

/**
 * MealSearch - Handles searching and browsing recipes with filtering
 */
public class MealSearch {
    private FirebaseService firebase;
    private Scanner scanner;
    private RecipeManager recipeManager;
    private RecipeFilter currentFilter;  // NEW: stores current filter settings

    // Constructor
    public MealSearch(FirebaseService firebase, Scanner scanner, RecipeManager recipeManager) {
        this.firebase = firebase;
        this.scanner = scanner;
        this.recipeManager = recipeManager;
        this.currentFilter = new RecipeFilter();  // NEW: initialize filter
    }

    /**
     * Main search menu - NOW WITH FILTERS!
     */
    public void searchMenu() {
        System.out.println("\nSEARCH RECIPES");

        // Show active filters if any
        if (currentFilter.hasActiveFilters()) {
            System.out.println("[FILTERS ACTIVE] " + currentFilter.getSummary());
        }

        System.out.println("\n1. Search by keyword");
        System.out.println("2. Search by category");
        System.out.println("3. View all recipes");
        System.out.println("4. Set filters");  // NEW
        System.out.println("5. Clear filters"); // NEW
        System.out.println("6. Back");

        System.out.print("Choose: ");
        int choice = scanner.nextInt();
        scanner.nextLine(); // clear newline

        if (choice == 1) {
            searchByKeyword();
        } else if (choice == 2) {
            searchByCategory();
        } else if (choice == 3) {
            viewAllRecipes();
        } else if (choice == 4) {
            setFilters();  // NEW
        } else if (choice == 5) {
            clearFilters();  // NEW
        }
    }

    /**
     * NEW: Set up filters
     */
    private void setFilters() {
        System.out.println("\n===== RECIPE FILTERS =====");
        System.out.println("Select filters to apply:\n");

        // Dietary restrictions
        System.out.println("DIETARY RESTRICTIONS:");
        System.out.print("1. Vegetarian only? (yes/no): ");
        if (scanner.nextLine().equalsIgnoreCase("yes")) {
            currentFilter.setRequireVegetarian(true);
        }

        System.out.print("2. Vegan only? (yes/no): ");
        if (scanner.nextLine().equalsIgnoreCase("yes")) {
            currentFilter.setRequireVegan(true);
        }

        System.out.print("3. Gluten-free only? (yes/no): ");
        if (scanner.nextLine().equalsIgnoreCase("yes")) {
            currentFilter.setRequireGlutenFree(true);
        }

        System.out.print("4. Halal only? (yes/no): ");
        if (scanner.nextLine().equalsIgnoreCase("yes")) {
            currentFilter.setRequireHalal(true);
        }

        System.out.print("5. Dairy-free only? (yes/no): ");
        if (scanner.nextLine().equalsIgnoreCase("yes")) {
            currentFilter.setRequireDairyFree(true);
        }

        // Allergen exclusions
        System.out.println("\nALLERGEN EXCLUSIONS:");
        System.out.println("Select allergens to AVOID (type 'done' when finished)");
        System.out.println("Options: peanuts, shellfish, tree nuts, eggs, soy, fish");

        while (true) {
            System.out.print("Exclude allergen (or 'done'): ");
            String allergen = scanner.nextLine().trim();

            if (allergen.equalsIgnoreCase("done")) {
                break;
            }

            if (!allergen.isEmpty()) {
                currentFilter.addExcludedAllergen(allergen);
                System.out.println("  [ADDED] Will exclude recipes with " + allergen);
            }
        }

        // Prep time filter
        System.out.println("\nPREPARATION TIME:");
        System.out.print("Maximum prep time in minutes (0 for no limit): ");
        int maxTime = scanner.nextInt();
        scanner.nextLine();
        if (maxTime > 0) {
            currentFilter.setMaxPrepTime(maxTime);
        }

        // Difficulty filter
        System.out.println("\nDIFFICULTY LEVEL:");
        System.out.println("1. Any");
        System.out.println("2. Easy");
        System.out.println("3. Medium");
        System.out.println("4. Hard");
        System.out.print("Choose difficulty: ");
        int diffChoice = scanner.nextInt();
        scanner.nextLine();

        String[] difficulties = {"Any", "Easy", "Medium", "Hard"};
        if (diffChoice >= 1 && diffChoice <= 4) {
            currentFilter.setDifficulty(difficulties[diffChoice - 1]);
        }

        // Rating filter
        System.out.println("\nMINIMUM RATING:");
        System.out.print("Minimum rating (0-5, or 0 for no minimum): ");
        double minRating = scanner.nextDouble();
        scanner.nextLine();
        if (minRating > 0 && minRating <= 5) {
            currentFilter.setMinRating(minRating);
        }

        System.out.println("\n[SUCCESS] Filters applied!");
        System.out.println(currentFilter.getSummary());
    }

    /**
     * NEW: Clear all filters
     */
    private void clearFilters() {
        currentFilter.reset();
        System.out.println("[SUCCESS] All filters cleared!");
    }

    /**
     * Search recipes by keyword - NOW WITH FILTERS
     */
    private void searchByKeyword() {
        System.out.print("Enter keyword: ");
        String keyword = scanner.nextLine();

        List<Recipe> results = firebase.searchRecipes(keyword);

        // NEW: Apply filters to results
        results = currentFilter.applyTo(results);

        showSearchResults(results, "Results for: " + keyword);
    }

    /**
     * Search recipes by category - NOW WITH FILTERS
     */
    private void searchByCategory() {
        System.out.println("\nCategories:");
        System.out.println("  - Breakfast");
        System.out.println("  - Lunch");
        System.out.println("  - Dinner");
        System.out.println("  - Dessert");
        System.out.println("  - Snack");

        System.out.print("Choose category: ");
        String category = scanner.nextLine();

        List<Recipe> results = firebase.searchByCategory(category);

        // NEW: Apply filters to results
        results = currentFilter.applyTo(results);

        showSearchResults(results, category + " Recipes");
    }

    /**
     * View all recipes in system - NOW WITH FILTERS
     */
    private void viewAllRecipes() {
        List<Recipe> all = firebase.getAllRecipes();

        // NEW: Apply filters to results
        all = currentFilter.applyTo(all);

        showSearchResults(all, "All Recipes");
    }

    /**
     * Display search results
     */
    private void showSearchResults(List<Recipe> recipes, String title) {
        System.out.println("\n===== " + title + " =====");

        // NEW: Show filter info
        if (currentFilter.hasActiveFilters()) {
            System.out.println(currentFilter.getSummary());
        }

        // Check if empty
        if (recipes.isEmpty()) {
            if (currentFilter.hasActiveFilters()) {
                System.out.println("No recipes found matching your filters.");
                System.out.println("Try removing some filters to see more results.");
            } else {
                System.out.println("No recipes found.");
            }
            return;
        }

        // Sort by rating (highest first)
        recipes.sort((r1, r2) -> Double.compare(r2.getAverageRating(), r1.getAverageRating()));

        // Display all recipes
        System.out.println("\nFound " + recipes.size() + " recipe(s):\n");
        for (int i = 0; i < recipes.size(); i++) {
            Recipe r = recipes.get(i);
            System.out.printf("%d. %s\n", (i + 1), r);

            // NEW: Show dietary tags
            List<String> tags = new ArrayList<>();
            if (r.isVegetarian()) tags.add("Vegetarian");
            if (r.isVegan()) tags.add("Vegan");
            if (r.isGlutenFree()) tags.add("Gluten-Free");
            if (r.isHalal()) tags.add("Halal");
            if (r.isDairyFree()) tags.add("Dairy-Free");

            if (!tags.isEmpty()) {
                System.out.println("   Tags: " + String.join(", ", tags));
            }
            if (!r.getAllergens().isEmpty()) {
                System.out.println("   [WARNING] Contains: " + String.join(", ", r.getAllergens()));
            }
            System.out.println();
        }

        // Ask if user wants to view one
        System.out.print("Enter number to view recipe (or 0 to go back): ");
        int choice = scanner.nextInt();
        scanner.nextLine(); // clear newline

        if (choice > 0 && choice <= recipes.size()) {
            Recipe selected = recipes.get(choice - 1);
            recipeManager.showRecipe(selected);

            // Ask if they want to rate it
            System.out.print("Rate this recipe? (yes/no): ");
            if (scanner.nextLine().equalsIgnoreCase("yes")) {
                rateThisRecipe(selected);
            }
        }
    }

    /**
     * Rate a specific recipe
     */
    private void rateThisRecipe(Recipe recipe) {
        User currentUser = firebase.getCurrentUser();
        if (currentUser == null) {
            System.out.println("ERROR: You must be logged in to rate!");
            return;
        }

        // Check if already rated
        if (currentUser.hasRated(recipe.getRecipeId())) {
            System.out.println("You already rated this: " +
                    currentUser.getMyRating(recipe.getRecipeId()) + "/5");
            System.out.print("Change rating? (yes/no): ");
            if (!scanner.nextLine().equalsIgnoreCase("yes")) {
                return;
            }
        }

        // Get rating
        int rating = 0;
        while (rating < 1 || rating > 5) {
            System.out.print("Rate 1-5 stars: ");
            rating = scanner.nextInt();
            scanner.nextLine(); // clear newline

            if (rating < 1 || rating > 5) {
                System.out.println("Must be 1-5!");
            }
        }

        // Update rating
        recipe.updateRating(rating);
        currentUser.rateRecipe(recipe.getRecipeId(), rating);

        firebase.updateRecipe(recipe);
        firebase.updateUser(currentUser);

        System.out.printf("[SUCCESS] Rated %d/5! New average: %.1f/5\n",
                rating, recipe.getAverageRating());
    }
}