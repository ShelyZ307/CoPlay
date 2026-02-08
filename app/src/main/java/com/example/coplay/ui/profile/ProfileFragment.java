package com.example.coplay.ui.profile;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.coplay.MainActivity;
import com.example.coplay.R;
import com.example.coplay.models.User;
import com.example.coplay.repository.AuthManager;
import com.example.coplay.repository.UserRepository;
import com.example.coplay.utils.AvatarUtils;
import com.google.android.material.button.MaterialButton;

public class ProfileFragment extends Fragment {

    private ImageView avatarImage;
    private TextView avatarInitial;
    private View avatarContainer;
    private TextView usernameText;
    private TextView emailText;
    private TextView platformText;
    private TextView playstyleText;
    private TextView languageText;
    private TextView availabilityText;
    private TextView bioText;
    private View progressBar;
    private AuthManager authManager;
    private UserRepository userRepository;
    private User currentUser;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        authManager = ((MainActivity) requireActivity()).getAuthManager();
        userRepository = UserRepository.getInstance();

        avatarImage = view.findViewById(R.id.avatar_image);
        avatarInitial = view.findViewById(R.id.avatar_initial);
        avatarContainer = view.findViewById(R.id.avatar_container);
        usernameText = view.findViewById(R.id.username_text);
        emailText = view.findViewById(R.id.email_text);
        platformText = view.findViewById(R.id.platform_text);
        playstyleText = view.findViewById(R.id.playstyle_text);
        languageText = view.findViewById(R.id.language_text);
        availabilityText = view.findViewById(R.id.availability_text);
        bioText = view.findViewById(R.id.bio_text);
        MaterialButton editProfileButton = view.findViewById(R.id.edit_profile_button);
        MaterialButton logoutButton = view.findViewById(R.id.logout_button);
        progressBar = view.findViewById(R.id.progress_bar);

        // Set up avatar click listener
        avatarContainer.setOnClickListener(v -> openAvatarPicker());

        loadUserProfile();

        if (editProfileButton != null) {
            editProfileButton.setOnClickListener(v -> editProfile());
        }
        if (logoutButton != null) {
            logoutButton.setOnClickListener(v -> logout());
        }
    }

    private void openAvatarPicker() {
        if (currentUser == null) return;

        AvatarPickerDialog dialog = AvatarPickerDialog.newInstance(currentUser.getAvatarId());
        dialog.setOnAvatarSelectedListener(avatarId -> {
            // Update avatar in Firebase
            saveAvatarSelection(avatarId);
        });
        dialog.show(getChildFragmentManager(), "avatar_picker");
    }

    private void saveAvatarSelection(int avatarId) {
        if (currentUser == null) return;

        currentUser.setAvatarId(avatarId);
        String userId = authManager.getCurrentUserId();
        if (userId == null) return;

        userRepository.updateUser(userId, currentUser, new UserRepository.DataCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean data) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), R.string.avatar_updated, Toast.LENGTH_SHORT).show();
                updateAvatarDisplay(avatarId, currentUser.getUsername());
            }

            @Override
            public void onError(String error) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "Failed to update avatar: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateAvatarDisplay(int avatarId, String username) {
        AvatarUtils.setAvatarWithInitial(avatarImage, avatarInitial, avatarId, username);
    }

    private void loadUserProfile() {
        String userId = authManager.getCurrentUserId();
        if (userId == null) return;

        setLoading(true);

        userRepository.getUser(userId, new UserRepository.DataCallback<>() {
            @Override
            public void onSuccess(User user) {
                if (!isAdded()) return;
                setLoading(false);
                currentUser = user;

                // Migrate existing users: set default avatar if none set
                if (user.getAvatarId() == 0) {
                    // Assign a random default avatar (1-12) for new/migrated users
                    int defaultAvatarId = (int) (Math.random() * 12) + 1;
                    user.setAvatarId(defaultAvatarId);
                    // Save the default avatar silently
                    userRepository.updateUser(userId, user, new UserRepository.DataCallback<Boolean>() {
                        @Override
                        public void onSuccess(Boolean data) {
                            // Silently updated
                        }

                        @Override
                        public void onError(String error) {
                            // Ignore migration errors
                        }
                    });
                }

                displayUserInfo(user);
            }

            @Override
            public void onError(String error) {
                if (!isAdded()) return;
                setLoading(false);
                Toast.makeText(requireContext(), "Failed to load profile: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayUserInfo(User user) {
        usernameText.setText(user.getUsername());
        emailText.setText(user.getEmail());

        // Display avatar
        updateAvatarDisplay(user.getAvatarId(), user.getUsername());

        String notSpecified = getString(R.string.not_specified);

        String platforms = (user.getPlatforms() != null && !user.getPlatforms().isEmpty())
                ? String.join(", ", user.getPlatforms()) : notSpecified;
        platformText.setText(platforms);

        String playstyles = (user.getPlaystyles() != null && !user.getPlaystyles().isEmpty())
                ? String.join(", ", user.getPlaystyles()) : notSpecified;
        playstyleText.setText(playstyles);

        String lang = (user.getLanguage() != null) ? user.getLanguage() : notSpecified;
        languageText.setText(lang);

        String availabilities = (user.getAvailabilities() != null && !user.getAvailabilities().isEmpty())
                ? String.join(", ", user.getAvailabilities()) : notSpecified;
        availabilityText.setText(availabilities);

        bioText.setText((user.getBio() != null && !user.getBio().isEmpty()) ? user.getBio() : getString(R.string.no_biography));
    }

    private void editProfile() {
        Navigation.findNavController(requireView()).navigate(R.id.action_profile_to_edit_profile);
    }

    private void logout() {
        ((MainActivity) requireActivity()).handleLogout();
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadUserProfile();
    }
}
