# Offline content packs | حزم المحتوى

Open **Library → Content packs → Import pack** and select an approved ZIP through Android's document picker. The same screen displays installed resources and their module, source, language, license and approval reference. Import a newer approved file to update. Choose Remove and confirm to delete a pack. Bundled lessons and learning progress are preserved.

من **المكتبة ← حزم المحتوى**، اختر ملف ZIP معتمدًا من منتقي الملفات. تظهر في الشاشة موارد الحزمة ومصادرها ولغتها. استخدم إصدارًا أحدث معتمدًا للتحديث، أو اختر إزالة الحزمة وأكّد العملية.

Schema 1 supports read-only supplemental resources for original modules. Archives have two entries `manifest.json` and `resources.json`. The manifest declares `schema`, `id`, `version`, `language`, `modules`, `minAppVersionCode`, `maxAppVersionCode`, `license`, `reviewStatus`, `reviewReference` and a `files` map with the complete SHA-256 of `resources.json`. The second file has a `resources` array with `module`, `title`, `text` and `source` in each object. A module must exist in the bundled app.

The application trusts complete archive SHA-256 values in its bundled approval registry. Accept registry changes only after scholarly, linguistic and redistribution review of the exact bytes. The current approval list is empty. Tests use synthetic nonreligious material, which never enters the production content registry.

Archive and decompressed entry sizes are bounded. Entries are read into memory by their permitted names and are never extracted. Validation precedes atomic storage. Packs contain text only. Updating requires a higher approved version.

Debug tests check compressed and decoded size bounds, duplicate entries and approvals, non-root entry names, integer types, aborted writes and preservation of the installed version. The importer exercises the Android result contract with synthetic local file results. Device-level testing through external providers remains part of the acceptance worksheet.
