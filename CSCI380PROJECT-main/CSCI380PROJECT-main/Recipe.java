// Replace or merge with your existing Recipe.java
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Recipe {
    private String recipeId;
    private String title;
    private String authorId;      // id of the user who created it
    private String authorName;    // display name (used by getAuthorName)
    private boolean flagged;
    private String flagReason;
    private List<Comment> comments;

    public Recipe() {
        comments = new ArrayList<>();
    }

    public Recipe(String recipeId, String title, String authorId, String authorName) {
        this.recipeId = recipeId;
        this.title = title;
        this.authorId = authorId;
        this.authorName = authorName;
        this.flagged = false;
        this.flagReason = null;
        this.comments = new ArrayList<>();
    }

    public String getRecipeId() {
        return recipeId;
    }

    public void setRecipeId(String id) {
        this.recipeId = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String t) {
        this.title = t;
    }

    public String getAuthorId() {
        return authorId;
    }

    public void setAuthorId(String id) {
        this.authorId = id;
    }

    /**
     * Returns a display name for the recipe author.
     * If your app stores a userId only, you can keep this method and populate authorName
     * when constructing a Recipe (e.g., by looking up user info at read time).
     */
    public String getAuthorName() {
        return authorName != null ? authorName : authorId;
    }

    public void setAuthorName(String name) {
        this.authorName = name;
    }

    public boolean isFlagged() {
        return flagged;
    }

    public void flag(String reason) {
        this.flagged = true;
        this.flagReason = reason;
    }

    public void unflag() {
        this.flagged = false;
        this.flagReason = null;
    }

    public String getFlagReason() {
        return flagReason;
    }

    public List<Comment> getComments() {
        return comments;
    }

    public void addComment(Comment c) {
        if (comments == null) comments = new ArrayList<>();
        comments.add(c);
    }

    /**
     * Remove a comment by its id. Returns true if removed.
     */
    public boolean removeComment(String commentId) {
        if (comments == null) return false;
        Iterator<Comment> it = comments.iterator();
        while (it.hasNext()) {
            Comment c = it.next();
            if (c != null && commentId != null && commentId.equals(c.getCommentId())) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    /**
     * Convenience: get a comment by id (or null if not found)
     */
    public Comment getCommentById(String commentId) {
        if (comments == null) return null;
        for (Comment c : comments) {
            if (c != null && commentId != null && commentId.equals(c.getCommentId())) {
                return c;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return "Recipe{" +
                "recipeId='" + recipeId + '\'' +
                ", title='" + title + '\'' +
                ", authorId='" + authorId + '\'' +
                ", authorName='" + authorName + '\'' +
                ", flagged=" + flagged +
                ", flagReason='" + flagReason + '\'' +
                ", comments=" + comments +
                '}';
    }
}
