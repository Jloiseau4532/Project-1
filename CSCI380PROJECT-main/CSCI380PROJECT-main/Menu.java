import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Menu {
    private Scanner scanner = new Scanner(System.in);
    private RecipeManager recipeManager = new RecipeManager();
    // keep an in-memory list of users for demo
    private List<User> users = new ArrayList<>();

    public Menu() {
        // create a default admin account and demo users
        users.add(new User("admin", "admin", UserRole.ADMIN));
        users.add(new User("mod", "mod", UserRole.MODERATOR));
        users.add(new User("alice", "password", UserRole.USER));
        users.add(new User("bob", "password", UserRole.USER));

        // sample recipes
        recipeManager.addSampleData();
    }

    public void start() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- Welcome to MealPlanner ---");
            System.out.println("[1] Login");
            System.out.println("[2] Register");
            System.out.println("[0] Exit");
            System.out.print("Choice: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> loginFlow();
                case "2" -> registerFlow();
                case "0" -> { running = false; System.out.println("Goodbye."); }
                default -> System.out.println("Invalid selection.");
            }
        }
    }

    private void registerFlow() {
        System.out.print("Choose username: ");
        String username = scanner.nextLine().trim();
        if (findUser(username) != null) {
            System.out.println("Username already exists.");
            return;
        }
        System.out.print("Choose password: ");
        String password = scanner.nextLine();
        users.add(new User(username, password, UserRole.USER));
        System.out.println("Registered! Please login.");
    }

    private void loginFlow() {
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine();
        User user = findUser(username);
        if (user == null || !user.checkPassword(password)) {
            System.out.println("Invalid credentials.");
            return;
        }
        System.out.println("Welcome, " + user.getUsername() + " (" + user.getRole() + ")");
        switch (user.getRole()) {
            case ADMIN -> {
                AdminDashboard admin = new AdminDashboard(recipeManager, users);
                admin.display();
            }
            case MODERATOR -> moderatorMenu(user);
            case USER -> userMenu(user);
            default -> userMenu(user);
        }
    }

    private void moderatorMenu(User u) {
        while (true) {
            System.out.println("\n--- MODERATOR MENU ---");
            System.out.println("[1] View flagged comments");
            System.out.println("[2] Unflag comment (by recipe & author)");
            System.out.println("[0] Logout");
            System.out.print("Choice: ");
            String ch = scanner.nextLine().trim();
            switch (ch) {
                case "1" -> recipeManager.displayFlaggedComments();
                case "2" -> unflagCommentFlow();
                case "0" -> { return; }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void unflagCommentFlow() {
        System.out.print("Enter recipe name: ");
        String recipeName = scanner.nextLine().trim();
        Recipe r = recipeManager.getRecipeByName(recipeName);
        if (r == null) {
            System.out.println("Recipe not found.");
            return;
        }
        System.out.println("Flagged comments for " + r.getName() + ":");
        List<Comment> flagged = new ArrayList<>();
        for (Comment c : r.getComments()) {
            if (c.isFlagged()) flagged.add(c);
        }
        if (flagged.isEmpty()) {
            System.out.println("No flagged comments.");
            return;
        }
        int idx = 1;
        for (Comment c : flagged) {
            System.out.println((idx++) + ") " + c.toString());
        }
        System.out.print("Choose number to unflag or 0 to cancel: ");
        String s = scanner.nextLine().trim();
        try {
            int n = Integer.parseInt(s);
            if (n <= 0 || n > flagged.size()) {
                System.out.println("Cancelled.");
                return;
            }
            flagged.get(n - 1).setFlagged(false);
            System.out.println("Comment unflagged.");
        } catch (NumberFormatException ex) {
            System.out.println("Invalid input.");
        }
    }

    private void userMenu(User currentUser) {
        while (true) {
            System.out.println("\n--- USER MENU ---");
            System.out.println("[1] List all recipes");
            System.out.println("[2] Search recipes by name");
            System.out.println("[3] View recipe details");
            System.out.println("[4] Bookmark a recipe");
            System.out.println("[5] View my bookmarks");
            System.out.println("[6] Remove a bookmark");
            System.out.println("[7] Logout");
            System.out.print("Choice: ");
            String ch = scanner.nextLine().trim();
            switch (ch) {
                case "1" -> recipeManager.listAllRecipes();
                case "2" -> searchFlow();
                case "3" -> viewRecipeDetailsFlow(currentUser);
                case "4" -> handleBookmark(currentUser);
                case "5" -> handleViewBookmarks(currentUser);
                case "6" -> handleRemoveBookmark(currentUser);
                case "7" -> { return; }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void searchFlow() {
        System.out.print("Enter search query: ");
        String q = scanner.nextLine().trim();
        List<Recipe> results = recipeManager.searchByName(q);
        if (results.isEmpty()) {
            System.out.println("No matches.");
            return;
        }
        System.out.println("Results:");
        int i = 1;
        for (Recipe r : results) System.out.println((i++) + ") " + r.toString());
    }

    private void viewRecipeDetailsFlow(User currentUser) {
        System.out.print("Enter recipe name: ");
        String name = scanner.nextLine().trim();
        Recipe r = recipeManager.getRecipeByName(name);
        if (r == null) {
            System.out.println("Recipe not found.");
            return;
        }
        System.out.println("\n--- " + r.getName() + " ---");
        System.out.println("Ingredients: " + r.getIngredients());
        System.out.println("Instructions: " + r.getInstructions());
        System.out.println("Difficulty: " + r.getDifficulty());
        System.out.println("Prep time (mins): " + r.getPrepTimeMinutes());
        System.out.println("Avg rating: " + String.format("%.2f", r.getAverageRating()));
        System.out.println("\nComments:");
        List<Comment> comments = r.getComments();
        if (comments.isEmpty()) {
            System.out.println(" (no comments)");
        } else {
            for (Comment c : comments) System.out.println(" - " + c.toString());
        }

        System.out.println("\nActions:");
        System.out.println("[1] Add comment");
        System.out.println("[2] Flag a comment");
        System.out.println("[3] Rate recipe");
        System.out.println("[0] Back");
        System.out.print("Choice: ");
        String a = scanner.nextLine().trim();
        switch (a) {
            case "1" -> {
                System.out.print("Enter comment: ");
                String text = scanner.nextLine();
                r.addComment(new Comment(currentUser.getUsername(), text));
                System.out.println("Comment added.");
            }
            case "2" -> {
                System.out.print("Enter the exact author of the comment to flag: ");
                String author = scanner.nextLine().trim();
                boolean found = false;
                for (Comment c : r.getComments()) {
                    if (c.getAuthor().equalsIgnoreCase(author)) {
                        c.setFlagged(true);
                        found = true;
                    }
                }
                System.out.println(found ? "Comment(s) flagged." : "No comment by that author found.");
            }
            case "3" -> {
                System.out.print("Enter rating (0-5): ");
                try {
                    double val = Double.parseDouble(scanner.nextLine().trim());
                    if (val < 0 || val > 5) System.out.println("Rating must be 0-5.");
                    else {
                        r.rate(val);
                        System.out.println("Thanks for rating!");
                    }
                } catch (NumberFormatException ex) {
                    System.out.println("Invalid number.");
                }
            }
            case "0" -> { /* back */ }
            default -> System.out.println("Invalid action.");
        }
    }

    // Bookmark handlers
    private void handleBookmark(User currentUser) {
        System.out.print("Enter recipe name to bookmark: ");
        String recipeName = scanner.nextLine().trim();
        if (recipeManager.recipeExists(recipeName)) {
            currentUser.bookmarkRecipe(recipeName);
            System.out.println("Bookmarked: " + recipeName);
        } else {
            System.out.println("Recipe not found: " + recipeName);
        }
    }

    private void handleViewBookmarks(User currentUser) {
        System.out.println("\nYour Bookmarks:");
        if (currentUser.getBookmarks().isEmpty()) {
            System.out.println(" (no bookmarks)");
            return;
        }
        int i = 1;
        for (String b : currentUser.getBookmarks()) {
            System.out.println((i++) + ". " + b);
        }
    }

    private void handleRemoveBookmark(User currentUser) {
        System.out.print("Enter recipe name to remove from bookmarks: ");
        String recipeName = scanner.nextLine().trim();
        if (currentUser.getBookmarks().contains(recipeName)) {
            currentUser.removeBookmark(recipeName);
            System.out.println("Removed bookmark: " + recipeName);
        } else {
            System.out.println("Bookmark not found: " + recipeName);
        }
    }

    // Utility: find a user object by username (case-insensitive)
    private User findUser(String username) {
        if (username == null) return null;
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username)) return u;
        }
        return null;
    }
}
