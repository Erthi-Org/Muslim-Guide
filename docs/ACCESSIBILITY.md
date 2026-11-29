# Accessibility acceptance | قبول الإتاحة

Use Compose headings, accessible control names, selected/toggle state and minimum touch targets. Exercise dashboard, library, sources, search, lesson navigation, progress, favorites and settings using TalkBack on physical phones and tablets. Include blind and low-vision Arabic and English users, Urdu RTL, portrait and landscape, 200% system font, light, dark and high contrast, plus keyboard navigation where available.

Record device, API, locale, font, theme, commit, actual focus/announcement and result. Check that activity completion and goals are distinguishable, lesson steps announce progress, and Quran references, reading order and source attribution can be reached. Current emulator tests provide Compose semantics and rendering evidence. Physical and human acceptance is pending.

The API 35 CI runner also sets the Android system font to 200% and checks lesson entry, sources and verse search at a compact 320×640 viewport in English/light and Arabic/dark. It restores the font and display settings after the test. Screenshots carry the tested Git revision and Android API in their artifact.

At enlarged font settings, the main destination bar uses a full-width navigation button. Its scrollable menu gives each destination its own row. The earlier 200% capture showed the five simultaneous labels wrapping mid-word on a narrow screen.

Use the [accessibility and child acceptance cases](review/acceptance-track.md) to record the focus order, spoken labels and completion feedback for a tested version.


The synthetic audio fixture retains visible text when playback is unavailable. The keyboard case focuses and activates playback, checks the pause action, stop, speed and repeat state. This is an engineering test host. Public media scope and human confirmation stay in the release gates.

يُبقي اختبار الصوت الاصطناعي البديل النصي ظاهرًا عند تعذر التشغيل، ويختبر التركيز والتشغيل بلوحة المفاتيح ثم الإيقاف والسرعة والتكرار. يظل اعتماد تشغيل الوسائط وتجربة الإتاحة البشرية ضمن بوابات الإصدار.

The keyboard assessment case sends Tab and Enter through the actual lesson screens. It checks the prerequisite message, disabled submission, feedback live region, a heading for the correct response, retry and resumed work. The connected test uses a private synthetic catalog. Record the spoken focus order, Switch Access scanning order and gesture results separately on a physical device.

يستخدم اختبار التقييم مفاتيح Tab وEnter عبر شاشات الدروس الفعلية للتحقق من رسالة المتطلبات السابقة، وتعطيل الإرسال، وإعلان التغذية الراجعة، وعنوان الإجابة الصحيحة، وإعادة المحاولة والاستئناف. يستخدم الاختبار سجلًا اصطناعيًا خاصًا. سجّل ترتيب التركيز المسموع ونتائج Switch Access والإيماءات بصورة مستقلة على أجهزة فعلية.
