# 🚀 Smart Life Manager — Complete Setup Guide

A modern Android app built with Kotlin, Jetpack Compose, MVVM + Clean Architecture, Material 3, Firebase Auth, and Room Database.

---

## 📁 Complete Project Folder Structure

```
SmartLifeManager/
├── build.gradle.kts                          ← Project-level Gradle
├── settings.gradle.kts                       ← Module includes
├── gradle.properties                         ← JVM/Android flags
├── gradle/
│   └── libs.versions.toml                    ← Version catalog (all deps)
│
└── app/
    ├── build.gradle.kts                      ← App-level Gradle + plugins
    ├── proguard-rules.pro                    ← Release shrinking rules
    │
    └── src/main/
        ├── AndroidManifest.xml
        │
        ├── java/com/smartlife/manager/
        │   │
        │   ├── SmartLifeApp.kt               ← @HiltAndroidApp Application
        │   ├── MainActivity.kt               ← Single Activity entry point
        │   │
        │   ├── data/
        │   │   ├── local/
        │   │   │   ├── SmartLifeDatabase.kt  ← Room Database class
        │   │   │   ├── dao/
        │   │   │   │   └── Daos.kt           ← TaskDao, HabitDao, NoteDao
        │   │   │   └── entity/
        │   │   │       └── Entities.kt       ← Room entities + mappers
        │   │   └── repository/
        │   │       ├── RepositoryImpls.kt    ← Task/Habit/Note repo impls
        │   │       └── AuthRepositoryImpl.kt ← Firebase Auth impl
        │   │
        │   ├── domain/
        │   │   ├── model/
        │   │   │   └── Models.kt             ← Task, Habit, Note, User
        │   │   ├── repository/
        │   │   │   └── Repositories.kt       ← Repository interfaces
        │   │   └── usecase/
        │   │       ├── task/TaskUseCases.kt
        │   │       ├── habit/HabitUseCases.kt
        │   │       └── note/NoteUseCases.kt
        │   │
        │   ├── di/
        │   │   └── AppModule.kt              ← All Hilt @Provides/@Binds
        │   │
        │   ├── ui/
        │   │   ├── theme/
        │   │   │   ├── Theme.kt              ← SmartLifeTheme composable
        │   │   │   ├── Type.kt               ← Typography scale
        │   │   │   └── Shape.kt              ← Corner radius shapes
        │   │   ├── navigation/
        │   │   │   └── Navigation.kt         ← NavHost + Screen routes
        │   │   ├── components/
        │   │   │   └── Components.kt         ← Reusable composables
        │   │   └── screens/
        │   │       ├── auth/
        │   │       │   ├── AuthViewModel.kt
        │   │       │   └── AuthScreens.kt    ← LoginScreen + SignUpScreen
        │   │       ├── dashboard/
        │   │       │   ├── DashboardViewModel.kt
        │   │       │   └── DashboardScreen.kt
        │   │       ├── task/
        │   │       │   ├── TaskViewModels.kt  ← TaskViewModel + AddEditTaskViewModel
        │   │       │   └── TaskScreens.kt    ← TaskScreen + AddEditTaskScreen
        │   │       ├── habit/
        │   │       │   └── HabitScreen.kt    ← HabitViewModel + HabitScreen
        │   │       ├── notes/
        │   │       │   ├── NotesViewModel.kt
        │   │       │   └── NotesScreens.kt   ← NotesScreen + NoteDetailScreen
        │   │       └── settings/
        │   │           └── SettingsScreen.kt ← SettingsViewModel + SettingsScreen
        │   │
        │   └── util/
        │       ├── Extensions.kt             ← Date helpers, UiState, score calc
        │       └── UserPreferences.kt        ← DataStore for dark mode etc.
        │
        └── res/
            ├── drawable/
            │   └── ic_splash.xml             ← Splash screen icon
            └── values/
                ├── strings.xml
                └── themes.xml                ← Splash + base theme
```

---

## 🛠️ Step-by-Step Setup in Android Studio

### Step 1 — Prerequisites

Make sure you have installed:

| Tool | Minimum Version |
|------|----------------|
| Android Studio | Hedgehog (2023.1.1) or newer |
| JDK | 17 (bundled with Studio) |
| Android SDK | API 35 (Android 15) |
| Kotlin | 2.0.21 (set in libs.versions.toml) |
| Gradle | 8.5+ |

---

### Step 2 — Create the Android Studio Project

1. Open Android Studio → **New Project**
2. Choose **Empty Activity**
3. Configure:
   - **Name:** `SmartLifeManager`
   - **Package name:** `com.smartlife.manager`
   - **Save location:** Choose your folder
   - **Language:** Kotlin
   - **Minimum SDK:** API 26 (Android 8.0)
4. Click **Finish**

> **Important:** Android Studio creates a default project. You'll replace the generated files with all the files from this guide.

---

### Step 3 — Replace Gradle Files

**Delete** the generated `build.gradle.kts` files and replace with ours:

#### A. `settings.gradle.kts` (project root)
Paste the content from our `settings.gradle.kts`.

#### B. `build.gradle.kts` (project root)
Paste the content from our root `build.gradle.kts`.

#### C. `gradle/libs.versions.toml`
- In Android Studio, look for the `gradle/` folder in the project root
- If `libs.versions.toml` doesn't exist, create it: right-click `gradle/` → **New → File**
- Paste the entire version catalog content

#### D. `app/build.gradle.kts`
Replace the generated `app/build.gradle.kts` with our version.

#### E. `gradle.properties`
Add our properties to the existing file (or replace it entirely).

After replacing all Gradle files, click **Sync Now** when the yellow bar appears, or go to **File → Sync Project with Gradle Files**.

> **Troubleshoot:** If sync fails, check that your JDK is set to 17:
> Android Studio → Settings → Build, Execution, Deployment → Build Tools → Gradle → **Gradle JDK → 17**

---

### Step 4 — Set Up Firebase

#### 4a. Create a Firebase Project

1. Go to [https://console.firebase.google.com](https://console.firebase.google.com)
2. Click **Add project** → name it `SmartLifeManager` → Continue
3. Disable Google Analytics (optional for development) → **Create project**

#### 4b. Add Android App to Firebase

1. In the Firebase Console, click the **Android icon** (Add app)
2. Enter your **Android package name:** `com.smartlife.manager`
3. Enter a **nickname:** SmartLife Manager (optional)
4. Enter your **debug SHA-1** (required for Google Sign-In):
   ```bash
   # Run this in Android Studio Terminal (View → Tool Windows → Terminal)
   ./gradlew signingReport
   ```
   Copy the **SHA1** value from the `debug` variant output
5. Click **Register app**

#### 4c. Download `google-services.json`

1. Download `google-services.json` from Firebase Console
2. Place it at: `app/google-services.json`
   - In Android Studio's **Project** view (not Android view), drop the file into the `app/` folder

#### 4d. Enable Authentication Methods

1. In Firebase Console → **Authentication** → **Get started**
2. Click **Sign-in method** tab
3. Enable **Email/Password** → toggle ON → **Save**
4. Enable **Google**:
   - Toggle ON
   - Enter a **Project support email** (your Google account)
   - Click **Save**

#### 4e. (Optional) Enable Firestore for Cloud Sync

1. Firebase Console → **Firestore Database** → **Create database**
2. Choose **Start in test mode** (for development)
3. Select a server location → **Enable**

---

### Step 5 — Create the Package Structure

In Android Studio's **Project** view, navigate to:
`app/src/main/java/com/smartlife/manager/`

Right-click and create these packages:
- `data/local/dao`
- `data/local/entity`
- `data/repository`
- `domain/model`
- `domain/repository`
- `domain/usecase/task`
- `domain/usecase/habit`
- `domain/usecase/note`
- `di`
- `ui/theme`
- `ui/navigation`
- `ui/components`
- `ui/screens/auth`
- `ui/screens/dashboard`
- `ui/screens/task`
- `ui/screens/habit`
- `ui/screens/notes`
- `ui/screens/settings`
- `util`

---

### Step 6 — Add All Kotlin Source Files

Create each Kotlin file in its correct package by right-clicking the package folder → **New → Kotlin Class/File → File**:

| File | Package Location |
|------|-----------------|
| `SmartLifeApp.kt` | `com.smartlife.manager` |
| `MainActivity.kt` | `com.smartlife.manager` |
| `Entities.kt` | `data.local.entity` |
| `Daos.kt` | `data.local.dao` |
| `SmartLifeDatabase.kt` | `data.local` |
| `RepositoryImpls.kt` | `data.repository` |
| `AuthRepositoryImpl.kt` | `data.repository` |
| `Models.kt` | `domain.model` |
| `Repositories.kt` | `domain.repository` |
| `TaskUseCases.kt` | `domain.usecase.task` |
| `HabitUseCases.kt` | `domain.usecase.habit` |
| `NoteUseCases.kt` | `domain.usecase.note` |
| `AppModule.kt` | `di` |
| `Theme.kt` | `ui.theme` |
| `Type.kt` | `ui.theme` |
| `Shape.kt` | `ui.theme` |
| `Navigation.kt` | `ui.navigation` |
| `Components.kt` | `ui.components` |
| `AuthViewModel.kt` | `ui.screens.auth` |
| `AuthScreens.kt` | `ui.screens.auth` |
| `DashboardViewModel.kt` | `ui.screens.dashboard` |
| `DashboardScreen.kt` | `ui.screens.dashboard` |
| `TaskViewModels.kt` | `ui.screens.task` |
| `TaskScreens.kt` | `ui.screens.task` |
| `HabitScreen.kt` | `ui.screens.habit` |
| `NotesViewModel.kt` | `ui.screens.notes` |
| `NotesScreens.kt` | `ui.screens.notes` |
| `SettingsScreen.kt` | `ui.screens.settings` |
| `Extensions.kt` | `util` |
| `UserPreferences.kt` | `util` |

---

### Step 7 — Add Resource Files

#### `app/src/main/res/values/strings.xml`
Replace the generated `strings.xml` with our version.

#### `app/src/main/res/values/themes.xml`
Create this file if it doesn't exist (right-click `values/` → New → Values Resource File → `themes`).

#### `app/src/main/res/drawable/ic_splash.xml`
Create this file: right-click `drawable/` → New → Vector Asset, or create the XML directly.

---

### Step 8 — Update AndroidManifest.xml

Replace the generated `AndroidManifest.xml` with our version. Key changes:
- `android:name=".SmartLifeApp"` (adds our Application class)
- Permission declarations (INTERNET, POST_NOTIFICATIONS, etc.)
- WorkManager initializer removal (for Hilt compatibility)

---

### Step 9 — Build and Run

1. Connect a physical Android device (API 26+) **or** create an AVD:
   - **Tools → Device Manager → Create Device**
   - Choose **Pixel 6** → API **34** → Finish

2. Click the **Run** button (▶) or press **Shift + F10**

3. The app will build, install, and launch the **Login screen**

> **First Run Tip:** The initial build takes 3–5 minutes because Hilt generates code. Subsequent builds are much faster.

---

## 🔥 Firebase Integration — Deep Dive

### How Authentication Works

```
User taps "Sign In"
    ↓
AuthViewModel.signInWithEmail(email, password)
    ↓
AuthRepositoryImpl → FirebaseAuth.signInWithEmailAndPassword()
    ↓ (Result<User>)
ViewModel updates UiState(isSuccess = true)
    ↓
LaunchedEffect(isSuccess) → navController.navigate(Dashboard)
```

### Google Sign-In Setup (Additional Steps)

To enable Google Sign-In beyond what Firebase sets up:

1. Add to `app/build.gradle.kts` (already included):
   ```kotlin
   implementation(libs.play.services.auth)
   ```

2. In your `LoginScreen`, add a Google Sign-In button and handle the credential:
   ```kotlin
   val launcher = rememberLauncherForActivityResult(
       contract = ActivityResultContracts.StartActivityForResult()
   ) { result ->
       val account = GoogleSignIn.getSignedInAccountFromIntent(result.data)
       account.result?.idToken?.let { token ->
           viewModel.signInWithGoogle(token)
       }
   }

   // Configure Google Sign-In
   val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
       .requestIdToken(stringResource(R.string.default_web_client_id)) // from google-services.json
       .requestEmail()
       .build()
   val googleClient = GoogleSignIn.getClient(context, gso)

   Button(onClick = { launcher.launch(googleClient.signInIntent) }) {
       Text("Sign in with Google")
   }
   ```

3. The `default_web_client_id` string is auto-generated in `res/values/` when you add `google-services.json`.

---

## ▶️ How to Run the App

### Debug Mode
```bash
# In Android Studio Terminal
./gradlew assembleDebug
# Then install on connected device:
./gradlew installDebug
```

### Release Mode
```bash
./gradlew assembleRelease
# Output: app/build/outputs/apk/release/app-release.apk
```

### Run Tests
```bash
./gradlew test                  # Unit tests
./gradlew connectedAndroidTest  # Instrumentation tests
```

---

## 🏗️ Architecture Overview

```
┌─────────────────────────────────────────────┐
│                  UI Layer                    │
│  Composable Screens ← ViewModels (StateFlow) │
└───────────────────┬─────────────────────────┘
                    │ calls Use Cases
┌───────────────────▼─────────────────────────┐
│               Domain Layer                   │
│    Use Cases ← Repository Interfaces         │
└───────────────────┬─────────────────────────┘
                    │ implements
┌───────────────────▼─────────────────────────┐
│                Data Layer                    │
│  Room DB (local) + Firebase Auth (remote)    │
└─────────────────────────────────────────────┘
```

### Key Architecture Principles Applied

| Principle | How It's Implemented |
|-----------|---------------------|
| **Single Source of Truth** | Room DB is the ground truth; UI observes via Flow |
| **Unidirectional Data Flow** | ViewModel holds StateFlow → UI reads, never writes state directly |
| **Separation of Concerns** | Data / Domain / UI layers strictly separated |
| **Dependency Inversion** | Domain depends on interfaces, not concrete classes |
| **Repository Pattern** | All data access goes through Repository interfaces |
| **Offline-first** | Room provides local cache; works without internet |

---

## 🎨 UI Features Breakdown

### Material 3 Components Used
- `ElevatedCard` — Task and Habit cards
- `FilledIconToggleButton` — Habit completion toggle
- `FilterChip` — Task filters and priority selectors
- `ModalBottomSheet` — Add Habit form
- `DatePickerDialog` — Task due date selection
- `ExtendedFloatingActionButton` — Add Task/Habit
- `CircularProgressIndicator` — Productivity ring
- `LazyVerticalStaggeredGrid` — Notes masonry layout
- `TopAppBar` — All screen headers
- `NavigationBar` — (can be added for bottom nav)

### Animations
- **Screen transitions** — `slideInHorizontally` + `fadeIn` (see Navigation.kt)
- **List items** — `AnimatedVisibility` with `slideInVertically` on entry
- **Productivity ring** — `animateIntAsState` with 1s tween for score counter
- **Bottom sheet** — Material 3 built-in `ModalBottomSheet` animation
- **Dark/light transition** — System-level color scheme swap

### Dark Mode
Dark mode persists across app restarts via DataStore preferences:
```
Toggle switch in Settings
    ↓
SettingsViewModel → UserPreferences.setDarkMode(true)
    ↓
DataStore emits new value
    ↓
MainActivity.isDarkMode StateFlow updates
    ↓
SmartLifeTheme(darkTheme = isDarkMode) recomposes
```

---

## 🔧 Troubleshooting Common Issues

### ❌ "Cannot find symbol: @HiltAndroidApp"
**Fix:** Ensure `hilt-android-compiler` is added as a `ksp` dependency (not `annotationProcessor`). Check `app/build.gradle.kts`.

### ❌ Build fails: "Duplicate class kotlin.collections..."
**Fix:** Add to `gradle.properties`:
```properties
android.suppressKotlinVersionCompatibilityCheck=true
```

### ❌ "google-services.json not found"
**Fix:** Make sure the file is in the `app/` folder (not the root project folder). In Android Studio's **Project** view (not Android view), it should sit at `MyApp/app/google-services.json`.

### ❌ Room compile error: "Cannot figure out how to save this field"
**Fix:** Make sure you've added `@TypeConverters(Converters::class)` to the `SmartLifeDatabase` class AND to the entity class that uses `List<Date>` or `Date` fields.

### ❌ Hilt: "cannot be provided without an @Provides-annotated method"
**Fix:** Verify all bindings in `AppModule.kt`. Every interface must have a corresponding `@Binds` method in `RepositoryModule`. Check that `AuthRepositoryImpl` has `@Singleton` and `@Inject constructor`.

### ❌ App crashes on first launch: "WorkManager is already initialized"
**Fix:** The `AndroidManifest.xml` must include the WorkManager initializer removal:
```xml
<meta-data
    android:name="androidx.work.WorkManagerInitializer"
    android:value="androidx.startup"
    tools:node="remove" />
```

### ❌ "CLEARTEXT communication not permitted"
**Fix:** Firebase uses HTTPS so this shouldn't appear. If using a local emulator, add to `AndroidManifest.xml`:
```xml
android:usesCleartextTraffic="true"
```

---

## 📱 Extending the App — Next Steps

Here are features you can add to grow the app:

### 1. Notifications / Reminders
WorkManager is already a dependency. Create a `ReminderWorker`:
```kotlin
@HiltWorker
class ReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        // Show notification using NotificationManagerCompat
        return Result.success()
    }
}
```

Schedule it when a task has a reminder time:
```kotlin
val request = OneTimeWorkRequestBuilder<ReminderWorker>()
    .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
    .build()
WorkManager.getInstance(context).enqueue(request)
```

### 2. Firestore Cloud Sync
Add a sync layer in `RepositoryImpls` that mirrors Room writes to Firestore:
```kotlin
// After inserting locally:
firestore.collection("users/${auth.uid}/tasks")
    .document(id.toString())
    .set(task.toFirestoreMap())
```

### 3. Widgets (Glance API)
```kotlin
// Add dependency: androidx.glance:glance-appwidget
class TasksWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent { TasksWidgetContent() }
    }
}
```

### 4. Backup & Export
Use Android's `BackupAgent` or let users export notes as `.txt` files:
```kotlin
val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
    addCategory(Intent.CATEGORY_OPENABLE)
    type = "text/plain"
    putExtra(Intent.EXTRA_TITLE, "my-notes-export.txt")
}
```

---

## 📦 Full Dependencies Reference

| Library | Purpose | Version |
|---------|---------|---------|
| Jetpack Compose BOM | All Compose libs | 2024.09.03 |
| Material 3 | UI components | via BOM |
| Navigation Compose | Screen navigation | 2.8.2 |
| Hilt | Dependency injection | 2.52 |
| Room | Local database | 2.6.1 |
| Firebase Auth | Authentication | via BOM 33.4.0 |
| DataStore | Preferences storage | 1.1.1 |
| WorkManager | Background tasks | 2.9.1 |
| Coroutines | Async programming | 1.9.0 |
| Coil | Image loading | 2.7.0 |
| Core Splash Screen | Splash API | 1.0.1 |
| KSP | Kotlin Symbol Processing | 2.0.21-1.0.27 |

---

## 🔐 Security Checklist Before Publishing

- [ ] Move `google-services.json` SHA to release keystore SHA in Firebase Console
- [ ] Enable Firebase App Check to prevent API abuse
- [ ] Add Firestore security rules (don't leave in test mode)
- [ ] Enable ProGuard (`isMinifyEnabled = true`) in release build
- [ ] Remove any `Log.d()` statements from production code
- [ ] Review all Firebase Auth error messages shown to users

---

*Built with ❤️ using Kotlin + Jetpack Compose + Clean Architecture*
