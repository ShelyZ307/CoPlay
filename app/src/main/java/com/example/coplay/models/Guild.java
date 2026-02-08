package com.example.coplay.models;

import java.util.HashMap;
import java.util.Map;

public class Guild {
    public static final int MAX_MEMBERS = 50;

    // Role constants
    public static final String ROLE_MASTER = "master";
    public static final String ROLE_MANAGER = "manager";
    public static final String ROLE_MEMBER = "member";

    private String guildId;
    private String name;
    private String masterId;
    private String announcement;
    private long createdAt;
    private Map<String, String> members; // userId -> role

    public Guild() {
        members = new HashMap<>();
    }

    public Guild(String guildId, String name, String masterId) {
        this.guildId = guildId;
        this.name = name;
        this.masterId = masterId;
        this.createdAt = System.currentTimeMillis();
        this.announcement = "";
        this.members = new HashMap<>();
        this.members.put(masterId, ROLE_MASTER);
    }

    // Permission checks
    public boolean canRenameGuild(String userId) {
        return ROLE_MASTER.equals(members.get(userId));
    }

    public boolean canUpdateAnnouncement(String userId) {
        String role = members.get(userId);
        return ROLE_MASTER.equals(role) || ROLE_MANAGER.equals(role);
    }

    public boolean canInviteMembers(String userId) {
        String role = members.get(userId);
        return ROLE_MASTER.equals(role) || ROLE_MANAGER.equals(role);
    }

    public boolean canRemoveMember(String actorId, String targetId) {
        String actorRole = members.get(actorId);
        String targetRole = members.get(targetId);

        if (actorRole == null || targetRole == null) return false;

        // Master can remove anyone except themselves
        if (ROLE_MASTER.equals(actorRole)) {
            return !actorId.equals(targetId);
        }

        // Manager can only remove regular members
        if (ROLE_MANAGER.equals(actorRole)) {
            return ROLE_MEMBER.equals(targetRole);
        }

        return false;
    }

    public boolean canPromoteToManager(String actorId, String targetId) {
        String actorRole = members.get(actorId);
        String targetRole = members.get(targetId);

        // Only master can promote to manager
        if (!ROLE_MASTER.equals(actorRole)) return false;

        // Can only promote regular members
        return ROLE_MEMBER.equals(targetRole);
    }

    public boolean canDemoteManager(String actorId, String targetId) {
        String actorRole = members.get(actorId);
        String targetRole = members.get(targetId);

        // Only master can demote managers
        if (!ROLE_MASTER.equals(actorRole)) return false;

        // Can only demote managers
        return ROLE_MANAGER.equals(targetRole);
    }

    public boolean isMember(String userId) {
        return members != null && members.containsKey(userId);
    }

    public boolean isFull() {
        return members != null && members.size() >= MAX_MEMBERS;
    }

    public int getMemberCount() {
        return members != null ? members.size() : 0;
    }

    // Getters and setters
    public String getGuildId() {
        return guildId;
    }

    public void setGuildId(String guildId) {
        this.guildId = guildId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMasterId() {
        return masterId;
    }

    public void setMasterId(String masterId) {
        this.masterId = masterId;
    }

    public String getAnnouncement() {
        return announcement;
    }

    public void setAnnouncement(String announcement) {
        this.announcement = announcement;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public Map<String, String> getMembers() {
        return members;
    }

    public void setMembers(Map<String, String> members) {
        this.members = members;
    }

    public String getMemberRole(String userId) {
        return members != null ? members.get(userId) : null;
    }
}
