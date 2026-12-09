import java.util.*;

/**
 * MealPlanner - Plan meals for the week
 */
public class MealPlanner {
    private FirebaseService firebase;
    private Scanner scanner;
    private Map<String, List<Recipe>> weekPlan;  // Day name -> List of recipes

    // Constructor
    public MealPlanner(FirebaseService firebase, Scanner scanner) {
        this.firebase = firebase;
        this.scanner = scanner;
        this.weekPlan = new LinkedHashMap<>(); // Keeps order

        // Initialize empty week
        weekPlan.put("Monday", new ArrayList<>());
        weekPlan.put("Tuesday", new ArrayList<>());
        weekPlan.put("Wednesday", new ArrayList<>());
        weekPlan.put("Thursday", new ArrayList<>());
        weekPlan.put("Friday", new ArrayList<>());
        weekPlan.put("Saturday", new ArrayList<>());
        weekPlan.put("Sunday", new ArrayList<>());
    }

    /**
     * Main planner menu
     */
    public void plannerMenu() {
        while (true) {
            System.out.println("\nMEAL PLANNER");
            System.out.println("1. View weekly plan");
            System.out.println("2. Add meal to a day");
            System.out.println("3. Remove meal from a day");
            System.out.println("4. Generate shopping list");
            System.out.println("5. Clear plan");
            System.out.println("6. Back");

            System.out.print("Choose: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // clear newline

            if (choice == 1) {
                viewWeekPlan();
            } else if (choice == 2) {
                addMeal();
            } else if (choice == 3) {
                removeMeal();
            } else if (choice == 4) {
                makeShoppingList();
            } else if (choice == 5) {
                clearPlan();
            } else if (choice == 6) {
                break;
            }
        }
    }

    /**
     * Show the weekly meal plan
     */
    private void viewWeekPlan() {
        System.out.println("\n===== WEEKLY MEAL PLAN =====");

        boolean isEmpty = true;

        // Loop through each day
        for (String day : weekPlan.keySet()) {
            System.out.println("\n" + day + ":");

            List<Recipe> meals = weekPlan.get(day);
            if (meals.isEmpty()) {
                System.out.println("  (no meals planned)");
            } else {
                isEmpty = false;
                for (int i = 0; i < meals.size(); i++) {
                    System.out.println("  " + (i+1) + ". " + meals.get(i).getTitle());
                }
            }
        }

        if (isEmpty) {
            System.out.println("\nYour week is empty! Add some meals.");
        }
    }

    /**
     * Add a meal to a specific day
     */
    private void addMeal() {
        // Choose day
        String day = chooseDay();
        if (day == null) return;

        // Get all recipes
        List<Recipe> allRecipes = firebase.getAllRecipes();
        if (allRecipes.isEmpty()) {
            System.out.println("No recipes available!");
            return;
        }

        // Show recipes
        System.out.println("\nAvailable recipes:");
        for (int i = 0; i < allRecipes.size(); i++) {
            System.out.printf("%d. %s (%s)\n",
                    (i+1), allRecipes.get(i).getTitle(), allRecipes.get(i).getCategory());
        }

        // Choose recipe
        System.out.print("Pick recipe number: ");
        int choice = scanner.nextInt();
        scanner.nextLine();

        if (choice < 1 || choice > allRecipes.size()) {
            System.out.println("Invalid choice!");
            return;
        }

        Recipe selected = allRecipes.get(choice - 1);
        weekPlan.get(day).add(selected);

        System.out.println("✓ Added " + selected.getTitle() + " to " + day);
    }

    /**
     * Remove a meal from a day
     */
    private void removeMeal() {
        // Choose day
        String day = chooseDay();
        if (day == null) return;

        List<Recipe> meals = weekPlan.get(day);

        if (meals.isEmpty()) {
            System.out.println("No meals on " + day);
            return;
        }

        // Show meals for that day
        System.out.println("\nMeals on " + day + ":");
        for (int i = 0; i < meals.size(); i++) {
            System.out.println((i+1) + ". " + meals.get(i).getTitle());
        }

        // Choose which to remove
        System.out.print("Remove which meal? ");
        int choice = scanner.nextInt();
        scanner.nextLine();

        if (choice < 1 || choice > meals.size()) {
            System.out.println("Invalid choice!");
            return;
        }

        Recipe removed = meals.remove(choice - 1);
        System.out.println("Removed " + removed.getTitle());
    }

    /**
     * Generate shopping list from all meals
     */
    private void makeShoppingList() {
        Map<String, Integer> ingredientCounts = new HashMap<>();

        // Collect all ingredients from the week
        for (List<Recipe> dayMeals : weekPlan.values()) {
            for (Recipe recipe : dayMeals) {
                for (String ingredient : recipe.getIngredients()) {
                    int count = ingredientCounts.getOrDefault(ingredient, 0);
                    ingredientCounts.put(ingredient, count + 1);
                }
            }
        }

        // Check if empty
        if (ingredientCounts.isEmpty()) {
            System.out.println("No meals planned, so no shopping list!");
            return;
        }

        // Display shopping list
        System.out.println("\nSHOPPING LIST");

        // Sort alphabetically
        List<String> sortedIngredients = new ArrayList<>(ingredientCounts.keySet());
        Collections.sort(sortedIngredients);

        for (String ingredient : sortedIngredients) {
            int count = ingredientCounts.get(ingredient);
            if (count > 1) {
                System.out.println("* " + ingredient + " (needed " + count + " times)");
            } else {
                System.out.println("* " + ingredient);
            }
        }

        System.out.println("\nTotal items: " + ingredientCounts.size());
    }

    /**
     * Clear the entire meal plan
     */
    private void clearPlan() {
        System.out.print("Clear entire week? (yes/no): ");
        String confirm = scanner.nextLine();

        if (confirm.equalsIgnoreCase("yes")) {
            for (List<Recipe> dayMeals : weekPlan.values()) {
                dayMeals.clear();
            }
            System.out.println("Week cleared");
        }
    }

    /**
     * Helper method to choose a day of the week
     */
    private String chooseDay() {
        System.out.println("\nChoose day:");
        String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday",
                "Friday", "Saturday", "Sunday"};

        for (int i = 0; i < days.length; i++) {
            System.out.println((i+1) + ". " + days[i]);
        }

        System.out.print("Pick day (1-7): ");
        int choice = scanner.nextInt();
        scanner.nextLine(); // clear newline

        if (choice < 1 || choice > 7) {
            System.out.println("Invalid choice!");
            return null;
        }

        return days[choice - 1];
    }
}