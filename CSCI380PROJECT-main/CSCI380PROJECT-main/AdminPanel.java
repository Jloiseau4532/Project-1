import java.util.*;

public class AdminPanel {
    private FirebaseService firebase;
    private Scanner scanner;

    public AdminPanel(FirebaseService firebase, Scanner scanner) {
        this.firebase = firebase;
        this.scanner = scanner;
    }

    public void adminMenu() {
        User currentUser = firebase.getCurrentUser();
        if (currentUser == null || !currentUser.isAdmin()) {
            System.out.println("ERROR: Access denied. Admins only.");
            return;
        }

        while (true) {
            System.out.println("\n===== ADMIN PANEL =====");
            System.out.println("1. View all users");
            System.out.println("2. Manage user roles");
            System.out.println("3. System statistics");
            System.out.println("4. Back");

            System.out.print("Choose: ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            if (choice == 1) {
                viewAllUsers();
            } else if (choice == 2) {
                manageUserRoles();
            } else if (choice == 3) {
                systemStats();
            } else if (choice == 4) {
                break;
            }
        }
    }

    private void viewAllUsers() {
        System.out.println("\n[Admin feature - connect to Firebase to list users]");
    }

    private void manageUserRoles() {
        System.out.println("\n[Admin feature - connect to Firebase to manage roles]");
    }

    private void systemStats() {
        List<Recipe> all = firebase.getAllRecipes();
        System.out.println("\n===== SYSTEM STATISTICS =====");
        System.out.println("Total Recipes: " + all.size());
    }
}