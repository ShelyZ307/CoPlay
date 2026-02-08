# CoPlay - Manual Testing Guide

## 📱 Quick Setup: Create 3 Test Users

### Option A: Through the App (Recommended for Full Testing)

#### User 1: ProGamer_Alex
```
Email: gamer1@test.com
Password: Test123456
Username: ProGamer_Alex

Profile Setup:
✓ Platforms: PC, PlayStation
✓ Language: English
✓ Playstyles: Competitive, Co-op
✓ Availabilities: Evening, Weekend
✓ Bio: Competitive FPS player looking for serious teammates. Let's rank up!

Games to Add:
- Valorant ⭐
- Counter-Strike 2 ⭐
- Overwatch 2
- Rainbow Six Siege
```

#### User 2: ChillPlayer_Maya
```
Email: gamer2@test.com
Password: Test123456
Username: ChillPlayer_Maya

Profile Setup:
✓ Platforms: Mobile, PC
✓ Language: Hebrew
✓ Playstyles: Casual, Co-op
✓ Availabilities: Flexible
✓ Bio: משחקת רגועה שאוהבת לשחק עם חברים. מחפשת אנשים נחמדים!

Games to Add:
- Minecraft ⭐
- Among Us
- Genshin Impact ⭐
```

#### User 3: SportsKing_Jordan
```
Email: gamer3@test.com
Password: Test123456
Username: SportsKing_Jordan

Profile Setup:
✓ Platforms: Xbox, PlayStation
✓ Language: English
✓ Playstyles: Competitive, Casual
✓ Availabilities: Evening, Weekend
✓ Bio: Sports games enthusiast! FIFA and Rocket League are my jam!

Games to Add:
- Rocket League ⭐
- FIFA 24 ⭐
- Apex Legends
- Call of Duty: Warzone
```

---

## 🧪 Test Scenarios

### Test 1: Friend Request Flow (10 minutes)

**Devices/Emulators Needed:** 2

1. **Device 1:** Login as `ProGamer_Alex`
2. **Device 1:** Go to Search tab
3. **Device 1:** Filter by:
   - Game: Rocket League
   - Platform: Xbox
   - Playstyle: (any)
4. **Device 1:** Click Search
5. **Device 1:** Should see `SportsKing_Jordan`
6. **Device 1:** Click "Add Friend" button
7. **Device 1:** Toast: "Friend request sent!"

8. **Device 2:** Login as `SportsKing_Jordan`
9. **Device 2:** Notice Friends tab has red badge with "1"
10. **Device 2:** Go to Friends tab
11. **Device 2:** See "Friend Requests" section
12. **Device 2:** See request from `ProGamer_Alex`
13. **Device 2:** Click "Accept" button
14. **Device 2:** User moves to Friends list

15. **Both Devices:** Check Friends tab
16. **Expected:** Both users see each other in their Friends list

---

### Test 2: Private Chat Between Friends (15 minutes)

**Prerequisites:** Complete Test 1 (Alex & Jordan are friends)

1. **Device 1 (Alex):** Go to Friends tab
2. **Device 1:** Click on `SportsKing_Jordan`
3. **Device 1:** Click "Send Message" button
4. **Device 1:** Opens private chat
5. **Device 1:** Type: "Hey Jordan! Want to play Rocket League?"
6. **Device 1:** Click send

7. **Device 2 (Jordan):** Notice Chat tab has red badge
8. **Device 2:** Go to Chat tab
9. **Device 2:** See private chat with `ProGamer_Alex`
10. **Device 2:** Click on chat
11. **Device 2:** See Alex's message
12. **Device 2:** Reply: "Sure! I'm setting up now"
13. **Device 2:** Click send

14. **Device 1:** Should see Jordan's reply appear instantly

---

### Test 3: Group Chat in Game (20 minutes)

**Devices Needed:** 2-3 (use Alex, Maya, and Jordan)

**Part A: Join Group Chat**

1. **Device 1 (Alex):** Go to Favorites tab
2. **Device 1:** Click on "Counter-Strike 2" (one of his favorites)
3. **Device 1:** Button shows "Join Group Chat"
4. **Device 1:** Click "Join Group Chat"
5. **Device 1:** Opens group chat
6. **Device 1:** Type: "Any CS2 players here? Looking for competitive teammates"
7. **Device 1:** Send message

**Part B: Another User Joins Same Game**

8. **Device 2 (Maya):** Go to Home tab
9. **Device 2:** Search for "Counter-Strike"
10. **Device 2:** Add "Counter-Strike 2" to Games I Play
11. **Device 2:** Mark it as favorite ⭐
12. **Device 2:** Go to Favorites tab
13. **Device 2:** Click on "Counter-Strike 2"
14. **Device 2:** Join group chat
15. **Device 2:** Should see Alex's message!
16. **Device 2:** Reply: "היי! אני מעוניינת" (Hi! I'm interested)

17. **Device 1 (Alex):** Should see Maya's Hebrew message appear

**Part C: Third User Joins**

18. **Device 3 (Jordan):** Add CS2 to games, favorite it, join chat
19. **Device 3:** Send: "Room for one more?"
20. **All Devices:** Everyone sees all messages in real-time

---

### Test 4: Search Filters Work Correctly (10 minutes)

**Device:** Any user

1. Go to Search tab

**Test A: Game Filter**
2. Select Game: Minecraft
3. Select Platform: (all)
4. Select Playstyle: (all)
5. Click Search
6. **Expected:** Only see users who have Minecraft in "Games I Play"
7. Should see `ChillPlayer_Maya`

**Test B: Platform Filter**
8. Select Game: (all)
9. Select Platform: Mobile
10. Click Search
11. **Expected:** Only users with Mobile platform
12. Should see `ChillPlayer_Maya`

**Test C: Playstyle Filter**
13. Select Game: (all)
14. Select Platform: (all)
15. Select Playstyle: Competitive
16. Click Search
17. **Expected:** Users with Competitive playstyle
18. Should see `ProGamer_Alex` and `SportsKing_Jordan`

**Test D: Combined Filters**
19. Select Game: FIFA 24
20. Select Platform: PlayStation
21. Select Playstyle: Competitive
22. Click Search
23. **Expected:** Should see `SportsKing_Jordan` (has FIFA + PS + Competitive)

---

### Test 5: Friend Request States (15 minutes)

**Devices:** 2

**Test A: Cannot Send Duplicate Request**

1. **Device 1 (Alex):** Search for Maya
2. **Device 1:** Click "Add Friend"
3. **Device 1:** Success toast
4. **Device 1:** Try clicking "Add Friend" again
5. **Expected:** Button should be disabled or show "Request Sent"

**Test B: Cannot Add Already Friends**

6. **Device 1 (Alex):** Search for Jordan (already friends from Test 1)
7. **Device 1:** Should see "Send Message" button only, not "Add Friend"

**Test C: Decline Request**

8. **Device 2 (Maya):** Go to Friends tab (should have badge)
9. **Device 2:** See request from Alex
10. **Device 2:** Click "Decline"
11. **Expected:** Request disappears, badge updates

**Test D: Accept After Declined**

12. **Device 1 (Alex):** Search for Maya again
13. **Device 1:** Can send new friend request (old one was declined)
14. **Device 1:** Send request again
15. **Device 2 (Maya):** Accept this time
16. **Expected:** Now friends, can chat

---

### Test 6: Badge Notifications (10 minutes)

**Devices:** 2

**Test A: Friend Request Badge**

1. **Device 1:** Send friend request to someone
2. **Device 2:** Notice Friends tab gets red badge with count
3. **Device 2:** Go to Friends tab
4. **Expected:** Badge disappears when viewing Friends tab

**Test B: Chat Message Badge**

5. **Device 1:** Send private message to Device 2 user
6. **Device 2:** Notice Chat tab gets red badge
7. **Device 2:** Click on Chat tab
8. **Expected:** Badge disappears

**Test C: Multiple Notifications**

9. **Device 1:** Send 3 messages to Device 2
10. **Device 2:** Badge shows "3"
11. **Device 2:** Open Chat tab
12. **Expected:** Badge clears

---

### Test 7: Navigation Flow (5 minutes)

**Test Bottom Navigation:**

1. Login as any user
2. Click each bottom tab in order:
   - Home → shows profile summary + games
   - Search → search interface
   - Favorites → favorite games list
   - Friends → friends & requests
   - Chat → chat list
   - Profile → your profile
3. **Expected:** All tabs load correctly, no crashes

**Test Deep Navigation:**

4. From Favorites → click game → Group Chat (back button works?)
5. From Friends → click friend → Private Chat (back button works?)
6. From Search → click user → shows user details? (if implemented)
7. From Profile → Edit Profile → back button works?

**Test Auth Flow:**

8. Click Logout in Profile tab
9. **Expected:** Return to Login screen, bottom nav hidden
10. Login again
11. **Expected:** Return to Home, bottom nav visible

---

### Test 8: RTL Support (5 minutes)

1. Login as `ChillPlayer_Maya` (Hebrew profile)
2. Check profile bio displays RTL correctly
3. Go to Group Chat
4. Send Hebrew message: "שלום! מישהו רוצה לשחק?"
5. **Expected:** Text aligns right, displays correctly
6. Check if English messages also work in same chat
7. Mix Hebrew + English in one message

---

### Test 9: Multiple Games Per User (5 minutes)

1. Login as any user
2. Go to Home tab
3. Add multiple games (5+) to "Games I Play"
4. Mark 3 as favorites
5. Go to Favorites tab
6. **Expected:** See all 3 favorites
7. Click each favorite → each should open its own group chat

---

### Test 10: Edge Cases (15 minutes)

**Test A: Empty States**

1. Create new user (4th test user)
2. Complete profile setup
3. Don't add any games
4. Go to Favorites → should show empty state
5. Go to Friends → should show empty state
6. Go to Chat → should show empty state

**Test B: Search with No Results**

7. Go to Search
8. Filter: Game=FIFA, Platform=Mobile, Playstyle=Co-op
9. **Expected:** No results (no user matches all criteria)
10. Should show "No users found" message

**Test C: Long Username/Bio**

11. Edit profile
12. Enter very long bio (500+ characters)
13. Save
14. **Expected:** Should handle gracefully (truncate or scroll)

**Test D: Special Characters**

15. Edit profile
16. Use emojis in bio: "🎮 Gamer 🏆"
17. Save and check if displays correctly

**Test E: Rapid Actions**

18. Go to Search
19. Click search button multiple times rapidly
20. **Expected:** Should not crash, loading indicator works

---

## ✅ Testing Checklist

After running all tests, verify:

### Core Functionality
- [ ] Users can register and login
- [ ] Profile setup saves correctly
- [ ] Games can be added/removed
- [ ] Favorites can be marked/unmarked
- [ ] Search filters work correctly
- [ ] Friend requests send successfully
- [ ] Friend requests can be accepted/declined
- [ ] Friends list shows all friends
- [ ] Group chat works for each game
- [ ] Private chat works between friends
- [ ] Private chat blocked if not friends

### UI/UX
- [ ] Bottom navigation shows on main screens
- [ ] Bottom navigation hidden on auth/chat screens
- [ ] Back button navigation works correctly
- [ ] Loading indicators show during operations
- [ ] Error messages display clearly
- [ ] RTL text displays correctly
- [ ] Badges show correct counts
- [ ] Badges clear when viewing content

### Real-time Features
- [ ] Chat messages appear instantly
- [ ] Friend request badges update in real-time
- [ ] Multiple users can chat simultaneously
- [ ] Messages persist across app restarts

### Edge Cases
- [ ] Empty states handled gracefully
- [ ] No results states handled
- [ ] Long text doesn't break UI
- [ ] Special characters/emojis work
- [ ] Rapid clicking doesn't cause issues
- [ ] Network errors show helpful messages

---

## 🐛 Bug Reporting Template

If you find issues during testing, document them:

```
Bug Title: [Brief description]

Steps to Reproduce:
1.
2.
3.

Expected Behavior:
[What should happen]

Actual Behavior:
[What actually happened]

Device/Emulator:
[Android version, device model]

Severity:
[ ] Critical (app crashes/data loss)
[ ] High (feature doesn't work)
[ ] Medium (feature works but buggy)
[ ] Low (cosmetic issue)

Screenshots/Logs:
[Attach if available]
```

---

## 📊 Test Results Summary

After completing all tests, fill this out:

**Test Date:** ___________
**Tester:** ___________
**App Version:** ___________

| Test Scenario | Status | Notes |
|---------------|--------|-------|
| Friend Request Flow | ⬜ Pass / ⬜ Fail | |
| Private Chat | ⬜ Pass / ⬜ Fail | |
| Group Chat | ⬜ Pass / ⬜ Fail | |
| Search Filters | ⬜ Pass / ⬜ Fail | |
| Friend Request States | ⬜ Pass / ⬜ Fail | |
| Badge Notifications | ⬜ Pass / ⬜ Fail | |
| Navigation Flow | ⬜ Pass / ⬜ Fail | |
| RTL Support | ⬜ Pass / ⬜ Fail | |
| Multiple Games | ⬜ Pass / ⬜ Fail | |
| Edge Cases | ⬜ Pass / ⬜ Fail | |

**Overall Result:** ⬜ PASS / ⬜ FAIL

**Critical Issues Found:** ___________

**Recommendations:** ___________

---

## 🎯 Quick Start for Demo Day

If you need to quickly demonstrate the app:

1. **Setup (5 min):**
   - Create 2 test users through app
   - Add games and set up profiles

2. **Demo Flow (10 min):**
   - Show registration & profile setup
   - Show search with filters
   - Send friend request (device 1 → device 2)
   - Accept request on device 2
   - Open private chat
   - Show group chat for a game
   - Show real-time messaging

3. **Key Talking Points:**
   - Single Activity architecture
   - Repository pattern for Firebase
   - Navigation Component
   - Real-time features with badges
   - RTL support for Hebrew

---

Good luck with testing! 🚀
