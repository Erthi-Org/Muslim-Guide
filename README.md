# دليل المسلم | Muslim Guide

Erthi | إرثي — Free & Open-Source Islamic Software
https://erthi.org · admin@erthi.org

Offline Android alpha with the original 11 modules and 22 Arabic/English activities, sourced Quran excerpts, guided lesson paths, local search and portable learning progress. The original prompts and lesson placement await human review. Activity, reading, quiz and goal state are tracked independently.

## Test status and scope
This is 0.1.0-alpha.1, for technical testing. No scholarly certification, production readiness or physical-device validation is claimed. Erthi is a personal free/open-source initiative; the GitHub organization is not asserted to be an independent legal entity. No legal HifzAI IP assignment is claimed.

- Kotlin / Jetpack Compose / Material 3 / ViewModel, Navigation and private local persistence.
- Arabic-first resources plus English, French, Turkish, Urdu, Indonesian, German and Spanish. AppCompat app-language settings recreate safely; RTL/LTR follows locale. Native-speaker review remains pending.
- Dark/light/system appearance, high contrast, large system fonts, ordered full-width controls and accessible labels. Real TalkBack testing remains outstanding.
- No Internet, microphone, location or broad storage permission; Android backup disabled. AndroidX may declare its app-local signature permission for protected dynamic receivers.
- [Privacy](PRIVACY.md), [sources](docs/CONTENT_REGISTRY.json), [notices](NOTICE.md), [dependency policy](docs/DEPENDENCIES.md), [remaining release gates](docs/RELEASE_CHECKLIST.md).

## Build and checks
Use Java 17, Gradle 8.14.4 and Android SDK 36:

```sh
gradle :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleDebugAndroidTest :app:dependencyInventory
python3 tools/verify_foundation.py
```

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`. It uses a disposable Debug signature, not a production release key. GitHub Actions uploads a test-only APK with SHA-256 only after the build job succeeds. Emulator tests run separately on API 26 and 35. Always check the exact commit/run and test reports before attributing results. Production packaging is blocked pending review.

[دليل المطوّرين | Developer guide](docs/DEVELOPER_GUIDE.md)

## Next priorities
Review the existing text, lesson ordering and prompts module by module. The quiz and pack engines have test fixtures, and their production catalogs await approved content. Follow the [content review intake](docs/CONTENT_REVIEW.md), [pack format](docs/CONTENT_PACKS.md) and [technical acceptance matrix](docs/FEATURE_PARITY.md).

[دليل المستخدم بالعربية والإنجليزية | Arabic and English user guide](docs/USER_GUIDE.md)

## Move learning progress | نقل التقدّم

Open **Progress → Learning data** to export or restore a JSON backup. Android asks where to save or open the file. Import requires confirmation before replacing the app's current learning data. Keep the exported file private. Appearance and language are configured on each device.

افتح **التقدّم ← بيانات التعلّم** لتصدير نسخة من تقدّمك أو استعادتها. اختر الملف من منتقي ملفات Android، ثم أكّد الاستبدال عند الاستيراد. احتفظ بالملف في مكان خاص.
