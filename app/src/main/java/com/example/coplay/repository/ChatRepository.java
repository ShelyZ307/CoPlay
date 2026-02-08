package com.example.coplay.repository;

import com.example.coplay.models.Message;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChatRepository {
    private static ChatRepository instance;
    private final DatabaseReference groupMessagesRef;
    private final DatabaseReference privateMessagesRef;
    private final DatabaseReference groupMembersRef;
    private final DatabaseReference unreadChatsRef;
    private final DatabaseReference hiddenChatsRef;
    private final DatabaseReference deletedChatsRef;

    private ChatRepository() {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        groupMessagesRef = database.getReference("groupMessages");
        privateMessagesRef = database.getReference("privateMessages");
        groupMembersRef = database.getReference("groupMembers");
        unreadChatsRef = database.getReference("unreadChats");
        hiddenChatsRef = database.getReference("hiddenChats");
        deletedChatsRef = database.getReference("deletedChats");
    }

    public static synchronized ChatRepository getInstance() {
        if (instance == null) {
            instance = new ChatRepository();
        }
        return instance;
    }

    public String generatePrivateChatId(String userId1, String userId2) {
        if (userId1.compareTo(userId2) < 0) {
            return userId1 + "_" + userId2;
        } else {
            return userId2 + "_" + userId1;
        }
    }

    public String generateChatId(String userId1, String userId2) {
        return generatePrivateChatId(userId1, userId2);
    }

    public void getUserGroupChats(String userId, DataCallback<List<String>> callback) {
        groupMembersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                List<String> gameIds = new ArrayList<>();
                for (DataSnapshot gameSnapshot : snapshot.getChildren()) {
                    if (gameSnapshot.hasChild(userId)) {
                        gameIds.add(gameSnapshot.getKey());
                    }
                }
                callback.onSuccess(gameIds);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                callback.onError(error.getMessage());
            }
        });
    }

    public void sendGroupMessage(String gameId, String senderId, String senderUsername, String text, DataCallback<Boolean> callback) {
        String messageId = groupMessagesRef.child(gameId).push().getKey();
        if (messageId == null) {
            callback.onError("Failed to generate message ID");
            return;
        }

        Message message = new Message(messageId, senderId, senderUsername, text, System.currentTimeMillis(), gameId);
        Map<String, Object> messageMap = createMessageMap(message);

        groupMessagesRef.child(gameId).child(messageId).setValue(messageMap)
                .addOnSuccessListener(aVoid -> {
                    // Mark chat as unread for all group members except sender
                    markGroupChatUnreadForMembers(gameId, senderId);
                    callback.onSuccess(true);
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void sendPrivateMessage(String chatId, String senderId, String senderUsername, String text, String receiverId, DataCallback<Boolean> callback) {
        String messageId = privateMessagesRef.child(chatId).push().getKey();
        if (messageId == null) {
            callback.onError("Failed to generate message ID");
            return;
        }

        Message message = new Message(messageId, senderId, senderUsername, text, System.currentTimeMillis(), chatId);
        Map<String, Object> messageMap = createMessageMap(message);

        privateMessagesRef.child(chatId).child(messageId).setValue(messageMap)
                .addOnSuccessListener(aVoid -> {
                    // Mark chat as unread for the receiver
                    markChatUnreadForUser(receiverId, "private_" + chatId);
                    callback.onSuccess(true);
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void joinGroupChat(String gameId, String userId, DataCallback<Boolean> callback) {
        groupMembersRef.child(gameId).child(userId).setValue(true)
                .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void leaveGroupChat(String gameId, String userId, DataCallback<Boolean> callback) {
        groupMembersRef.child(gameId).child(userId).removeValue()
                .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void getGroupMessages(String gameId, int limit, DataCallback<List<Message>> callback) {
        groupMessagesRef.child(gameId).limitToLast(limit).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                List<Message> messages = new ArrayList<>();
                for (DataSnapshot messageSnapshot : snapshot.getChildren()) {
                    Message message = messageSnapshot.getValue(Message.class);
                    if (message != null) {
                        messages.add(message);
                    }
                }
                callback.onSuccess(messages);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                callback.onError(error.getMessage());
            }
        });
    }

    public void getPrivateMessages(String chatId, int limit, DataCallback<List<Message>> callback) {
        privateMessagesRef.child(chatId).limitToLast(limit).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                List<Message> messages = new ArrayList<>();
                for (DataSnapshot messageSnapshot : snapshot.getChildren()) {
                    Message message = messageSnapshot.getValue(Message.class);
                    if (message != null) {
                        messages.add(message);
                    }
                }
                callback.onSuccess(messages);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                callback.onError(error.getMessage());
            }
        });
    }

    public void listenToGroupMessages(String gameId, ChildEventListener listener) {
        groupMessagesRef.child(gameId).addChildEventListener(listener);
    }

    public void listenToPrivateMessages(String chatId, ChildEventListener listener) {
        privateMessagesRef.child(chatId).addChildEventListener(listener);
    }

    public void hideGroupChat(String userId, String gameId, DataCallback<Boolean> callback) {
        // Hide the group chat for this user only (does not delete messages)
        hiddenChatsRef.child(userId).child("group_" + gameId).setValue(true)
                .addOnSuccessListener(aVoid -> {
                    // Also clear any unread state for this chat
                    markChatAsRead(userId, "group_" + gameId);
                    callback.onSuccess(true);
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void hidePrivateChat(String userId, String chatId, DataCallback<Boolean> callback) {
        // Hide the private chat for this user only (does not delete messages)
        hiddenChatsRef.child(userId).child("private_" + chatId).setValue(true)
                .addOnSuccessListener(aVoid -> {
                    // Also clear any unread state for this chat
                    markChatAsRead(userId, "private_" + chatId);
                    callback.onSuccess(true);
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void unhideChat(String userId, String chatId, DataCallback<Boolean> callback) {
        // Unhide a chat for this user (e.g., when a new message arrives)
        hiddenChatsRef.child(userId).child(chatId).removeValue()
                .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void getHiddenChats(String userId, DataCallback<List<String>> callback) {
        hiddenChatsRef.child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                List<String> hiddenChatIds = new ArrayList<>();
                for (DataSnapshot chatSnapshot : snapshot.getChildren()) {
                    hiddenChatIds.add(chatSnapshot.getKey());
                }
                callback.onSuccess(hiddenChatIds);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                callback.onError(error.getMessage());
            }
        });
    }

    public boolean isChatHidden(String chatId, List<String> hiddenChatIds) {
        return hiddenChatIds != null && hiddenChatIds.contains(chatId);
    }

    // Unread chat management methods

    private void markChatUnreadForUser(String userId, String chatId) {
        // Check if chat was permanently deleted - if so, don't mark unread or unhide
        deletedChatsRef.child(userId).child(chatId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // Chat was permanently deleted, don't notify
                    return;
                }
                unreadChatsRef.child(userId).child(chatId).setValue(true);
                // Auto-unhide the chat so it reappears in the user's chat list
                hiddenChatsRef.child(userId).child(chatId).removeValue();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                // Silently fail
            }
        });
    }

    private void markGroupChatUnreadForMembers(String gameId, String senderId) {
        groupMembersRef.child(gameId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                for (DataSnapshot memberSnapshot : snapshot.getChildren()) {
                    String memberId = memberSnapshot.getKey();
                    if (memberId != null && !memberId.equals(senderId)) {
                        markChatUnreadForUser(memberId, "group_" + gameId);
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                // Silently fail
            }
        });
    }

    public void markChatAsRead(String userId, String chatId) {
        unreadChatsRef.child(userId).child(chatId).removeValue();
    }

    public void listenToUnreadChats(String userId, ValueEventListener listener) {
        unreadChatsRef.child(userId).addValueEventListener(listener);
    }

    public void removeUnreadChatsListener(String userId, ValueEventListener listener) {
        unreadChatsRef.child(userId).removeEventListener(listener);
    }

    public void getUnreadChats(String userId, DataCallback<List<String>> callback) {
        unreadChatsRef.child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                List<String> unreadChatIds = new ArrayList<>();
                for (DataSnapshot chatSnapshot : snapshot.getChildren()) {
                    unreadChatIds.add(chatSnapshot.getKey());
                }
                callback.onSuccess(unreadChatIds);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                callback.onError(error.getMessage());
            }
        });
    }

    public boolean isUnreadChat(String chatId, List<String> unreadChatIds) {
        return unreadChatIds != null && unreadChatIds.contains(chatId);
    }

    /**
     * Get all private chat IDs that involve this user (regardless of friendship status).
     * Chat IDs are in format "userId1_userId2" where userId1 < userId2 lexicographically.
     */
    public void getUserPrivateChats(String userId, DataCallback<List<String>> callback) {
        privateMessagesRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                List<String> chatIds = new ArrayList<>();
                for (DataSnapshot chatSnapshot : snapshot.getChildren()) {
                    String chatId = chatSnapshot.getKey();
                    if (chatId != null && chatId.contains(userId)) {
                        // Verify user is actually part of this chat (not just substring match)
                        String[] parts = chatId.split("_");
                        if (parts.length == 2 && (parts[0].equals(userId) || parts[1].equals(userId))) {
                            chatIds.add(chatId);
                        }
                    }
                }
                callback.onSuccess(chatIds);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                callback.onError(error.getMessage());
            }
        });
    }

    /**
     * Extract the other user's ID from a private chat ID.
     */
    public String getOtherUserIdFromChatId(String chatId, String currentUserId) {
        String[] parts = chatId.split("_");
        if (parts.length == 2) {
            return parts[0].equals(currentUserId) ? parts[1] : parts[0];
        }
        return null;
    }

    private Map<String, Object> createMessageMap(Message message) {
        Map<String, Object> map = new HashMap<>();
        map.put("messageId", message.getMessageId());
        map.put("senderId", message.getSenderId());
        map.put("senderUsername", message.getSenderUsername());
        map.put("text", message.getText());
        map.put("timestamp", message.getTimestamp());
        map.put("chatId", message.getChatId());
        return map;
    }

    // Permanent delete for user (removes from group membership, hides chat, clears unread)
    public void deleteGroupChatForUser(String userId, String gameId, DataCallback<Boolean> callback) {
        String fullChatId = "group_" + gameId;
        // Remove user from group members
        groupMembersRef.child(gameId).child(userId).removeValue()
            .addOnSuccessListener(aVoid -> {
                // Hide the chat and clear unread
                hiddenChatsRef.child(userId).child(fullChatId).setValue(true);
                unreadChatsRef.child(userId).child(fullChatId).removeValue();
                // Store in deletedChats so it never reappears
                deletedChatsRef.child(userId).child(fullChatId).setValue(true)
                    .addOnSuccessListener(v -> callback.onSuccess(true))
                    .addOnFailureListener(e -> callback.onError(e.getMessage()));
            })
            .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    // Permanent delete for user (hides chat, clears unread, marks as deleted)
    public void deletePrivateChatForUser(String userId, String chatId, DataCallback<Boolean> callback) {
        String fullChatId = "private_" + chatId;
        // Hide the chat and clear unread
        hiddenChatsRef.child(userId).child(fullChatId).setValue(true);
        unreadChatsRef.child(userId).child(fullChatId).removeValue();
        // Store in deletedChats so it never reappears even with new messages
        deletedChatsRef.child(userId).child(fullChatId).setValue(true)
            .addOnSuccessListener(aVoid -> callback.onSuccess(true))
            .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public interface DataCallback<T> {
        void onSuccess(T data);
        void onError(String error);
    }
}
