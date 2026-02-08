package com.example.coplay.ui.guild;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ProgressBar;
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
import com.example.coplay.adapters.GuildInviteAdapter;
import com.example.coplay.adapters.GuildListAdapter;
import com.example.coplay.models.Guild;
import com.example.coplay.models.GuildInvite;
import com.example.coplay.repository.AuthManager;
import com.example.coplay.repository.GuildRepository;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class GuildListFragment extends Fragment {

    private RecyclerView guildsRecycler;
    private RecyclerView invitesRecycler;
    private TextView noGuildsText;
    private TextView invitesHeader;
    private ProgressBar progressBar;
    private MaterialButton createGuildButton;
    private GuildListAdapter adapter;
    private GuildInviteAdapter inviteAdapter;
    private AuthManager authManager;
    private GuildRepository guildRepository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_guild_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        authManager = ((MainActivity) requireActivity()).getAuthManager();
        guildRepository = GuildRepository.getInstance();

        guildsRecycler = view.findViewById(R.id.guilds_recycler);
        invitesRecycler = view.findViewById(R.id.invites_recycler);
        noGuildsText = view.findViewById(R.id.no_guilds_text);
        invitesHeader = view.findViewById(R.id.invites_header);
        progressBar = view.findViewById(R.id.progress_bar);
        createGuildButton = view.findViewById(R.id.create_guild_button);

        setupRecyclerViews();

        createGuildButton.setOnClickListener(v -> showCreateGuildDialog());
    }

    @Override
    public void onResume() {
        super.onResume();
        loadGuilds();
        loadPendingInvites();
    }

    private void setupRecyclerViews() {
        String userId = authManager.getCurrentUserId();
        adapter = new GuildListAdapter(userId, this::onGuildClick);
        guildsRecycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        guildsRecycler.setAdapter(adapter);

        inviteAdapter = new GuildInviteAdapter(new GuildInviteAdapter.OnInviteActionListener() {
            @Override
            public void onAccept(GuildInvite invite) {
                acceptInvite(invite);
            }

            @Override
            public void onDecline(GuildInvite invite) {
                declineInvite(invite);
            }
        });
        invitesRecycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        invitesRecycler.setAdapter(inviteAdapter);
    }

    private void loadGuilds() {
        progressBar.setVisibility(View.VISIBLE);
        noGuildsText.setVisibility(View.GONE);

        String userId = authManager.getCurrentUserId();
        guildRepository.getUserGuilds(userId, new GuildRepository.DataCallback<List<Guild>>() {
            @Override
            public void onSuccess(List<Guild> guilds) {
                if (!isAdded()) return;
                progressBar.setVisibility(View.GONE);
                if (guilds.isEmpty()) {
                    noGuildsText.setVisibility(View.VISIBLE);
                    guildsRecycler.setVisibility(View.GONE);
                } else {
                    noGuildsText.setVisibility(View.GONE);
                    guildsRecycler.setVisibility(View.VISIBLE);
                    adapter.setGuilds(guilds);
                }
            }

            @Override
            public void onError(String error) {
                if (!isAdded()) return;
                progressBar.setVisibility(View.GONE);
                Toast.makeText(requireContext(), "Failed to load guilds: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadPendingInvites() {
        String userId = authManager.getCurrentUserId();
        if (userId == null) return;

        guildRepository.getPendingGuildInvites(userId, new GuildRepository.DataCallback<List<GuildInvite>>() {
            @Override
            public void onSuccess(List<GuildInvite> invites) {
                if (!isAdded()) return;
                if (invites.isEmpty()) {
                    invitesHeader.setVisibility(View.GONE);
                    invitesRecycler.setVisibility(View.GONE);
                } else {
                    invitesHeader.setVisibility(View.VISIBLE);
                    invitesRecycler.setVisibility(View.VISIBLE);
                    inviteAdapter.setInvites(invites);
                }
            }

            @Override
            public void onError(String error) {
                if (!isAdded()) return;
                invitesHeader.setVisibility(View.GONE);
                invitesRecycler.setVisibility(View.GONE);
            }
        });
    }

    private void acceptInvite(GuildInvite invite) {
        String userId = authManager.getCurrentUserId();
        if (userId == null) return;

        guildRepository.acceptGuildInvite(invite.getInviteId(), invite.getGuildId(), userId,
                new GuildRepository.DataCallback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean data) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), R.string.guild_invite_accepted, Toast.LENGTH_SHORT).show();
                        loadPendingInvites();
                        loadGuilds();
                    }

                    @Override
                    public void onError(String error) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(),
                                getString(R.string.failed_to_accept_invite) + error,
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void declineInvite(GuildInvite invite) {
        guildRepository.declineGuildInvite(invite.getInviteId(),
                new GuildRepository.DataCallback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean data) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), R.string.guild_invite_declined, Toast.LENGTH_SHORT).show();
                        loadPendingInvites();
                    }

                    @Override
                    public void onError(String error) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(),
                                getString(R.string.failed_to_decline_invite) + error,
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showCreateGuildDialog() {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_create_guild, null);
        EditText guildNameInput = dialogView.findViewById(R.id.guild_name_input);

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.create_guild)
                .setView(dialogView)
                .setPositiveButton(R.string.create, (dialog, which) -> {
                    String name = guildNameInput.getText().toString().trim();
                    if (!name.isEmpty()) {
                        createGuild(name);
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void createGuild(String name) {
        progressBar.setVisibility(View.VISIBLE);
        String userId = authManager.getCurrentUserId();

        guildRepository.createGuild(name, userId, new GuildRepository.DataCallback<Guild>() {
            @Override
            public void onSuccess(Guild guild) {
                if (!isAdded()) return;
                progressBar.setVisibility(View.GONE);
                Toast.makeText(requireContext(), R.string.guild_created, Toast.LENGTH_SHORT).show();
                loadGuilds();
            }

            @Override
            public void onError(String error) {
                if (!isAdded()) return;
                progressBar.setVisibility(View.GONE);
                Toast.makeText(requireContext(), getString(R.string.failed_to_create_guild) + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void onGuildClick(Guild guild) {
        Bundle args = new Bundle();
        args.putString("guildId", guild.getGuildId());
        args.putString("guildName", guild.getName());
        Navigation.findNavController(requireView())
                .navigate(R.id.action_guildListFragment_to_guildDetailFragment, args);
    }
}
