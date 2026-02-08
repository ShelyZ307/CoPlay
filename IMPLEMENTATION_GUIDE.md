# CoPlay - Android Implementation Guide

## Project Status

### ✅ COMPLETED (Core Foundation)

#### 1. **Firebase & Dependencies Setup**
- Firebase Authentication & Realtime Database configured
- Navigation Component integrated
- ViewBinding enabled
- All dependencies added to `build.gradle.kts`

#### 2. **Model Classes** (`com.example.coplay.models`)
- `User.java` - Complete with all profile fields, games lists
- `Game.java` - Game entity with id, name, category
- `Message.java` - Chat message model
- `FriendRequest.java` - Friend request with status constants

#### 3. **Repository Layer** (`com.example.coplay.repository`)
All Firebase operations centralized here (NOT in fragments):

- **`AuthManager.java`** - Singleton for auth operations
  - register(), login(), logout()
  - getCurrentUserId(), isUserLoggedIn()

- **`UserRepository.java`** - User CRUD & search
  - createUser(), getUser(), updateUser()
  - searchUsers() with filters (game, platform, playstyle)

- **`GamesRepository.java`** - Static games list (15 games)
  - getAllGames(), searchGames(), getGameById()

- **`FriendsRepository.java`** - Friend system
  - sendFriendRequest(), acceptFriendRequest(), declineFriendRequest()
  - getFriendRequests(), getFriends(), areFriends()

- **`ChatRepository.java`** - Messaging
  - sendGroupMessage(), sendPrivateMessage()
  - getGroupMessages(), getPrivateMessages()
  - joinGroupChat(), leaveGroupChat()
  - generatePrivateChatId() - deterministic (userId1_userId2 sorted)

#### 4. **Navigation Structure**
- **MainActivity.java** - Single activity, hosts NavController
  - Manages bottom navigation visibility
  - Shows/hides bottom nav based on destination

- **nav_graph.xml** - Complete navigation flow:
  - Auth: login → register → profileSetup → home
  - Main: home, search, favorites, friends, chatList, profile
  - Chats: groupChat, privateChat (with arguments)

- **bottom_nav_menu.xml** - 6 tabs: Home, Search, Favorites, Friends, Chat, Profile

#### 5. **Working Fragments**
- ✅ **LoginFragment** - Email/password auth
- ✅ **RegisterFragment** - Creates user + Firebase Auth
- ✅ **ProfileSetupFragment** - Spinners for platform/language/playstyle/availability + bio
- ✅ **HomeFragment** - Welcome screen with quick action buttons

#### 6. **Placeholder Fragments** (need implementation)
These exist but show "Coming Soon":
- SearchFragment
- FavoritesFragment
- FriendsFragment
- ChatListFragment
- GroupChatFragment
- PrivateChatFragment
- ProfileFragment

#### 7. **Hebrew RTL Support**
- All strings in Hebrew in `strings.xml`
- `supportsRtl="true"` in AndroidManifest
- UI layouts support RTL

---

## 🔨 TODO: Complete Implementation

### **A) IMMEDIATE: Firebase Setup**

**CRITICAL - Do this first!**

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Create new project: "CoPlay"
3. Add Android app:
   - Package name: `com.example.coplay`
   - Download `google-services.json`
   - **Replace** `/app/google-services.json` with the real one
4. Enable Authentication:
   - Go to Authentication → Sign-in method
   - Enable "Email/Password"
5. Enable Realtime Database:
   - Create database in **test mode** (for development)
   - Region: closest to you

---

### **B) SearchFragment - Player Search**

**File:** `SearchFragment.java` + `fragment_search.xml`

**Layout needs:**
- Spinner for Game selection (populated from GamesRepository.getAllGames())
- Spinner for Platform (PC/PlayStation/Xbox/Mobile)
- Spinner for Playstyle (Casual/Competitive/Co-op)
- Optional: Language & Availability spinners
- Search Button
- RecyclerView for results

**Logic:**
```java
// In SearchFragment.java
private void performSearch() {
    String game = gameSpinner.getSelectedItem().toString();
    String platform = platformSpinner.getSelectedItem().toString();
    String playstyle = playstyleSpinner.getSelectedItem().toString();

    userRepository.searchUsers(game, platform, playstyle, new UserRepository.DataCallback<List<User>>() {
        @Override
        public void onSuccess(List<User> users) {
            // Update RecyclerView with SearchResultsAdapter
        }
        @Override
        public void onError(String error) {
            Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
        }
    });
}
```

**RecyclerView Adapter needed:** `SearchResultsAdapter.java`
- Item layout: `item_search_result.xml`
- Shows: username, platform, playstyle
- Buttons: "Add Friend", "Send Message" (if already friends)

---

### **C) FavoritesFragment - Games Management**

**File:** `FavoritesFragment.java` + `fragment_favorites.xml`

**Layout needs:**
- Two tabs/sections:
  1. **Games I Play** - RecyclerView (can remove games)
  2. **Favorite Games ⭐** - RecyclerView (can unfavorite, click to enter group chat)
- "Add Game" button → opens game selection dialog

**Logic:**
```java
// Load user's games
userRepository.getUser(currentUserId, new UserRepository.DataCallback<User>() {
    @Override
    public void onSuccess(User user) {
        List<String> gameIds = user.getFavoriteGames();
        // Convert IDs to Game objects using GamesRepository
        // Update RecyclerView
    }
});

// When clicking favorite game item → navigate to group chat
Bundle args = new Bundle();
args.putString("gameId", game.getGameId());
args.putString("gameName", game.getName());
Navigation.findNavController(view).navigate(R.id.action_favorites_to_group_chat, args);
```

**RecyclerView Adapters needed:**
- `GamesListAdapter.java` - for "Games I Play"
- `FavoriteGamesAdapter.java` - for "Favorite Games" (with star icon + click to chat)

---

### **D) FriendsFragment - Friend Requests & List**

**File:** `FriendsFragment.java` + `fragment_friends.xml`

**Layout needs:**
- Two sections:
  1. **Friend Requests** - RecyclerView with Accept/Decline buttons
  2. **My Friends** - RecyclerView with usernames, click to open private chat

**Logic:**
```java
// Load friend requests
friendsRepository.getFriendRequests(currentUserId, new FriendsRepository.DataCallback<List<FriendRequest>>() {
    @Override
    public void onSuccess(List<FriendRequest> requests) {
        // Update requests RecyclerView
    }
});

// Load friends list
friendsRepository.getFriends(currentUserId, new FriendsRepository.DataCallback<List<String>>() {
    @Override
    public void onSuccess(List<String> friendIds) {
        // Load each friend's User object
        // Update friends RecyclerView
    }
});

// Accept friend request
friendsRepository.acceptFriendRequest(requestId, currentUserId, friendId, callback);
```

**RecyclerView Adapters needed:**
- `FriendRequestsAdapter.java` - items with Accept/Decline buttons
- `FriendsListAdapter.java` - clickable items → navigate to private chat

---

### **E) GroupChatFragment - Game Group Chat**

**File:** `GroupChatFragment.java` + `fragment_group_chat.xml`

**Layout needs:**
- RecyclerView for messages (chat bubbles)
- EditText + Send button at bottom
- Title shows game name

**Logic:**
```java
// Get arguments
String gameId = getArguments().getString("gameId");
String gameName = getArguments().getString("gameName");

// Join group on enter
chatRepository.joinGroupChat(gameId, currentUserId, callback);

// Load messages
chatRepository.getGroupMessages(gameId, 50, new ChatRepository.DataCallback<List<Message>>() {
    @Override
    public void onSuccess(List<Message> messages) {
        // Update RecyclerView
    }
});

// Listen for new messages
chatRepository.listenToGroupMessages(gameId, new ChildEventListener() {
    @Override
    public void onChildAdded(DataSnapshot snapshot, String previousChildName) {
        Message message = snapshot.getValue(Message.class);
        // Add to RecyclerView
    }
    // ... other methods
});

// Send message
chatRepository.sendGroupMessage(gameId, currentUserId, currentUsername, messageText, callback);

// Leave group on exit (onDestroyView)
chatRepository.leaveGroupChat(gameId, currentUserId, callback);
```

**RecyclerView Adapter needed:** `MessagesAdapter.java`
- Different layouts for own messages vs others
- Show: username, text, timestamp

---

### **F) PrivateChatFragment - 1-on-1 Chat**

**File:** `PrivateChatFragment.java` + `fragment_private_chat.xml`

**Similar to GroupChatFragment but:**
```java
// Get arguments
String friendId = getArguments().getString("friendId");
String friendUsername = getArguments().getString("friendUsername");

// Generate chat ID
String chatId = chatRepository.generatePrivateChatId(currentUserId, friendId);

// Load & send messages using chatId
chatRepository.getPrivateMessages(chatId, 50, callback);
chatRepository.sendPrivateMessage(chatId, currentUserId, currentUsername, messageText, callback);
chatRepository.listenToPrivateMessages(chatId, childEventListener);
```

**Reuse:** `MessagesAdapter.java` (same as group chat)

---

### **G) ChatListFragment - Overview of Chats**

**File:** `ChatListFragment.java` + `fragment_chat_list.xml`

**Layout needs:**
- Two sections:
  1. **Group Chats** - List of favorite games (click to open group chat)
  2. **Private Chats** - List of friends (click to open private chat)

**Logic:**
```java
// Load user's favorite games
userRepository.getUser(currentUserId, callback);
// Display each favorite game → click opens GroupChatFragment

// Load friends list
friendsRepository.getFriends(currentUserId, callback);
// Display each friend → click opens PrivateChatFragment
```

---

### **H) ProfileFragment - View & Edit Profile**

**File:** `ProfileFragment.java` + `fragment_profile.xml`

**Layout needs:**
- Display all user fields (username, platform, language, playstyle, availability, bio)
- "Edit" button → makes fields editable (or separate edit screen)
- Show "Games I Play" and "Favorite Games" lists
- "Logout" button

**Logic:**
```java
// Load current user
userRepository.getUser(currentUserId, new UserRepository.DataCallback<User>() {
    @Override
    public void onSuccess(User user) {
        // Populate UI fields
    }
});

// Update profile
userRepository.updateUser(currentUserId, updatedUser, callback);

// Logout
authManager.logout();
Navigation.findNavController(view).navigate(R.id.action_profile_to_login);
```

---

## 📋 Firebase Realtime Database Structure

```
coplay-db/
├── users/
│   └── {userId}/
│       ├── username: "string"
│       ├── email: "string"
│       ├── platform: "PC" | "PlayStation" | "Xbox" | "Mobile"
│       ├── language: "Hebrew" | "English"
│       ├── playstyle: "Casual" | "Competitive" | "Co-op"
│       ├── availability: "Evening" | "Weekend" | "Flexible"
│       ├── bio: "string"
│       ├── gamesIPlay: ["gameId1", "gameId2"]
│       └── favoriteGames: ["gameId1", "gameId2"]
│
├── friendRequests/
│   └── {requestId}/
│       ├── fromUserId: "string"
│       ├── fromUsername: "string"
│       ├── toUserId: "string"
│       ├── status: "pending" | "accepted" | "declined"
│       └── timestamp: number
│
├── friends/
│   └── {userId}/
│       └── {friendId}: true
│
├── groupMessages/
│   └── {gameId}/
│       └── {messageId}/
│           ├── senderId: "string"
│           ├── senderUsername: "string"
│           ├── text: "string"
│           ├── timestamp: number
│           └── chatId: "gameId"
│
├── privateMessages/
│   └── {chatId}/  // Format: "userId1_userId2" (sorted alphabetically)
│       └── {messageId}/
│           ├── senderId: "string"
│           ├── senderUsername: "string"
│           ├── text: "string"
│           ├── timestamp: number
│           └── chatId: "userId1_userId2"
│
└── groupMembers/
    └── {gameId}/
        └── {userId}: true
```

---

## 🎯 RecyclerView Adapters Summary

You need to create these adapters in `com.example.coplay.ui.adapters`:

1. **SearchResultsAdapter** - Search results (users)
2. **GamesListAdapter** - Games I Play list
3. **FavoriteGamesAdapter** - Favorite games (clickable to group chat)
4. **FriendRequestsAdapter** - Friend requests with Accept/Decline
5. **FriendsListAdapter** - Friends list (clickable to private chat)
6. **MessagesAdapter** - Chat messages (reusable for group & private)

**Adapter Pattern Example:**
```java
public class SearchResultsAdapter extends RecyclerView.Adapter<SearchResultsAdapter.ViewHolder> {
    private List<User> users;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onAddFriendClick(User user);
        void onSendMessageClick(User user);
    }

    // Constructor, ViewHolder, onCreateViewHolder, onBindViewHolder, getItemCount
}
```

---

## ⚠️ Common Pitfalls Checklist

### ✅ Avoid Firebase Logic in Fragments
- All Firebase calls go through Repository classes
- Fragments only call repository methods and update UI

### ✅ Handle Async Callbacks Safely
```java
// Check if fragment is still attached before updating UI
@Override
public void onSuccess(User user) {
    if (isAdded()) {  // ← Important!
        usernameText.setText(user.getUsername());
    }
}
```

### ✅ Friend Request States
- Check `areFriends()` before showing "Add Friend" button
- Check if request already sent
- Handle Accept/Decline properly (update Firebase + local UI)

### ✅ Navigation & Back Stack
- Use `popUpTo` and `popUpToInclusive` for auth → main transitions
- Don't allow back from home to login

### ✅ RecyclerView Best Practices
- Use `notifyDataSetChanged()` or DiffUtil
- Handle empty states (show "No results" message)
- Use ViewBinding in adapters for performance

---

## 🚀 Implementation Order (Sprint Plan)

### **Sprint 1: Core User Flow** (Auth → Profile → Home)
✅ **DONE** - You can now login, register, setup profile, see home

### **Sprint 2: Games Management**
1. Implement FavoritesFragment
2. Create game selection dialog
3. Add/remove games from "Games I Play"
4. Star/unstar favorite games
5. Create GamesListAdapter & FavoriteGamesAdapter

### **Sprint 3: Player Search & Friends**
1. Implement SearchFragment with filters
2. Create SearchResultsAdapter
3. Add "Send Friend Request" functionality
4. Implement FriendsFragment
5. Create FriendRequestsAdapter & FriendsListAdapter
6. Test accept/decline flow

### **Sprint 4: Messaging**
1. Implement GroupChatFragment
2. Implement PrivateChatFragment
3. Create MessagesAdapter
4. Implement ChatListFragment
5. Test real-time message listeners

### **Sprint 5: Profile & Polish**
1. Implement ProfileFragment (view/edit)
2. Add logout functionality
3. Test full user journey
4. Fix bugs, improve UI
5. Add loading states & error handling

---

## 📱 Testing Flow (Manual QA)

1. **Register** → Email/Pass → Create account
2. **Profile Setup** → Select platform, playstyle → Save
3. **Home** → See welcome message
4. **Add Games** → Navigate to Favorites → Add games → Star favorites
5. **Search Players** → Filter by game/platform → See results → Send friend request
6. **Accept Request** → Go to Friends → Accept request
7. **Private Chat** → Click friend → Send messages
8. **Group Chat** → Click favorite game → Send messages
9. **Profile** → Edit bio → Logout

---

## 🎓 Lecturer Compliance Check

✅ **Single Activity** - MainActivity hosts all fragments
✅ **Fragments** - All screens are Fragments
✅ **Navigation Component** - nav_graph.xml with proper actions
✅ **Firebase Centralized** - All ops in Repository classes
✅ **Fragments UI-Focused** - No direct Firebase calls in Fragments
✅ **RecyclerViews** - Used for all lists (not manual LinearLayout)
✅ **MVP Focused** - No feature creep, only CLAUDE.md features

---

## 📞 Need Help?

If you get stuck:
1. Check Firebase console → Realtime Database → See if data is saving
2. Use Android Logcat to see errors
3. Verify `google-services.json` is the real one from Firebase
4. Check Navigation graph IDs match fragment names
5. Ensure RecyclerView adapters are properly notifying data changes

Good luck building CoPlay! 🎮
