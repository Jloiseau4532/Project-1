import java.util.*;

/**
 * Simple in-memory recipe manager. Keys recipes by lowercase name.
 * If your original project used IDs or a different scheme, adapt accordingly.
 */
public class RecipeManager {
    // store recipes keyed by lowercase name
    private Map<String, Recipe> recipes = new HashMap<>();

    public RecipeManager() {
    }

    public boolean addRecipe(Recipe r) {
        if (r == null || r.getName() == null) return false;
        String key = r.getName().trim().toLowerCase();
        if (key.isEmpty()) return false;
        recipes.put(key, r);
        return true;
    }

    public boolean recipeExists(String name) {
        if (name == null) return false;
        return recipes.containsKey(name.trim().toLowerCase());
    }

    public Recipe getRecipeByName(String name) {
        if (name == null) return null;
        return recipes.get(name.trim().toLowerCase());
    }

    public boolean deleteRecipe(String name) {
        if (name == null) return false;
        return recipes.remove(name.trim().toLowerCase()) != null;
    }

    /**
     * Return an unmodifiable map view of all recipes.
     */
    public Map<String, Recipe> getAllRecipes() {
        return Collections.unmodifiableMap(recipes);
    }

    /**
     * Simple search by name substring (case-insensitive). Returns matching recipes.
     */
    public List<Recipe> searchByName(String query) {
        List<Recipe> out = new ArrayList<>();
        if (query == null || query.trim().isEmpty()) return out;
        String q = query.trim().toLowerCase();
        for (Recipe r : recipes.values()) {
            if (r.getName().toLowerCase().contains(q)) out.add(r);
        }
        return out;
    }

    /**
     * Print flagged comments across recipes.
     */
    public void displayFlaggedComments() {
        boolean any = false;
        for (Recipe r : recipes.values()) {
            for (Comment c : r.getComments()) {
                if (c.isFlagged()) {
                    System.out.println("Recipe: " + r.getName() + " | " + c.toString());
                    any = true;
                }
            }
        }
        if (!any) {
            System.out.println("No flagged comments.");
        }
    }

    /**
     * Convenience method to add sample data so the UI isn't empty.
     */
    public void addSampleData() {
        Recipe r1 = new Recipe("Simple Omelette", Arrays.asList("2 eggs", "Salt", "Butter"), "Beat eggs, cook in pan.");
        r1.setDifficulty("Easy"); r1.setPrepTimeMinutes(10); r1.rate(4.0); r1.rate(5.0);
        r1.addComment(new Comment("alice", "Tastes great!"));
        r1.addComment(new Comment("bob", "Used milk, turned out perfect."));

        Recipe r2 = new Recipe("Peanut Butter Shake", Arrays.asList("Milk", "Peanut butter", "Protein powder"),
                "Blend all ingredients until smooth.");
        r2.setDifficulty("Easy"); r2.setPrepTimeMinutes(5); r2.rate(5.0);

        addRecipe(r1);
        addRecipe(r2);
    }

    public void listAllRecipes() {
        if (recipes.isEmpty()) {
            System.out.println("No recipes available.");
            return;
        }
        int i = 1;
        for (Recipe r : recipes.values()) {
            System.out.println(i++ + ". " + r.toString());
        }
    }
}
