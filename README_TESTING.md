CoPlay – Android Social Gaming Platform
Overview

CoPlay is an Android application designed to help gamers find teammates, manage gaming groups (guilds), and communicate through real-time chat.
The project focuses on clean Android architecture, Firebase integration, and handling real-world app flows such as authentication, search, and asynchronous data updates.

This project was developed as part of an advanced academic Android development course.

Main Features

User authentication (Login / Register / Logout)

Search players by Game ID with optional filters (language, availability)

Personal profile management

Friends system (add, accept, view)

Guilds (create, join, view members)

Private and group chat using Firebase Realtime Database

Fragment-based UI with Single-Activity architecture

Architecture & Design

Single Activity + Fragments architecture

Clear separation of responsibilities:

UI handled in Fragments

Authentication delegated to MainActivity

Data access isolated in repository classes

Navigation implemented using Android Navigation Component

Firebase access is performed only through repository layers (no direct DB access from UI)

Technologies Used

Android (Java)

Firebase Authentication

Firebase Realtime Database

Android Navigation Component

Gradle (Kotlin DSL)

Project Structure (High Level)
app/
 ├── ui/              # Fragments (auth, home, chat, guilds, profile, search)
 ├── repository/      # Data access & Firebase logic
 ├── models/          # Data models
 ├── adapters/        # RecyclerView adapters
 └── utils/           # Utility classes

Setup Instructions

Clone the repository

Open the project in Android Studio

Add your own google-services.json file under:

app/google-services.json


Sync Gradle

Run the app on an emulator or physical device

Note: google-services.json is intentionally excluded from version control.

Testing & Validation

Manual testing was performed for all major user flows:

Authentication lifecycle

Search and filtering

Guild and chat navigation

Fragment lifecycle edge cases

Special care was taken to prevent crashes caused by asynchronous callbacks after fragment detachment.

Known Limitations

No offline mode support

No automated test suite (manual testing only)

UI optimized for portrait mode

Firebase rules are simplified for academic purposes

Academic Context

This project was developed as part of an academic course and emphasizes:

Proper Android architecture

Lifecycle-safe asynchronous handling

Clear separation of concerns

Readable and maintainable code
