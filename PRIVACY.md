# Privacy — Erthi | إرثي
This alpha stores preferences and learning progress on the device. It has no Internet, microphone, location or storage permission, analytics, advertising or remote accounts. Android backup is disabled. Language selection uses Android/AppCompat app locales. Clearing app storage or uninstalling removes local data. No cloud recovery is provided. Public contact: admin@erthi.org.

The operator is an individual using the public Erthi identity; Erthi-Org is not claimed to be a separate legal entity. Do not place private legal records, personal details or signing keys in this project.

The Learning data screen lets the user export a readable JSON file by choosing a destination in Android's document picker. The file contains learning progress, goals, bookmarks, favorites and lesson positions. Handle exported copies like personal learning data. Importing a valid file replaces the local learning data after confirmation. Deletion clears that data inside the app, while exported files and appearance/language settings remain under the user's control.

The first successful learning-state change after a Debug upgrade moves legacy progress to an app-private atomic snapshot. Confirmed deletion clears that snapshot after the migration, and the former learning preferences are removed. The app retains the earlier committed state when a replacement fails.
