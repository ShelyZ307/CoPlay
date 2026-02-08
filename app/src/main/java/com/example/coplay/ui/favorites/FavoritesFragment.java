package com.example.coplay.ui.favorites;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.coplay.MainActivity;
import com.example.coplay.R;
import com.example.coplay.adapters.DiscoverGamesAdapter;
import com.example.coplay.adapters.MyGamesAdapter;
import com.example.coplay.models.Game;
import com.example.coplay.models.User;
import com.example.coplay.repository.AuthManager;
import com.example.coplay.repository.GamesRepository;
import com.example.coplay.repository.UserRepository;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FavoritesFragment extends Fragment {

    // Views
    private MaterialButtonToggleGroup tabToggle;
    private MaterialButton tabMyGames;
    private MaterialButton tabDiscover;
    private View searchContainer;
    private EditText searchInput;
    private ImageView clearSearch;
    private View categoryScroll;
    private ChipGroup categoryChips;
    private View myGamesContainer;
    private View discoverContainer;
    private RecyclerView myGamesRecycler;
    private RecyclerView discoverRecycler;
    private View emptyMyGames;
    private View emptyDiscover;
    private MaterialButton btnGoDiscover;
    private View progressBar;

    // Adapters
    private MyGamesAdapter myGamesAdapter;
    private DiscoverGamesAdapter discoverGamesAdapter;

    // Data
    private AuthManager authManager;
    private UserRepository userRepository;
    private GamesRepository gamesRepository;
    private User currentUser;
    private String currentCategory = GamesRepository.CATEGORY_ALL;
    private String currentSearchQuery = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_favorites, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        authManager = ((MainActivity) requireActivity()).getAuthManager();
        userRepository = UserRepository.getInstance();
        gamesRepository = GamesRepository.getInstance();

        initViews(view);
        setupTabs();
        setupSearch();
        setupCategoryChips();
        setupRecyclerViews();
        loadUserData();
    }

    private void initViews(View view) {
        tabToggle = view.findViewById(R.id.tab_toggle);
        tabMyGames = view.findViewById(R.id.tab_my_games);
        tabDiscover = view.findViewById(R.id.tab_discover);
        searchContainer = view.findViewById(R.id.search_container);
        searchInput = view.findViewById(R.id.search_input);
        clearSearch = view.findViewById(R.id.clear_search);
        categoryScroll = view.findViewById(R.id.category_scroll);
        categoryChips = view.findViewById(R.id.category_chips);
        myGamesContainer = view.findViewById(R.id.my_games_container);
        discoverContainer = view.findViewById(R.id.discover_container);
        myGamesRecycler = view.findViewById(R.id.my_games_recycler);
        discoverRecycler = view.findViewById(R.id.discover_recycler);
        emptyMyGames = view.findViewById(R.id.empty_my_games);
        emptyDiscover = view.findViewById(R.id.empty_discover);
        btnGoDiscover = view.findViewById(R.id.btn_go_discover);
        progressBar = view.findViewById(R.id.progress_bar);

        // Go to Discover button
        btnGoDiscover.setOnClickListener(v -> {
            tabToggle.check(R.id.tab_discover);
        });
    }

    private void setupTabs() {
        tabToggle.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == R.id.tab_my_games) {
                    showMyGamesTab();
                } else if (checkedId == R.id.tab_discover) {
                    showDiscoverTab();
                }
            }
        });
    }

    private void showMyGamesTab() {
        myGamesContainer.setVisibility(View.VISIBLE);
        discoverContainer.setVisibility(View.GONE);
        searchContainer.setVisibility(View.GONE);
        categoryScroll.setVisibility(View.GONE);
        emptyDiscover.setVisibility(View.GONE);

        updateMyGamesVisibility();
    }

    private void showDiscoverTab() {
        myGamesContainer.setVisibility(View.GONE);
        discoverContainer.setVisibility(View.VISIBLE);
        searchContainer.setVisibility(View.VISIBLE);
        categoryScroll.setVisibility(View.VISIBLE);
        emptyMyGames.setVisibility(View.GONE);

        // Refresh discover list with current user's games
        updateDiscoverList();
    }

    private void setupSearch() {
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearchQuery = s.toString();
                clearSearch.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
                filterDiscoverGames();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        clearSearch.setOnClickListener(v -> {
            searchInput.setText("");
            currentSearchQuery = "";
        });
    }

    private void setupCategoryChips() {
        Chip chipAll = categoryChips.findViewById(R.id.chip_all);
        Chip chipFps = categoryChips.findViewById(R.id.chip_fps);
        Chip chipMoba = categoryChips.findViewById(R.id.chip_moba);
        Chip chipBattleRoyale = categoryChips.findViewById(R.id.chip_battle_royale);
        Chip chipSports = categoryChips.findViewById(R.id.chip_sports);
        Chip chipRpg = categoryChips.findViewById(R.id.chip_rpg);
        Chip chipOther = categoryChips.findViewById(R.id.chip_other);

        View.OnClickListener chipClickListener = v -> {
            Chip chip = (Chip) v;
            if (chip.isChecked()) {
                currentCategory = getCategoryFromChip(chip.getId());
            } else {
                // If unchecking, default to All
                currentCategory = GamesRepository.CATEGORY_ALL;
                chipAll.setChecked(true);
            }
            filterDiscoverGames();
        };

        chipAll.setOnClickListener(chipClickListener);
        chipFps.setOnClickListener(chipClickListener);
        chipMoba.setOnClickListener(chipClickListener);
        chipBattleRoyale.setOnClickListener(chipClickListener);
        chipSports.setOnClickListener(chipClickListener);
        chipRpg.setOnClickListener(chipClickListener);
        chipOther.setOnClickListener(chipClickListener);
    }

    private String getCategoryFromChip(int chipId) {
        if (chipId == R.id.chip_all) return GamesRepository.CATEGORY_ALL;
        if (chipId == R.id.chip_fps) return GamesRepository.CATEGORY_FPS;
        if (chipId == R.id.chip_moba) return GamesRepository.CATEGORY_MOBA;
        if (chipId == R.id.chip_battle_royale) return GamesRepository.CATEGORY_BATTLE_ROYALE;
        if (chipId == R.id.chip_sports) return GamesRepository.CATEGORY_SPORTS;
        if (chipId == R.id.chip_rpg) return GamesRepository.CATEGORY_RPG;
        if (chipId == R.id.chip_other) return GamesRepository.CATEGORY_OTHER;
        return GamesRepository.CATEGORY_ALL;
    }

    private void setupRecyclerViews() {
        // My Games adapter
        myGamesAdapter = new MyGamesAdapter(new MyGamesAdapter.OnGameActionListener() {
            @Override
            public void onRemoveGame(Game game) {
                removeGameFromLibrary(game);
            }

            @Override
            public void onGameClick(Game game) {
                // Could navigate to game details or show a dialog
                Toast.makeText(requireContext(), game.getName(), Toast.LENGTH_SHORT).show();
            }
        });
        myGamesRecycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        myGamesRecycler.setAdapter(myGamesAdapter);

        // Discover Games adapter
        discoverGamesAdapter = new DiscoverGamesAdapter(new DiscoverGamesAdapter.OnGameActionListener() {
            @Override
            public void onAddGame(Game game) {
                addGameToLibrary(game);
            }

            @Override
            public void onGameClick(Game game) {
                // Could navigate to game details or show a dialog
                Toast.makeText(requireContext(), game.getName() + " - " + game.getCategory(), Toast.LENGTH_SHORT).show();
            }
        });
        discoverRecycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        discoverRecycler.setAdapter(discoverGamesAdapter);

        // Initialize discover list
        discoverGamesAdapter.setGames(gamesRepository.getAllGames());
    }

    private void loadUserData() {
        String userId = authManager.getCurrentUserId();
        if (userId == null) return;

        setLoading(true);

        userRepository.getUser(userId, new UserRepository.DataCallback<User>() {
            @Override
            public void onSuccess(User user) {
                if (!isAdded()) return;
                setLoading(false);
                currentUser = user;
                displayMyGames();
                updateDiscoverList();
            }

            @Override
            public void onError(String error) {
                if (!isAdded()) return;
                setLoading(false);
                Toast.makeText(requireContext(), "Failed to load user data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayMyGames() {
        if (currentUser == null) return;

        List<String> gameIds = currentUser.getGamesIPlay();
        List<Game> myGames = gamesRepository.getGamesByIds(gameIds);
        myGamesAdapter.setGames(myGames);

        updateMyGamesVisibility();
    }

    private void updateMyGamesVisibility() {
        boolean hasGames = myGamesAdapter.getItemCount() > 0;

        if (tabToggle.getCheckedButtonId() == R.id.tab_my_games) {
            myGamesRecycler.setVisibility(hasGames ? View.VISIBLE : View.GONE);
            emptyMyGames.setVisibility(hasGames ? View.GONE : View.VISIBLE);
        }
    }

    private void updateDiscoverList() {
        if (currentUser == null) return;

        // Get user's current games as a set for quick lookup
        List<String> userGameIds = currentUser.getGamesIPlay();
        Set<String> addedGameIds = userGameIds != null ? new HashSet<>(userGameIds) : new HashSet<>();
        discoverGamesAdapter.setAddedGameIds(addedGameIds);

        filterDiscoverGames();
    }

    private void filterDiscoverGames() {
        List<Game> filteredGames = gamesRepository.searchGames(currentSearchQuery, currentCategory);
        discoverGamesAdapter.setGames(filteredGames);

        // Show/hide empty state
        boolean hasResults = filteredGames.size() > 0;
        if (tabToggle.getCheckedButtonId() == R.id.tab_discover) {
            discoverRecycler.setVisibility(hasResults ? View.VISIBLE : View.GONE);
            emptyDiscover.setVisibility(hasResults ? View.GONE : View.VISIBLE);
        }
    }

    private void addGameToLibrary(Game game) {
        if (currentUser == null) return;

        List<String> gamesIPlay = currentUser.getGamesIPlay();
        if (gamesIPlay == null) {
            gamesIPlay = new ArrayList<>();
        }

        if (gamesIPlay.contains(game.getGameId())) {
            Toast.makeText(requireContext(), "Game already in your library", Toast.LENGTH_SHORT).show();
            return;
        }

        gamesIPlay.add(game.getGameId());
        currentUser.setGamesIPlay(gamesIPlay);
        updateUser("Added " + game.getName());
    }

    private void removeGameFromLibrary(Game game) {
        if (currentUser == null) return;

        List<String> gamesIPlay = currentUser.getGamesIPlay();
        if (gamesIPlay != null) {
            gamesIPlay.remove(game.getGameId());
            currentUser.setGamesIPlay(gamesIPlay);
            updateUser("Removed " + game.getName());
        }
    }

    private void updateUser(String successMessage) {
        String userId = authManager.getCurrentUserId();
        if (userId == null) return;

        userRepository.updateUser(userId, currentUser, new UserRepository.DataCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean data) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), successMessage, Toast.LENGTH_SHORT).show();
                displayMyGames();
                updateDiscoverList();
            }

            @Override
            public void onError(String error) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "Failed to update: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
    }
}
