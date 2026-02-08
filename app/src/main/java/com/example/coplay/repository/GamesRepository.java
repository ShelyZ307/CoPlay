package com.example.coplay.repository;

import com.example.coplay.models.Game;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class GamesRepository {
    private static GamesRepository instance;
    private List<Game> gamesList;

    // Category constants
    public static final String CATEGORY_ALL = "All";
    public static final String CATEGORY_FPS = "FPS";
    public static final String CATEGORY_MOBA = "MOBA";
    public static final String CATEGORY_BATTLE_ROYALE = "Battle Royale";
    public static final String CATEGORY_SPORTS = "Sports";
    public static final String CATEGORY_RPG = "RPG";
    public static final String CATEGORY_OTHER = "Other";

    // Known categories for filtering
    private static final Set<String> KNOWN_CATEGORIES = new HashSet<>(Arrays.asList(
            CATEGORY_FPS, CATEGORY_MOBA, CATEGORY_BATTLE_ROYALE, CATEGORY_SPORTS, CATEGORY_RPG
    ));

    private GamesRepository() {
        initializeGames();
    }

    public static synchronized GamesRepository getInstance() {
        if (instance == null) {
            instance = new GamesRepository();
        }
        return instance;
    }

    private void initializeGames() {
        gamesList = new ArrayList<>();
        gamesList.add(new Game("1", "Valorant", "FPS"));
        gamesList.add(new Game("2", "League of Legends", "MOBA"));
        gamesList.add(new Game("3", "Apex Legends", "Battle Royale"));
        gamesList.add(new Game("4", "Counter-Strike 2", "FPS"));
        gamesList.add(new Game("5", "Fortnite", "Battle Royale"));
        gamesList.add(new Game("6", "Minecraft", "Sandbox"));
        gamesList.add(new Game("7", "Overwatch 2", "FPS"));
        gamesList.add(new Game("8", "Rocket League", "Sports"));
        gamesList.add(new Game("9", "Call of Duty: Warzone", "Battle Royale"));
        gamesList.add(new Game("10", "Dota 2", "MOBA"));
        gamesList.add(new Game("11", "Rainbow Six Siege", "FPS"));
        gamesList.add(new Game("12", "FIFA 24", "Sports"));
        gamesList.add(new Game("13", "Among Us", "Party"));
        gamesList.add(new Game("14", "Destiny 2", "FPS"));
        gamesList.add(new Game("15", "Genshin Impact", "RPG"));
        gamesList.add(new Game("16", "PUBG", "Battle Royale"));
        gamesList.add(new Game("17", "World of Warcraft", "RPG"));
        gamesList.add(new Game("18", "Hearthstone", "Card Game"));
        gamesList.add(new Game("19", "Diablo IV", "RPG"));
        gamesList.add(new Game("20", "NBA 2K24", "Sports"));
    }

    public List<Game> getAllGames() {
        return new ArrayList<>(gamesList);
    }

    /**
     * Search games by name query
     */
    public List<Game> searchGames(String query) {
        List<Game> results = new ArrayList<>();
        if (query == null || query.isEmpty()) {
            return getAllGames();
        }

        String lowerQuery = query.toLowerCase();
        for (Game game : gamesList) {
            if (game.getName().toLowerCase().contains(lowerQuery)) {
                results.add(game);
            }
        }
        return results;
    }

    /**
     * Filter games by category
     */
    public List<Game> getGamesByCategory(String category) {
        if (category == null || category.equals(CATEGORY_ALL)) {
            return getAllGames();
        }

        List<Game> results = new ArrayList<>();
        for (Game game : gamesList) {
            if (category.equals(CATEGORY_OTHER)) {
                // "Other" matches any category not in the known list
                if (!KNOWN_CATEGORIES.contains(game.getCategory())) {
                    results.add(game);
                }
            } else if (game.getCategory().equalsIgnoreCase(category)) {
                results.add(game);
            }
        }
        return results;
    }

    /**
     * Search games by query and filter by category
     */
    public List<Game> searchGames(String query, String category) {
        List<Game> categoryFiltered = getGamesByCategory(category);

        if (query == null || query.isEmpty()) {
            return categoryFiltered;
        }

        List<Game> results = new ArrayList<>();
        String lowerQuery = query.toLowerCase();
        for (Game game : categoryFiltered) {
            if (game.getName().toLowerCase().contains(lowerQuery)) {
                results.add(game);
            }
        }
        return results;
    }

    /**
     * Get all unique categories
     */
    public List<String> getAllCategories() {
        Set<String> categories = new HashSet<>();
        for (Game game : gamesList) {
            categories.add(game.getCategory());
        }
        return new ArrayList<>(categories);
    }

    public Game getGameById(String gameId) {
        for (Game game : gamesList) {
            if (game.getGameId().equals(gameId)) {
                return game;
            }
        }
        return null;
    }

    public Game getGameByName(String name) {
        for (Game game : gamesList) {
            if (game.getName().equalsIgnoreCase(name)) {
                return game;
            }
        }
        return null;
    }

    public String getGameNameById(String gameId) {
        Game game = getGameById(gameId);
        return game != null ? game.getName() : "Unknown Game";
    }

    /**
     * Get games by list of IDs
     */
    public List<Game> getGamesByIds(List<String> gameIds) {
        List<Game> games = new ArrayList<>();
        if (gameIds == null) return games;

        for (String gameId : gameIds) {
            Game game = getGameById(gameId);
            if (game != null) {
                games.add(game);
            }
        }
        return games;
    }
}
