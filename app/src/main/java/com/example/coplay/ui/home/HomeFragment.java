package com.example.coplay.ui.home;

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

import com.example.coplay.MainActivity;
import com.example.coplay.R;
import com.example.coplay.models.Guild;
import com.example.coplay.models.User;
import com.example.coplay.repository.AuthManager;
import com.example.coplay.repository.FriendsRepository;
import com.example.coplay.repository.GuildRepository;
import com.example.coplay.repository.UserRepository;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class HomeFragment extends Fragment {

    private TextView usernameText;
    private TextView gamesCountText;
    private TextView friendsCountText;
    private TextView platformText;
    private TextView playstyleText;
    private TextView guildStatusText;
    private MaterialButton findPlayersButton;
    private MaterialCardView myGuildsCard;
    private View progressBar;
    private AuthManager authManager;
    private UserRepository userRepository;
    private FriendsRepository friendsRepository;
    private GuildRepository guildRepository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        authManager = ((MainActivity) requireActivity()).getAuthManager();
        userRepository = UserRepository.getInstance();
        friendsRepository = FriendsRepository.getInstance();
        guildRepository = GuildRepository.getInstance();

        usernameText = view.findViewById(R.id.username_text);
        gamesCountText = view.findViewById(R.id.games_count_text);
        friendsCountText = view.findViewById(R.id.friends_count_text);
        platformText = view.findViewById(R.id.platform_text);
        playstyleText = view.findViewById(R.id.playstyle_text);
        guildStatusText = view.findViewById(R.id.guild_status_text);
        findPlayersButton = view.findViewById(R.id.find_players_button);
        myGuildsCard = view.findViewById(R.id.my_guilds_card);
        progressBar = view.findViewById(R.id.progress_bar);

        loadUserData();
        loadGuildStatus();

        findPlayersButton.setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.searchFragment));

        myGuildsCard.setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.action_home_to_guild_list));
    }

    private void loadUserData() {
        String userId = authManager.getCurrentUserId();
        if (userId == null) return;


        progressBar.setVisibility(View.VISIBLE);

        userRepository.getUser(userId, new UserRepository.DataCallback<User>() {
            @Override
            public void onSuccess(User user) {
                if (!isAdded()) return;
                progressBar.setVisibility(View.GONE);
                displayUserData(user);
            }

            @Override
            public void onError(String error) {
                if (!isAdded()) return;
                progressBar.setVisibility(View.GONE);
                Toast.makeText(requireContext(), "Failed to load user data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayUserData(User user) {
        usernameText.setText("Hello, " + user.getUsername() + "!");

        // Games count
        int gamesCount = user.getGamesIPlay() != null ? user.getGamesIPlay().size() : 0;
        gamesCountText.setText(String.valueOf(gamesCount));

        // Platform
        platformText.setText(user.getPlatform() != null ? user.getPlatform() : "-");

        // Playstyle
        playstyleText.setText(user.getPlaystyle() != null ? user.getPlaystyle() : "-");

        // Load friends count from Firebase
        loadFriendsCount();
    }

    private void loadFriendsCount() {
        String userId = authManager.getCurrentUserId();
        if (userId == null) return;

        friendsRepository.getFriends(userId, new FriendsRepository.DataCallback<List<String>>() {
            @Override
            public void onSuccess(List<String> friendIds) {
                if (!isAdded()) return;
                friendsCountText.setText(String.valueOf(friendIds.size()));
            }

            @Override
            public void onError(String error) {
                if (!isAdded()) return;
                friendsCountText.setText("0");
            }
        });
    }

    private void loadGuildStatus() {
        String userId = authManager.getCurrentUserId();
        if (userId == null) return;

        guildRepository.getUserGuilds(userId, new GuildRepository.DataCallback<List<Guild>>() {
            @Override
            public void onSuccess(List<Guild> guilds) {
                if (!isAdded()) return;

                if (guilds.isEmpty()) {
                    guildStatusText.setText("You are not in any guild yet.");
                } else if (guilds.size() == 1) {
                    Guild guild = guilds.get(0);
                    String role = guild.getMemberRole(userId);
                    String roleLabel = getRoleLabel(role);
                    guildStatusText.setText("Guild: " + guild.getName() + " • Role: " + roleLabel);
                } else {
                    guildStatusText.setText("You are in " + guilds.size() + " guilds.");
                }
            }

            @Override
            public void onError(String error) {
                if (!isAdded()) return;
                guildStatusText.setText("You are not in any guild yet.");
            }
        });
    }

    private String getRoleLabel(String role) {
        if (role == null) return "Member";
        switch (role) {
            case Guild.ROLE_MASTER:
                return "Guild Master";
            case Guild.ROLE_MANAGER:
                return "Manager";
            case Guild.ROLE_MEMBER:
            default:
                return "Member";
        }
    }
}
