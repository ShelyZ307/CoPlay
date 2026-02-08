package com.example.coplay.ui.friends;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.coplay.MainActivity;
import com.example.coplay.R;
import com.example.coplay.adapters.FriendRequestsAdapter;
import com.example.coplay.adapters.FriendsAdapter;
import com.example.coplay.models.FriendRequest;
import com.example.coplay.models.User;
import com.example.coplay.repository.AuthManager;
import com.example.coplay.repository.FriendsRepository;
import com.example.coplay.repository.GamesRepository;
import com.example.coplay.repository.UserRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class FriendsFragment extends Fragment {

    private RecyclerView requestsRecycler;
    private RecyclerView friendsRecycler;
    private TextView noRequestsText;
    private TextView noFriendsText;
    private View progressBar;
    private FriendRequestsAdapter requestsAdapter;
    private FriendsAdapter friendsAdapter;
    private AuthManager authManager;
    private FriendsRepository friendsRepository;
    private UserRepository userRepository;
    private GamesRepository gamesRepository;
    private List<String> currentUserGames;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_friends, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        authManager = ((MainActivity) requireActivity()).getAuthManager();
        friendsRepository = FriendsRepository.getInstance();
        userRepository = UserRepository.getInstance();
        gamesRepository = GamesRepository.getInstance();

        requestsRecycler = view.findViewById(R.id.requests_recycler);
        friendsRecycler = view.findViewById(R.id.friends_recycler);
        noRequestsText = view.findViewById(R.id.no_requests_text);
        noFriendsText = view.findViewById(R.id.no_friends_text);
        progressBar = view.findViewById(R.id.progress_bar);

        setupRecyclerViews();
        loadFriendRequests();
        loadFriends();
    }

    private void setupRecyclerViews() {
        requestsAdapter = new FriendRequestsAdapter(new FriendRequestsAdapter.OnRequestActionListener() {
            @Override
            public void onAccept(FriendRequest request) {
                acceptFriendRequest(request);
            }

            @Override
            public void onDecline(FriendRequest request) {
                declineFriendRequest(request);
            }
        });

        requestsRecycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        requestsRecycler.setAdapter(requestsAdapter);

        friendsAdapter = new FriendsAdapter(new FriendsAdapter.OnFriendClickListener() {
            @Override
            public void onFriendClick(User friend) {
                // Could navigate to friend profile in the future
            }

            @Override
            public void onChatClick(User friend) {
                navigateToPrivateChat(friend);
            }

            @Override
            public void onRemoveClick(User friend) {
                showRemoveFriendDialog(friend);
            }
        });

        friendsRecycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        friendsRecycler.setAdapter(friendsAdapter);
    }

    private void loadFriendRequests() {
        String currentUserId = authManager.getCurrentUserId();
        if (currentUserId == null) return;

        setLoading(true);

        friendsRepository.getFriendRequests(currentUserId, new FriendsRepository.DataCallback<List<FriendRequest>>() {
            @Override
            public void onSuccess(List<FriendRequest> requests) {
                if (!isAdded()) return;
                setLoading(false);
                requestsAdapter.setRequests(requests);
                noRequestsText.setVisibility(requests.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String error) {
                if (!isAdded()) return;
                setLoading(false);
                Toast.makeText(requireContext(), "Failed to load requests: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadFriends() {
        String currentUserId = authManager.getCurrentUserId();
        if (currentUserId == null) return;

        // First load current user's games
        userRepository.getUser(currentUserId, new UserRepository.DataCallback<User>() {
            @Override
            public void onSuccess(User currentUser) {
                if (!isAdded()) return;
                currentUserGames = currentUser.getGamesIPlay() != null
                    ? currentUser.getGamesIPlay()
                    : new ArrayList<>();

                friendsRepository.getFriends(currentUserId, new FriendsRepository.DataCallback<List<String>>() {
                    @Override
                    public void onSuccess(List<String> friendIds) {
                        if (!isAdded()) return;
                        if (friendIds.isEmpty()) {
                            noFriendsText.setVisibility(View.VISIBLE);
                            friendsAdapter.setFriends(new ArrayList<>());
                            return;
                        }

                        noFriendsText.setVisibility(View.GONE);
                        loadFriendDetails(friendIds);
                    }

                    @Override
                    public void onError(String error) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), "Failed to load friends: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onError(String error) {
                if (!isAdded()) return;
                currentUserGames = new ArrayList<>();
                Toast.makeText(requireContext(), "Failed to load user data: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadFriendDetails(List<String> friendIds) {
        List<User> friends = new ArrayList<>();
        Map<String, String> friendIdToCommonGame = new HashMap<>();
        final int[] loadedCount = {0};

        for (String friendId : friendIds) {
            userRepository.getUser(friendId, new UserRepository.DataCallback<User>() {
                @Override
                public void onSuccess(User user) {
                    if (!isAdded()) return;
                    friends.add(user);

                    String commonGame = findCommonGame(user.getGamesIPlay());
                    friendIdToCommonGame.put(friendId, commonGame);

                    loadedCount[0]++;
                    if (loadedCount[0] == friendIds.size()) {
                        friendsAdapter.setFriends(friends);
                        friendsAdapter.setCommonGames(friendIdToCommonGame);
                    }
                }

                @Override
                public void onError(String error) {
                    if (!isAdded()) return;
                    loadedCount[0]++;
                    if (loadedCount[0] == friendIds.size()) {
                        friendsAdapter.setFriends(friends);
                        friendsAdapter.setCommonGames(friendIdToCommonGame);
                    }
                }
            });
        }
    }

    private String findCommonGame(List<String> friendGames) {
        if (currentUserGames == null || currentUserGames.isEmpty() ||
            friendGames == null || friendGames.isEmpty()) {
            return "No common games";
        }

        // Find intersection
        Set<String> userGamesSet = new HashSet<>(currentUserGames);
        for (String gameId : friendGames) {
            if (userGamesSet.contains(gameId)) {
                // Found a common game, return its name
                String gameName = gamesRepository.getGameNameById(gameId);
                return gameName != null ? gameName : "No common games";
            }
        }

        return "No common games";
    }

    private void acceptFriendRequest(FriendRequest request) {
        String currentUserId = authManager.getCurrentUserId();
        if (currentUserId == null) return;

        friendsRepository.acceptFriendRequest(request.getRequestId(), currentUserId, request.getFromUserId(),
                new FriendsRepository.DataCallback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean data) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), "Friend request accepted!", Toast.LENGTH_SHORT).show();
                        loadFriendRequests();
                        loadFriends();
                    }

                    @Override
                    public void onError(String error) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), "Failed to accept request: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void declineFriendRequest(FriendRequest request) {
        friendsRepository.declineFriendRequest(request.getRequestId(), new FriendsRepository.DataCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean data) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "Friend request declined", Toast.LENGTH_SHORT).show();
                loadFriendRequests();
            }

            @Override
            public void onError(String error) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "Failed to decline request: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showRemoveFriendDialog(User friend) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Remove Friend")
                .setMessage("Are you sure you want to remove " + friend.getUsername() + " from your friends list?")
                .setPositiveButton("Remove", (dialog, which) -> removeFriend(friend))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void removeFriend(User friend) {
        String currentUserId = authManager.getCurrentUserId();
        if (currentUserId == null) return;

        friendsRepository.removeFriend(currentUserId, friend.getUserId(), new FriendsRepository.DataCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean data) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), friend.getUsername() + " removed from friends list", Toast.LENGTH_SHORT).show();
                loadFriends();
            }

            @Override
            public void onError(String error) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "Failed to remove friend: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void navigateToPrivateChat(User friend) {
        Bundle args = new Bundle();
        args.putString("friendId", friend.getUserId());
        args.putString("friendUsername", friend.getUsername());
        Navigation.findNavController(requireView()).navigate(R.id.action_friends_to_private_chat, args);
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
    }
}
