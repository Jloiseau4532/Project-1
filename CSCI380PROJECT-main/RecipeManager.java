import java.util.*;

/**
 * RecipeManager - Handles creating, viewing, and rating recipes
 */
public class RecipeManager {
    private FirebaseService firebase;
    private Scanner scanner;

    // Constructor
    public RecipeManager(FirebaseService firebase, Scanner scanner) {
        this.firebase = firebase;
        this.scanner = scanner;
    }

    /**
     * Post a new recipe - asks user for all recipe details
     */
    public void postRecipe() {
        // Check if user is logged in
        User currentUser = firebase.getCurrentUser();
        if (currentUser == null) {
            System.out.println("ERROR: You must be logged in to post a recipe!");
            return;
        }

        System.out.println("\n===== POST NEW RECIPE =====");

        // Get recipe title
        System.out.print("Recipe Name: ");
        String title = scanner.nextLine();

        // Create new recipe object
        Recipe recipe = new Recipe(title, currentUser.getUsername());

        // Get category
        System.out.print("Category (Breakfast/Lunch/Dinner/Dessert/Snack): ");
        recipe.setCategory(scanner.nextLine());

        // Get servings
        System.out.print("Number of Servings: ");
        recipe.setServings(scanner.nextInt());
        scanner.nextLine(); // clear the newline

        // NEW: Get prep time
        System.out.print("Preparation time (minutes): ");
        recipe.setPrepTimeMinutes(scanner.nextInt());
        scanner.nextLine();

        // NEW: Get difficulty
        System.out.println("Difficulty (Easy/Medium/Hard): ");
        String difficulty = scanner.nextLine();
        recipe.setDifficulty(difficulty);

        // NEW: Get dietary information
        System.out.println("\nDIETARY INFORMATION:");
        System.out.print("Is this vegetarian? (yes/no): ");
        if (scanner.nextLine().equalsIgnoreCase("yes")) {
            recipe.setVegetarian(true);
        }

        System.out.print("Is this vegan? (yes/no): ");
        if (scanner.nextLine().equalsIgnoreCase("yes")) {
            recipe.setVegan(true);
        }

        System.out.print("Is this gluten-free? (yes/no): ");
        if (scanner.nextLine().equalsIgnoreCase("yes")) {
            recipe.setGlutenFree(true);
        }

        System.out.print("Is this halal? (yes/no): ");
        if (scanner.nextLine().equalsIgnoreCase("yes")) {
            recipe.setHalal(true);
        }

        System.out.print("Is this dairy-free? (yes/no): ");
        if (scanner.nextLine().equalsIgnoreCase("yes")) {
            recipe.setDairyFree(true);
        }

        // NEW: Get allergen information
        System.out.println("\nALLERGEN WARNINGS:");
        System.out.println("Does this recipe contain any allergens?");
        System.out.println("(peanuts, shellfish, tree nuts, eggs, soy, fish)");
        System.out.println("Type each allergen and press Enter. Type 'done' when finished.");

        // Get recipe image
        System.out.print("\nImage filename (or press Enter to skip): ");
        String imagePath = scanner.nextLine().trim();
        if (!imagePath.isEmpty()) {
            recipe.setImagePath(imagePath);
            System.out.println("Image set: " + imagePath);
        } else {
            System.out.println("Using default image");
        }

        while (true) {
            System.out.print("Allergen: ");
            String allergen = scanner.nextLine().trim();

            if (allergen.equalsIgnoreCase("done")) {
                break;
            }

            if (!allergen.isEmpty()) {
                recipe.addAllergen(allergen);
                System.out.println("  ⚠ Added allergen: " + allergen);
            }
        }

        // Get ingredients
        System.out.println("\nINGREDIENTS:");
        System.out.println("Enter ingredients (type 'done' when finished):");
        while (true) {
            System.out.print("  - ");
            String ingredient = scanner.nextLine();

            if (ingredient.equalsIgnoreCase("done")) {
                break;
            }

            recipe.addIngredient(ingredient);
        }

        // Get instructions
        System.out.println("\nCOOKING INSTRUCTIONS:");
        System.out.println("Enter cooking steps (type 'done' when finished):");
        int step = 1;
        while (true) {
            System.out.print("  Step " + step + ": ");
            String instruction = scanner.nextLine();

            if (instruction.equalsIgnoreCase("done")) {
                break;
            }

            recipe.addInstruction(instruction);
            step++;
        }

        // Save recipe
        if (firebase.saveRecipe(recipe)) {
            currentUser.addMyRecipe(recipe.getRecipeId());
            firebase.updateUser(currentUser);
            System.out.println("\n✓ SUCCESS! Recipe posted!");

            // Show summary
            System.out.println("\nRecipe Summary:");
            System.out.println("  Title: " + recipe.getTitle());
            System.out.println("  Category: " + recipe.getCategory());
            System.out.println("  Prep Time: " + recipe.getPrepTimeMinutes() + " minutes");
            System.out.println("  Difficulty: " + recipe.getDifficulty());

            List<String> tags = new ArrayList<>();
            if (recipe.isVegetarian()) tags.add("Vegetarian");
            if (recipe.isVegan()) tags.add("Vegan");
            if (recipe.isGlutenFree()) tags.add("Gluten-Free");
            if (recipe.isHalal()) tags.add("Halal");
            if (recipe.isDairyFree()) tags.add("Dairy-Free");

            if (!tags.isEmpty()) {
                System.out.println("  Tags: " + String.join(", ", tags));
            }
            if (!recipe.getAllergens().isEmpty()) {
                System.out.println("  Allergens: " + String.join(", ", recipe.getAllergens()));
            }
        } else {
            System.out.println("\n✗ ERROR! Failed to post recipe.");
        }
    }

    /**
     * Display full recipe details with comments
     */
    public void showRecipe(Recipe recipe) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("  " + recipe.getTitle().toUpperCase());
        System.out.println("=".repeat(60));
        System.out.println("By: " + recipe.getAuthorName());
        System.out.println("Category: " + recipe.getCategory());
        System.out.println("Servings: " + recipe.getServings());
        System.out.println("Prep Time: " + recipe.getPrepTimeMinutes() + " minutes");
        System.out.println("Difficulty: " + recipe.getDifficulty());
        System.out.printf("Rating: %.1f/5 (%d ratings)\n",
                recipe.getAverageRating(), recipe.getTotalRatings());

        // Show dietary tags
        List<String> tags = new ArrayList<>();
        if (recipe.isVegetarian()) tags.add("Vegetarian");
        if (recipe.isVegan()) tags.add("Vegan");
        if (recipe.isGlutenFree()) tags.add("Gluten-Free");
        if (recipe.isHalal()) tags.add("Halal");
        if (recipe.isDairyFree()) tags.add("Dairy-Free");

        if (!tags.isEmpty()) {
            System.out.println("🏷 Tags: " + String.join(", ", tags));
        }

        // Show allergen warnings
        if (!recipe.getAllergens().isEmpty()) {
            System.out.println("⚠ Allergen Warning: Contains " +
                    String.join(", ", recipe.getAllergens()));
        }

        System.out.println("\nINGREDIENTS:");
        int num = 1;
        for (String ingredient : recipe.getIngredients()) {
            System.out.println("  " + num + ". " + ingredient);
            num++;
        }

        System.out.println("\nINSTRUCTIONS:");
        num = 1;
        for (String instruction : recipe.getInstructions()) {
            System.out.println("  Step " + num + ": " + instruction);
            num++;
        }

        // Show comments
        viewComments(recipe);

        System.out.println("\n" + "=".repeat(60));

        // Interactive menu
        User currentUser = firebase.getCurrentUser();
        if (currentUser != null && currentUser.canPost()) {
            System.out.println("\nWHAT WOULD YOU LIKE TO DO?");
            System.out.println("1. Add a comment");
            System.out.println("2. Flag inappropriate comment");
            System.out.println("3. Bookmark this recipe");
            System.out.println("4. Back to menu");

            System.out.print("\nChoose: ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            if (choice == 1) {
                addCommentToRecipe(recipe);
                showRecipe(recipe); // Refresh to show new comment
            } else if (choice == 2) {
                flagComment(recipe);
            } else if (choice == 3) {
                currentUser.addBookmark(recipe.getRecipeId());
                firebase.updateUser(currentUser);
                System.out.println("✓ Recipe bookmarked!");
            }
        } else {
            System.out.println("\n[Login to comment and bookmark recipes]");
        }

        System.out.println("=".repeat(60) + "\n");
    }

    /**
     * Rate a recipe
     */
    public void rateRecipe() {
        // Check if user is logged in
        User currentUser = firebase.getCurrentUser();
        if (currentUser == null) {
            System.out.println("ERROR: You must be logged in to rate recipes!");
            return;
        }

        System.out.print("Enter Recipe ID: ");
        String recipeId = scanner.nextLine();

        // Find the recipe
        Recipe recipe = firebase.getRecipeById(recipeId);
        if (recipe == null) {
            System.out.println("ERROR: Recipe not found!");
            return;
        }

        System.out.println("Rating: " + recipe.getTitle());

        // Check if already rated
        if (currentUser.hasRated(recipeId)) {
            System.out.println("You already rated this: " + currentUser.getMyRating(recipeId) + "/5");
            System.out.print("Change your rating? (yes/no): ");
            if (!scanner.nextLine().equalsIgnoreCase("yes")) {
                return;
            }
        }

        // Get rating from user
        int rating = 0;
        while (rating < 1 || rating > 5) {
            System.out.print("Enter rating (1-5 stars): ");
            rating = scanner.nextInt();
            scanner.nextLine(); // clear newline

            if (rating < 1 || rating > 5) {
                System.out.println("Invalid! Must be between 1 and 5.");
            }
        }

        // Update recipe and user
        recipe.updateRating(rating);
        currentUser.rateRecipe(recipeId, rating);

        firebase.updateRecipe(recipe);
        firebase.updateUser(currentUser);

        System.out.printf("✓ Rated %d/5! New average: %.1f/5\n",
                rating, recipe.getAverageRating());
    }

    /**
     * View all recipes I posted
     */
    public void viewMyRecipes() {
        User currentUser = firebase.getCurrentUser();
        if (currentUser == null) {
            System.out.println("ERROR: You must be logged in!");
            return;
        }

        List<String> myRecipeIds = currentUser.getMyRecipeIds();

        if (myRecipeIds.isEmpty()) {
            System.out.println("You haven't posted any recipes yet.");
            return;
        }

        System.out.println("\nMY RECIPES:");
        for (String recipeId : myRecipeIds) {
            Recipe recipe = firebase.getRecipeById(recipeId);
            if (recipe != null) {
                System.out.println("  • " + recipe);
            }
        }
    }

    /**
     * View bookmarked recipes
     */
    public void viewBookmarks() {
        User currentUser = firebase.getCurrentUser();
        if (currentUser == null) {
            System.out.println("ERROR: You must be logged in!");
            return;
        }

        Set<String> bookmarks = currentUser.getBookmarkedRecipeIds();

        if (bookmarks.isEmpty()) {
            System.out.println("You haven't bookmarked any recipes yet.");
            return;
        }

        System.out.println("\n===== MY BOOKMARKS =====");
        for (String recipeId : bookmarks) {
            Recipe recipe = firebase.getRecipeById(recipeId);
            if (recipe != null) {
                System.out.println("  • " + recipe);
            }
        }
    }

    /**
     * Edit one of my recipes
     */
    public void editMyRecipe() {
        User currentUser = firebase.getCurrentUser();
        if (currentUser == null) {
            System.out.println("ERROR: You must be logged in!");
            return;
        }

        List<String> myRecipeIds = currentUser.getMyRecipeIds();

        if (myRecipeIds.isEmpty()) {
            System.out.println("You haven't posted any recipes yet.");
            return;
        }

        System.out.println("\nYOUR RECIPES:");
        List<Recipe> myRecipes = new ArrayList<>();
        for (int i = 0; i < myRecipeIds.size(); i++) {
            Recipe r = firebase.getRecipeById(myRecipeIds.get(i));
            if (r != null) {
                myRecipes.add(r);
                System.out.println((i+1) + ". " + r.getTitle());
            }
        }

        System.out.print("\nSelect recipe to edit (or 0 to cancel): ");
        int choice = scanner.nextInt();
        scanner.nextLine();

        if (choice > 0 && choice <= myRecipes.size()) {
            Recipe recipe = myRecipes.get(choice - 1);
            System.out.println("\n[Edit feature - to be implemented]");
            System.out.println("Selected: " + recipe.getTitle());
        }
    }

    /**
     * Add a comment to a recipe
     */
    public void addCommentToRecipe(Recipe recipe) {
        User currentUser = firebase.getCurrentUser();
        if (currentUser == null || !currentUser.canPost()) {
            System.out.println("ERROR: You must be logged in to comment!");
            return;
        }

        System.out.print("Your comment: ");
        String text = scanner.nextLine();

        if (text.trim().isEmpty()) {
            System.out.println("Comment cannot be empty!");
            return;
        }

        Comment comment = new Comment(
                currentUser.getUserId(),
                currentUser.getUsername(),
                text
        );

        recipe.addComment(comment);
        firebase.updateRecipe(recipe);

        System.out.println("✓ Comment added!");
    }

    /**
     * View all comments on a recipe
     */
    public void viewComments(Recipe recipe) {
        List<Comment> comments = recipe.getComments();

        if (comments.isEmpty()) {
            System.out.println("\nNo comments yet. Be the first to comment!");
            return;
        }

        System.out.println("\n===== COMMENTS (" + comments.size() + ") =====");
        for (int i = 0; i < comments.size(); i++) {
            Comment c = comments.get(i);
            System.out.printf("\n%d. %s\n", (i+1), c.getUsername());
            System.out.println("   " + c.getText());
            System.out.println("   Posted: " + c.getTimestamp());
            if (c.isFlagged()) {
                System.out.println("   [⚠ FLAGGED FOR REVIEW]");
            }
        }
    }

    /**
     * Flag a comment as inappropriate
     */
    public void flagComment(Recipe recipe) {
        User currentUser = firebase.getCurrentUser();
        if (currentUser == null || !currentUser.canPost()) {
            System.out.println("ERROR: You must be logged in!");
            return;
        }

        List<Comment> comments = recipe.getComments();
        if (comments.isEmpty()) {
            System.out.println("No comments to flag.");
            return;
        }

        System.out.println("\nCOMMENTS:");
        for (int i = 0; i < comments.size(); i++) {
            System.out.printf("%d. %s: %s\n",
                    (i+1), comments.get(i).getUsername(), comments.get(i).getText());
        }

        System.out.print("\nFlag which comment? (0 to cancel): ");
        int choice = scanner.nextInt();
        scanner.nextLine();

        if (choice > 0 && choice <= comments.size()) {
            Comment comment = comments.get(choice - 1);
            comment.flag();
            firebase.updateRecipe(recipe);
            System.out.println("✓ Comment flagged for moderator review.");
        }
    }
}