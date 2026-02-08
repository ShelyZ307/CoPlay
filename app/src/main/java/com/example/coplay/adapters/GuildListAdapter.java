package com.example.coplay.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.coplay.R;
import com.example.coplay.models.Guild;

import java.util.ArrayList;
import java.util.List;

public class GuildListAdapter extends RecyclerView.Adapter<GuildListAdapter.GuildViewHolder> {

    private List<Guild> guilds = new ArrayList<>();
    private final String currentUserId;
    private final OnGuildClickListener listener;

    public interface OnGuildClickListener {
        void onGuildClick(Guild guild);
    }

    public GuildListAdapter(String currentUserId, OnGuildClickListener listener) {
        this.currentUserId = currentUserId;
        this.listener = listener;
    }

    public void setGuilds(List<Guild> guilds) {
        this.guilds = guilds;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public GuildViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_guild, parent, false);
        return new GuildViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GuildViewHolder holder, int position) {
        Guild guild = guilds.get(position);
        holder.bind(guild, currentUserId, listener);
    }

    @Override
    public int getItemCount() {
        return guilds.size();
    }

    static class GuildViewHolder extends RecyclerView.ViewHolder {
        private final TextView guildNameText;
        private final TextView guildMembersText;
        private final TextView guildRoleText;

        public GuildViewHolder(@NonNull View itemView) {
            super(itemView);
            guildNameText = itemView.findViewById(R.id.guild_name_text);
            guildMembersText = itemView.findViewById(R.id.guild_members_text);
            guildRoleText = itemView.findViewById(R.id.guild_role_text);
        }

        public void bind(Guild guild, String currentUserId, OnGuildClickListener listener) {
            guildNameText.setText(guild.getName());

            String membersText = itemView.getContext().getString(
                    R.string.guild_members, guild.getMemberCount(), Guild.MAX_MEMBERS);
            guildMembersText.setText(membersText);

            String role = guild.getMemberRole(currentUserId);
            if (Guild.ROLE_MASTER.equals(role)) {
                guildRoleText.setText(R.string.guild_master);
            } else if (Guild.ROLE_MANAGER.equals(role)) {
                guildRoleText.setText(R.string.guild_manager);
            } else {
                guildRoleText.setText(R.string.guild_member);
            }

            itemView.setOnClickListener(v -> listener.onGuildClick(guild));
        }
    }
}
