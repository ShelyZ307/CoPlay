package com.example.coplay.ui.profile;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.Spinner;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.coplay.MainActivity;
import com.example.coplay.R;
import com.example.coplay.models.User;
import com.example.coplay.repository.AuthManager;
import com.example.coplay.repository.UserRepository;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class ProfileSetupFragment extends Fragment {

    private CheckBox platformPC, platformPlayStation, platformXbox, platformMobile;
    private Spinner languageSpinner;
    private CheckBox playstyleCasual, playstyleCompetitive, playstyleCoop;
    private CheckBox availabilityEvening, availabilityWeekend, availabilityFlexible;
    private TextInputEditText bioInput;
    private MaterialButton saveButton;
    private View progressBar;
    private AuthManager authManager;
    private UserRepository userRepository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile_setup, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        authManager = ((MainActivity) requireActivity()).getAuthManager();
        userRepository = UserRepository.getInstance();

        platformPC = view.findViewById(R.id.platform_pc);
        platformPlayStation = view.findViewById(R.id.platform_playstation);
        platformXbox = view.findViewById(R.id.platform_xbox);
        platformMobile = view.findViewById(R.id.platform_mobile);

        languageSpinner = view.findViewById(R.id.language_spinner);

        playstyleCasual = view.findViewById(R.id.playstyle_casual);
        playstyleCompetitive = view.findViewById(R.id.playstyle_competitive);
        playstyleCoop = view.findViewById(R.id.playstyle_coop);

        availabilityEvening = view.findViewById(R.id.availability_evening);
        availabilityWeekend = view.findViewById(R.id.availability_weekend);
        availabilityFlexible = view.findViewById(R.id.availability_flexible);

        bioInput = view.findViewById(R.id.bio_input);
        saveButton = view.findViewById(R.id.save_button);
        progressBar = view.findViewById(R.id.progress_bar);

        setupSpinners();

        saveButton.setOnClickListener(v -> saveProfile());
    }

    private void setupSpinners() {
        String[] languages = {getString(R.string.lang_english)};
        languageSpinner.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, languages));
    }

    private void saveProfile() {
        String userId = authManager.getCurrentUserId();
        if (userId == null) {
            Toast.makeText(requireContext(), "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        List<String> selectedPlatforms = getSelectedPlatforms();
        List<String> selectedPlaystyles = getSelectedPlaystyles();
        List<String> selectedAvailabilities = getSelectedAvailabilities();

        if (selectedPlatforms.isEmpty()) {
            Toast.makeText(requireContext(), "Please select at least one platform", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedPlaystyles.isEmpty()) {
            Toast.makeText(requireContext(), "Please select at least one playstyle", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedAvailabilities.isEmpty()) {
            Toast.makeText(requireContext(), "Please select at least one availability", Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);

        userRepository.getUser(userId, new UserRepository.DataCallback<User>() {
            @Override
            public void onSuccess(User user) {
                if (!isAdded()) return;
                user.setPlatforms(selectedPlatforms);
                user.setLanguage(languageSpinner.getSelectedItem().toString());
                user.setPlaystyles(selectedPlaystyles);
                user.setAvailabilities(selectedAvailabilities);
                user.setBio(bioInput.getText() != null ? bioInput.getText().toString() : "");

                userRepository.updateUser(userId, user, new UserRepository.DataCallback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean data) {
                        if (!isAdded()) return;
                        setLoading(false);
                        Navigation.findNavController(requireView()).navigate(R.id.action_profile_setup_to_home);
                    }

                    @Override
                    public void onError(String error) {
                        if (!isAdded()) return;
                        setLoading(false);
                        Toast.makeText(requireContext(), "Failed to save profile: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onError(String error) {
                if (!isAdded()) return;
                setLoading(false);
                Toast.makeText(requireContext(), "Failed to load user: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private List<String> getSelectedPlatforms() {
        List<String> platforms = new ArrayList<>();
        if (platformPC.isChecked()) platforms.add("PC");
        if (platformPlayStation.isChecked()) platforms.add("PlayStation");
        if (platformXbox.isChecked()) platforms.add("Xbox");
        if (platformMobile.isChecked()) platforms.add("Mobile");
        return platforms;
    }

    private List<String> getSelectedPlaystyles() {
        List<String> playstyles = new ArrayList<>();
        if (playstyleCasual.isChecked()) playstyles.add(getString(R.string.playstyle_casual));
        if (playstyleCompetitive.isChecked()) playstyles.add(getString(R.string.playstyle_competitive));
        if (playstyleCoop.isChecked()) playstyles.add(getString(R.string.playstyle_coop));
        return playstyles;
    }

    private List<String> getSelectedAvailabilities() {
        List<String> availabilities = new ArrayList<>();
        if (availabilityEvening.isChecked()) availabilities.add(getString(R.string.availability_evening));
        if (availabilityWeekend.isChecked()) availabilities.add(getString(R.string.availability_weekend));
        if (availabilityFlexible.isChecked()) availabilities.add(getString(R.string.availability_flexible));
        return availabilities;
    }

    private void setLoading(boolean loading) {
        saveButton.setEnabled(!loading);
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
    }
}
