# Comprehensive Technical Checklist Implementation Plan

Upgrade the Dream Journal Android application to meet all 6 professional technical checklist requirements (Auth, Remote Networking/Firestore, Room Caching & Offline Support, WorkManager & Notifications, MVVM Architecture, and Robust UI States).

## User Review Required

> [!IMPORTANT]
> This upgrade integrates full Authentication (Guest vs Authenticated roles), Cloud/Remote Data synchronization, Room offline caching, WorkManager background tasks, and Local Notifications.

## Proposed Changes

### 1. Auth, Roles & Profile (`AuthManager`, `AuthScreen`, `ProfileScreen`)
- Implement an Authentication repository/manager supporting:
  - Sign up, Sign in, and Logout (supporting Firebase Auth or secure local/remote auth session).
  - Two distinct roles: **Guest** (local-only, read/write local dreams) and **Authenticated User** (cloud sync, remote profile, advanced features).
- Profile screen displaying remotely fetched user metadata (email, display name, account creation date).

### 2. Networking & Remote Data (`RemoteDataSource`, `DreamRepository`)
- Integrate remote data synchronization (Firebase Firestore or REST API sync).
- Offline-first repository pattern: reads from Room cache instantly, syncs with remote in background.

### 3. Room & Offline Support (`DreamEntity`, `DreamDao`, `DreamDatabase`)
- Expand Room database entities to include user ownership (`userId`), sync status (`isSynced: Boolean`).
- Reactive `Flow` updates across screens when local DB changes.
- Full offline access to cached dreams.

### 4. Notifications & Background Work (`DreamSyncWorker`, `NotificationHelper`)
- Implement `WorkManager` worker (`DreamSyncWorker`) with network constraints (`NetworkType.CONNECTED`) to periodically sync local unsynced dreams to cloud/remote.
- Notification channel setup + runtime notification permissions (`POST_NOTIFICATIONS`) to notify user upon successful background sync or daily dream journaling reminder.

### 5. Architecture & UI States (`DreamViewModel`, `Screens.kt`)
- MVVM architecture with strict separation between DTOs, Room Entities, and Domain models.
- Handle Loading, Empty, Success, and Error states across all screens with clear user feedback (Snackbar, validation errors).
- Secure credential handling and repository hygiene.

## Verification Plan

### Automated Tests
- Unit tests for ViewModel validation rules, Auth state machine, and Repository caching logic.

### Manual Verification
- Test Guest mode vs Authenticated mode.
- Test offline creation of dreams and online background sync via WorkManager.
- Test notification permission prompt and trigger.
