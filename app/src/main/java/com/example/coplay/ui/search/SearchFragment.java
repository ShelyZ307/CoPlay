package com.example.coplay.ui.search;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.coplay.MainActivity;
import com.example.coplay.R;
import com.example.coplay.adapters.SearchResultsAdapter;
import com.example.coplay.models.Game;
import com.example.coplay.models.User;
import com.example.coplay.repository.AuthManager;
import com.example.coplay.repository.FriendsRepository;
import com.example.coplay.repository.GamesRepository;
import com.example.coplay.repository.UserRepository;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class SearchFragment extends Fragment {

    private Spinner gameSpinner;
    private Spinner platformSpinner;
    private Spinner playstyleSpinner;
    private Spinner languageSpinner;
    private Spinner availabilitySpinner;
    private MaterialButton searchButton;
    private RecyclerView resultsRecycler;
    private View progressBar;
    private SearchResultsAdapter adapter;
    private AuthManager authManager;
    private UserRepository userRepository;
    private FriendsRepository friendsRepository;
    private GamesRepository gamesRepository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_search, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        authManager = ((MainActivity) requireActivity()).getAuthManager();
        userRepository = UserRepository.getInstance();
        friendsRepository = FriendsRepository.getInstance();
        gamesRepository = GamesRepository.getInstance();

        gameSpinner = view.findViewById(R.id.game_spinner);
        platformSpinner = view.findViewById(R.id.platform_spinner);
        playstyleSpinner = view.findViewById(R.id.playstyle_spinner);
        languageSpinner = view.findViewById(R.id.language_spinner);
        availabilitySpinner = view.findViewById(R.id.availability_spinner);
        searchButton = view.findViewById(R.id.search_button);
        resultsRecycler = view.findViewById(R.id.results_recycler);
        progressBar = view.findViewById(R.id.progress_bar);

        setupSpinners();
        setupRecyclerView();

        searchButton.setOnClickListener(v -> performSearch());
    }

    private void setupSpinners() {
        List<Game> games = gamesRepository.getAllGames();
        List<String> gameNames = new ArrayList<>();
        gameNames.add("All Games");
        for (Game game : games) {
            gameNames.add(game.getName());
        }
        gameSpinner.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, gameNames));

        String[] platforms = {"All Platforms", "PC", "PlayStation", "Xbox", "Mobile"};
        platformSpinner.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, platforms));

        String[] playstyles = {"All Playstyles", getString(R.string.playstyle_casual), getString(R.string.playstyle_competitive), getString(R.string.playstyle_coop)};
        playstyleSpinner.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, playstyles));

        String[] languages = {"All Languages", getString(R.string.lang_english), getString(R.string.lang_hebrew)};
        languageSpinner.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, languages));

        String[] availabilities = {"All Availabilities", getString(R.string.availability_evening), getString(R.string.availability_weekend), getString(R.string.availability_flexible)};
        availabilitySpinner.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, availabilities));
    }

    private void setupRecyclerView() {
        adapter = new SearchResultsAdapter(new SearchResultsAdapter.OnUserActionListener() {
            @Override
            public void onAddFriend(User user) {
                sendFriendRequest(user);
            }

            @Override
            public void onSendMessage(User user) {
                checkFriendshipAndNavigate(user);
            }

            @Override
            public void checkFriendshipStatus(User user, SearchResultsAdapter.FriendshipStatusCallback callback) {
                checkUserFriendshipStatus(user, callback);
            }
        });

        resultsRecycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        resultsRecycler.setAdapter(adapter);
    }

    private void performSearch() {
        String selectedGame = gameSpinner.getSelectedItem().toString();
        String selectedPlatform = platformSpinner.getSelectedItem().toString();
        String selectedPlaystyle = playstyleSpinner.getSelectedItem().toString();
        String selectedLanguage = languageSpinner.getSelectedItem().toString();
        String selectedAvailability = availabilitySpinner.getSelectedItem().toString();

        // Convert game name to game ID since gamesIPlay stores IDs
        String game = null;
        if (!selectedGame.equals("All Games")) {
            Game selectedGameObj = gamesRepository.getGameByName(selectedGame);
            if (selectedGameObj != null) {
                game = selectedGameObj.getGameId();
            }
        }
        String platform = selectedPlatform.equals("All Platforms") ? null : selectedPlatform;
        String playstyle = selectedPlaystyle.equals("All Playstyles") ? null : selectedPlaystyle;
        String language = selectedLanguage.equals("All Languages") ? null : selectedLanguage;
        String availability = selectedAvailability.equals("All Availabilities") ? null : selectedAvailability;

        setLoading(true);

        userRepository.searchUsers(game, platform, playstyle, language, availability, new UserRepository.DataCallback<List<User>>() {
            @Override
            public void onSuccess(List<User> users) {
                if (!isAdded()) return;
                setLoading(false);
                String currentUserId = authManager.getCurrentUserId();
                List<User> filteredUsers = new ArrayList<>();
                for (User user : users) {
                    if (!user.getUserId().equals(currentUserId)) {
                        filteredUsers.add(user);
                    }
                }
                adapter.setUsers(filteredUsers);
            }

            @Override
            public void onError(String error) {
                if (!isAdded()) return;
                setLoading(false);
                Toast.makeText(requireContext(), "Search failed: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void sendFriendRequest(User user) {
        String currentUserId = authManager.getCurrentUserId();
        userRepository.getUser(currentUserId, new UserRepository.DataCallback<User>() {
            @Override
            public void onSuccess(User currentUser) {
                if (!isAdded()) return;
                friendsRepository.sendFriendRequest(currentUserId, currentUser.getUsername(), user.getUserId(),
                        new FriendsRepository.DataCallback<Boolean>() {
                            @Override
                            public void onSuccess(Boolean data) {
                                if (!isAdded()) return;
                                Toast.makeText(requireContext(), R.string.request_sent, Toast.LENGTH_SHORT).show();
                                adapter.notifyDataSetChanged();
                            }

                            @Override
                            public void onError(String error) {
                                if (!isAdded()) return;
                                Toast.makeText(requireContext(), "Failed to send request: " + error, Toast.LENGTH_SHORT).show();
                            }
                        });
            }

            @Override
            public void onError(String error) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "Failed to load user data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void checkFriendshipAndNavigate(User user) {
        String currentUserId = authManager.getCurrentUserId();
        friendsRepository.areFriends(currentUserId, user.getUserId(), new FriendsRepository.DataCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean areFriends) {
                if (!isAdded()) return;
                if (areFriends) {
                    Bundle args = new Bundle();
                    args.putString("friendId", user.getUserId());
                    args.putString("friendUsername", user.getUsername());
                    Navigation.findNavController(requireView()).navigate(R.id.privateChatFragment, args);
                } else {
                    Toast.makeText(requireContext(), "You must be friends to send messages", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(String error) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "Failed to check friendship", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void checkUserFriendshipStatus(User user, SearchResultsAdapter.FriendshipStatusCallback callback) {
        String currentUserId = authManager.getCurrentUserId();

        // First check if already friends
        friendsRepository.areFriends(currentUserId, user.getUserId(), new FriendsRepository.DataCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean areFriends) {
                if (areFriends) {
                    callback.onStatusChecked(SearchResultsAdapter.FriendshipStatus.ALREADY_FRIENDS);
                } else {
                    // Check if request already sent
                    friendsRepository.hasPendingRequest(currentUserId, user.getUserId(), new FriendsRepository.DataCallback<Boolean>() {
                        @Override
                        public void onSuccess(Boolean hasPending) {
                            if (hasPending) {
                                callback.onStatusChecked(SearchResultsAdapter.FriendshipStatus.REQUEST_SENT);
                            } else {
                                callback.onStatusChecked(SearchResultsAdapter.FriendshipStatus.NOT_FRIENDS);
                            }
                        }

                        @Override
                        public void onError(String error) {
                            callback.onStatusChecked(SearchResultsAdapter.FriendshipStatus.NOT_FRIENDS);
                        }
                    });
                }
            }

            @Override
            public void onError(String error) {
                callback.onStatusChecked(SearchResultsAdapter.FriendshipStatus.NOT_FRIENDS);
            }
        });
    }

    private void setLoading(boolean loading) {
        searchButton.setEnabled(!loading);
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
    }
}
