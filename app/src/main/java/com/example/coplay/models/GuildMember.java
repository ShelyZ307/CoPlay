package com.example.coplay.models;

/**
 * Helper class to display guild members with their user info and role.
 */
public class GuildMember {
    private String userId;
    private String username;
    private String role;
    private int avatarId;

    public GuildMember() {
    }

    public GuildMember(String userId, String username, String role) {
        this.userId = userId;
        this.username = username;
        this.role = role;
    }

    public GuildMember(String userId, String username, String role, int avatarId) {
        this.userId = userId;
        this.username = username;
        this.role = role;
        this.avatarId = avatarId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public int getAvatarId() {
        return avatarId;
    }

    public void setAvatarId(int avatarId) {
        this.avatarId = avatarId;
    }

    public String getRoleDisplayName() {
        if (role == null) return "Member";
        switch (role) {
            case Guild.ROLE_MASTER:
                return "Guild Master";
            case Guild.ROLE_MANAGER:
                return "Manager";
            case Guild.ROLE_MEMBER:
            default:
                return "Member";
        }
    }
}
