# App security

The source manifest has one exported launcher activity and disables Android backup. The built APK check covers the exact application ID, declared permissions and recognized native libraries. The bundled Quran excerpt is pinned by the content registry and checked in source and Debug APK. There are currently no external import flows, accounts or runtime network connections.

Verify exported components, backup behavior (including device transfer), dependencies and private progress before release. For imports, validate schema and size before committing data, reject untrusted content approvals and preserve prior state on errors. Confirm shared-device and child privacy with human testing. See [privacy](../PRIVACY.md) and [responsible disclosure](../SECURITY.md).
