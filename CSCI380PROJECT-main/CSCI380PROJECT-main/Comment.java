// Replace or merge with your existing Comment.java
public class Comment {
    private String commentId;
    private String username; // who posted the comment (may be userId or display name)
    private String text;
    private boolean flagged;
    private String flagReason;

    public Comment() { }

    public Comment(String commentId, String username, String text) {
        this.commentId = commentId;
        this.username = username;
        this.text = text;
        this.flagged = false;
        this.flagReason = null;
    }

    public String getCommentId() {
        return commentId;
    }

    public void setCommentId(String id) {
        this.commentId = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String name) {
        this.username = name;
    }

    public String getText() {
        return text;
    }

    public void setText(String t) {
        this.text = t;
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

    @Override
    public String toString() {
        return "Comment{" +
                "commentId='" + commentId + '\'' +
                ", username='" + username + '\'' +
                ", text='" + text + '\'' +
                ", flagged=" + flagged +
                ", flagReason='" + flagReason + '\'' +
                '}';
    }
}
