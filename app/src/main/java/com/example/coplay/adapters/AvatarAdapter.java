package com.example.coplay.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.coplay.R;
import com.example.coplay.utils.AvatarUtils;
import com.google.android.material.card.MaterialCardView;

/**
 * Adapter for displaying avatar options in a grid
 */
public class AvatarAdapter extends RecyclerView.Adapter<AvatarAdapter.AvatarViewHolder> {

    private final int[] avatarDrawables;
    private int selectedPosition = -1;
    private final OnAvatarSelectedListener listener;

    public interface OnAvatarSelectedListener {
        void onAvatarSelected(int avatarId);
    }

    public AvatarAdapter(OnAvatarSelectedListener listener) {
        this.avatarDrawables = AvatarUtils.getAllAvatars();
        this.listener = listener;
    }

    /**
     * Set the currently selected avatar
     * @param avatarId The avatar ID (1-based index)
     */
    public void setSelectedAvatarId(int avatarId) {
        int oldPosition = selectedPosition;
        selectedPosition = avatarId - 1; // Convert to 0-based index

        if (oldPosition >= 0 && oldPosition < avatarDrawables.length) {
            notifyItemChanged(oldPosition);
        }
        if (selectedPosition >= 0 && selectedPosition < avatarDrawables.length) {
            notifyItemChanged(selectedPosition);
        }
    }

    @NonNull
    @Override
    public AvatarViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_avatar, parent, false);
        return new AvatarViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AvatarViewHolder holder, int position) {
        int drawableRes = avatarDrawables[position];
        boolean isSelected = position == selectedPosition;
        holder.bind(drawableRes, isSelected, position + 1, listener); // Avatar ID is 1-based
    }

    @Override
    public int getItemCount() {
        return avatarDrawables.length;
    }

    static class AvatarViewHolder extends RecyclerView.ViewHolder {
        private final MaterialCardView avatarCard;
        private final ImageView avatarImage;
        private final ImageView selectedCheck;

        public AvatarViewHolder(@NonNull View itemView) {
            super(itemView);
            avatarCard = itemView.findViewById(R.id.avatar_card);
            avatarImage = itemView.findViewById(R.id.avatar_image);
            selectedCheck = itemView.findViewById(R.id.selected_check);
        }

        public void bind(int drawableRes, boolean isSelected, int avatarId, OnAvatarSelectedListener listener) {
            avatarImage.setImageResource(drawableRes);

            // Show selection state
            if (isSelected) {
                avatarCard.setStrokeColor(itemView.getContext().getColor(R.color.primary));
                avatarCard.setStrokeWidth(4);
                selectedCheck.setVisibility(View.VISIBLE);
            } else {
                avatarCard.setStrokeColor(itemView.getContext().getColor(android.R.color.transparent));
                avatarCard.setStrokeWidth(0);
                selectedCheck.setVisibility(View.GONE);
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAvatarSelected(avatarId);
                }
            });
        }
    }
}
