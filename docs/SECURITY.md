# App security

The source manifest has one exported launcher activity and disables Android backup. The built APK check covers the exact application ID, declared permissions and recognized native libraries. The bundled Quran excerpt is pinned by the content registry and checked in source and Debug APK. The document picker supplies user-selected files for progress restore and content-pack installation. The app has no accounts or runtime network connections.

Debug APK inspection showed the Compose test dependency declaring an exported empty host. The Debug manifest makes the host private. The instrumentation audit checks the installed launcher, providers and services, and permits the AndroidX Profile Installer receiver only with its platform `android.permission.DUMP` restriction.

Verify backup behavior (including device transfer), dependencies and private progress before release. For imports, validate schema and size before committing data, reject untrusted content approvals and preserve prior state on errors. Confirm shared-device and child privacy with human testing. See [privacy](../PRIVACY.md) and [responsible disclosure](../SECURITY.md).

Content pack archives must match an application-bundled digest and supported version before decompression. The parser reads only the expected bounded entries and never uses archive paths for storage. Private pack storage uses Android AtomicFile. See [content pack format](CONTENT_PACKS.md).


## Debug privacy and dependency audit

The installed-component test enumerates activities, providers, services and receivers on both Android APIs. The private-state case saves a synthetic bookmark through the ordinary snapshot store and checks app UID ownership, the private files directory and absence of other-user file permission bits. The source and APK gates check disabled backup, device-transfer exclusions and the network permission boundary. Physical shared-device and provider acceptance remain in MG-067 and MG-034.

The production Kotlin sources contain no direct Android logger, Timber, standard-output logging or stack-trace printing calls. Import failures and version or digest rejections disclose a localized status, while the last valid snapshot remains on disk. The Android application declares no external network permission. See the [current verification graph and publisher checks](DEPENDENCIES.md) for dependency and OSV scope.
