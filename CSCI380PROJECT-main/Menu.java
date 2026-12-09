import java.util.*;

/**
 * Menu - Main menu and navigation for the app
 * Now supports Guest, Registered User, Moderator, and Admin roles
 */
public class Menu {
    private Scanner scanner;
    private FirebaseService firebase;
    private RecipeManager recipeManager;
    private MealSearch mealSearch;
    private MealPlanner mealPlanner;
    private ModeratorPanel moderatorPanel;
    private AdminPanel adminPanel;

    public Menu() {
        this.scanner = new Scanner(System.in);
        this.firebase = new FirebaseService();
        this.recipeManager = new RecipeManager(firebase, scanner);
        this.mealSearch = new MealSearch(firebase, scanner, recipeManager);
        this.mealPlanner = new MealPlanner(firebase, scanner);
        this.moderatorPanel = new ModeratorPanel(firebase, scanner);
        this.adminPanel = new AdminPanel(firebase, scanner);
    }

    /**
     * Start the app
     */
    public void start() {
        System.out.println("Welcome to Recipe App!");

        if (!loginOrRegister()) {
            System.out.println("Goodbye!");
            return;
        }

        while (true) {
            showMainMenu();
        }
    }

    /**
     * Login/Register/Guest screen
     */
    private boolean loginOrRegister() {
        System.out.println("\n1. Login");
        System.out.println("2. Register");
        System.out.println("3. Continue as Guest");
        System.out.println("4. Exit");

        System.out.print("Choose: ");
        int choice = scanner.nextInt();
        scanner.nextLine();

        if (choice == 1) {
            return doLogin();
        } else if (choice == 2) {
            return doRegister();
        } else if (choice == 3) {
            return doGuestLogin();
        } else {
            return false;
        }
    }

    /**
     * Guest login
     */
    private boolean doGuestLogin() {
        if (firebase.guestLogin()) {
            System.out.println("✓ Browsing as Guest");
            System.out.println("Note: Guests can view recipes but cannot post, rate, or comment.");
            return true;
        }
        return false;
    }

    /**
     * Handle login
     */
    private boolean doLogin() {
        System.out.println("\n===== LOGIN =====");
        System.out.println("(Hint: Use admin@recipeapp.com / admin123 for admin access)");

        System.out.print("Email: ");
        String email = scanner.nextLine();

        System.out.print("Password: ");
        String password = scanner.nextLine();

        if (firebase.login(email, password)) {
            User user = firebase.getCurrentUser();
            System.out.println("✓ Login successful!");
            System.out.println("Welcome, " + user.getUsername() + " (" + user.getRole() + ")");
            return true;
        } else {
            System.out.println("✗ Login failed!");
            System.out.print("Try again? (yes/no): ");
            if (scanner.nextLine().equalsIgnoreCase("yes")) {
                return loginOrRegister();
            }
            return false;
        }
    }

    /**
     * Handle registration
     */
    private boolean doRegister() {
        System.out.println("\n===== REGISTER =====");
        System.out.print("Email: ");
        String email = scanner.nextLine();

        System.out.print("Username: ");
        String username = scanner.nextLine();

        System.out.print("Password: ");
        String password = scanner.nextLine();

        if (firebase.register(email, password, username)) {
            System.out.println("✓ Registration successful! Please login.");
            return doLogin();
        } else {
            System.out.println("✗ Registration failed!");
            return false;
        }
    }

    /**
     * Display main menu based on user role
     */
    private void showMainMenu() {
        User user = firebase.getCurrentUser();

        System.out.println("\n" + "=".repeat(50));
        System.out.println("MAIN MENU");
        if (user != null) {
            System.out.println("User: " + user.getUsername() + " [" + user.getRole() + "]");
        }
        System.out.println("=".repeat(50));

        // Options available to ALL users (including guests)
        System.out.println("1. Search Recipes");
        System.out.println("2. Browse All Recipes");
        System.out.println("3. View Random Recipe");

        // Options for REGISTERED USERS and above
        if (user != null && user.canPost()) {
            System.out.println("4. Post a Recipe");
            System.out.println("5. My Recipes");
            System.out.println("6. My Bookmarks");
            System.out.println("7. Meal Planner");
            System.out.println("8. Edit My Recipe");
            System.out.println("9. My Preferences");
        }

        // Options for MODERATORS
        if (user != null && user.canModerate()) {
            System.out.println("10. Moderator Panel");
        }

        // Options for ADMINS
        if (user != null && user.isAdmin()) {
            System.out.println("11. Admin Panel");
        }

        System.out.println("0. Logout/Exit");

        System.out.print("\nChoose: ");
        int choice = scanner.nextInt();
        scanner.nextLine();

        handleMenuChoice(choice);
    }

    /**
     * Handle menu selections
     */
    private void handleMenuChoice(int choice) {
        User user = firebase.getCurrentUser();

        switch (choice) {
            case 1:
                mealSearch.searchMenu();
                break;
            case 2:
                browseAllRecipes();
                break;
            case 3:
                viewRandomRecipe();
                break;
            case 4:
                if (user != null && user.canPost()) {
                    recipeManager.postRecipe();
                } else {
                    System.out.println("ERROR: Register to post recipes!");
                }
                break;
            case 5:
                if (user != null && user.canPost()) {
                    recipeManager.viewMyRecipes();
                }
                break;
            case 6:
                if (user != null && user.canPost()) {
                    recipeManager.viewBookmarks();
                }
                break;
            case 7:
                if (user != null && user.canPost()) {
                    mealPlanner.plannerMenu();
                }
                break;
            case 8:
                if (user != null && user.canPost()) {
                    recipeManager.editMyRecipe();
                }
                break;
            case 9:
                if (user != null && user.canPost()) {
                    userPreferences();
                }
                break;
            case 10:
                if (user != null && user.canModerate()) {
                    moderatorPanel.moderatorMenu();
                }
                break;
            case 11:
                if (user != null && user.isAdmin()) {
                    adminPanel.adminMenu();
                }
                break;
            case 0:
                doLogout();
                break;
            default:
                System.out.println("Invalid choice!");
        }
    }

    /**
     * Browse all recipes
     */
    private void browseAllRecipes() {
        List<Recipe> all = firebase.getAllRecipes();

        if (all.isEmpty()) {
            System.out.println("No recipes yet! Be the first to post.");
            return;
        }

        all.sort((r1, r2) -> Double.compare(r2.getAverageRating(), r1.getAverageRating()));

        System.out.println("\n===== ALL RECIPES =====");
        for (int i = 0; i < all.size(); i++) {
            System.out.printf("%d. %s\n", (i+1), all.get(i));
        }

        System.out.print("\nView recipe number (or 0 to go back): ");
        int choice = scanner.nextInt();
        scanner.nextLine();

        if (choice > 0 && choice <= all.size()) {
            recipeManager.showRecipe(all.get(choice - 1));
        }
    }

    /**
     * View a random recipe
     */
    private void viewRandomRecipe() {
        Recipe random = firebase.getRandomRecipe();

        if (random == null) {
            System.out.println("No recipes available yet!");
            return;
        }

        System.out.println("\n RANDOM RECIPE ");
        recipeManager.showRecipe(random);
    }

    /**
     * User dietary preferences and allergens
     */
    private void userPreferences() {
        User user = firebase.getCurrentUser();
        if (user == null) {
            return;
        }

        System.out.println("\n===== MY PREFERENCES =====");
        System.out.println("1. Set dietary preferences");
        System.out.println("2. Set allergens to avoid");
        System.out.println("3. View current preferences");
        System.out.println("4. Back");

        System.out.print("Choose: ");
        int choice = scanner.nextInt();
        scanner.nextLine();

        if (choice == 1) {
            setDietaryPreferences(user);
        } else if (choice == 2) {
            setAllergens(user);
        } else if (choice == 3) {
            viewPreferences(user);
        }
    }

    /**
     * Set dietary preferences
     */
    private void setDietaryPreferences(User user) {
        System.out.println("\nSelect dietary preferences:");
        System.out.println("Type each preference and press Enter. Type 'done' when finished.");
        System.out.println("Options: vegetarian, vegan, gluten-free, halal, dairy-free");

        while (true) {
            System.out.print("Preference: ");
            String pref = scanner.nextLine().trim();

            if (pref.equalsIgnoreCase("done")) {
                break;
            }

            if (!pref.isEmpty()) {
                user.addDietaryPreference(pref);
                System.out.println("  ✓ Added: " + pref);
            }
        }

        firebase.updateUser(user);
        System.out.println("Preferences saved!");
    }

    /**
     * Set allergens to avoid
     */
    private void setAllergens(User user) {
        System.out.println("\nSelect allergens to AVOID:");
        System.out.println("Type each allergen and press Enter. Type 'done' when finished.");
        System.out.println("Options: peanuts, shellfish, tree nuts, eggs, soy, fish");

        while (true) {
            System.out.print("Allergen: ");
            String allergen = scanner.nextLine().trim();

            if (allergen.equalsIgnoreCase("done")) {
                break;
            }

            if (!allergen.isEmpty()) {
                user.addAllergen(allergen);
                System.out.println("  ⚠ Will avoid: " + allergen);
            }
        }

        firebase.updateUser(user);
        System.out.println("Allergens saved!");
    }

    /**
     * View current preferences
     */
    private void viewPreferences(User user) {
        System.out.println("\n===== YOUR PREFERENCES =====");

        Set<String> dietary = user.getDietaryPreferences();
        if (!dietary.isEmpty()) {
            System.out.println("Dietary: " + String.join(", ", dietary));
        } else {
            System.out.println("Dietary: None set");
        }

        Set<String> allergens = user.getAllergens();
        if (!allergens.isEmpty()) {
            System.out.println("Allergens to avoid: " + String.join(", ", allergens));
        } else {
            System.out.println("Allergens: None set");
        }
    }

    /**
     * Logout
     */
    private void doLogout() {
        System.out.print("Logout? (yes/no): ");
        String confirm = scanner.nextLine();

        if (confirm.equalsIgnoreCase("yes")) {
            firebase.logout();
            System.out.println("✓ Logged out");

            if (!loginOrRegister()) {
                doExit();
            }
        }
    }

    /**
     * Exit app
     */
    private void doExit() {
        System.out.println("\n Thanks for using Recipe App! ");
        scanner.close();
        System.exit(0);
    }
}