package com.example.coplay.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.coplay.R;
import com.example.coplay.models.GuildInvite;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class GuildInviteAdapter extends RecyclerView.Adapter<GuildInviteAdapter.InviteViewHolder> {

    private List<GuildInvite> invites;
    private final OnInviteActionListener listener;

    public interface OnInviteActionListener {
        void onAccept(GuildInvite invite);
        void onDecline(GuildInvite invite);
    }

    public GuildInviteAdapter(OnInviteActionListener listener) {
        this.invites = new ArrayList<>();
        this.listener = listener;
    }

    public void setInvites(List<GuildInvite> invites) {
        this.invites = invites;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public InviteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_guild_invite, parent, false);
        return new InviteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull InviteViewHolder holder, int position) {
        GuildInvite invite = invites.get(position);
        holder.bind(invite, listener);
    }

    @Override
    public int getItemCount() {
        return invites.size();
    }

    static class InviteViewHolder extends RecyclerView.ViewHolder {
        private final TextView guildNameText;
        private final TextView fromText;
        private final MaterialButton acceptButton;
        private final MaterialButton declineButton;

        public InviteViewHolder(@NonNull View itemView) {
            super(itemView);
            guildNameText = itemView.findViewById(R.id.invite_guild_name);
            fromText = itemView.findViewById(R.id.invite_from_text);
            acceptButton = itemView.findViewById(R.id.accept_button);
            declineButton = itemView.findViewById(R.id.decline_button);
        }

        public void bind(GuildInvite invite, OnInviteActionListener listener) {
            guildNameText.setText(invite.getGuildName());
            fromText.setText(itemView.getContext().getString(R.string.invited_by, invite.getFromUsername()));

            acceptButton.setOnClickListener(v -> listener.onAccept(invite));
            declineButton.setOnClickListener(v -> listener.onDecline(invite));
        }
    }
}
