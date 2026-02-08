/**
 * Firebase Admin SDK script to create 3 test users for CoPlay app
 *
 * Run this with Node.js after installing firebase-admin:
 * npm install firebase-admin
 * node create_test_users.js
 *
 * Make sure to place your Firebase service account key as 'serviceAccountKey.json'
 */

const admin = require('firebase-admin');

// Initialize Firebase Admin
const serviceAccount = require('./serviceAccountKey.json');

admin.initializeApp({
  credential: admin.credential.cert(serviceAccount),
  databaseURL: "https://your-project-id.firebaseio.com" // Update with your Firebase URL
});

const auth = admin.auth();
const db = admin.database();

// Test User Profiles
const testUsers = [
  {
    email: "gamer1@test.com",
    password: "Test123456",
    username: "ProGamer_Alex",
    platforms: ["PC", "PlayStation"],
    language: "English",
    playstyles: ["Competitive", "Co-op"],
    availabilities: ["Evening", "Weekend"],
    bio: "Competitive FPS player looking for serious teammates. Let's rank up together!",
    gamesIPlay: ["1", "4", "7", "11"], // Valorant, CS2, Overwatch 2, Rainbow Six
    favoriteGames: ["1", "4"] // Valorant, CS2
  },
  {
    email: "gamer2@test.com",
    password: "Test123456",
    username: "ChillPlayer_Maya",
    platforms: ["Mobile", "PC"],
    language: "Hebrew",
    playstyles: ["Casual", "Co-op"],
    availabilities: ["Flexible"],
    bio: "משחקת רגועה שאוהבת לשחק עם חברים. מחפשת אנשים נחמדים למשחקים מהנים!",
    gamesIPlay: ["6", "13", "15"], // Minecraft, Among Us, Genshin Impact
    favoriteGames: ["6", "15"] // Minecraft, Genshin Impact
  },
  {
    email: "gamer3@test.com",
    password: "Test123456",
    username: "SportsKing_Jordan",
    platforms: ["Xbox", "PlayStation"],
    language: "English",
    playstyles: ["Competitive", "Casual"],
    availabilities: ["Evening", "Weekend"],
    bio: "Sports games enthusiast! FIFA and Rocket League are my jam. Always up for friendly matches.",
    gamesIPlay: ["8", "12", "3", "9"], // Rocket League, FIFA, Apex, Warzone
    favoriteGames: ["8", "12"] // Rocket League, FIFA
  }
];

async function createTestUsers() {
  console.log("🎮 Creating test users for CoPlay...\n");

  for (let i = 0; i < testUsers.length; i++) {
    const userData = testUsers[i];

    try {
      // Create Firebase Auth user
      console.log(`Creating user ${i + 1}: ${userData.username} (${userData.email})`);

      const userRecord = await auth.createUser({
        email: userData.email,
        password: userData.password,
        displayName: userData.username
      });

      console.log(`✅ Auth user created with UID: ${userRecord.uid}`);

      // Create user profile in Realtime Database
      const userProfile = {
        userId: userRecord.uid,
        username: userData.username,
        email: userData.email,
        platforms: userData.platforms,
        language: userData.language,
        playstyles: userData.playstyles,
        availabilities: userData.availabilities,
        bio: userData.bio,
        gamesIPlay: userData.gamesIPlay,
        favoriteGames: userData.favoriteGames
      };

      await db.ref(`users/${userRecord.uid}`).set(userProfile);
      console.log(`✅ User profile created in database\n`);

    } catch (error) {
      if (error.code === 'auth/email-already-exists') {
        console.log(`⚠️  User ${userData.email} already exists, skipping...\n`);
      } else {
        console.error(`❌ Error creating user ${userData.email}:`, error.message, "\n");
      }
    }
  }

  console.log("\n🎉 Test users creation complete!\n");
  console.log("📝 Login credentials:");
  console.log("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
  testUsers.forEach((user, idx) => {
    console.log(`\nUser ${idx + 1}: ${user.username}`);
    console.log(`Email: ${user.email}`);
    console.log(`Password: ${user.password}`);
    console.log(`Bio: ${user.bio}`);
  });
  console.log("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

  process.exit(0);
}

createTestUsers();
