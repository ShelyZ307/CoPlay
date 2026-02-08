package com.example.coplay.ui.chat;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.coplay.MainActivity;
import com.example.coplay.R;
import com.example.coplay.adapters.MessagesAdapter;
import com.example.coplay.models.Message;
import com.example.coplay.models.User;
import com.example.coplay.repository.AuthManager;
import com.example.coplay.repository.ChatRepository;
import com.example.coplay.repository.NotificationManager;
import com.example.coplay.repository.UserRepository;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class GroupChatFragment extends Fragment {

    private RecyclerView messagesRecycler;
    private EditText messageInput;
    private MaterialButton sendButton;
    private MessagesAdapter adapter;
    private AuthManager authManager;
    private ChatRepository chatRepository;
    private UserRepository userRepository;
    private NotificationManager notificationManager;
    private String gameId;
    private String gameName;
    private String currentUsername;
    private Set<String> loadedMessageIds = new HashSet<>();
    private boolean initialLoadComplete = false;
    private boolean isInForeground = false;
    private ChildEventListener messagesListener;
    private DatabaseReference messagesRef;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_group_chat, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        authManager = ((MainActivity) requireActivity()).getAuthManager();
        chatRepository = ChatRepository.getInstance();
        userRepository = UserRepository.getInstance();
        notificationManager = ((MainActivity) requireActivity()).getNotificationManager();

        if (getArguments() != null) {
            gameId = getArguments().getString("gameId");
            gameName = getArguments().getString("gameName");
        }

        messagesRecycler = view.findViewById(R.id.messages_recycler);
        messageInput = view.findViewById(R.id.message_input);
        sendButton = view.findViewById(R.id.send_button);

        setupRecyclerView();
        loadUsername();
        joinGroupChat();
        loadMessages();
        
        sendButton.setOnClickListener(v -> sendMessage());

        // Mark this chat as read when opened
        notificationManager.markChatAsRead("group_" + gameId);
    }

    @Override
    public void onResume() {
        super.onResume();
        isInForeground = true;
        notificationManager.markChatAsRead("group_" + gameId);
    }

    @Override
    public void onPause() {
        super.onPause();
        isInForeground = false;
    }

    private void setupRecyclerView() {
        String currentUserId = authManager.getCurrentUserId();
        adapter = new MessagesAdapter(currentUserId);
        messagesRecycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        messagesRecycler.setAdapter(adapter);
    }

    private void loadUsername() {
        String userId = authManager.getCurrentUserId();
        userRepository.getUser(userId, new UserRepository.DataCallback<User>() {
            @Override
            public void onSuccess(User user) {
                currentUsername = user.getUsername();
            }

            @Override
            public void onError(String error) {
                currentUsername = "Unknown";
            }
        });
    }

    private void joinGroupChat() {
        String userId = authManager.getCurrentUserId();
        chatRepository.joinGroupChat(gameId, userId, new ChatRepository.DataCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean data) {
                // Joined successfully
            }

            @Override
            public void onError(String error) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "Failed to join chat", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadMessages() {
        chatRepository.getGroupMessages(gameId, 50, new ChatRepository.DataCallback<List<Message>>() {
            @Override
            public void onSuccess(List<Message> messages) {
                if (!isAdded()) return;
                for (Message msg : messages) {
                    loadedMessageIds.add(msg.getMessageId());
                }
                adapter.setMessages(messages);
                scrollToBottom();
                initialLoadComplete = true;
                listenForNewMessages();
            }

            @Override
            public void onError(String error) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "Failed to load messages", Toast.LENGTH_SHORT).show();
                initialLoadComplete = true;
                listenForNewMessages();
            }
        });
    }

    private void listenForNewMessages() {
        messagesRef = FirebaseDatabase.getInstance().getReference("groupMessages").child(gameId);
        messagesListener = new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
                if (!initialLoadComplete || !isAdded()) return;

                Message message = snapshot.getValue(Message.class);
                if (message != null && !loadedMessageIds.contains(message.getMessageId())) {
                    loadedMessageIds.add(message.getMessageId());
                    adapter.addMessage(message);
                    scrollToBottom();

                    // If in foreground and received message from other user, mark as read immediately
                    String currentUserId = authManager.getCurrentUserId();
                    if (!message.getSenderId().equals(currentUserId) && isInForeground) {
                        notificationManager.markChatAsRead("group_" + gameId);
                    }
                }
            }

            @Override
            public void onChildChanged(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
            }

            @Override
            public void onChildRemoved(@NonNull DataSnapshot snapshot) {
            }

            @Override
            public void onChildMoved(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        };
        messagesRef.addChildEventListener(messagesListener);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (messagesRef != null && messagesListener != null) {
            messagesRef.removeEventListener(messagesListener);
            messagesListener = null;
        }
    }

    private void sendMessage() {
        String text = messageInput.getText().toString().trim();
        if (text.isEmpty()) return;

        String userId = authManager.getCurrentUserId();
        chatRepository.sendGroupMessage(gameId, userId, currentUsername, text, new ChatRepository.DataCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean data) {
                if (!isAdded()) return;
                messageInput.setText("");
            }

            @Override
            public void onError(String error) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "Failed to send message", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void scrollToBottom() {
        if (adapter.getItemCount() > 0) {
            messagesRecycler.smoothScrollToPosition(adapter.getItemCount() - 1);
        }
    }
}
