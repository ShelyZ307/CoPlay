package com.example.coplay.models;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class User {
    private String userId;
    private String username;
    private String email;
    private int avatarId;  // Avatar drawable ID (0 = default)
    private List<String> platforms;
    private String language;
    private List<String> playstyles;
    private List<String> availabilities;
    private String bio;
    private List<String> gamesIPlay;
    private List<String> favoriteGames;
    private List<String> friends;

    public User() {
        this.platforms = new ArrayList<>();
        this.playstyles = new ArrayList<>();
        this.availabilities = new ArrayList<>();
        this.gamesIPlay = new ArrayList<>();
        this.favoriteGames = new ArrayList<>();
        this.friends = new ArrayList<>();
    }

    public User(String userId, String username, String email) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.platforms = new ArrayList<>();
        this.playstyles = new ArrayList<>();
        this.availabilities = new ArrayList<>();
        this.gamesIPlay = new ArrayList<>();
        this.favoriteGames = new ArrayList<>();
        this.friends = new ArrayList<>();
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getAvatarId() {
        return avatarId;
    }

    public void setAvatarId(int avatarId) {
        this.avatarId = avatarId;
    }

    public List<String> getPlatforms() {
        return platforms;
    }

    public void setPlatforms(List<String> platforms) {
        this.platforms = platforms;
    }

    public String getPlatform() {
        if (platforms != null && !platforms.isEmpty()) {
            return String.join(", ", platforms);
        }
        return null;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public List<String> getPlaystyles() {
        return playstyles;
    }

    public void setPlaystyles(List<String> playstyles) {
        this.playstyles = playstyles;
    }

    public String getPlaystyle() {
        if (playstyles != null && !playstyles.isEmpty()) {
            return String.join(", ", playstyles);
        }
        return null;
    }

    public List<String> getAvailabilities() {
        return availabilities;
    }

    public void setAvailabilities(List<String> availabilities) {
        this.availabilities = availabilities;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public List<String> getGamesIPlay() {
        return gamesIPlay;
    }

    public void setGamesIPlay(List<String> gamesIPlay) {
        this.gamesIPlay = gamesIPlay;
    }

    public List<String> getFavoriteGames() {
        return favoriteGames;
    }

    public void setFavoriteGames(List<String> favoriteGames) {
        this.favoriteGames = favoriteGames;
    }

    public List<String> getFriends() {
        return friends;
    }

    public void setFriends(List<String> friends) {
        this.friends = friends;
    }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("userId", userId);
        map.put("username", username);
        map.put("email", email);
        map.put("avatarId", avatarId);
        map.put("platforms", platforms);
        map.put("language", language);
        map.put("playstyles", playstyles);
        map.put("availabilities", availabilities);
        map.put("bio", bio);
        map.put("gamesIPlay", gamesIPlay);
        map.put("favoriteGames", favoriteGames);
        map.put("friends", friends);
        return map;
    }
}
