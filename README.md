# Smart Grocery Shopping List
**Android app — Kotlin + Jetpack Compose + Room (SQLite) + Firebase (Auth + Cloud Firestore)**

---

## 1. Features
- **Auto-categorisation**: items are sorted into aisles automatically (milk → Dairy, atta → Grains, foil → Household…)
- **Smart suggestions**: based on your own shopping history, most frequent first
- **Price memory**: remembers the last price you paid for each item
- **Budget tracker**: progress bar plus an over-budget warning
- **Purchased items** move to the bottom of their aisle, with a "Clear purchased" button
- **Share list** via WhatsApp or any other app
- **Offline-first**: everything is stored in an on-device **SQLite database (Room)**
- **Cloud sync**: data is backed up to **Cloud Firestore**, and restored automatically after reinstalling

---

## 2. Run it in Android Studio
1. Unzip this folder to a simple path, e.g. `C:\Projects\SmartGrocery`.
2. Android Studio → **File → Open** → select the `SmartGrocery` folder.
3. Wait for **Gradle sync**. It needs internet the first time and can take 5–10 min.
   - If asked, let Android Studio **create `local.properties`** (it points to your Android SDK).
   - If asked about the **Gradle JDK**, choose the bundled **JBR 17** (or newer).
4. **Device Manager → Create Device** → Pixel → API 34 (or plug in your phone with **USB debugging** on).
5. Press **Run ▶**.

> Without Firebase set up, the app runs fully in **offline mode** and the screen shows
> "📴 Offline mode (Firebase not configured)". Do step 3 below to switch on the cloud backend.

---

## 3. Switch on the cloud backend (Firebase) – about 10 minutes
1. Go to <https://console.firebase.google.com> → **Add project** → name it `SmartGrocery` (Google Analytics can be turned off).
2. Click the **Android** icon to add an app:
   - **Package name:** `com.example.smartgrocery` (it must match exactly)
   - Click **Register app** → **Download `google-services.json`**
3. Put `google-services.json` inside the **`app/`** folder (next to `app/build.gradle.kts`).
4. Firebase console → **Build → Authentication → Get started → Sign-in method → Anonymous → Enable**.
5. Firebase console → **Build → Firestore Database → Create database** → choose a location (e.g. `asia-south1`, Mumbai) → **Start in production mode**.
6. Firestore → **Rules** tab → paste the rules below and click **Publish**:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Each user can only read/write their own data
    match /users/{userId}/{document=**} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
    match /users/{userId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
  }
}
```

7. In Android Studio click **File → Sync Project with Gradle Files**, then **Run ▶**.
8. The screen should now show **"☁ Cloud sync on"**. Add some items, then open **Firestore → Data** in the console to see them appear live under `users/{uid}/items`. This is a good screenshot for the report.

---

## 4. Project structure
```
SmartGrocery/
├── app/
│   ├── build.gradle.kts            ← app dependencies (Compose, Room, Firebase)
│   ├── google-services.json        ← YOU add this (Firebase config)
│   └── src/main/
│       ├── AndroidManifest.xml     ← INTERNET permission, launcher activity
│       ├── res/values/             ← app name, theme
│       └── java/com/example/smartgrocery/
│           ├── MainActivity.kt     ← UI (Jetpack Compose screens)
│           ├── GroceryViewModel.kt ← app logic, connects UI ↔ Room ↔ Firebase
│           ├── Models.kt           ← data tables + aisle auto-categoriser
│           └── data/
│               ├── AppDatabase.kt  ← Room database + DAO (SQL queries)
│               └── CloudSync.kt    ← Firebase Auth + Firestore backend
├── build.gradle.kts                ← plugin versions
├── settings.gradle.kts
├── gradle.properties
├── gradlew / gradlew.bat           ← Gradle wrapper
└── gradle/wrapper/
```

---

## 5. Architecture
```
 ┌──────────── Android app ─────────────┐
 │  Jetpack Compose UI (MainActivity)   │
 │              │                        │
 │      GroceryViewModel (logic)         │
 │        │                    │         │
 │  Room / SQLite        CloudSync       │
 │  (smart_grocery.db)        │          │
 └────────────────────────────┼─────────┘
                              │ HTTPS
              ┌───────────────▼───────────────┐
              │ Firebase Authentication (uid)  │
              │ Cloud Firestore                │
              │  users/{uid}            budget │
              │  users/{uid}/items/{id}        │
              │  users/{uid}/history/{name}    │
              └────────────────────────────────┘
```
**Data flow:** user action → state updated instantly on screen → saved to **Room** on a background thread → pushed to **Firestore** (queued automatically when offline and uploaded when the network returns).

---

## 6. Mapping to the assignment rubric
| Rubric part | What this project uses |
|---|---|
| **Frontend** | **Jetpack Compose** + **Material 3**: summary card, add-item bar, suggestion chips, aisle-grouped list, budget dialog |
| **Backend** | **Firebase Authentication** (anonymous) + **Cloud Firestore** as a serverless backend, with per-user **security rules** |
| **Database** | **Local:** Room (SQLite) with 2 tables, `grocery_items` and `history`. **Cloud:** Firestore collections. Budget is stored in **SharedPreferences** |
| **Deployment** | Debug/release **APK** (Build → Build APK(s)); backend hosted on **Google Cloud via Firebase** |

## 7. Operating-system concepts demonstrated
| Feature | OS concept |
|---|---|
| Room queries run on `Dispatchers.IO` | **Threads & concurrency**, keeping the UI (main) thread free |
| SQLite database file + SharedPreferences | **File system & storage management**, private **app sandbox** storage |
| Firestore offline queue | **Buffering / I/O scheduling**, writes held until the network is available |
| INTERNET permission, `MODE_PRIVATE` files, Firestore rules | **Protection & security** |
| Share-list Intent to WhatsApp | **Inter-process communication (IPC)** via Android Intents |
| ViewModel survives screen rotation | **Process & activity lifecycle management** |
