package com.example.coplay.adapters;

import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.coplay.R;
import com.example.coplay.models.ChatItem;
import com.example.coplay.utils.AvatarUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class ChatListAdapter extends RecyclerView.Adapter<ChatListAdapter.ChatViewHolder> {

    private List<ChatItem> chats;
    private final OnChatClickListener listener;
    private Set<String> unreadChatIds;

    public interface OnChatClickListener {
        void onChatClick(ChatItem chat);
    }

    public ChatListAdapter(OnChatClickListener listener) {
        this.chats = new ArrayList<>();
        this.listener = listener;
    }

    public void setChats(List<ChatItem> chats) {
        this.chats = chats;
        notifyDataSetChanged();
    }

    public void setUnreadChatIds(Set<String> unreadChatIds) {
        this.unreadChatIds = unreadChatIds;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_chat, parent, false);
        return new ChatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        ChatItem chat = chats.get(position);
        boolean isUnread = unreadChatIds != null && unreadChatIds.contains(chat.getChatId());
        holder.bind(chat, listener, isUnread);
    }

    @Override
    public int getItemCount() {
        return chats.size();
    }

    static class ChatViewHolder extends RecyclerView.ViewHolder {
        private final ImageView avatarImage;
        private final TextView avatarInitial;
        private final TextView chatNameText;
        private final TextView lastMessageText;
        private final TextView timeText;
        private final View unreadIndicator;

        public ChatViewHolder(@NonNull View itemView) {
            super(itemView);
            avatarImage = itemView.findViewById(R.id.chat_avatar_image);
            avatarInitial = itemView.findViewById(R.id.chat_avatar_initial);
            chatNameText = itemView.findViewById(R.id.chat_name);
            lastMessageText = itemView.findViewById(R.id.last_message);
            timeText = itemView.findViewById(R.id.time_text);
            unreadIndicator = itemView.findViewById(R.id.unread_indicator);
        }

        public void bind(ChatItem chat, OnChatClickListener listener, boolean isUnread) {
            chatNameText.setText(chat.getChatName());
            lastMessageText.setText(chat.getLastMessage() != null ? chat.getLastMessage() : "No messages");

            // Set avatar using AvatarUtils
            AvatarUtils.setAvatar(avatarImage, avatarInitial, chat.getAvatarId(), chat.getChatName());

            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
            timeText.setText(sdf.format(new Date(chat.getLastMessageTime())));

            // Show unread indicator and bold text for unread chats
            if (unreadIndicator != null) {
                unreadIndicator.setVisibility(isUnread ? View.VISIBLE : View.GONE);
            }
            chatNameText.setTypeface(null, isUnread ? Typeface.BOLD : Typeface.NORMAL);
            lastMessageText.setTypeface(null, isUnread ? Typeface.BOLD : Typeface.NORMAL);

            itemView.setOnClickListener(v -> listener.onChatClick(chat));
        }
    }
}
