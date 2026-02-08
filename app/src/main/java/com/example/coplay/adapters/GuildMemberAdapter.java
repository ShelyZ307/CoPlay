package com.example.coplay.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.coplay.R;
import com.example.coplay.models.Guild;
import com.example.coplay.models.GuildMember;
import com.example.coplay.utils.AvatarUtils;

import java.util.ArrayList;
import java.util.List;

public class GuildMemberAdapter extends RecyclerView.Adapter<GuildMemberAdapter.MemberViewHolder> {

    private List<GuildMember> members = new ArrayList<>();
    private final String currentUserId;
    private String currentUserRole;
    private final OnMemberActionListener listener;

    public interface OnMemberActionListener {
        void onMemberOptionsClick(GuildMember member, View anchor);
    }

    public GuildMemberAdapter(String currentUserId, OnMemberActionListener listener) {
        this.currentUserId = currentUserId;
        this.listener = listener;
    }

    public void setMembers(List<GuildMember> members) {
        this.members = members;
        notifyDataSetChanged();
    }

    public void setCurrentUserRole(String role) {
        this.currentUserRole = role;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MemberViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_guild_member, parent, false);
        return new MemberViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MemberViewHolder holder, int position) {
        GuildMember member = members.get(position);
        holder.bind(member, currentUserId, currentUserRole, listener);
    }

    @Override
    public int getItemCount() {
        return members.size();
    }

    static class MemberViewHolder extends RecyclerView.ViewHolder {
        private final ImageView avatarImage;
        private final TextView avatarInitial;
        private final TextView memberNameText;
        private final TextView memberRoleText;
        private final ImageButton memberOptionsButton;

        public MemberViewHolder(@NonNull View itemView) {
            super(itemView);
            avatarImage = itemView.findViewById(R.id.member_avatar_image);
            avatarInitial = itemView.findViewById(R.id.member_avatar_initial);
            memberNameText = itemView.findViewById(R.id.member_name_text);
            memberRoleText = itemView.findViewById(R.id.member_role_text);
            memberOptionsButton = itemView.findViewById(R.id.member_options_button);
        }

        public void bind(GuildMember member, String currentUserId, String currentUserRole,
                        OnMemberActionListener listener) {
            memberNameText.setText(member.getUsername());
            memberRoleText.setText(member.getRoleDisplayName());

            // Set avatar using AvatarUtils
            AvatarUtils.setAvatar(avatarImage, avatarInitial, member.getAvatarId(), member.getUsername());

            // Show options button only if current user has permission to manage this member
            boolean canManage = canManageMember(currentUserId, currentUserRole, member);
            memberOptionsButton.setVisibility(canManage ? View.VISIBLE : View.GONE);

            if (canManage) {
                memberOptionsButton.setOnClickListener(v -> listener.onMemberOptionsClick(member, v));
            }
        }

        private boolean canManageMember(String currentUserId, String currentUserRole, GuildMember member) {
            // Can't manage yourself
            if (currentUserId.equals(member.getUserId())) {
                return false;
            }

            // Only master and manager can manage
            if (!Guild.ROLE_MASTER.equals(currentUserRole) && !Guild.ROLE_MANAGER.equals(currentUserRole)) {
                return false;
            }

            // Manager can only manage regular members
            if (Guild.ROLE_MANAGER.equals(currentUserRole)) {
                return Guild.ROLE_MEMBER.equals(member.getRole());
            }

            // Master can manage anyone except themselves (already handled above)
            return true;
        }
    }
}
