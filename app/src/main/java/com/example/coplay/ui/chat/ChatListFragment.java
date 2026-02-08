package com.example.coplay.ui.chat;

import android.app.AlertDialog;
import android.graphics.Canvas;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.coplay.MainActivity;
import com.example.coplay.R;
import com.example.coplay.adapters.ChatListAdapter;
import com.example.coplay.models.ChatItem;
import com.example.coplay.models.Message;
import com.example.coplay.models.User;
import com.example.coplay.repository.AuthManager;
import com.example.coplay.repository.ChatRepository;
import com.example.coplay.repository.FriendsRepository;
import com.example.coplay.repository.GamesRepository;
import com.example.coplay.repository.NotificationManager;
import com.example.coplay.repository.UserRepository;
import com.google.android.material.button.MaterialButtonToggleGroup;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ChatListFragment extends Fragment {

    private RecyclerView chatsRecycler;
    private TextView noChatsText;
    private ProgressBar progressBar;
    private ChatListAdapter adapter;
    private AuthManager authManager;
    private ChatRepository chatRepository;
    private FriendsRepository friendsRepository;
    private UserRepository userRepository;
    private GamesRepository gamesRepository;
    private NotificationManager notificationManager;
    private List<ChatItem> chatItems = new ArrayList<>();
    private List<ChatItem> archivedChatItems = new ArrayList<>();
    private List<String> hiddenChatIds = new ArrayList<>();
    private boolean groupChatsLoaded = false;
    private boolean privateChatsLoaded = false;
    private boolean showingArchive = false;
    private ItemTouchHelper currentSwipeHelper;
    private MaterialButtonToggleGroup chatToggleGroup;
    private int archiveLoadId = 0; // To cancel stale archive loads

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_chat_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        authManager = ((MainActivity) requireActivity()).getAuthManager();
        chatRepository = ChatRepository.getInstance();
        friendsRepository = FriendsRepository.getInstance();
        userRepository = UserRepository.getInstance();
        gamesRepository = GamesRepository.getInstance();
        notificationManager = ((MainActivity) requireActivity()).getNotificationManager();

        chatsRecycler = view.findViewById(R.id.chats_recycler);
        noChatsText = view.findViewById(R.id.no_chats_text);
        progressBar = view.findViewById(R.id.progress_bar);
        chatToggleGroup = view.findViewById(R.id.chat_toggle_group);

        setupRecyclerView();

        chatToggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == R.id.btn_chats) {
                    showingArchive = false;
                    loadAllChats();
                } else if (checkedId == R.id.btn_archive) {
                    showingArchive = true;
                    loadArchivedChats();
                }
            }
        });

        // Initial load will happen in onResume
    }

    @Override
    public void onResume() {
        super.onResume();
        // Sync showingArchive with actual toggle state (in case of fragment recreation)
        int checkedId = chatToggleGroup.getCheckedButtonId();
        showingArchive = (checkedId == R.id.btn_archive);

        // Reload the appropriate list based on current toggle state
        if (showingArchive) {
            loadArchivedChats();
        } else {
            loadAllChats();
        }
    }

    private void setupRecyclerView() {
        adapter = new ChatListAdapter(this::onChatClick);
        chatsRecycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        chatsRecycler.setAdapter(adapter);
        attachSwipeHelper(false);
    }

    private void attachSwipeHelper(boolean isArchiveMode) {
        if (currentSwipeHelper != null) {
            currentSwipeHelper.attachToRecyclerView(null);
        }

        currentSwipeHelper = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(
                0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {

            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder,
                                @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                if (isArchiveMode) {
                    ChatItem swipedChat = archivedChatItems.get(position);
                    showRestoreOrDeleteDialog(swipedChat, position);
                } else {
                    ChatItem swipedChat = chatItems.get(position);
                    showArchiveOrDeleteDialog(swipedChat, position);
                }
            }

            @Override
            public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView recyclerView,
                                  @NonNull RecyclerView.ViewHolder viewHolder, float dX, float dY,
                                  int actionState, boolean isCurrentlyActive) {
                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
            }
        });
        currentSwipeHelper.attachToRecyclerView(chatsRecycler);
    }

    // ========== Active Chats ==========

    private void loadAllChats() {
        progressBar.setVisibility(View.VISIBLE);
        noChatsText.setVisibility(View.GONE);
        chatItems.clear();
        hiddenChatIds.clear();
        groupChatsLoaded = false;
        privateChatsLoaded = false;

        attachSwipeHelper(false);

        String userId = authManager.getCurrentUserId();

        // First load hidden chats, then load all chats filtering out hidden ones
        chatRepository.getHiddenChats(userId, new ChatRepository.DataCallback<List<String>>() {
            @Override
            public void onSuccess(List<String> hiddenIds) {
                hiddenChatIds.addAll(hiddenIds);
                // Now load group chats and all private chats (including with non-friends)
                loadGroupChats();
                loadAllPrivateChats();
            }

            @Override
            public void onError(String error) {
                // Continue loading even if hidden chats fail to load
                loadGroupChats();
                loadAllPrivateChats();
            }
        });
    }

    private void loadAllPrivateChats() {
        String userId = authManager.getCurrentUserId();

        chatRepository.getUserPrivateChats(userId, new ChatRepository.DataCallback<List<String>>() {
            @Override
            public void onSuccess(List<String> chatIds) {
                if (chatIds.isEmpty()) {
                    privateChatsLoaded = true;
                    checkAndUpdateUI();
                    return;
                }

                final int[] loadedCount = {0};
                for (String chatId : chatIds) {
                    loadPrivateChatDetails(chatId, userId, () -> {
                        loadedCount[0]++;
                        if (loadedCount[0] == chatIds.size()) {
                            privateChatsLoaded = true;
                            checkAndUpdateUI();
                        }
                    });
                }
            }

            @Override
            public void onError(String error) {
                privateChatsLoaded = true;
                checkAndUpdateUI();
            }
        });
    }

    private void loadPrivateChatDetails(String chatId, String currentUserId, Runnable onComplete) {
        // Skip if this chat is hidden for this user
        String fullChatId = "private_" + chatId;
        if (chatRepository.isChatHidden(fullChatId, hiddenChatIds)) {
            onComplete.run();
            return;
        }

        chatRepository.getPrivateMessages(chatId, 1, new ChatRepository.DataCallback<List<Message>>() {
            @Override
            public void onSuccess(List<Message> messages) {
                if (!messages.isEmpty()) {
                    Message lastMsg = messages.get(0);
                    String otherUserId = chatRepository.getOtherUserIdFromChatId(chatId, currentUserId);

                    if (otherUserId != null) {
                        // Get the other user's username
                        userRepository.getUser(otherUserId, new UserRepository.DataCallback<User>() {
                            @Override
                            public void onSuccess(User user) {
                                ChatItem item = new ChatItem(
                                        fullChatId,
                                        user.getUsername(),
                                        lastMsg.getText(),
                                        lastMsg.getTimestamp(),
                                        "private",
                                        otherUserId,
                                        user.getAvatarId()
                                );
                                chatItems.add(item);
                                onComplete.run();
                            }

                            @Override
                            public void onError(String error) {
                                ChatItem item = new ChatItem(
                                        fullChatId,
                                        "Unknown User",
                                        lastMsg.getText(),
                                        lastMsg.getTimestamp(),
                                        "private",
                                        otherUserId
                                );
                                chatItems.add(item);
                                onComplete.run();
                            }
                        });
                    } else {
                        onComplete.run();
                    }
                } else {
                    // No messages, don't show this chat
                    onComplete.run();
                }
            }

            @Override
            public void onError(String error) {
                onComplete.run();
            }
        });
    }

    private void loadGroupChats() {
        String userId = authManager.getCurrentUserId();
        chatRepository.getUserGroupChats(userId, new ChatRepository.DataCallback<List<String>>() {
            @Override
            public void onSuccess(List<String> gameIds) {
                if (gameIds.isEmpty()) {
                    groupChatsLoaded = true;
                    checkAndUpdateUI();
                    return;
                }

                final int[] loadedCount = {0};
                for (String gameId : gameIds) {
                    loadGroupChatDetails(gameId, () -> {
                        loadedCount[0]++;
                        if (loadedCount[0] == gameIds.size()) {
                            groupChatsLoaded = true;
                            checkAndUpdateUI();
                        }
                    });
                }
            }

            @Override
            public void onError(String error) {
                groupChatsLoaded = true;
                checkAndUpdateUI();
            }
        });
    }

    private void loadGroupChatDetails(String gameId, Runnable onComplete) {
        // Skip if this chat is hidden for this user
        String fullChatId = "group_" + gameId;
        if (chatRepository.isChatHidden(fullChatId, hiddenChatIds)) {
            onComplete.run();
            return;
        }

        chatRepository.getGroupMessages(gameId, 1, new ChatRepository.DataCallback<List<Message>>() {
            @Override
            public void onSuccess(List<Message> messages) {
                String gameName = gamesRepository.getGameNameById(gameId);
                if (!messages.isEmpty()) {
                    Message lastMsg = messages.get(0);
                    ChatItem item = new ChatItem(
                            fullChatId,
                            gameName,
                            lastMsg.getText(),
                            lastMsg.getTimestamp(),
                            "group",
                            null
                    );
                    chatItems.add(item);
                } else {
                    // Group exists but no messages yet
                    ChatItem item = new ChatItem(
                            fullChatId,
                            gameName,
                            "No messages yet",
                            System.currentTimeMillis(),
                            "group",
                            null
                    );
                    chatItems.add(item);
                }
                onComplete.run();
            }

            @Override
            public void onError(String error) {
                onComplete.run();
            }
        });
    }

    private void checkAndUpdateUI() {
        // Only update UI when both group and private chats are loaded
        if (groupChatsLoaded && privateChatsLoaded) {
            if (!isAdded()) return;
            updateUI();
        }
    }

    private void updateUI() {
        progressBar.setVisibility(View.GONE);
        if (chatItems.isEmpty()) {
            noChatsText.setText(R.string.no_chats);
            noChatsText.setVisibility(View.VISIBLE);
            chatsRecycler.setVisibility(View.GONE);
        } else {
            noChatsText.setVisibility(View.GONE);
            chatsRecycler.setVisibility(View.VISIBLE);

            // Sort by most recent first
            Collections.sort(chatItems, (a, b) -> Long.compare(b.getLastMessageTime(), a.getLastMessageTime()));
            adapter.setChats(chatItems);
            // Set unread state for each chat
            adapter.setUnreadChatIds(notificationManager.getUnreadChatIds());
        }
    }

    // ========== Archived Chats ==========

    private void loadArchivedChats() {
        progressBar.setVisibility(View.VISIBLE);
        noChatsText.setVisibility(View.GONE);
        archivedChatItems.clear();
        archiveLoadId++; // Increment to invalidate any in-flight loads
        final int currentLoadId = archiveLoadId;

        attachSwipeHelper(true);

        String userId = authManager.getCurrentUserId();

        chatRepository.getHiddenChats(userId, new ChatRepository.DataCallback<List<String>>() {
            @Override
            public void onSuccess(List<String> hiddenIds) {
                // Check if this load is still valid
                if (currentLoadId != archiveLoadId) return;

                if (hiddenIds.isEmpty()) {
                    updateArchivedUI();
                    return;
                }

                final int[] loadedCount = {0};
                final int totalToLoad = hiddenIds.size();

                for (String hiddenChatId : hiddenIds) {
                    loadArchivedChatDetails(hiddenChatId, userId, currentLoadId, () -> {
                        // Check if this load is still valid
                        if (currentLoadId != archiveLoadId) return;

                        loadedCount[0]++;
                        if (loadedCount[0] == totalToLoad) {
                            updateArchivedUI();
                        }
                    });
                }
            }

            @Override
            public void onError(String error) {
                if (currentLoadId != archiveLoadId || !isAdded()) return;
                progressBar.setVisibility(View.GONE);
                Toast.makeText(requireContext(), "Failed to load archived chats", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadArchivedChatDetails(String fullChatId, String currentUserId, int loadId, Runnable onComplete) {
        if (fullChatId.startsWith("group_")) {
            String gameId = fullChatId.replace("group_", "");
            chatRepository.getGroupMessages(gameId, 1, new ChatRepository.DataCallback<List<Message>>() {
                @Override
                public void onSuccess(List<Message> messages) {
                    if (loadId != archiveLoadId) return; // Stale load
                    String gameName = gamesRepository.getGameNameById(gameId);
                    if (!messages.isEmpty()) {
                        Message lastMsg = messages.get(0);
                        archivedChatItems.add(new ChatItem(
                                fullChatId, gameName, lastMsg.getText(),
                                lastMsg.getTimestamp(), "group", null));
                    } else {
                        archivedChatItems.add(new ChatItem(
                                fullChatId, gameName, "No messages yet",
                                System.currentTimeMillis(), "group", null));
                    }
                    onComplete.run();
                }

                @Override
                public void onError(String error) {
                    onComplete.run();
                }
            });
        } else if (fullChatId.startsWith("private_")) {
            String chatId = fullChatId.replace("private_", "");
            String otherUserId = chatRepository.getOtherUserIdFromChatId(chatId, currentUserId);

            if (otherUserId == null) {
                onComplete.run();
                return;
            }

            chatRepository.getPrivateMessages(chatId, 1, new ChatRepository.DataCallback<List<Message>>() {
                @Override
                public void onSuccess(List<Message> messages) {
                    if (loadId != archiveLoadId) return; // Stale load
                    if (!messages.isEmpty()) {
                        Message lastMsg = messages.get(0);
                        userRepository.getUser(otherUserId, new UserRepository.DataCallback<User>() {
                            @Override
                            public void onSuccess(User user) {
                                if (loadId != archiveLoadId) return; // Stale load
                                archivedChatItems.add(new ChatItem(
                                        fullChatId, user.getUsername(), lastMsg.getText(),
                                        lastMsg.getTimestamp(), "private", otherUserId,
                                        user.getAvatarId()));
                                onComplete.run();
                            }

                            @Override
                            public void onError(String error) {
                                if (loadId != archiveLoadId) return; // Stale load
                                archivedChatItems.add(new ChatItem(
                                        fullChatId, "Unknown User", lastMsg.getText(),
                                        lastMsg.getTimestamp(), "private", otherUserId));
                                onComplete.run();
                            }
                        });
                    } else {
                        onComplete.run();
                    }
                }

                @Override
                public void onError(String error) {
                    onComplete.run();
                }
            });
        } else {
            onComplete.run();
        }
    }

    private void updateArchivedUI() {
        if (!isAdded()) return;
        progressBar.setVisibility(View.GONE);
        if (archivedChatItems.isEmpty()) {
            noChatsText.setText(R.string.no_archived_chats);
            noChatsText.setVisibility(View.VISIBLE);
            chatsRecycler.setVisibility(View.GONE);
        } else {
            noChatsText.setVisibility(View.GONE);
            chatsRecycler.setVisibility(View.VISIBLE);
            Collections.sort(archivedChatItems, (a, b) -> Long.compare(b.getLastMessageTime(), a.getLastMessageTime()));
            adapter.setChats(archivedChatItems);
            // No unread indicators for archived chats
            adapter.setUnreadChatIds(null);
        }
    }

    // ========== Chat Click ==========

    private void onChatClick(ChatItem chat) {
        // Mark this chat as read when clicking on it
        notificationManager.markChatAsRead(chat.getChatId());

        NavController navController = Navigation.findNavController(requireView());
        Bundle args = new Bundle();

        if (chat.getChatType().equals("group")) {
            String gameId = chat.getChatId().replace("group_", "");
            args.putString("gameId", gameId);
            args.putString("gameName", chat.getChatName());
            navController.navigate(R.id.action_chatListFragment_to_groupChatFragment, args);
        } else {
            args.putString("friendId", chat.getOtherUserId());
            args.putString("friendUsername", chat.getChatName());
            navController.navigate(R.id.action_chatListFragment_to_privateChatFragment, args);
        }
    }

    // ========== Archive / Delete / Restore Dialogs ==========

    private void showArchiveOrDeleteDialog(ChatItem chat, int position) {
        String[] options = {getString(R.string.archive_action), getString(R.string.delete_permanently)};
        new AlertDialog.Builder(requireContext())
                .setTitle(chat.getChatName())
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        showArchiveConfirmationDialog(chat, position);
                    } else {
                        showDeleteConfirmationDialog(chat, position);
                    }
                })
                .setNegativeButton(R.string.cancel, (dialog, which) -> {
                    adapter.notifyItemChanged(position);
                })
                .setOnCancelListener(dialog -> {
                    adapter.notifyItemChanged(position);
                })
                .show();
    }

    private void showArchiveConfirmationDialog(ChatItem chat, int position) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.archive_chat_title)
                .setMessage(R.string.archive_chat_message)
                .setPositiveButton(R.string.archive_action, (dialog, which) -> archiveChat(chat, position))
                .setNegativeButton(R.string.cancel, (dialog, which) -> {
                    adapter.notifyItemChanged(position);
                })
                .setOnCancelListener(dialog -> {
                    adapter.notifyItemChanged(position);
                })
                .show();
    }

    private void showDeleteConfirmationDialog(ChatItem chat, int position) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.delete_chat_title)
                .setMessage(R.string.delete_chat_message)
                .setPositiveButton(R.string.delete_permanently, (dialog, which) -> deleteChatPermanently(chat, position))
                .setNegativeButton(R.string.cancel, (dialog, which) -> {
                    adapter.notifyItemChanged(position);
                })
                .setOnCancelListener(dialog -> {
                    adapter.notifyItemChanged(position);
                })
                .show();
    }

    private void archiveChat(ChatItem chat, int position) {
        String userId = authManager.getCurrentUserId();

        if (chat.getChatType().equals("group")) {
            String gameId = chat.getChatId().replace("group_", "");
            chatRepository.hideGroupChat(userId, gameId, new ChatRepository.DataCallback<Boolean>() {
                @Override
                public void onSuccess(Boolean data) {
                    if (!isAdded()) return;
                    chatItems.remove(position);
                    adapter.notifyItemRemoved(position);
                    Toast.makeText(requireContext(), R.string.chat_archived, Toast.LENGTH_SHORT).show();

                    if (chatItems.isEmpty()) {
                        noChatsText.setText(R.string.no_chats);
                        noChatsText.setVisibility(View.VISIBLE);
                        chatsRecycler.setVisibility(View.GONE);
                    }
                }

                @Override
                public void onError(String error) {
                    if (!isAdded()) return;
                    adapter.notifyItemChanged(position);
                    Toast.makeText(requireContext(), getString(R.string.failed_to_archive_chat) + error, Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            String privateChatId = chat.getChatId().replace("private_", "");
            chatRepository.hidePrivateChat(userId, privateChatId, new ChatRepository.DataCallback<Boolean>() {
                @Override
                public void onSuccess(Boolean data) {
                    if (!isAdded()) return;
                    chatItems.remove(position);
                    adapter.notifyItemRemoved(position);
                    Toast.makeText(requireContext(), R.string.chat_archived, Toast.LENGTH_SHORT).show();

                    if (chatItems.isEmpty()) {
                        noChatsText.setText(R.string.no_chats);
                        noChatsText.setVisibility(View.VISIBLE);
                        chatsRecycler.setVisibility(View.GONE);
                    }
                }

                @Override
                public void onError(String error) {
                    if (!isAdded()) return;
                    adapter.notifyItemChanged(position);
                    Toast.makeText(requireContext(), getString(R.string.failed_to_archive_chat) + error, Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void deleteChatPermanently(ChatItem chat, int position) {
        String userId = authManager.getCurrentUserId();

        if (chat.getChatType().equals("group")) {
            String gameId = chat.getChatId().replace("group_", "");
            chatRepository.deleteGroupChatForUser(userId, gameId, new ChatRepository.DataCallback<Boolean>() {
                @Override
                public void onSuccess(Boolean data) {
                    if (!isAdded()) return;
                    chatItems.remove(position);
                    adapter.notifyItemRemoved(position);
                    Toast.makeText(requireContext(), R.string.chat_deleted, Toast.LENGTH_SHORT).show();

                    if (chatItems.isEmpty()) {
                        noChatsText.setText(R.string.no_chats);
                        noChatsText.setVisibility(View.VISIBLE);
                        chatsRecycler.setVisibility(View.GONE);
                    }
                }

                @Override
                public void onError(String error) {
                    if (!isAdded()) return;
                    adapter.notifyItemChanged(position);
                    Toast.makeText(requireContext(), getString(R.string.failed_to_delete_chat) + error, Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            String privateChatId = chat.getChatId().replace("private_", "");
            chatRepository.deletePrivateChatForUser(userId, privateChatId, new ChatRepository.DataCallback<Boolean>() {
                @Override
                public void onSuccess(Boolean data) {
                    if (!isAdded()) return;
                    chatItems.remove(position);
                    adapter.notifyItemRemoved(position);
                    Toast.makeText(requireContext(), R.string.chat_deleted, Toast.LENGTH_SHORT).show();

                    if (chatItems.isEmpty()) {
                        noChatsText.setText(R.string.no_chats);
                        noChatsText.setVisibility(View.VISIBLE);
                        chatsRecycler.setVisibility(View.GONE);
                    }
                }

                @Override
                public void onError(String error) {
                    if (!isAdded()) return;
                    adapter.notifyItemChanged(position);
                    Toast.makeText(requireContext(), getString(R.string.failed_to_delete_chat) + error, Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void showRestoreOrDeleteDialog(ChatItem chat, int position) {
        String[] options = {getString(R.string.unarchive), getString(R.string.delete_permanently)};
        new AlertDialog.Builder(requireContext())
                .setTitle(chat.getChatName())
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        restoreChat(chat, position);
                    } else {
                        showDeleteArchivedConfirmationDialog(chat, position);
                    }
                })
                .setNegativeButton(R.string.cancel, (dialog, which) -> {
                    adapter.notifyItemChanged(position);
                })
                .setOnCancelListener(dialog -> {
                    adapter.notifyItemChanged(position);
                })
                .show();
    }

    private void showDeleteArchivedConfirmationDialog(ChatItem chat, int position) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.delete_chat_title)
                .setMessage(R.string.delete_chat_message)
                .setPositiveButton(R.string.delete_permanently, (dialog, which) -> deleteArchivedChatPermanently(chat, position))
                .setNegativeButton(R.string.cancel, (dialog, which) -> {
                    adapter.notifyItemChanged(position);
                })
                .setOnCancelListener(dialog -> {
                    adapter.notifyItemChanged(position);
                })
                .show();
    }

    private void restoreChat(ChatItem chat, int position) {
        String userId = authManager.getCurrentUserId();

        chatRepository.unhideChat(userId, chat.getChatId(), new ChatRepository.DataCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean data) {
                if (!isAdded()) return;
                archivedChatItems.remove(position);
                adapter.notifyItemRemoved(position);
                Toast.makeText(requireContext(), R.string.chat_unarchived, Toast.LENGTH_SHORT).show();

                if (archivedChatItems.isEmpty()) {
                    noChatsText.setText(R.string.no_archived_chats);
                    noChatsText.setVisibility(View.VISIBLE);
                    chatsRecycler.setVisibility(View.GONE);
                }
            }

            @Override
            public void onError(String error) {
                if (!isAdded()) return;
                adapter.notifyItemChanged(position);
                Toast.makeText(requireContext(), getString(R.string.failed_to_unarchive_chat) + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void deleteArchivedChatPermanently(ChatItem chat, int position) {
        String userId = authManager.getCurrentUserId();

        if (chat.getChatType().equals("group")) {
            String gameId = chat.getChatId().replace("group_", "");
            chatRepository.deleteGroupChatForUser(userId, gameId, new ChatRepository.DataCallback<Boolean>() {
                @Override
                public void onSuccess(Boolean data) {
                    if (!isAdded()) return;
                    archivedChatItems.remove(position);
                    adapter.notifyItemRemoved(position);
                    Toast.makeText(requireContext(), R.string.chat_deleted, Toast.LENGTH_SHORT).show();

                    if (archivedChatItems.isEmpty()) {
                        noChatsText.setText(R.string.no_archived_chats);
                        noChatsText.setVisibility(View.VISIBLE);
                        chatsRecycler.setVisibility(View.GONE);
                    }
                }

                @Override
                public void onError(String error) {
                    if (!isAdded()) return;
                    adapter.notifyItemChanged(position);
                    Toast.makeText(requireContext(), getString(R.string.failed_to_delete_chat) + error, Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            String privateChatId = chat.getChatId().replace("private_", "");
            chatRepository.deletePrivateChatForUser(userId, privateChatId, new ChatRepository.DataCallback<Boolean>() {
                @Override
                public void onSuccess(Boolean data) {
                    if (!isAdded()) return;
                    archivedChatItems.remove(position);
                    adapter.notifyItemRemoved(position);
                    Toast.makeText(requireContext(), R.string.chat_deleted, Toast.LENGTH_SHORT).show();

                    if (archivedChatItems.isEmpty()) {
                        noChatsText.setText(R.string.no_archived_chats);
                        noChatsText.setVisibility(View.VISIBLE);
                        chatsRecycler.setVisibility(View.GONE);
                    }
                }

                @Override
                public void onError(String error) {
                    if (!isAdded()) return;
                    adapter.notifyItemChanged(position);
                    Toast.makeText(requireContext(), getString(R.string.failed_to_delete_chat) + error, Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}
