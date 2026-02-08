package com.example.coplay.models;

public class ChatItem {
    private String chatId;
    private String chatName;
    private String lastMessage;
    private long lastMessageTime;
    private String chatType; // "group" or "private"
    private String otherUserId; // for private chats
    private int avatarId; // for displaying user avatar in private chats

    public ChatItem() {
    }

    public ChatItem(String chatId, String chatName, String lastMessage, long lastMessageTime, String chatType, String otherUserId) {
        this.chatId = chatId;
        this.chatName = chatName;
        this.lastMessage = lastMessage;
        this.lastMessageTime = lastMessageTime;
        this.chatType = chatType;
        this.otherUserId = otherUserId;
    }

    public ChatItem(String chatId, String chatName, String lastMessage, long lastMessageTime, String chatType, String otherUserId, int avatarId) {
        this.chatId = chatId;
        this.chatName = chatName;
        this.lastMessage = lastMessage;
        this.lastMessageTime = lastMessageTime;
        this.chatType = chatType;
        this.otherUserId = otherUserId;
        this.avatarId = avatarId;
    }

    public String getChatId() {
        return chatId;
    }

    public void setChatId(String chatId) {
        this.chatId = chatId;
    }

    public String getChatName() {
        return chatName;
    }

    public void setChatName(String chatName) {
        this.chatName = chatName;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(String lastMessage) {
        this.lastMessage = lastMessage;
    }

    public long getLastMessageTime() {
        return lastMessageTime;
    }

    public void setLastMessageTime(long lastMessageTime) {
        this.lastMessageTime = lastMessageTime;
    }

    public String getChatType() {
        return chatType;
    }

    public void setChatType(String chatType) {
        this.chatType = chatType;
    }

    public String getOtherUserId() {
        return otherUserId;
    }

    public void setOtherUserId(String otherUserId) {
        this.otherUserId = otherUserId;
    }

    public int getAvatarId() {
        return avatarId;
    }

    public void setAvatarId(int avatarId) {
        this.avatarId = avatarId;
    }
}
