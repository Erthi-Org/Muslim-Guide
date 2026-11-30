# Android Work Profile compatibility · التوافق مع ملف العمل

Muslim Guide uses its existing package and signing identity in Android's personal and managed users. Learning snapshots, app preferences, optional profile snapshots and installed packs are private to the Android user where the app is running. Import and export use the Storage Access Framework and depend on the document providers and cross-profile policy configured by the device administrator.

يستخدم دليل المسلم هوية التطبيق وتوقيعه الحاليين داخل الملف الشخصي وملف العمل. يُحفظ التقدم والإعدادات وحزم المحتوى داخل مساحة التطبيق الخاصة بكل ملف. يعتمد الاستيراد والتصدير على موفري المستندات وسياسة المشاركة بين الملفين التي يحددها مسؤول الجهاز.

## Acceptance on a managed test device · القبول على جهاز اختبار مُدار

1. Install the same test APK in both users and record the Android build, app version, commit, signer digest and the active sharing policy. Use only synthetic learner state.
2. In the personal user, save a favorite, bookmark and lesson position. In the work user, open the same unit and verify that the personal items are absent. Save distinct work items and verify isolation in both directions after restart and when the work profile is paused and resumed.
3. Install distinct approved test fixtures through each user's document picker. Export and restore the corresponding synthetic progress inside each profile. Record the behavior when the administrator blocks cross-profile sharing and verify that cancellation preserves the last state.
4. Upgrade both installations using a matching signer. Verify progress, favorites, bookmarks, resume position, language, theme and the installed pack in each profile. Remove the work profile from the test device and verify that personal progress remains.

استخدم بيانات اصطناعية في الملفين. سجّل إصدار Android وإصدار التطبيق والالتزام وبصمة التوقيع وسياسة المشاركة. اختبر عزل البيانات في الاتجاهين وبعد إعادة التشغيل وتعليق ملف العمل. كرّر التصدير والاستعادة مع تفعيل منع المشاركة بين الملفين، ثم تحقّق من بقاء بيانات كل ملف بعد التحديث. اختبر إزالة ملف العمل على جهاز الاختبار فقط وتحقّق من بقاء البيانات الشخصية.

Managed-device execution and acceptance are pending. Enrollment and policy changes belong to the managed test environment.
