# Human acceptance packet | حزمة القبول البشري

Use the commit written in the review archive. Copy these prompts into your private review system. The public record can carry the review role, date, revision, artifact digest, item ID, decision, and unresolved finding. Keep names, contact details, participant recordings and correspondence out of the repository and CI artifacts.

استعمل المراجعة المثبتة داخل الحزمة. احفظ قرارات المراجعين ومراسلاتهم وبيانات المشاركين في نظام خاص. انشر حالة القبول ومعرّف البند وبصمته والنتيجة فقط.

| Review | Scope | Evidence to record |
| --- | --- | --- |
| Scholarly | Exact Tanzil text and reference placement, activities, any future questions and pack material | Module and stable step ID, source, original and rendered item, decision with unresolved points |
| Linguistic | Arabic and English learning prompts, eight interface locales, formatting, accessibility names | Locale, application revision, string or activity ID, corrected wording and approved version |
| Rights | Tanzil distribution terms, original design-reference image, packaged resources and component notices | Asset or component ID, publisher, source/digest, license and attribution review |
| Accessibility | TalkBack on physical small phones and tablets in Arabic and English at conventional and enlarged font settings | Device/API, direction, expected and heard labels, focus order, selected checkbox/radio state, navigation, failure and feedback |
| Child suitability and shared devices | Adult-managed test data, lock-screen and app data behavior, local deletion and exported copies | Test environment, expected visibility before/after confirmed deletion, observed outcome, no child identity or personal input |
| Physical-device acceptance | Upgrade from Debug version 1 to 2, the system document picker with representative providers, storage pressure, long sessions, memory and ANR observation | Both build digests, devices, scenarios, timings, failures, recovery and repeat counts |

For every case record `revision`, `artifact SHA-256`, `case ID`, `role`, `date`, `pass/fail/blocked`, `finding` and `private evidence reference`. Keep the acceptance status pending until its reviewer completes the relevant scope.
