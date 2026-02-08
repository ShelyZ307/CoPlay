package com.example.coplay.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.coplay.R;
import com.example.coplay.models.User;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SearchResultsAdapter extends RecyclerView.Adapter<SearchResultsAdapter.UserViewHolder> {

    private List<User> users;
    private final OnUserActionListener listener;
    private Map<String, FriendshipStatus> friendshipStatusMap = new HashMap<>();

    public enum FriendshipStatus {
        NOT_FRIENDS,
        ALREADY_FRIENDS,
        REQUEST_SENT
    }

    public interface OnUserActionListener {
        void onAddFriend(User user);
        void onSendMessage(User user);
        void checkFriendshipStatus(User user, FriendshipStatusCallback callback);
    }

    public interface FriendshipStatusCallback {
        void onStatusChecked(FriendshipStatus status);
    }

    public SearchResultsAdapter(OnUserActionListener listener) {
        this.users = new ArrayList<>();
        this.listener = listener;
    }

    public void setUsers(List<User> users) {
        this.users = users;
        friendshipStatusMap.clear();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_search_result, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = users.get(position);
        holder.bind(user, listener);
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        private final TextView usernameText;
        private final TextView platformText;
        private final TextView playstyleText;
        private final MaterialButton addFriendButton;
        private final MaterialButton sendMessageButton;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            usernameText = itemView.findViewById(R.id.username_text);
            platformText = itemView.findViewById(R.id.platform_text);
            playstyleText = itemView.findViewById(R.id.playstyle_text);
            addFriendButton = itemView.findViewById(R.id.add_friend_button);
            sendMessageButton = itemView.findViewById(R.id.send_message_button);
        }

        public void bind(User user, OnUserActionListener listener) {
            usernameText.setText(user.getUsername());

            String platforms = user.getPlatforms() != null && !user.getPlatforms().isEmpty()
                ? String.join(", ", user.getPlatforms()) : "Not specified";
            platformText.setText(platforms);

            String playstyles = user.getPlaystyles() != null && !user.getPlaystyles().isEmpty()
                ? String.join(", ", user.getPlaystyles()) : "Not specified";
            playstyleText.setText(playstyles);

            // Check friendship status and update buttons accordingly
            listener.checkFriendshipStatus(user, status -> {
                switch (status) {
                    case ALREADY_FRIENDS:
                        addFriendButton.setText(R.string.my_friends);
                        addFriendButton.setEnabled(false);
                        sendMessageButton.setVisibility(View.VISIBLE);
                        sendMessageButton.setOnClickListener(v -> listener.onSendMessage(user));
                        break;
                    case REQUEST_SENT:
                        addFriendButton.setText(R.string.request_sent);
                        addFriendButton.setEnabled(false);
                        sendMessageButton.setVisibility(View.GONE);
                        break;
                    case NOT_FRIENDS:
                    default:
                        addFriendButton.setText(R.string.add_friend);
                        addFriendButton.setEnabled(true);
                        addFriendButton.setOnClickListener(v -> listener.onAddFriend(user));
                        sendMessageButton.setVisibility(View.GONE);
                        break;
                }
            });
        }
    }
}
