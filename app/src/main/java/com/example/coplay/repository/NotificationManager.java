package com.example.coplay.repository;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashSet;
import java.util.Set;

public class NotificationManager {
    private static NotificationManager instance;
    private Set<String> unreadChatIds = new HashSet<>();
    private Set<String> hiddenChatIds = new HashSet<>();
    private NotificationListener listener;
    private ChatRepository chatRepository;
    private String currentUserId;
    private ValueEventListener unreadChatsListener;
    private ValueEventListener hiddenChatsListener;
    private DatabaseReference hiddenChatsRef;

    private NotificationManager() {
        chatRepository = ChatRepository.getInstance();
        hiddenChatsRef = FirebaseDatabase.getInstance().getReference("hiddenChats");
    }

    public static synchronized NotificationManager getInstance() {
        if (instance == null) {
            instance = new NotificationManager();
        }
        return instance;
    }

    public void startListening(String userId) {
        if (userId == null) return;

        // Prevent duplicate listeners
        if (currentUserId != null && currentUserId.equals(userId) && unreadChatsListener != null) {
            return;
        }

        // Clean up previous listener if user changed
        stopListening();

        currentUserId = userId;

        // Listen to hidden chats so we can exclude them from badge count
        hiddenChatsListener = new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                hiddenChatIds.clear();
                for (DataSnapshot chatSnapshot : snapshot.getChildren()) {
                    String chatId = chatSnapshot.getKey();
                    if (chatId != null) {
                        hiddenChatIds.add(chatId);
                    }
                }
                notifyListener();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                // Handle error silently
            }
        };
        hiddenChatsRef.child(userId).addValueEventListener(hiddenChatsListener);

        unreadChatsListener = new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                unreadChatIds.clear();
                for (DataSnapshot chatSnapshot : snapshot.getChildren()) {
                    String chatId = chatSnapshot.getKey();
                    if (chatId != null) {
                        unreadChatIds.add(chatId);
                    }
                }
                notifyListener();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                // Handle error silently
            }
        };

        chatRepository.listenToUnreadChats(userId, unreadChatsListener);
    }

    public void stopListening() {
        if (currentUserId != null) {
            if (unreadChatsListener != null) {
                chatRepository.removeUnreadChatsListener(currentUserId, unreadChatsListener);
                unreadChatsListener = null;
            }
            if (hiddenChatsListener != null) {
                hiddenChatsRef.child(currentUserId).removeEventListener(hiddenChatsListener);
                hiddenChatsListener = null;
            }
        }
        unreadChatIds.clear();
        hiddenChatIds.clear();
        currentUserId = null;
        notifyListener();
    }

    public void markChatAsRead(String chatId) {
        if (currentUserId != null && unreadChatIds.contains(chatId)) {
            chatRepository.markChatAsRead(currentUserId, chatId);
            // Local state will be updated by the listener
        }
    }

    public void clearAllNotifications() {
        // This is now a no-op for Firebase-based tracking
        // Individual chats must be marked as read explicitly
        // Kept for compatibility
    }

    public int getUnreadCount() {
        return getVisibleUnreadChatIds().size();
    }

    public Set<String> getUnreadChatIds() {
        return getVisibleUnreadChatIds();
    }

    /**
     * Returns unread chat IDs excluding any that are currently hidden for this user.
     */
    private Set<String> getVisibleUnreadChatIds() {
        Set<String> visible = new HashSet<>(unreadChatIds);
        visible.removeAll(hiddenChatIds);
        return visible;
    }

    public boolean isChatUnread(String chatId) {
        return unreadChatIds.contains(chatId) && !hiddenChatIds.contains(chatId);
    }

    public void setNotificationListener(NotificationListener listener) {
        this.listener = listener;
        // Immediately notify with current state
        notifyListener();
    }

    private void notifyListener() {
        if (listener != null) {
            listener.onUnreadCountChanged(getUnreadCount());
        }
    }

    public interface NotificationListener {
        void onUnreadCountChanged(int count);
    }
}
