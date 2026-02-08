package com.example.coplay.ui.guild;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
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
import com.example.coplay.repository.GuildRepository;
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

public class GuildChatFragment extends Fragment {

    private TextView guildChatHeader;
    private RecyclerView messagesRecycler;
    private EditText messageInput;
    private MaterialButton sendButton;

    private MessagesAdapter adapter;
    private AuthManager authManager;
    private GuildRepository guildRepository;
    private UserRepository userRepository;

    private String guildId;
    private String guildName;
    private String currentUsername;
    private Set<String> loadedMessageIds = new HashSet<>();
    private boolean initialLoadComplete = false;

    private ChildEventListener messagesListener;
    private DatabaseReference messagesRef;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_guild_chat, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        authManager = ((MainActivity) requireActivity()).getAuthManager();
        guildRepository = GuildRepository.getInstance();
        userRepository = UserRepository.getInstance();

        if (getArguments() != null) {
            guildId = getArguments().getString("guildId");
            guildName = getArguments().getString("guildName");
        }

        guildChatHeader = view.findViewById(R.id.guild_chat_header);
        messagesRecycler = view.findViewById(R.id.messages_recycler);
        messageInput = view.findViewById(R.id.message_input);
        sendButton = view.findViewById(R.id.send_button);

        guildChatHeader.setText(guildName);

        setupRecyclerView();
        loadCurrentUsername();
        sendButton.setOnClickListener(v -> sendMessage());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (messagesRef != null && messagesListener != null) {
            messagesRef.removeEventListener(messagesListener);
            messagesListener = null;
        }
    }

    private void setupRecyclerView() {
        String currentUserId = authManager.getCurrentUserId();
        adapter = new MessagesAdapter(currentUserId);
        LinearLayoutManager layoutManager = new LinearLayoutManager(requireContext());
        layoutManager.setStackFromEnd(true);
        messagesRecycler.setLayoutManager(layoutManager);
        messagesRecycler.setAdapter(adapter);
    }

    private void loadCurrentUsername() {
        String userId = authManager.getCurrentUserId();
        userRepository.getUser(userId, new UserRepository.DataCallback<User>() {
            @Override
            public void onSuccess(User user) {
                currentUsername = user.getUsername();
                loadMessages();
            }

            @Override
            public void onError(String error) {
                currentUsername = "Unknown";
                loadMessages();
            }
        });
    }

    private void loadMessages() {
        guildRepository.getGuildMessages(guildId, 50, new GuildRepository.DataCallback<List<Message>>() {
            @Override
            public void onSuccess(List<Message> messages) {
                if (!isAdded()) return;
                for (Message message : messages) {
                    loadedMessageIds.add(message.getMessageId());
                    adapter.addMessage(message);
                }
                scrollToBottom();
                initialLoadComplete = true;
                listenForNewMessages();
            }

            @Override
            public void onError(String error) {
                if (!isAdded()) return;
                initialLoadComplete = true;
                listenForNewMessages();
            }
        });
    }

    private void listenForNewMessages() {
        messagesRef = FirebaseDatabase.getInstance().getReference("guildMessages").child(guildId);
        messagesListener = new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
                if (!initialLoadComplete || !isAdded()) return;

                Message message = snapshot.getValue(Message.class);
                if (message != null && !loadedMessageIds.contains(message.getMessageId())) {
                    loadedMessageIds.add(message.getMessageId());
                    adapter.addMessage(message);
                    scrollToBottom();
                }
            }

            @Override
            public void onChildChanged(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {}

            @Override
            public void onChildRemoved(@NonNull DataSnapshot snapshot) {}

            @Override
            public void onChildMoved(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {}

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        };

        messagesRef.addChildEventListener(messagesListener);
    }

    private void sendMessage() {
        String text = messageInput.getText().toString().trim();
        if (text.isEmpty()) return;

        String userId = authManager.getCurrentUserId();
        messageInput.setText("");

        guildRepository.sendGuildMessage(guildId, userId, currentUsername, text,
                new GuildRepository.DataCallback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean data) {
                        // Message sent successfully
                    }

                    @Override
                    public void onError(String error) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), "Failed to send message: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void scrollToBottom() {
        if (adapter.getItemCount() > 0) {
            messagesRecycler.smoothScrollToPosition(adapter.getItemCount() - 1);
        }
    }
}
