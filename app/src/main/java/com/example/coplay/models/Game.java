package com.example.coplay.models;

public class Game {
    private String gameId;
    private String name;
    private String category;

    public Game() {
    }

    public Game(String gameId, String name, String category) {
        this.gameId = gameId;
        this.name = name;
        this.category = category;
    }

    public String getGameId() {
        return gameId;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
