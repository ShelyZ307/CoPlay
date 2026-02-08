package com.example.coplay;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;

import com.example.coplay.models.FriendRequest;
import com.example.coplay.models.User;
import com.example.coplay.repository.AuthManager;
import com.example.coplay.repository.NotificationManager;
import com.example.coplay.repository.UserRepository;
import com.example.coplay.ui.auth.LoginFragment;
import com.example.coplay.ui.auth.RegisterFragment;
import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Arrays;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private NavController navController;
    private BottomNavigationView bottomNavigationView;
    private AppBarConfiguration appBarConfiguration;
    private AuthManager authManager;
    private UserRepository userRepository;
    private NotificationManager notificationManager;
    private BadgeDrawable chatBadge;
    private BadgeDrawable friendsBadge;
    private DatabaseReference friendRequestsRef;
    private ValueEventListener friendRequestsListener;

    private static final List<Integer> AUTH_DESTINATIONS = Arrays.asList(
            R.id.loginFragment,
            R.id.registerFragment,
            R.id.profileSetupFragment
    );

    private static final List<Integer> MAIN_DESTINATIONS = Arrays.asList(
            R.id.homeFragment,
            R.id.searchFragment,
            R.id.favoritesFragment,
            R.id.friendsFragment,
            R.id.chatListFragment,
            R.id.profileFragment
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        setContentView(R.layout.activity_main);

        authManager = AuthManager.getInstance();
        userRepository = UserRepository.getInstance();
        notificationManager = NotificationManager.getInstance();

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        if (navHostFragment != null) {
            navController = navHostFragment.getNavController();
        }

        bottomNavigationView = findViewById(R.id.bottom_navigation);
        if (bottomNavigationView != null && navController != null) {
            appBarConfiguration = new AppBarConfiguration.Builder(
                    R.id.homeFragment,
                    R.id.searchFragment,
                    R.id.favoritesFragment,
                    R.id.friendsFragment,
                    R.id.chatListFragment,
                    R.id.profileFragment
            ).build();

            bottomNavigationView.setOnItemSelectedListener(item -> {
                int currentDestId = navController.getCurrentDestination() != null
                    ? navController.getCurrentDestination().getId()
                    : -1;
                int selectedDestId = item.getItemId();
                if (currentDestId == selectedDestId) return true;

                navController.popBackStack(R.id.homeFragment, false);

                if (selectedDestId != R.id.homeFragment) {
                    navController.navigate(selectedDestId);
                }
                return true;
            });

            bottomNavigationView.setOnItemReselectedListener(item -> {
                navController.popBackStack(item.getItemId(), false);
            });

            setupChatBadge();
            setupFriendsBadge();
        }

        if (navController != null) {
            navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
                if (AUTH_DESTINATIONS.contains(destination.getId())) {
                    bottomNavigationView.setVisibility(View.GONE);
                    removeRealTimeFriendRequestsListener();
                    notificationManager.stopListening();
                } else if (MAIN_DESTINATIONS.contains(destination.getId())) {
                    bottomNavigationView.setVisibility(View.VISIBLE);
                    setupRealTimeFriendRequestsListener();
                    notificationManager.startListening(authManager.getCurrentUserId());
                } else {
                    bottomNavigationView.setVisibility(View.GONE);
                }
            });

            if (authManager.isUserLoggedIn()) {
                navController.navigate(R.id.homeFragment);
            }
        }
    }

    private Fragment getVisibleFragment() {
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
        if (navHostFragment != null && !navHostFragment.getChildFragmentManager().getFragments().isEmpty()) {
            return navHostFragment.getChildFragmentManager().getFragments().get(0);
        }
        return null;
    }

    public void handleLogin(String email, String password) {
        authManager.login(email, password, new AuthManager.AuthCallback() {
            @Override
            public void onSuccess(String userId) {
                runOnUiThread(() -> {
                    Fragment visibleFragment = getVisibleFragment();
                    if (visibleFragment instanceof LoginFragment) {
                        ((LoginFragment) visibleFragment).setLoading(false);
                    }
                    navController.navigate(R.id.action_login_to_home);
                });
            }

            @Override
            public void onFailure(String error) {
                runOnUiThread(() -> {
                    Fragment visibleFragment = getVisibleFragment();
                    if (visibleFragment instanceof LoginFragment) {
                        ((LoginFragment) visibleFragment).setLoading(false);
                    }
                    Toast.makeText(MainActivity.this, "Login failed: " + error, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    public void handleRegister(String username, String email, String password) {
        authManager.register(email, password, new AuthManager.AuthCallback() {
            @Override
            public void onSuccess(String userId) {
                User user = new User(userId, username, email);
                userRepository.createUser(user, new UserRepository.DataCallback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean data) {
                        runOnUiThread(() -> {
                            Fragment visibleFragment = getVisibleFragment();
                            if (visibleFragment instanceof RegisterFragment) {
                                ((RegisterFragment) visibleFragment).setLoading(false);
                            }
                            navController.navigate(R.id.action_register_to_profile_setup);
                        });
                    }

                    @Override
                    public void onError(String error) {
                        runOnUiThread(() -> {
                            Fragment visibleFragment = getVisibleFragment();
                            if (visibleFragment instanceof RegisterFragment) {
                                ((RegisterFragment) visibleFragment).setLoading(false);
                            }
                            Toast.makeText(MainActivity.this, "Failed to create user: " + error, Toast.LENGTH_SHORT).show();
                        });
                    }
                });
            }

            @Override
            public void onFailure(String error) {
                runOnUiThread(() -> {
                    Fragment visibleFragment = getVisibleFragment();
                    if (visibleFragment instanceof RegisterFragment) {
                        ((RegisterFragment) visibleFragment).setLoading(false);
                    }
                    Toast.makeText(MainActivity.this, "Registration failed: " + error, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void setupRealTimeFriendRequestsListener() {
        String currentUserId = authManager.getCurrentUserId();
        if (currentUserId == null) return;
        if (friendRequestsListener != null) return;

        friendRequestsRef = FirebaseDatabase.getInstance().getReference("friendRequests");
        friendRequestsListener = new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                int pendingCount = 0;
                for (DataSnapshot requestSnapshot : snapshot.getChildren()) {
                    FriendRequest request = requestSnapshot.getValue(FriendRequest.class);
                    if (request != null &&
                        request.getToUserId() != null &&
                        request.getToUserId().equals(currentUserId) &&
                        FriendRequest.STATUS_PENDING.equals(request.getStatus())) {
                        pendingCount++;
                    }
                }
                updateFriendsBadge(pendingCount);
            }

            @Override
            public void onCancelled(DatabaseError error) {}
        };
        friendRequestsRef.addValueEventListener(friendRequestsListener);
    }

    private void removeRealTimeFriendRequestsListener() {
        if (friendRequestsRef != null && friendRequestsListener != null) {
            friendRequestsRef.removeEventListener(friendRequestsListener);
            friendRequestsListener = null;
        }
        updateFriendsBadge(0);
    }

    private void setupChatBadge() {
        chatBadge = bottomNavigationView.getOrCreateBadge(R.id.chatListFragment);
        chatBadge.setVisible(false);
        chatBadge.setBackgroundColor(Color.RED);
        chatBadge.setBadgeTextColor(Color.WHITE);

        notificationManager.setNotificationListener(count -> runOnUiThread(() -> {
            if (count > 0) {
                chatBadge.setNumber(count);
                chatBadge.setVisible(true);
            } else {
                chatBadge.setVisible(false);
                chatBadge.clearNumber();
            }
        }));
    }

    public void handleLogout() {
        authManager.logout();
        notificationManager.stopListening();
        removeRealTimeFriendRequestsListener();
        navController.navigate(R.id.action_profile_to_login);
    }

    public AuthManager getAuthManager() {
        return authManager;
    }

    private void setupFriendsBadge() {
        friendsBadge = bottomNavigationView.getOrCreateBadge(R.id.friendsFragment);
        friendsBadge.setVisible(false);
        friendsBadge.setBackgroundColor(Color.RED);
        friendsBadge.setBadgeTextColor(Color.WHITE);
    }

    public void updateFriendsBadge(int count) {
        if (friendsBadge != null) {
            runOnUiThread(() -> {
                if (count > 0) {
                    friendsBadge.setNumber(count);
                    friendsBadge.setVisible(true);
                } else {
                    friendsBadge.setVisible(false);
                    friendsBadge.clearNumber();
                }
            });
        }
    }

    public NotificationManager getNotificationManager() {
        return notificationManager;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        removeRealTimeFriendRequestsListener();
        notificationManager.stopListening();
    }
}
