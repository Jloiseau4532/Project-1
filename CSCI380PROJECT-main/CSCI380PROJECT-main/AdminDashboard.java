import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class AdminDashboard {

    private RecipeManager recipeManager;
    private List<User> users;

    public AdminDashboard(RecipeManager recipeManager, List<User> users) {
        this.recipeManager = recipeManager;
        this.users = users;
    }

    public void display() {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n--- ADMIN DASHBOARD ---");
            System.out.println("[1] View users");
            System.out.println("[2] Toggle user role (USER <-> MODERATOR)");
            System.out.println("[3] Delete user");
            System.out.println("[4] View all recipes");
            System.out.println("[5] Delete recipe");
            System.out.println("[6] View flagged comments");
            System.out.println("[7] View a user's bookmarks");
            System.out.println("[0] Back to previous menu");
            System.out.print("Choice: ");
            String ch = sc.nextLine().trim();
            switch (ch) {
                case "1" -> viewUsers();
                case "2" -> changeUserRole(sc);
                case "3" -> deleteUser(sc);
                case "4" -> viewRecipes();
                case "5" -> deleteRecipe(sc);
                case "6" -> viewFlaggedComments();
                case "7" -> viewUserBookmarks(sc);
                case "0" -> { return; }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void viewUsers() {
        if (users == null || users.isEmpty()) {
            System.out.println("No users.");
            return;
        }
        System.out.println("\n--- USERS ---");
        for (User u : users) {
            System.out.println(" - " + u.getUsername() + " | Role: " + u.getRole());
        }
    }

    private void changeUserRole(Scanner sc) {
        System.out.print("Enter username to toggle role: ");
        String uname = sc.nextLine().trim();
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(uname)) {
                if (u.getRole() == UserRole.USER) {
                    u.setRole(UserRole.MODERATOR);
                    System.out.println(u.getUsername() + " promoted to MODERATOR.");
                } else if (u.getRole() == UserRole.MODERATOR) {
                    u.setRole(UserRole.USER);
                    System.out.println(u.getUsername() + " demoted to USER.");
                } else {
                    System.out.println("Cannot change role for: " + u.getRole());
                }
                return;
            }
        }
        System.out.println("User not found.");
    }

    private void deleteUser(Scanner sc) {
        System.out.print("Enter username to delete: ");
        String uname = sc.nextLine().trim();
        boolean removed = users.removeIf(u -> u.getUsername().equalsIgnoreCase(uname));
        System.out.println(removed ? "User removed." : "User not found.");
    }

    private void viewRecipes() {
        System.out.println("\n--- RECIPES ---");
        recipeManager.listAllRecipes();
    }

    private void deleteRecipe(Scanner sc) {
        System.out.print("Enter recipe name to delete: ");
        String r = sc.nextLine().trim();
        if (recipeManager.deleteRecipe(r)) {
            System.out.println("Recipe deleted.");
        } else {
            System.out.println("Recipe not found.");
        }
    }

    private void viewFlaggedComments() {
        System.out.println("\n--- FLAGGED COMMENTS ---");
        recipeManager.displayFlaggedComments();
    }

    private void viewUserBookmarks(Scanner sc) {
        System.out.print("Enter username: ");
        String uname = sc.nextLine().trim();
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(uname)) {
                System.out.println("Bookmarks for " + u.getUsername() + ":");
                if (u.getBookmarks().isEmpty()) {
                    System.out.println(" (none)");
                } else {
                    for (String b : u.getBookmarks()) {
                        System.out.println(" - " + b);
                    }
                }
                return;
            }
        }
        System.out.println("User not found.");
    }
}
