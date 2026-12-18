# Changes from the original version

## Bug fixes
- **Aisle auto-categorisation** now matches **whole words** only (plurals accepted), and checks multi-word phrases first:
  | Item | Before | After |
  |---|---|---|
  | Aluminium foil | Grains & Pantry ❌ | Household ✅ |
  | Steak | Beverages ❌ | Meat & Fish ✅ |
  | Watermelon | Beverages ❌ | Fruits & Vegetables ✅ |
  | Eggplant | Dairy & Eggs ❌ | Fruits & Vegetables ✅ |
  | Hair oil | Grains & Pantry ❌ | Personal Care ✅ |
  | Face cream | Dairy & Eggs ❌ | Personal Care ✅ |
  | Dry fruits | Fruits & Vegetables ❌ | Grains & Pantry ✅ |
- The price hint now shows `₹45.00` instead of `₹45.0`.
- Removed a duplicate "banana" keyword.

## New: real database (Room / SQLite)
- Replaced the JSON-in-SharedPreferences storage with a **Room database** (`smart_grocery.db`) with two tables, `grocery_items` and `history`.
- All database work runs on **background threads** (Kotlin coroutines, `Dispatchers.IO`).
- New files: `data/AppDatabase.kt` (database + DAO). `Storage.kt` was removed because it's no longer needed.

## New: cloud backend (Firebase)
- **Firebase Authentication** (anonymous) gives each install a user ID.
- **Cloud Firestore** stores items, history and budget per user, and restores them after reinstalling.
- The **sync status** appears on the home screen ("☁ Cloud sync on" / "📴 Offline mode").
- Firebase switches on automatically once `app/google-services.json` is added. The app still builds and runs without it.
- New file: `data/CloudSync.kt`.

## Clean-up
- Removed the previous developer's machine-specific files: `local.properties` (it contained their PC's SDK path), `.idea/`, `.gradle/`, `app/build/`.
- Added the missing **Gradle wrapper** (`gradlew`, `gradlew.bat`, `gradle-wrapper.jar`).
- Added `.gitignore` so machine-specific files don't get shared again.
