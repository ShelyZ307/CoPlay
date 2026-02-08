package com.example.coplay.repository;

import com.example.coplay.models.FriendRequest;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FriendsRepository {
    private static FriendsRepository instance;
    private final DatabaseReference friendRequestsRef;
    private final DatabaseReference friendsRef;

    private FriendsRepository() {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        friendRequestsRef = database.getReference("friendRequests");
        friendsRef = database.getReference("friends");
    }

    public static synchronized FriendsRepository getInstance() {
        if (instance == null) {
            instance = new FriendsRepository();
        }
        return instance;
    }

    public void sendFriendRequest(String fromUserId, String fromUsername, String toUserId, DataCallback<Boolean> callback) {
        hasPendingRequestBetween(fromUserId, toUserId, new DataCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean hasPending) {
                if (hasPending) {
                    callback.onError("A friend request already exists between these users");
                    return;
                }

                areFriends(fromUserId, toUserId, new DataCallback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean areFriends) {
                        if (areFriends) {
                            callback.onError("Users are already friends");
                            return;
                        }

                        String requestId = friendRequestsRef.push().getKey();
                        if (requestId == null) {
                            callback.onError("Failed to generate request ID");
                            return;
                        }

                        FriendRequest request = new FriendRequest(
                                requestId,
                                fromUserId,
                                fromUsername,
                                toUserId,
                                FriendRequest.STATUS_PENDING,
                                System.currentTimeMillis()
                        );

                        Map<String, Object> requestMap = new HashMap<>();
                        requestMap.put("requestId", request.getRequestId());
                        requestMap.put("fromUserId", request.getFromUserId());
                        requestMap.put("fromUsername", request.getFromUsername());
                        requestMap.put("toUserId", request.getToUserId());
                        requestMap.put("status", request.getStatus());
                        requestMap.put("timestamp", request.getTimestamp());

                        friendRequestsRef.child(requestId).setValue(requestMap)
                                .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                                .addOnFailureListener(e -> callback.onError(e.getMessage()));
                    }

                    @Override
                    public void onError(String error) {
                        callback.onError(error);
                    }
                });
            }

            @Override
            public void onError(String error) {
                callback.onError(error);
            }
        });
    }

    public void acceptFriendRequest(String requestId, String userId, String friendId, DataCallback<Boolean> callback) {
        friendRequestsRef.child(requestId).child("status").setValue(FriendRequest.STATUS_ACCEPTED)
                .addOnSuccessListener(aVoid -> {
                    addFriendship(userId, friendId, callback);
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    private void addFriendship(String userId, String friendId, DataCallback<Boolean> callback) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("friends/" + userId + "/" + friendId, true);
        updates.put("friends/" + friendId + "/" + userId, true);

        FirebaseDatabase.getInstance().getReference().updateChildren(updates)
                .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void declineFriendRequest(String requestId, DataCallback<Boolean> callback) {
        friendRequestsRef.child(requestId).child("status").setValue(FriendRequest.STATUS_DECLINED)
                .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void getFriendRequests(String userId, DataCallback<List<FriendRequest>> callback) {
        friendRequestsRef.orderByChild("toUserId").equalTo(userId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        List<FriendRequest> requests = new ArrayList<>();
                        for (DataSnapshot requestSnapshot : snapshot.getChildren()) {
                            FriendRequest request = requestSnapshot.getValue(FriendRequest.class);
                            if (request != null && FriendRequest.STATUS_PENDING.equals(request.getStatus())) {
                                requests.add(request);
                            }
                        }
                        callback.onSuccess(requests);
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        callback.onError(error.getMessage());
                    }
                });
    }

    public void getFriends(String userId, DataCallback<List<String>> callback) {
        friendsRef.child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                List<String> friendIds = new ArrayList<>();
                for (DataSnapshot friendSnapshot : snapshot.getChildren()) {
                    friendIds.add(friendSnapshot.getKey());
                }
                callback.onSuccess(friendIds);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                callback.onError(error.getMessage());
            }
        });
    }

    public void areFriends(String userId, String otherUserId, DataCallback<Boolean> callback) {
        friendsRef.child(userId).child(otherUserId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                callback.onSuccess(snapshot.exists());
            }

            @Override
            public void onCancelled(DatabaseError error) {
                callback.onError(error.getMessage());
            }
        });
    }

    public void hasPendingRequest(String fromUserId, String toUserId, DataCallback<Boolean> callback) {
        friendRequestsRef.orderByChild("fromUserId").equalTo(fromUserId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        for (DataSnapshot requestSnapshot : snapshot.getChildren()) {
                            FriendRequest request = requestSnapshot.getValue(FriendRequest.class);
                            if (request != null &&
                                request.getToUserId().equals(toUserId) &&
                                FriendRequest.STATUS_PENDING.equals(request.getStatus())) {
                                callback.onSuccess(true);
                                return;
                            }
                        }
                        callback.onSuccess(false);
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        callback.onError(error.getMessage());
                    }
                });
    }

    public void hasPendingRequestBetween(String userId1, String userId2, DataCallback<Boolean> callback) {
        friendRequestsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                for (DataSnapshot requestSnapshot : snapshot.getChildren()) {
                    FriendRequest request = requestSnapshot.getValue(FriendRequest.class);
                    if (request != null && FriendRequest.STATUS_PENDING.equals(request.getStatus())) {
                        if ((request.getFromUserId().equals(userId1) && request.getToUserId().equals(userId2)) ||
                            (request.getFromUserId().equals(userId2) && request.getToUserId().equals(userId1))) {
                            callback.onSuccess(true);
                            return;
                        }
                    }
                }
                callback.onSuccess(false);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                callback.onError(error.getMessage());
            }
        });
    }

    public void removeFriend(String userId, String friendId, DataCallback<Boolean> callback) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("friends/" + userId + "/" + friendId, null);
        updates.put("friends/" + friendId + "/" + userId, null);

        FirebaseDatabase.getInstance().getReference().updateChildren(updates)
                .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void getFriendIds(String currentUserId, DataCallback<List<String>> callback) {
        getFriends(currentUserId, callback);
    }

    public interface DataCallback<T> {
        void onSuccess(T data);
        void onError(String error);
    }
}
