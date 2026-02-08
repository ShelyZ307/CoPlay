package com.example.coplay.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.coplay.R;
import com.example.coplay.models.User;
import com.example.coplay.utils.AvatarUtils;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FriendsAdapter extends RecyclerView.Adapter<FriendsAdapter.FriendViewHolder> {

    private List<User> friends;
    private Map<String, String> friendIdToCommonGame;
    private final OnFriendClickListener listener;

    public interface OnFriendClickListener {
        void onFriendClick(User friend);
        void onChatClick(User friend);
        void onRemoveClick(User friend);
    }

    public FriendsAdapter(OnFriendClickListener listener) {
        this.friends = new ArrayList<>();
        this.friendIdToCommonGame = new HashMap<>();
        this.listener = listener;
    }

    public void setFriends(List<User> friends) {
        this.friends = friends;
        notifyDataSetChanged();
    }

    public void setCommonGames(Map<String, String> friendIdToCommonGame) {
        this.friendIdToCommonGame = friendIdToCommonGame;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FriendViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_friend, parent, false);
        return new FriendViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FriendViewHolder holder, int position) {
        User friend = friends.get(position);
        String commonGame = friendIdToCommonGame.getOrDefault(friend.getUserId(), "No common games");
        holder.bind(friend, commonGame, listener);
    }

    @Override
    public int getItemCount() {
        return friends.size();
    }

    static class FriendViewHolder extends RecyclerView.ViewHolder {
        private final ImageView avatarImage;
        private final TextView avatarInitial;
        private final TextView usernameText;
        private final TextView commonGameText;
        private final MaterialButton chatButton;
        private final MaterialButton removeButton;

        public FriendViewHolder(@NonNull View itemView) {
            super(itemView);
            avatarImage = itemView.findViewById(R.id.friend_avatar_image);
            avatarInitial = itemView.findViewById(R.id.friend_avatar_initial);
            usernameText = itemView.findViewById(R.id.friend_username);
            commonGameText = itemView.findViewById(R.id.friend_platform);
            chatButton = itemView.findViewById(R.id.chat_button);
            removeButton = itemView.findViewById(R.id.remove_button);
        }

        public void bind(User friend, String commonGame, OnFriendClickListener listener) {
            String username = friend.getUsername();
            usernameText.setText(username);
            commonGameText.setText(commonGame);

            // Set avatar using AvatarUtils
            AvatarUtils.setAvatarWithInitial(avatarImage, avatarInitial, friend.getAvatarId(), username);

            itemView.setOnClickListener(v -> listener.onFriendClick(friend));
            chatButton.setOnClickListener(v -> listener.onChatClick(friend));
            removeButton.setOnClickListener(v -> listener.onRemoveClick(friend));
        }
    }
}
