# قرارات القبول والإصدار | Owner acceptance and release decisions

راجع [ملف القبول النهائي لإصدار 1.0](https://github.com/Erthi-Org/Muslim-Guide/blob/work/release-readiness/docs/review/V1_FINAL_ACCEPTANCE.md) للاختبارات على الأجهزة وقرارات النشر ذات الأولوية.

استخدم معرّف النسخة المختبرة وبصمات SHA-256 داخل الحزمة نفسها. سجّل القرار ودور المراجع والتاريخ والأثر والمرجع في نموذج القبول الخاص. نتيجة الهندسة وقبول المحتوى والحقوق والإتاحة والتوزيع قرارات مستقلة.

Use the tested revision and SHA-256 manifest from this archive. Record the decision, reviewer role, date, impact and evidence in the private acceptance form. Engineering results, content, rights, accessibility and distribution each have their own acceptance criteria.

| البوابة / Gate | القرار والخيارات والتوصية / Decision, choices and recommendation | الأثر والدليل / Impact and evidence |
| --- | --- | --- |
| MG-019 · Pending / معلّق | قبول عرض الآيات الـ16 أو تسجيل التصحيحات، بعد مراجعة شرعية وعلى الأجهزة. / Accept the rendering of all 16 verses or record changes after scholarly and device review. | يحدد استعمال النص الحالي. / Governs use of the existing excerpt. [Quran evidence](../CONTENT_REVIEW.md) |
| MG-020 · Pending / معلّق | اعتماد مصادر وطبعات محددة للأحاديث والأذكار أو إبقاء السجل فارغًا. أوصي بإثبات المصدر والحقوق لكل مادة. / Select collections and editions or hold intake. Document the source and rights for each item. | يحدد نطاق سجل المواد المرشحة. / Defines intake scope. [Item schema](item.schema.json) |
| MG-034 · Pending / معلّق | اعتماد الفئات والملفات العائلية أو إبقاء النطاق الحالي. أوصي بمراجعة بالغين باستخدام بيانات اصطناعية. / Approve age categories and family profiles or retain present scope. Test with adults and synthetic data. | ظهور الملفات والحذف والتصدير على الأجهزة المشتركة. / Governs visibility, deletion and export on shared devices. [Family proposal](scope-proposals.md) · [Acceptance cases](acceptance-track.md) |
| MG-035 · Pending / معلّق | اعتماد مسار حديثي الإسلام أو تأجيله. أوصي بمراجعة مسار قصير يعيد استخدام دروس معتمدة. / Approve or defer the beginner pathway. Review a short sequence that reuses approved lessons. | الجمهور واللغات والمحتوى. / Sets audience, locales and content. [Pathway proposal](scope-proposals.md) |
| MG-046 · Pending / معلّق | اختيار النص فقط أو إضافة صور وصوت بعد إثبات الحقوق. أوصي بإجازة كل أصل وبديل الصوت النصي. / Retain text-only scope or clear images and audio individually, including the audio text alternative. | ما يمكن عرضه وتشغيله دون اتصال. / Controls offline media activation. [Rights worksheet](rights-track.md) |
| MG-057 · Pending / معلّق | قبول المسارات أو تسجيل العوائق بعد اختبارات TalkBack وSwitch Access على أجهزة فعلية. / Accept the journeys or record blockers after physical TalkBack and Switch Access tests. | يثبت ترتيب التركيز والإعلانات. / Confirms focus and announcements. [Accessibility cases](acceptance-track.md) |
| MG-061 · Pending / معلّق | قبول كل لغة من اللغات الثماني أو إعادة عناصر محددة للتحرير. أوصي بمراجع من المتحدثين الأصليين لكل لغة. / Accept each locale or return specific strings for editing. Assign a native speaker to each locale. | يثبت قبول لغة الواجهة. / Records UI language acceptance. [Language worksheet](linguistic-track.md) |
| MG-070 · Pending / معلّق | اعتماد الحدود المقترحة أو تعديلها قبل القياس. أوصي بثلاث فئات أجهزة وبيئة مقارنة متطابقة. / Approve or revise the thresholds before measuring three matched device tiers. | قرار الأداء والاستقرار. / Supports performance and stability acceptance. [Device performance](device-performance.md) |
| MG-078 · Pending / معلّق | قبول الحقوق المثبتة أو استبعاد الأصل. أوصي بمطابقة كل بصمة مع الإذن والإسناد. / Accept documented rights or exclude the asset. Match each digest to its permission and attribution. | يحدد ما يمكن إعادة توزيعه. / Controls redistribution. [Rights worksheet](rights-track.md) |
| MG-080 · Pending / معلّق | قبول المنهج وبنك الأسئلة أو طلب تعديلات. أوصي بقبول مرحلي مرتبط بإصدار كل وحدة وسؤال ومصدرهما. / Approve selected curriculum and bank items or request changes. Bind staged approval to each unit, question and source version. | يحدد الدروس والتقييمات المتاحة. / Controls what can be enabled. [Curriculum draft](curriculum.json) · [Question form](item-decision.md) |
| MG-087 · Pending / معلّق | تفويض تجهيز التوقيع بعد القبول السابق أو استمرار الحجب. أوصي بتوثيق عهدة المفتاح خارج المستودع. / Authorize signing after prerequisite reviews or keep the gate closed. Record key custody privately. | يتيح تجهيز حزمة مرشحة. / Enables candidate packaging. [Release checklist](../RELEASE_CHECKLIST.md) |
| MG-088 · Pending / معلّق | قبول الحزمة الموقّعة أو إعادتها للبناء. أوصي بإثبات بصماتها وسلسلة التوقيع والترقية. / Accept the exact signed artifact or return it for rebuilding. Verify digests, signer and upgrade path. | يعيّن الحزمة المرشحة. / Identifies the candidate artifact. [Release checklist](../RELEASE_CHECKLIST.md) |
| MG-089 · Pending / معلّق | التصريح بالقنوات والإصدار المحدد أو استمرار التأجيل. / Authorize the exact version and channels or continue to hold distribution. | يحسم النشر العام. / Governs public distribution. [Gate decision form](../RELEASE_GATES.md) |

نتائج التنفيذ والتحقق الهندسي في المصفوفة. قبول المنهج والمحتوى الشرعي واللغة والحقوق وملاءمة الأطفال والإتاحة والأجهزة قيد المراجعة. إعداد الإصدار المرشح والإنتاج والتوزيع مرهون ببواباته.

Code and engineering evidence are in the requirements matrix. Curriculum, scholarly, linguistic, rights, child suitability, accessibility and device acceptance are pending. Candidate packaging, production and distribution are gated.


## بنك الأسئلة وجلسات المراجعة | Question bank and review sessions

تتضمن الحزمة أرشيفًا مستقلًا لكل وحدة مع الخطوات الثابتة وأهداف المراجعة وبصمات المصادر. أثبتت الجلسة الداخلية باستخدام البيانات الاصطناعية حفظ المسودة والمراجعة بعد انقطاع العملية. قبول بنك الأسئلة يتطلب قرارات منفصلة على نص كل سؤال وإجابته وتغذيته الراجعة وحقوقه وإصداره.

Each unit archive contains its stable steps, proposed objectives and source digests. The synthetic internal session exercises drafts and review after process loss. Approval of the bank requires independent decisions for each question, answer, feedback, rights and content version.
