package com.example.coplay.ui.guild;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.PopupMenu;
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
import com.example.coplay.adapters.GuildMemberAdapter;
import com.example.coplay.models.Guild;
import com.example.coplay.models.GuildMember;
import com.example.coplay.models.User;
import com.example.coplay.repository.AuthManager;
import com.example.coplay.repository.FriendsRepository;
import com.example.coplay.repository.GuildRepository;
import com.example.coplay.repository.UserRepository;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GuildDetailFragment extends Fragment {

    private TextView guildNameHeader;
    private TextView announcementText;
    private TextView membersHeader;
    private ImageButton editAnnouncementButton;
    private MaterialButton guildChatButton;
    private MaterialButton inviteMemberButton;
    private MaterialButton renameGuildButton;
    private MaterialButton leaveGuildButton;
    private RecyclerView membersRecycler;
    private ProgressBar progressBar;

    private GuildMemberAdapter memberAdapter;
    private AuthManager authManager;
    private GuildRepository guildRepository;
    private UserRepository userRepository;
    private FriendsRepository friendsRepository;

    private String guildId;
    private String guildName;
    private Guild currentGuild;
    private String currentUserId;
    private String currentUsername;
    private ValueEventListener guildListener;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_guild_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        authManager = ((MainActivity) requireActivity()).getAuthManager();
        guildRepository = GuildRepository.getInstance();
        userRepository = UserRepository.getInstance();
        friendsRepository = FriendsRepository.getInstance();
        currentUserId = authManager.getCurrentUserId();

        if (getArguments() != null) {
            guildId = getArguments().getString("guildId");
            guildName = getArguments().getString("guildName");
        }

        guildNameHeader = view.findViewById(R.id.guild_name_header);
        announcementText = view.findViewById(R.id.announcement_text);
        membersHeader = view.findViewById(R.id.members_header);
        editAnnouncementButton = view.findViewById(R.id.edit_announcement_button);
        guildChatButton = view.findViewById(R.id.guild_chat_button);
        inviteMemberButton = view.findViewById(R.id.invite_member_button);
        renameGuildButton = view.findViewById(R.id.rename_guild_button);
        leaveGuildButton = view.findViewById(R.id.leave_guild_button);
        membersRecycler = view.findViewById(R.id.members_recycler);
        progressBar = view.findViewById(R.id.progress_bar);

        guildNameHeader.setText(guildName);

        // Load current user's username for invite messages
        userRepository.getUser(currentUserId, new UserRepository.DataCallback<User>() {
            @Override
            public void onSuccess(User user) {
                currentUsername = user.getUsername();
            }

            @Override
            public void onError(String error) {
                currentUsername = "Unknown";
            }
        });

        setupMembersRecycler();
        setupButtons();
        setupGuildListener();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (guildListener != null && guildId != null) {
            guildRepository.removeGuildListener(guildId, guildListener);
        }
    }

    private void setupMembersRecycler() {
        memberAdapter = new GuildMemberAdapter(currentUserId, this::showMemberOptionsMenu);
        membersRecycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        membersRecycler.setAdapter(memberAdapter);
    }

    private void setupButtons() {
        guildChatButton.setOnClickListener(v -> {
            Bundle args = new Bundle();
            args.putString("guildId", guildId);
            args.putString("guildName", guildName);
            Navigation.findNavController(requireView())
                    .navigate(R.id.action_guildDetailFragment_to_guildChatFragment, args);
        });

        editAnnouncementButton.setOnClickListener(v -> showEditAnnouncementDialog());
        inviteMemberButton.setOnClickListener(v -> showInviteMemberDialog());
        renameGuildButton.setOnClickListener(v -> showRenameGuildDialog());
        leaveGuildButton.setOnClickListener(v -> showLeaveGuildDialog());
    }

    private void setupGuildListener() {
        progressBar.setVisibility(View.VISIBLE);

        guildListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!isAdded()) return;
                currentGuild = snapshot.getValue(Guild.class);
                if (currentGuild != null) {
                    updateUI();
                    loadMemberDetails();
                }
                progressBar.setVisibility(View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if (!isAdded()) return;
                progressBar.setVisibility(View.GONE);
                Toast.makeText(requireContext(), "Failed to load guild", Toast.LENGTH_SHORT).show();
            }
        };

        guildRepository.listenToGuild(guildId, guildListener);
    }

    private void updateUI() {
        guildNameHeader.setText(currentGuild.getName());
        guildName = currentGuild.getName();

        // Update announcement
        String announcement = currentGuild.getAnnouncement();
        if (announcement != null && !announcement.isEmpty()) {
            announcementText.setText(announcement);
        } else {
            announcementText.setText(R.string.no_announcement);
        }

        // Update members header
        membersHeader.setText(getString(R.string.guild_members,
                currentGuild.getMemberCount(), Guild.MAX_MEMBERS));

        // Update button visibility based on permissions
        String myRole = currentGuild.getMemberRole(currentUserId);
        memberAdapter.setCurrentUserRole(myRole);

        boolean canEditAnnouncement = currentGuild.canUpdateAnnouncement(currentUserId);
        editAnnouncementButton.setVisibility(canEditAnnouncement ? View.VISIBLE : View.GONE);

        boolean canInvite = currentGuild.canInviteMembers(currentUserId);
        inviteMemberButton.setVisibility(canInvite ? View.VISIBLE : View.GONE);

        boolean canRename = currentGuild.canRenameGuild(currentUserId);
        renameGuildButton.setVisibility(canRename ? View.VISIBLE : View.GONE);

        // Master cannot leave (must transfer or disband)
        boolean isMaster = Guild.ROLE_MASTER.equals(myRole);
        leaveGuildButton.setVisibility(isMaster ? View.GONE : View.VISIBLE);
    }

    private void loadMemberDetails() {
        Map<String, String> members = currentGuild.getMembers();
        if (members == null || members.isEmpty()) {
            memberAdapter.setMembers(new ArrayList<>());
            return;
        }

        List<GuildMember> memberList = new ArrayList<>();
        final int[] loadedCount = {0};
        final int totalMembers = members.size();

        for (Map.Entry<String, String> entry : members.entrySet()) {
            String userId = entry.getKey();
            String role = entry.getValue();

            userRepository.getUser(userId, new UserRepository.DataCallback<User>() {
                @Override
                public void onSuccess(User user) {
                    if (!isAdded()) return;
                    memberList.add(new GuildMember(userId, user.getUsername(), role, user.getAvatarId()));
                    loadedCount[0]++;
                    if (loadedCount[0] == totalMembers) {
                        // Sort: Master first, then Managers, then Members
                        memberList.sort((a, b) -> {
                            int roleOrder = getRoleOrder(a.getRole()) - getRoleOrder(b.getRole());
                            if (roleOrder != 0) return roleOrder;
                            return a.getUsername().compareToIgnoreCase(b.getUsername());
                        });
                        memberAdapter.setMembers(memberList);
                    }
                }

                @Override
                public void onError(String error) {
                    if (!isAdded()) return;
                    memberList.add(new GuildMember(userId, "Unknown", role));
                    loadedCount[0]++;
                    if (loadedCount[0] == totalMembers) {
                        memberAdapter.setMembers(memberList);
                    }
                }
            });
        }
    }

    private int getRoleOrder(String role) {
        switch (role) {
            case Guild.ROLE_MASTER: return 0;
            case Guild.ROLE_MANAGER: return 1;
            default: return 2;
        }
    }

    private void showMemberOptionsMenu(GuildMember member, View anchor) {
        PopupMenu popup = new PopupMenu(requireContext(), anchor);
        String myRole = currentGuild.getMemberRole(currentUserId);

        // Master can promote/demote
        if (Guild.ROLE_MASTER.equals(myRole)) {
            if (Guild.ROLE_MEMBER.equals(member.getRole())) {
                popup.getMenu().add(0, 1, 0, R.string.promote_to_manager);
            } else if (Guild.ROLE_MANAGER.equals(member.getRole())) {
                popup.getMenu().add(0, 2, 0, R.string.demote_to_member);
            }
        }

        // Master or Manager can remove (based on permissions)
        if (currentGuild.canRemoveMember(currentUserId, member.getUserId())) {
            popup.getMenu().add(0, 3, 0, R.string.remove_from_guild);
        }

        popup.setOnMenuItemClickListener(item -> {
            switch (item.getItemId()) {
                case 1:
                    promoteToManager(member);
                    return true;
                case 2:
                    demoteToMember(member);
                    return true;
                case 3:
                    showRemoveMemberDialog(member);
                    return true;
            }
            return false;
        });

        popup.show();
    }

    private void promoteToManager(GuildMember member) {
        guildRepository.promoteToManager(guildId, currentUserId, member.getUserId(),
                new GuildRepository.DataCallback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean data) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), R.string.member_promoted, Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(String error) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void demoteToMember(GuildMember member) {
        guildRepository.demoteToMember(guildId, currentUserId, member.getUserId(),
                new GuildRepository.DataCallback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean data) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), R.string.member_demoted, Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(String error) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showRemoveMemberDialog(GuildMember member) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.remove_from_guild)
                .setMessage("Remove " + member.getUsername() + " from the guild?")
                .setPositiveButton(R.string.remove, (dialog, which) -> removeMember(member))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void removeMember(GuildMember member) {
        guildRepository.removeMember(guildId, currentUserId, member.getUserId(),
                new GuildRepository.DataCallback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean data) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), R.string.member_removed, Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(String error) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showEditAnnouncementDialog() {
        EditText input = new EditText(requireContext());
        input.setText(currentGuild.getAnnouncement());
        input.setHint(R.string.announcement_hint);

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.edit_announcement)
                .setView(input)
                .setPositiveButton(R.string.save, (dialog, which) -> {
                    String announcement = input.getText().toString().trim();
                    updateAnnouncement(announcement);
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void updateAnnouncement(String announcement) {
        guildRepository.updateAnnouncement(guildId, currentUserId, announcement,
                new GuildRepository.DataCallback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean data) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), R.string.announcement_updated, Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(String error) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showInviteMemberDialog() {
        progressBar.setVisibility(View.VISIBLE);

        // Get friends list and filter out those already in guild
        friendsRepository.getFriendIds(currentUserId, new FriendsRepository.DataCallback<List<String>>() {
            @Override
            public void onSuccess(List<String> friendIds) {
                if (!isAdded()) return;
                List<String> availableFriendIds = new ArrayList<>();
                for (String friendId : friendIds) {
                    if (!currentGuild.isMember(friendId)) {
                        availableFriendIds.add(friendId);
                    }
                }

                if (availableFriendIds.isEmpty()) {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(requireContext(), R.string.no_friends_to_invite, Toast.LENGTH_SHORT).show();
                    return;
                }

                // Load friend usernames
                loadFriendsForInvite(availableFriendIds);
            }

            @Override
            public void onError(String error) {
                if (!isAdded()) return;
                progressBar.setVisibility(View.GONE);
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadFriendsForInvite(List<String> friendIds) {
        List<User> friends = new ArrayList<>();
        final int[] loadedCount = {0};

        for (String friendId : friendIds) {
            userRepository.getUser(friendId, new UserRepository.DataCallback<User>() {
                @Override
                public void onSuccess(User user) {
                    if (!isAdded()) return;
                    friends.add(user);
                    loadedCount[0]++;
                    if (loadedCount[0] == friendIds.size()) {
                        progressBar.setVisibility(View.GONE);
                        showFriendSelectionDialog(friends);
                    }
                }

                @Override
                public void onError(String error) {
                    if (!isAdded()) return;
                    loadedCount[0]++;
                    if (loadedCount[0] == friendIds.size()) {
                        progressBar.setVisibility(View.GONE);
                        if (!friends.isEmpty()) {
                            showFriendSelectionDialog(friends);
                        }
                    }
                }
            });
        }
    }

    private void showFriendSelectionDialog(List<User> friends) {
        String[] friendNames = new String[friends.size()];
        for (int i = 0; i < friends.size(); i++) {
            friendNames[i] = friends.get(i).getUsername();
        }

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.select_friend_to_invite)
                .setItems(friendNames, (dialog, which) -> {
                    User selectedFriend = friends.get(which);
                    inviteMember(selectedFriend);
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void inviteMember(User friend) {
        if (currentGuild.isFull()) {
            Toast.makeText(requireContext(), R.string.guild_full, Toast.LENGTH_SHORT).show();
            return;
        }

        String inviterName = currentUsername != null ? currentUsername : "Unknown";

        guildRepository.sendGuildInvite(guildId, guildName, currentUserId, inviterName, friend.getUserId(),
                new GuildRepository.DataCallback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean data) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), R.string.invite_sent, Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(String error) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), getString(R.string.failed_to_invite) + error, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showRenameGuildDialog() {
        EditText input = new EditText(requireContext());
        input.setText(currentGuild.getName());

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.rename_guild)
                .setView(input)
                .setPositiveButton(R.string.save, (dialog, which) -> {
                    String newName = input.getText().toString().trim();
                    if (!newName.isEmpty()) {
                        renameGuild(newName);
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void renameGuild(String newName) {
        guildRepository.renameGuild(guildId, currentUserId, newName,
                new GuildRepository.DataCallback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean data) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), R.string.guild_renamed, Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(String error) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showLeaveGuildDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.leave_guild)
                .setMessage(R.string.leave_guild_confirm)
                .setPositiveButton(R.string.leave_guild, (dialog, which) -> leaveGuild())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void leaveGuild() {
        guildRepository.leaveGuild(guildId, currentUserId, new GuildRepository.DataCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean data) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), R.string.left_guild, Toast.LENGTH_SHORT).show();
                Navigation.findNavController(requireView()).popBackStack();
            }

            @Override
            public void onError(String error) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
