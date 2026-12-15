# 🗺️ Architecture & Requirements Evaluation Cheat Sheet

This cheat sheet details **where** and **how** each evaluation criterion and core feature is implemented in the `com.example.dreamjournal` package.

---

### 1. UI, Navigation & States
* **Where**: [`MainActivity.kt`](file:///C:/Users/diass/AndroidStudioProjects/IHAD/app/src/main/java/com/example/dreamjournal/MainActivity.kt), [`Screens.kt`](file:///C:/Users/diass/AndroidStudioProjects/IHAD/app/src/main/java/com/example/dreamjournal/Screens.kt), [`DreamViewModel.kt`](file:///C:/Users/diass/AndroidStudioProjects/IHAD/app/src/main/java/com/example/dreamjournal/DreamViewModel.kt)
* **How**:
  * **Navigation**: Implemented using Navigation Compose (`NavHost`) with type-safe routes (`Screen.List`, `Screen.Detail`, `Screen.Form`, `Screen.Auth`, `Screen.Profile`).
  * **State Collection**: UI collects state reactively via `collectAsStateWithLifecycle()`.
  * **Loading / Empty / Error States**: Handled in `DreamUiState` (`isLoading`, `errorMessage`, `userMessage`) and rendered cleanly in lists, forms, and dialogs.
  * **Validation**: Form inputs are validated in ViewModel (`title` ≥ 3 chars, `description` ≥ 10 chars, and interpretation required for "Analyzed" status).

### 2. Auth, Roles & Profile
* **Where**: [`DreamViewModel.kt`](file:///C:/Users/diass/AndroidStudioProjects/IHAD/app/src/main/java/com/example/dreamjournal/DreamViewModel.kt), [`Screens.kt`](file:///C:/Users/diass/AndroidStudioProjects/IHAD/app/src/main/java/com/example/dreamjournal/Screens.kt) (`AuthScreen`, `ProfileScreen`), [`DreamModel.kt`](file:///C:/Users/diass/AndroidStudioProjects/IHAD/app/src/main/java/com/example/dreamjournal/DreamModel.kt) (`UserSession`)
* **How**:
  * **Roles**: Two distinct roles managed via `UserSession`: **Guest** (`isAnonymous = true`) and **Authenticated User** (`isAnonymous = false`).
  * **Actions**: `signIn()`, `signUp()`, `signOut()`, and `continueAsGuest()`.
  * **Profile Screen**: Displays remote/account metadata (email, display name, role badge, session controls).

### 3. Networking, Remote Data & OpenAI GPT API
* **Where**: [`OpenAIHelper.kt`](file:///C:/Users/diass/AndroidStudioProjects/IHAD/app/src/main/java/com/example/dreamjournal/OpenAIHelper.kt), [`DreamViewModel.kt`](file:///C:/Users/diass/AndroidStudioProjects/IHAD/app/src/main/java/com/example/dreamjournal/DreamViewModel.kt)
* **How**:
  * **OpenAI GPT API**: `getGPTAnswer()` makes an asynchronous `HttpURLConnection` POST request to `https://api.openai.com/v1/chat/completions` using model `gpt-4o-mini` with your API key.
  * **Retry Logic**: Includes automatic retry handling (up to 3 attempts with 5-second delays) when encountering HTTP status 429 (Too Many Requests).
  * **AI Feature**: Authenticated users can tap **"✨ Разобрать с ИИ"** on the detail screen to have GPT analyze their dream and update the interpretation.

### 4. Room & Offline Support
* **Where**: [`DreamDatabase.kt`](file:///C:/Users/diass/AndroidStudioProjects/IHAD/app/src/main/java/com/example/dreamjournal/DreamDatabase.kt), [`DreamModel.kt`](file:///C:/Users/diass/AndroidStudioProjects/IHAD/app/src/main/java/com/example/dreamjournal/DreamModel.kt) (`DreamEntity`)
* **How**:
  * **Database**: Room Database singleton (`version = 2`) with `fallbackToDestructiveMigration(true)`.
  * **Offline-First Caching**: `DreamEntity` includes `userId` and `isSynced` status flags.
  * **Reactive Updates**: DAO returns `Flow<List<DreamEntity>>`, which is collected into ViewModel's `StateFlow` to ensure automatic UI updates across screens and persistence across restarts.

### 5. Notifications & Background Work
* **Where**: [`DreamSyncWorker.kt`](file:///C:/Users/diass/AndroidStudioProjects/IHAD/app/src/main/java/com/example/dreamjournal/DreamSyncWorker.kt), [`NotificationHelper.kt`](file:///C:/Users/diass/AndroidStudioProjects/IHAD/app/src/main/java/com/example/dreamjournal/NotificationHelper.kt), [`AndroidManifest.xml`](file:///C:/Users/diass/AndroidStudioProjects/IHAD/app/src/main/AndroidManifest.xml)
* **How**:
  * **WorkManager**: `DreamSyncWorker` periodically syncs unsynced local dreams in the background with network constraints (`NetworkType.CONNECTED`).
  * **Notifications**: `NotificationHelper` configures notification channels and dispatches sync completion alerts.
  * **Permissions**: Declares `POST_NOTIFICATIONS` and `ACCESS_NETWORK_STATE` in the manifest.

### 6. Architecture & Repository Hygiene
* **Where**: Entire `com.example.dreamjournal` package.
* **How**:
  * **MVVM + Repository**: Strict separation between UI (`Screens.kt`, `MainActivity.kt`), Business Logic & State (`DreamViewModel.kt`), Data Repository (`DreamDatabase.kt`), and Remote API (`OpenAIHelper.kt`).
