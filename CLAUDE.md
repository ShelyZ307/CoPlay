I need you as my technical teammate for a university Android project. Please read everything carefully and do not assume features beyond what I list.

🎮 App Name: CoPlay
What kind of app am I building?

CoPlay is a social / matchmaking + chat Android app for gamers. The goal is to help users find compatible teammates for specific games using filters, manage friend requests, and chat (group chat per game + private chat between friends).

Language / Tech

Android app in JAVA (not Kotlin)

Android Studio project

Firebase (Auth + Realtime Database)

UI uses Fragments + Navigation Component (not multiple Activities)

Code status

I’m starting fresh (or early stage). I want a clean, course-correct architecture from the start (no messy Firebase calls inside every Fragment).

✅ Lecturer Requirements (MUST FOLLOW)

These are strict:

Single Activity (MainActivity) that hosts everything.

Use Fragments for screens.

Use Navigation Component with a nav graph for navigation.

Firebase operations should be centralized (MainActivity and/or dedicated manager/repository classes).

Fragments should be UI-focused: collect input → call manager/repo → render results.

Any lists must use RecyclerView (no manual LinearLayout lists).

Keep MVP focused. No feature creep.

🧩 MVP Features (ONLY THESE)
1) Authentication

Firebase Auth: Email + Password

Register / Login / Logout

2) User Profile (fixed fields)

Each user has:

username

platform: PC / PlayStation / Xbox / Mobile

language: Hebrew / English

playstyle: Casual / Competitive / Co-op

availability: Evening / Weekend / Flexible

short bio (free text)
Lists:

Games I Play

Favorite Games ⭐

3) Games

Static/predefined games list (no external APIs)

Search game by name locally

Add/remove to “Games I Play”

Mark/unmark as “Favorite”

From a favorite game → user can enter that game’s group chat

4) Search Players (filters)

Required filters:

Game

Platform

Playstyle

Optional filters:

Language

Availability

Search results list item shows:

username, platform, playstyle
Buttons:

“Add Friend”

“Send Message” only if already friends

5) Friends

Friend statuses:

Not Friends

Request Sent

Request Received

Friends

Actions:

Send request

Accept / Decline

Friends list

Private chat unlocked only when Friends

6) Chat (text only)

Two chat types:

Game Group Chat per game

join/leave

text messages only

Private Chat between friends only

text messages only

7) UI / Navigation

Hebrew RTL support

Bottom navigation tabs:
Home | Search | Favorites | Friends | Chat | Profile

🚫 Explicitly Out of Scope (DO NOT ADD)

voice/video

file sharing

“last seen”

ratings / likes / popularity

advanced ML matching

external APIs (Steam/Discord/etc.)

🧠 What I need from you (your output)

Please respond with a clear, step-by-step implementation plan that follows the lecturer rules and uses Java.

Your answer must include:

A) App Flow (end-to-end)

First-time user → profile setup → add games → favorite games → search players → friend request → accept → private chat

Favorites → enter game group chat → send messages

B) Architecture (Java, course-friendly)

High-level structure of packages/classes:

models (User, Game, Message, FriendRequest)

repositories/managers (AuthManager, UserRepository, FriendsRepository, ChatRepository, GamesRepository)

ui/fragments

adapters (RecyclerViews)

Explain what lives in MainActivity vs what lives in repositories vs fragments (Firebase boundaries).

C) Navigation Graph Plan

List all fragments and how they connect (including bottom navigation).

D) Firebase Realtime Database design

Propose a clean minimal structure for:

users

userGames

favorites

friendRequests

friends

groupMembers

groupMessages

privateMessages

Also propose a deterministic chatId strategy for private chats.

E) RecyclerViews list

Which screens require RecyclerView + what adapter each one needs.

F) Implementation order (MVP sprint plan)

Give me an order that is easiest to implement and test:
Auth → Profile → Games/Favorites → Search → Friends → Chats

G) Common pitfalls checklist

Especially:

avoiding Firebase logic inside fragments

async callbacks and updating UI safely

handling friend request states correctly

keeping nav/back stack clean

🎯 Tone & Style

Keep the response structured and practical (like a senior Android mentor).
You can use gamer wording lightly (quests / missions), but don’t get fluffy.

If anything is missing, ask only the minimum clarification questions at the end.
