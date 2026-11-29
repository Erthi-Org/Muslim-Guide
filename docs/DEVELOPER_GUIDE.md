# دليل المطوّرين | Developer guide

## العربية

يتطلب البناء JDK 17 وGradle 8.14.4 ومنصة Android SDK 35 وأدوات البناء 35.0.0. اضبط `ANDROID_HOME` على مسار SDK. استخدم فرع طلب الدمج الحالي لإكمال العمل. يعتمد التطبيق على واجهات Compose، ومستودع محتوى للقراءة دون اتصال، وطبقة حالة تحفظ التقدّم في ملف خاص. راجع [المعمارية](ARCHITECTURE.md) قبل تغيير المسارات أو البيانات.

1. شغّل أوامر التحقق أدناه. اختبر الواجهات على Android API 26 و35. يسجّل تشغيل GitHub Actions إصدار Android وGit وصور الشاشات، ويختبر الترقية الفعلية من النسخة الاختبارية الأولى.
2. حافظ على معرفات الوحدات والأنشطة وبصمة ملف القرآن. ضع مسودات المناهج في مجلد المراجعة. يسجّل [سجل المحتوى](CONTENT_REGISTRY.json) ملفات التطبيق ومصادرها.
3. حدّث [مصفوفة المتطلبات](FEATURE_PARITY.md) و[سجل التطوير](DEVELOPMENT_LOG.md) مع مرجع الاختبارات. أرفق دليلًا مطابقًا للمراجعة قبل رفع حالة المتطلب.
4. راجع [بوابات الإصدار](RELEASE_GATES.md) مع المالك والمراجعين. استخدم بناء Debug في الاختبارات واحفظ بيانات المراجعة والتوقيع في نظام خاص.

## English

Build with JDK 17, Gradle 8.14.4, Android SDK Platform 35 and Build Tools 35.0.0. Set `ANDROID_HOME` to the SDK location. Continue changes on the existing integration branch. Read the [architecture](ARCHITECTURE.md) before changing the Compose entry points, offline content repository or private learning snapshot.

1. Run the checks below. Exercise connected tests on both API 26 and API 35. Android CI records the tested revision and emulator captures, and exercises an in-place Debug v1 to v2 upgrade.
2. Preserve the stable unit and activity IDs and the registered Quran digest. Keep editorial drafts in the review directory. Inspect the [content registry](CONTENT_REGISTRY.json) when adding a bundled asset.
3. Update the [requirement matrix](FEATURE_PARITY.md) and [development log](DEVELOPMENT_LOG.md). Cite an exact revision and test result when changing verification status.
4. Track human decisions in the [external gate register](RELEASE_GATES.md). Use Debug builds for testing. Keep private reviewer data and production signing keys in approved private storage.

## أوامر التحقق | Verification commands

```sh
python3 tools/verify_foundation.py
python3 -m unittest discover -s tools
gradle :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleDebugAndroidTest :app:dependencyInventory :buildToolingInventory
```

For the full emulator sequence used by CI, select a test emulator and run `bash tools/check_emulator.sh`. This sequence replaces the installed Debug app when it exercises the upgrade, so use an emulator dedicated to this project. See the [test plan](TEST_PLAN.md), [contributing guide](../CONTRIBUTING.md), and [rights and privacy notes](PRIVACY_AND_RIGHTS.md).

لتكرار تسلسل CI كاملاً شغّل `bash tools/check_emulator.sh` على محاكي اختبار مخصص للمشروع. يستبدل تسلسل الترقية نسخة Debug المثبتة على المحاكي.
