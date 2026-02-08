package com.example.coplay.models;

/**
 * Represents a pending guild invitation.
 * Mirrors the FriendRequest pattern: pending → accepted/declined.
 */
public class GuildInvite {
    public static final String STATUS_PENDING = "pending";
    public static final String STATUS_ACCEPTED = "accepted";
    public static final String STATUS_DECLINED = "declined";

    private String inviteId;
    private String guildId;
    private String guildName;
    private String fromUserId;
    private String fromUsername;
    private String toUserId;
    private String status;
    private long timestamp;

    public GuildInvite() {
    }

    public GuildInvite(String inviteId, String guildId, String guildName,
                       String fromUserId, String fromUsername, String toUserId,
                       String status, long timestamp) {
        this.inviteId = inviteId;
        this.guildId = guildId;
        this.guildName = guildName;
        this.fromUserId = fromUserId;
        this.fromUsername = fromUsername;
        this.toUserId = toUserId;
        this.status = status;
        this.timestamp = timestamp;
    }

    public String getInviteId() {
        return inviteId;
    }

    public void setInviteId(String inviteId) {
        this.inviteId = inviteId;
    }

    public String getGuildId() {
        return guildId;
    }

    public void setGuildId(String guildId) {
        this.guildId = guildId;
    }

    public String getGuildName() {
        return guildName;
    }

    public void setGuildName(String guildName) {
        this.guildName = guildName;
    }

    public String getFromUserId() {
        return fromUserId;
    }

    public void setFromUserId(String fromUserId) {
        this.fromUserId = fromUserId;
    }

    public String getFromUsername() {
        return fromUsername;
    }

    public void setFromUsername(String fromUsername) {
        this.fromUsername = fromUsername;
    }

    public String getToUserId() {
        return toUserId;
    }

    public void setToUserId(String toUserId) {
        this.toUserId = toUserId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
