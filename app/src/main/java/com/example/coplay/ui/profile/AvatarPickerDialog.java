package com.example.coplay.ui.profile;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.coplay.R;
import com.example.coplay.adapters.AvatarAdapter;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;

/**
 * Bottom sheet dialog for selecting an avatar from the preset gallery
 */
public class AvatarPickerDialog extends BottomSheetDialogFragment {

    private static final String ARG_CURRENT_AVATAR_ID = "current_avatar_id";

    private int currentAvatarId;
    private OnAvatarSelectedListener listener;
    private AvatarAdapter adapter;

    public interface OnAvatarSelectedListener {
        void onAvatarSelected(int avatarId);
    }

    public static AvatarPickerDialog newInstance(int currentAvatarId) {
        AvatarPickerDialog dialog = new AvatarPickerDialog();
        Bundle args = new Bundle();
        args.putInt(ARG_CURRENT_AVATAR_ID, currentAvatarId);
        dialog.setArguments(args);
        return dialog;
    }

    public void setOnAvatarSelectedListener(OnAvatarSelectedListener listener) {
        this.listener = listener;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            currentAvatarId = getArguments().getInt(ARG_CURRENT_AVATAR_ID, 0);
        }
        setStyle(STYLE_NORMAL, R.style.Theme_CoPlay_BottomSheet);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_avatar_picker, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView avatarGrid = view.findViewById(R.id.avatar_grid);
        MaterialButton cancelButton = view.findViewById(R.id.cancel_button);

        // Setup grid
        avatarGrid.setLayoutManager(new GridLayoutManager(requireContext(), 4));

        adapter = new AvatarAdapter(avatarId -> {
            if (listener != null) {
                listener.onAvatarSelected(avatarId);
            }
            dismiss();
        });

        // Set current selection
        if (currentAvatarId > 0) {
            adapter.setSelectedAvatarId(currentAvatarId);
        }

        avatarGrid.setAdapter(adapter);

        // Cancel button
        cancelButton.setOnClickListener(v -> dismiss());
    }
}
