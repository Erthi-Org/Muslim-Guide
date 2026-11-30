# خطة الأداء على أجهزة فعلية | Physical-device performance plan

يعتمد المالك الحدود المقترحة قبل استخدامها للحكم على القبول. يمكن تسجيل القياسات فور توفر الأجهزة. استخدم جهاز اختبار من كل فئة وبيانات اصطناعية. سجّل طراز الجهاز والذاكرة والإصدار ومعدل تحديث الشاشة ودرجة الحرارة والالتزام وبصمة APK. كرر القياس للمرجع والنسخة الحالية في ظروف متطابقة.

Record measurements as devices become available. The owner ratifies or revises the proposed thresholds before using them for acceptance. Use a dedicated test device and synthetic data for each tier. Record model, RAM, Android build, refresh rate, temperature, revision and APK digest. Compare both builds in matched conditions.

| Device tier / الفئة | Android / RAM | Cold P95 / بارد | Warm P95 / دافئ | Frame P95 / زمن الإطار | Session PSS / ذاكرة الجلسة |
| --- | --- | ---: | ---: | ---: | ---: |
| Low-end phone / هاتف منخفض الإمكانات | API 26–30 / 2–3 GiB | ≤ 3.5 s | ≤ 1 s | ≤ 50 ms | ≤ 180 MiB |
| Mid-range phone / هاتف متوسط الإمكانات | API 33–35 / 4–6 GiB | ≤ 2.5 s | ≤ 750 ms | ≤ 34 ms | ≤ 220 MiB |
| Tablet / جهاز لوحي | API 33–35 / ≥ 4 GiB | ≤ 2.8 s | ≤ 750 ms | ≤ 34 ms | ≤ 250 MiB |

1. Match dataset, locale, display, connectivity and power settings. Use the upgrade-compatible signer and ten launches per build in ABBA order. Reuse the repository startup runners for process-cold and retained-process measurements.
2. Reset per-app frame data with `adb shell dumpsys gfxinfo org.erthi.guide reset`. Repeat the Home → Library → lesson → search → progress journey, ten identical scroll gestures, and data restore. Save `adb shell dumpsys gfxinfo org.erthi.guide framestats` and report median, P95 and jank. Proposed jank limits are 10% on the low-end tier and 5% on the other tiers.
3. Run a 30-minute offline session, then repeat under ordinary memory pressure. Capture PSS using `adb shell dumpsys meminfo org.erthi.guide` after five minutes idle and at the end. Capture CPU and main-thread work with Android Studio System Trace or Perfetto, where available. Repeat the verified 500-query Arabic/English workload. Proposed search P95 is 40 ms per batch on the low-end tier and 30 ms on the other tiers.
4. Record crashes and ANRs attributable to the app. Proposed acceptance is zero app crashes and ANRs during the trials. Keep traces and raw logs private. Attach timings, test device, reviewer role and build digest to MG-070. Record document-provider and shared-device results separately under MG-067.

نفّذ مقارنة بدء التشغيل بترتيب ABBA، وكرّر رحلة التمرير وجلسة محلية مدتها 30 دقيقة. سجّل CPU وPSS وزمن البحث والأعطال وANR، واربط النتائج الفعلية بالالتزام وبصمة الحزمة. توثّق وثيقة الاختبار توقيت التصدير والاستعادة وسلوك مزوّد المستندات في الموضع المخصص لهما.
