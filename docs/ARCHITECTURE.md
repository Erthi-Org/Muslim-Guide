# Android architecture

- `MainActivity.kt` hosts Compose Material 3, settings, appearance state and AppCompat locale selection.
- `HomeScreen.kt` hosts module, library, search, progress and favorite screens. `GuideModel` owns learning state. `ModuleSearch.kt` normalizes the search index/query for comparison.
- Bundled assets contain original bilingual activities and a registered Quran excerpt. Activity identifiers use stable module IDs and existing positional identifiers, which are already stored on devices.
- `guide-learning-v1` and `appearance` are private SharedPreferences stores. Keep existing keys readable during changes. Goals and activity completion represent distinct user actions.
- Repository source and APK checks run in Android CI. Debug builds support technical testing, with release packaging gated in `app/build.gradle.kts`.
