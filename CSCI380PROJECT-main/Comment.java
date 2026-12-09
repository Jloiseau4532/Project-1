import java.util.*;

public class Comment {
    private String commentId;
    private String userId;
    private String username;
    private String text;
    private Date timestamp;
    private boolean isFlagged;

    public Comment(String userId, String username, String text) {
        this.commentId = UUID.randomUUID().toString();
        this.userId = userId;
        this.username = username;
        this.text = text;
        this.timestamp = new Date();
        this.isFlagged = false;
    }

    public String getCommentId() {
        return commentId;
    }

    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getText() {
        return text;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public boolean isFlagged() {
        return isFlagged;
    }

    public void flag() {
        this.isFlagged = true;
    }

    public void unflag() {
        this.isFlagged = false;
    }

    @Override
    public String toString() {
        return username + ": " + text;
    }
}