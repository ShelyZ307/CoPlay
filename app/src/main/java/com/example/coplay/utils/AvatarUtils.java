package com.example.coplay.utils;

import android.widget.ImageView;
import android.widget.TextView;

import com.example.coplay.R;

/**
 * Utility class for managing avatar display across the app.
 * Provides a fixed set of preset avatars that users can choose from.
 */
public class AvatarUtils {

    // Default avatar ID (0 means no avatar selected, use default)
    public static final int DEFAULT_AVATAR_ID = 0;

    // Array of all available avatar drawable resource IDs
    private static final int[] AVATAR_DRAWABLES = {
            R.drawable.avatar_1,
            R.drawable.avatar_2,
            R.drawable.avatar_3,
            R.drawable.avatar_4,
            R.drawable.avatar_5,
            R.drawable.avatar_6,
            R.drawable.avatar_7,
            R.drawable.avatar_8,
            R.drawable.avatar_9,
            R.drawable.avatar_10,
            R.drawable.avatar_11,
            R.drawable.avatar_12
    };

    /**
     * Get all available avatar drawable resource IDs
     */
    public static int[] getAllAvatars() {
        return AVATAR_DRAWABLES;
    }

    /**
     * Get the total number of available avatars
     */
    public static int getAvatarCount() {
        return AVATAR_DRAWABLES.length;
    }

    /**
     * Get the drawable resource ID for a given avatar ID
     * @param avatarId The avatar ID (1-12), 0 returns default
     * @return The drawable resource ID
     */
    public static int getAvatarDrawable(int avatarId) {
        if (avatarId <= 0 || avatarId > AVATAR_DRAWABLES.length) {
            return R.drawable.avatar_default;
        }
        return AVATAR_DRAWABLES[avatarId - 1]; // Avatar IDs are 1-based
    }

    /**
     * Set avatar on an ImageView with optional initial text fallback
     * @param imageView The ImageView to set the avatar on
     * @param initialTextView Optional TextView for displaying initial (can be null)
     * @param avatarId The avatar ID
     * @param username Username for generating initial (used if avatarId is 0)
     */
    public static void setAvatar(ImageView imageView, TextView initialTextView, int avatarId, String username) {
        int drawableRes = getAvatarDrawable(avatarId);
        imageView.setImageResource(drawableRes);

        // Handle initial text visibility
        if (initialTextView != null) {
            if (avatarId <= 0 && username != null && !username.isEmpty()) {
                // Show initial only for default avatar
                initialTextView.setVisibility(android.view.View.VISIBLE);
                initialTextView.setText(String.valueOf(username.charAt(0)).toUpperCase());
            } else {
                // Hide initial when using a preset avatar
                initialTextView.setVisibility(android.view.View.GONE);
            }
        }
    }

    /**
     * Simple avatar setter without initial text
     * @param imageView The ImageView to set the avatar on
     * @param avatarId The avatar ID
     */
    public static void setAvatar(ImageView imageView, int avatarId) {
        imageView.setImageResource(getAvatarDrawable(avatarId));
    }

    /**
     * Set avatar with initial letter overlay
     * This version shows the initial letter on top of the avatar background
     * @param imageView The ImageView for the background
     * @param initialTextView The TextView for the initial letter
     * @param avatarId The avatar ID
     * @param username The username to extract initial from
     */
    public static void setAvatarWithInitial(ImageView imageView, TextView initialTextView,
                                             int avatarId, String username) {
        int drawableRes = getAvatarDrawable(avatarId);
        imageView.setImageResource(drawableRes);

        if (initialTextView != null && username != null && !username.isEmpty()) {
            initialTextView.setVisibility(android.view.View.VISIBLE);
            initialTextView.setText(String.valueOf(username.charAt(0)).toUpperCase());
        } else if (initialTextView != null) {
            initialTextView.setVisibility(android.view.View.GONE);
        }
    }
}
