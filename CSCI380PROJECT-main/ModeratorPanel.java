import java.util.*;

/**
 * ModeratorPanel - Tools for moderators to manage content
 */
public class ModeratorPanel {
    private FirebaseService firebase;
    private Scanner scanner;

    public ModeratorPanel(FirebaseService firebase, Scanner scanner) {
        this.firebase = firebase;
        this.scanner = scanner;
    }

    /**
     * Main moderator menu
     */
    public void moderatorMenu() {
        User currentUser = firebase.getCurrentUser();
        if (currentUser == null || !currentUser.canModerate()) {
            System.out.println("ERROR: Access denied. Moderators only.");
            return;
        }

        while (true) {
            System.out.println("\n===== MODERATOR PANEL =====");
            System.out.println("1. Review flagged recipes");
            System.out.println("2. Review flagged comments");
            System.out.println("3. Delete recipe");
            System.out.println("4. Remove comment");
            System.out.println("5. View all recipes");
            System.out.println("6. Back");

            System.out.print("Choose: ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            if (choice == 1) {
                reviewFlaggedRecipes();
            } else if (choice == 2) {
                reviewFlaggedComments();
            } else if (choice == 3) {
                deleteRecipe();
            } else if (choice == 4) {
                removeComment();
            } else if (choice == 5) {
                viewAllRecipes();
            } else if (choice == 6) {
                break;
            }
        }
    }

    /**
     * Review recipes that have been flagged
     */
    private void reviewFlaggedRecipes() {
        List<Recipe> flagged = firebase.getFlaggedRecipes();

        if (flagged.isEmpty()) {
            System.out.println("No flagged recipes!");
            return;
        }

        System.out.println("\n===== FLAGGED RECIPES =====");
        for (int i = 0; i < flagged.size(); i++) {
            Recipe r = flagged.get(i);
            System.out.printf("%d. %s\n", (i+1), r.getAuthorName());
            System.out.println("   Reason: " + r.getFlagReason());
            System.out.println("   By: " + r.getAuthorName());
        }

        System.out.print("\nSelect recipe to review (or 0 to go back): ");
        int choice = scanner.nextInt();
        scanner.nextLine();

        if (choice < 1 || choice > flagged.size()) {
            return;
        }

        Recipe recipe = flagged.get(choice - 1);
        reviewRecipe(recipe);
    }

    /**
     * Review a specific recipe
     */
    private void reviewRecipe(Recipe recipe) {
        System.out.println("\n===== REVIEWING RECIPE =====");
        System.out.println("Title: " + recipe.getAuthorName());
        System.out.println("Author: " + recipe.getAuthorName());
        System.out.println("Flag Reason: " + recipe.getFlagReason());

        System.out.println("\nACTIONS:");
        System.out.println("1. View full recipe");
        System.out.println("2. Remove flag (approve)");
        System.out.println("3. Delete recipe");
        System.out.println("4. Back");

        System.out.print("Choose: ");
        int choice = scanner.nextInt();
        scanner.nextLine();

        if (choice == 1) {
            // Show full recipe details
            System.out.println("\n" + "=".repeat(60));
            System.out.println("INGREDIENTS:");
            for (String ing : recipe.getIngredients()) {
                System.out.println("  • " + ing);
            }
            System.out.println("\nINSTRUCTIONS:");
            int step = 1;
            for (String inst : recipe.getInstructions()) {
                System.out.println("  " + step + ". " + inst);
                step++;
            }
            System.out.println("=".repeat(60));

            // Show menu again
            reviewRecipe(recipe);
        } else if (choice == 2) {
            recipe.unflag();
            firebase.updateRecipe(recipe);
            System.out.println("✓ Flag removed. Recipe approved.");
        } else if (choice == 3) {
            System.out.print("Confirm delete? (yes/no): ");
            if (scanner.nextLine().equalsIgnoreCase("yes")) {
                firebase.deleteRecipe(recipe.getRecipeId());
                System.out.println("✓ Recipe deleted!");
            }
        }
    }

    /**
     * Review flagged comments
     */
    private void reviewFlaggedComments() {
        List<Recipe> allRecipes = firebase.getAllRecipes();
        List<Comment> flaggedComments = new ArrayList<>();
        Map<Comment, Recipe> commentToRecipe = new HashMap<>();

        // Collect all flagged comments
        for (Recipe recipe : allRecipes) {
            for (Comment comment : recipe.getComments()) {
                if (comment.isFlagged()) {
                    flaggedComments.add(comment);
                    commentToRecipe.put(comment, recipe);
                }
            }
        }

        if (flaggedComments.isEmpty()) {
            System.out.println("No flagged comments!");
            return;
        }

        System.out.println("\n===== FLAGGED COMMENTS =====");
        for (int i = 0; i < flaggedComments.size(); i++) {
            Comment c = flaggedComments.get(i);
            Recipe r = commentToRecipe.get(c);
            System.out.printf("%d. %s on '%s'\n", (i+1), c.getUsername(), r.getAuthorName());
            System.out.println("   Comment: " + c.getText());
        }

        System.out.print("\nSelect comment to review (or 0 to go back): ");
        int choice = scanner.nextInt();
        scanner.nextLine();

        if (choice < 1 || choice > flaggedComments.size()) {
            return;
        }

        Comment comment = flaggedComments.get(choice - 1);
        Recipe recipe = commentToRecipe.get(comment);

        System.out.println("\nACTIONS:");
        System.out.println("1. Remove flag (approve)");
        System.out.println("2. Delete comment");

        System.out.print("Choose: ");
        int action = scanner.nextInt();
        scanner.nextLine();

        if (action == 1) {
            comment.unflag();
            firebase.updateRecipe(recipe);
            System.out.println("✓ Flag removed. Comment approved.");
        } else if (action == 2) {
            recipe.removeComment(comment.getCommentId());
            firebase.updateRecipe(recipe);
            System.out.println("✓ Comment deleted!");
        }
    }

    /**
     * Delete any recipe
     */
    private void deleteRecipe() {
        System.out.print("Enter Recipe ID to delete: ");
        String recipeId = scanner.nextLine();

        Recipe recipe = firebase.getRecipeById(recipeId);
        if (recipe == null) {
            System.out.println("Recipe not found!");
            return;
        }

        System.out.println("Recipe: " + recipe.getAuthorName());
        System.out.print("Confirm delete? (yes/no): ");

        if (scanner.nextLine().equalsIgnoreCase("yes")) {
            firebase.deleteRecipe(recipeId);
            System.out.println("✓ Recipe deleted!");
        }
    }

    /**
     * Remove a comment from any recipe
     */
    private void removeComment() {
        System.out.print("Enter Recipe ID: ");
        String recipeId = scanner.nextLine();

        Recipe recipe = firebase.getRecipeById(recipeId);
        if (recipe == null) {
            System.out.println("Recipe not found!");
            return;
        }

        List<Comment> comments = recipe.getComments();
        if (comments.isEmpty()) {
            System.out.println("No comments on this recipe.");
            return;
        }

        System.out.println("\nCOMMENTS:");
        for (int i = 0; i < comments.size(); i++) {
            System.out.printf("%d. %s\n", (i+1), comments.get(i));
        }

        System.out.print("Select comment to delete (or 0 to cancel): ");
        int choice = scanner.nextInt();
        scanner.nextLine();

        if (choice > 0 && choice <= comments.size()) {
            Comment comment = comments.get(choice - 1);
            recipe.removeComment(comment.getCommentId());
            firebase.updateRecipe(recipe);
            System.out.println("✓ Comment removed!");
        }
    }

    /**
     * View all recipes with moderation info
     */
    private void viewAllRecipes() {
        List<Recipe> all = firebase.getAllRecipes();

        System.out.println("\n===== ALL RECIPES =====");
        for (Recipe r : all) {
            String flagged = r.isFlagged() ? " [FLAGGED]" : "";
            System.out.printf("• %s%s\n", r, flagged);
        }

        System.out.println("\nTotal recipes: " + all.size());
    }
}