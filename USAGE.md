# 🌙 Dream Journal - User Guide & Instructions

## What is Dream Journal?
**Dream Journal** is a modern, production-grade Android application built with Jetpack Compose, MVVM architecture, Room Database, and WorkManager. It allows you to record, analyze, and categorize your dreams while supporting secure user authentication, offline caching, background cloud synchronization, and notifications.

---

## 📱 How to Use the App

### 1. Authentication & Profile
* **Guest Mode**: Upon opening the app, you can immediately browse and record dreams as a Guest.
* **Sign In / Register**: Tap the **👤 Guest / 🌟 Profile** button in the top right corner of the list screen to access the account screen. Here you can sign in with an email and password or register a new account to upgrade to an **Authenticated User** role.

### 2. Managing Dreams (CRUD & Status Flow)
* **Log a Dream**: Tap the **+ Log New Dream** button at the bottom of the list screen. 
  * *Validation*: Title must be at least 3 characters, and description at least 10 characters.
* **Status Progression**: Dreams move through three stages:
  * **Draft**: Initial thought or quick notes.
  * **Analyzed**: Requires a non-blank **Interpretation** field (the app will block changing status to Analyzed if interpretation is empty).
  * **Lucid**: Fully conscious dream state.
* **View & Edit**: Tap any dream card in the list to view full details, change its status, edit its contents, or delete it.
* **Delete & Undo**: Deleting a dream prompts a confirmation dialog and triggers a **Snackbar with an "Undo" action**, allowing you to instantly restore the deleted dream if needed.

### 3. Background Sync & Notifications
* **Offline-First**: All dreams are saved instantly to the local Room database so you can access them offline anytime.
* **WorkManager Sync**: When your device connects to the internet, WorkManager automatically syncs any unsynced dreams in the background and sends a local notification upon successful synchronization.
