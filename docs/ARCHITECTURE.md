# Android architecture

- `MainActivity.kt` hosts Compose Material 3, settings, appearance state and AppCompat locale selection.
- `HomeScreen.kt` hosts module, library, search, progress and favorite screens. `GuideModel.kt` owns learning state and hands persistence to the store. `ModuleSearch.kt` normalizes the search index/query for comparison.
- Bundled assets contain original bilingual activities and a registered Quran excerpt. Activity identifiers use stable module IDs and existing positional identifiers, which are already stored on devices.
- The private `appearance` preferences store theme and contrast. The learning store migrates the legacy `guide-learning-v1` preferences into a private `AtomicFile` snapshot while retaining their original stable IDs. Goals and activity completion represent distinct user actions.
- Repository source and APK checks run in Android CI. Debug builds support technical testing, with release packaging gated in `app/build.gradle.kts`.

`GuideContentRepository.kt` loads the versioned `lesson-paths.json` asset, localizes activity display and resolves verse references to the unchanged Tanzil asset. Paths use stable step IDs. The `supplications` path contains five steps, while other paths currently contain three. The ViewModel stores per-module cursor and reading confirmations separately from activities and goals, using the existing learning preferences file. An opened lesson advances completion only when the learner explicitly checks a reading or activity.

`LearningProgressStore` reads the existing foundation keys and atomically replaces the full learning snapshot. A successful migration removes the legacy learning preferences. `LearningDataScreen` uses Android's document picker for explicit backup/export. Schema 1 validates types, IDs, position ownership, duplicate entries and goal consistency before confirmation. Invalid imports leave the snapshot untouched. Appearance and AppCompat locale settings remain in their own stores.

The assessment engine validates option IDs and response cardinality, compares exact choices/associations/order, and separates attempts from passing. A lesson assessment may require preceding steps. The assessment renderer, feedback and retry work offline; the loader requires scholarly and language approval. Schema 1 learning backups also carry passed assessment IDs when present and still read older schema 1 backups.


Unit review uses the content repository’s ordered steps and the ViewModel's existing completion state. Its review cursor belongs to Compose navigation state. Moving through a review leaves the persisted resume cursor available when the learner returns to the unit. The backup file format stays the same.
