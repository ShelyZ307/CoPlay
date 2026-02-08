package com.example.coplay.repository;

import com.example.coplay.models.User;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class UserRepository {
    private static UserRepository instance;
    private final DatabaseReference usersRef;

    private UserRepository() {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        usersRef = database.getReference("users");
    }

    public static synchronized UserRepository getInstance() {
        if (instance == null) {
            instance = new UserRepository();
        }
        return instance;
    }

    public void createUser(User user, DataCallback<Boolean> callback) {
        usersRef.child(user.getUserId()).setValue(user.toMap())
                .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void getUser(String userId, DataCallback<User> callback) {
        usersRef.child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                User user = snapshot.getValue(User.class);
                if (user != null) {
                    callback.onSuccess(user);
                } else {
                    callback.onError("User not found");
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                callback.onError(error.getMessage());
            }
        });
    }

    public void updateUser(String userId, User user, DataCallback<Boolean> callback) {
        usersRef.child(userId).setValue(user.toMap())
                .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void searchUsers(String game, String platform, String playstyle,
                            String language, String availability,
                            DataCallback<List<User>> callback) {
        usersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                List<User> users = new ArrayList<>();
                for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                    User user = userSnapshot.getValue(User.class);
                    if (user != null && matchesFilters(user, game, platform, playstyle, language, availability)) {
                        users.add(user);
                    }
                }
                callback.onSuccess(users);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                callback.onError(error.getMessage());
            }
        });
    }

    private boolean matchesFilters(User user, String game, String platform, String playstyle,
                                   String language, String availability) {
        if (game != null && !game.isEmpty()) {
            if (user.getGamesIPlay() == null || !user.getGamesIPlay().contains(game)) {
                return false;
            }
        }
        if (platform != null && !platform.isEmpty()) {
            if (user.getPlatforms() == null || !user.getPlatforms().contains(platform)) {
                return false;
            }
        }
        if (playstyle != null && !playstyle.isEmpty()) {
            if (user.getPlaystyles() == null || !user.getPlaystyles().contains(playstyle)) {
                return false;
            }
        }
        if (language != null && !language.isEmpty()) {
            if (user.getLanguage() == null || !user.getLanguage().equals(language)) {
                return false;
            }
        }
        if (availability != null && !availability.isEmpty()) {
            if (user.getAvailabilities() == null || !user.getAvailabilities().contains(availability)) {
                return false;
            }
        }
        return true;
    }

    public interface DataCallback<T> {
        void onSuccess(T data);
        void onError(String error);
    }
}
