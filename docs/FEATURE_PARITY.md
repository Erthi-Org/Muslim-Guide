# Requirements and engineering evidence

The [frozen 1.0 release scope](V1_RELEASE_SCOPE.md) lists release-specific acceptance separately from this 89-requirement matrix. Deferred features retain their original rows and statuses.

Engineering verification is **62/89 (69.7%)**. The denominator is the fixed original scope, including conditional gates until an explicit scope decision is recorded. The rows count engineering verification only. Independent religious, linguistic, rights, physical device and owner approvals are tracked in their corresponding rows.

- Baseline is PR #7 at `c321c278e55a821d52ad56f5771e24fe9abfa9b6`, with successful build, API 26 and API 35 jobs. Every baseline claim refers to that tested revision. [Baseline CI](https://github.com/Erthi-Org/Muslim-Guide/actions/runs/44837417520)
- Integration branch is `work/release-readiness`, based on the PR #7 head plus reusable tooling from PR #6. The APK check commit is `5e254d2cffd67ac9541ba67a2480dab687b60b06`. Its local source checks and 12 APK checker regression tests passed. See [integration PR](https://github.com/Erthi-Org/Muslim-Guide/pull/8) and [development log](DEVELOPMENT_LOG.md).
- Integration revision `9e90e6e2638109838a2c9faf8794628961e74f8b` passed the Debug build, lint, unit tests, APK packaging checks and both emulator jobs. [Integration evidence](https://github.com/Erthi-Org/Muslim-Guide/actions/runs/46208769230)
- PR head `3e4839950da17a7202839b0efe8b4ba6df803771` passed the Debug build, both emulator jobs and the 200% font case. The captures name the checked-out merge revision `bf0df17ea745cbb0b664fef4ec4da25593e68dd3`. [Integration CI and artifacts](https://github.com/Erthi-Org/Muslim-Guide/actions/runs/46209725162)
- PR head `d6d0d4c72ddadb9f0dd40f884537a22efb2f355b` passed the build, API 26/35 and review packet jobs. [CI](https://github.com/Erthi-Org/Muslim-Guide/actions/runs/46210277672) · [Review packet](https://github.com/Erthi-Org/Muslim-Guide/actions/runs/46210277672/artifacts/15289057539)
- The continuation build at `58e296149d5df2e6a2fcd496d36fafc32d6e8425` verified the fixed matrix structure, Debug runtime digests, and APK packaging. [Build and CI](https://github.com/Erthi-Org/Muslim-Guide/actions/runs/46230251173/job/141244242092)
- PR head `58e296149d5df2e6a2fcd496d36fafc32d6e8425` passed the build, API 26 and 35 suites, compact 200% capture, and reviewer archive. The emulator reports record the checkout SHA `e9b95a6ea7c0546a817f5ba83871b209de781f00`. [Continuation CI and artifacts](https://github.com/Erthi-Org/Muslim-Guide/actions/runs/46230251173)
- Human review is pending for all religious curriculum and accessibility acceptance, regardless of engineering status. Open technical work and its missing verification are listed in the matrix.

- Resumption audit at `dff570b967273fe24f972aee022d4488364b8f4f` confirmed the open draft PR, fixed IDs MG-001–MG-089 and the baseline counts of 45 Verified, 3 Implemented, 22 Partial, 6 Missing and 13 Blocked. The reference run passed build, both emulator APIs and reviewer packaging. [Reference CI](https://github.com/Erthi-Org/Muslim-Guide/actions/runs/46230786124)

- PR head `99fc632e4c538e728b7950b51bc7d29b507cf4f9` passed the build, API 26 and 35 connected/upgrade checks and reviewer packaging. The emulator checkout was `b6d594c87aa1f7869a6f8c7fbb93a1bb84c0e20a`. [CI and artifacts](https://github.com/Erthi-Org/Muslim-Guide/actions/runs/46235101181)

## Original 11 modules

| Stable ID | Arabic interface title | English interface title |
| --- | --- | --- |
| `child` | المسلم الصغير | Muslim Child |
| `prayer` | علّمني الصلاة | Learn Prayer |
| `hisn` | حصن المسلم | Hisn Al-Muslim |
| `prophets` | قصص الأنبياء | Prophets’ Stories |
| `manners` | الآداب والأخلاق | Manners and Ethics |
| `creed` | العقيدة المبسطة | Simplified Creed |
| `seerah` | السيرة النبوية | Seerah |
| `supplications` | الأدعية المأثورة | Supplications |
| `zakat` | الزكاة والصدقة | Zakat and Charity |
| `fasting` | الصيام ورمضان | Fasting and Ramadan |
| `hajj` | الحج والعمرة | Hajj and Umrah |

## Repository and governance

| ID | Stage | Requirement | Status | Implementation | Verification or remaining work | Revision / human gate |
| --- | --- | --- | --- | --- | --- | --- |
| MG-001 | P0 | Audit repository, branches, manifests, source, dependencies and tests | Verified | DEVELOPMENT_LOG; ARCHITECTURE | Resumption audit records branch, manifest, content, dependency and test evidence | 99fc632 / run 46235101181 and resumption audit |
| MG-002 | P0 | Freeze requirement scope and publish development evidence | Verified | FEATURE_PARITY; DEVELOPMENT_LOG | Fixed identifiers, status enum, and displayed total are enforced by the source CI check | 58e2961 / run 46230251173 build |
| MG-003 | P1 | Integrate foundation, PR #7 and reusable later APK tooling | Verified | Git tree; PR #8 | Integrated base and initial lesson work exercised by the complete Android run | a461ffb / run 46210714712 |
| MG-004 | P1 | Keep cloud AI workflows outside application integration | Verified | Git tree | Git tree inspection found only the Android workflow in the application branch | a461ffb / git tree audit |
| MG-005 | P2 | Kotlin, Material 3, Compose, ViewModels and offline startup | Verified | MainActivity; HomeScreen | Build and connected suites | Baseline / see below |
| MG-006 | P2 | Separate UI, content repository, domain and local persistence | Verified | GuideModel; GuideContentRepository; LearningProgressStore | Architecture audit traces UI entry, asset loading, grading and snapshot persistence; Android test suites exercise each boundary | 99fc632 / run 46235101181 |
| MG-007 | P2 | Versioned, validated content schema independent of UI | Verified | GuideContentRepository; lesson-paths.json | Schema 1, stable IDs and coverage passed in CI | 9e90e6e / run 46208769230 |

## Original curriculum

| ID | Stage | Requirement | Status | Implementation | Verification or remaining work | Revision / human gate |
| --- | --- | --- | --- | --- | --- | --- |
| MG-008 | P3 | Preserve 11 modules with unit introductions and objectives | Partial | HomeScreen; resources | Original unit titles and content counts; bilingual introductions and objectives are in the reviewer draft. Tailored public introductions need curriculum approval | Integration PR #8 |
| MG-009 | P3 | Cover the units with sequential, sourced lessons | Partial | HomeScreen; content registry | The stable paths cover 11 units and 35 steps; the reviewer map records the remaining topic/source gaps for sequential lessons | Baseline / see below |
| MG-010 | P3 | Provide 22 initial bilingual activity prompts | Verified | learning-activities.json | Source checks and activity navigation | Baseline / see below |
| MG-011 | P3 | Provide unit reviews and per-unit lesson completion | Verified | HomeScreen; LessonPathTest | Reviews reopen existing steps without moving the resume cursor. Completion reuses existing saved state. Connected review and completion tests passed on both APIs | 99fc632 / run 46235101181 |
| MG-012 | P4 | Track stable lesson ID, module, title, description, level and age | Verified | lesson_metadata.py; lesson paths | All 35 steps carry stable module and lesson IDs, bilingual titles and descriptions, and explicit draft level and age metadata | Source gate and reviewer packet |
| MG-013 | P4 | Track lesson objectives, sources, language, version, license and updates | Verified | lesson_metadata.py; CONTENT_REGISTRY | Every existing step has objectives, exact source digest, language, version, license and recorded update date. Educational approval remains in MG-080 | Source gate and reviewer packet |
| MG-014 | P4 | Record scholarly and linguistic states and transitions | Verified | editorial_review.py; item.schema.json | Synthetic fixtures exercise allowed transitions, version changes and independent scholarly and linguistic decisions bound to exact bytes | Python editorial regression tests |
| MG-015 | P4 | Gate production packaging pending content approval | Verified | app/build.gradle.kts | Release variants disabled in AGP; the verified branch produced Debug test artifacts only | a461ffb / run 46210714712 |
| MG-016 | P5 | Verify all 16 Quran references and underlying text against Tanzil | Verified | Quran asset; CONTENT_REVIEW | Exact upstream matches | Local source verification |
| MG-017 | P5 | Preserve registered Quran asset hash in source and packaged test APK check | Verified | CONTENT_REGISTRY; check_apk.py | Source verifier and 12 checker tests | 5e254d2 / local or PR |
| MG-018 | P5 | Check exact visual Quran display, direction, attribution and references | Verified | HomeScreen; GuideNavigationTest | All 16 registered records render exact text and separate paragraph/reference direction. API 26 exercised source attribution and exact clipboard bytes; MG-019 covers independent human display and scholarly review | Connected source and clipboard cases |
| MG-019 | P5 | Obtain human Quran display and context review | Blocked | CONTENT_REVIEW | Physical/rendering and scholarly acceptance pending | Human or owner |
| MG-020 | P6 | Establish approved scope for hadith, remembrance and supplication material | Blocked | CONTENT_POLICY; CONTENT_REVIEW | Rights and scholarly intake pending | Human or owner |
| MG-021 | P6 | Support sourced Hadith attribution, grading, numbering and translation metadata when approved | Verified | editorial_review.py; item.schema.json | Isolated records validate attribution, numbering, edition, grading and optional translation source. MG-020 still gates actual content intake | Python editorial regression tests |

## Education and discovery

| ID | Stage | Requirement | Status | Implementation | Verification or remaining work | Revision / human gate |
| --- | --- | --- | --- | --- | --- | --- |
| MG-022 | P7 | Render variable-length, data-driven lesson steps | Verified | GuideContentRepository; lesson-paths.json; HomeScreen | Connected tests covered the three-step prayer and five-step supplications paths | 58e2961 / run 46230251173 |
| MG-023 | P7 | Navigate previous/next and resume a step after restart | Verified | HomeScreen; GuideModel | Prior/next and cursor resume passed on both APIs | 9e90e6e / run 46208769230 |
| MG-024 | P7 | Render text, verses and activities inside paths | Verified | HomeScreen | Connected lesson paths rendered text, referenced verses, and both reading and practice actions | 58e2961 / run 46230251173 |
| MG-025 | P7 | Include licensed lesson media, assessments and review steps where approved | Partial | AssessmentCard; LearningProgress; lesson UI | The lesson surface exercises all four synthetic assessment formats, answer review and attempt restoration. Approved assessments and licensed lesson media still await intake | MG-046, MG-080 |
| MG-026 | P8 | Define learning paths, prerequisites and objectives | Partial | GuideContentRepository; HomeScreen | All 35 packaged steps have a sequence, completion and stable resume positions. Runtime assessment prerequisites and a cycle-free, bilingual review map cover the 11 units. Approval is pending for the proposed unit-specific objectives and prerequisites | Integration PR #8 |
| MG-027 | P8 | Distinguish lesson opened, reading, activities, quizzes and goals | Verified | GuideModel; LearningProgress | Separate persisted activity, reading and goal state, plus assessed pass semantics | 3e48399 / run 46209725162 |
| MG-028 | P8 | Implement multiple choice and true/false | Verified | AssessmentQuestion; AssessmentCard | Synthetic choice/true-false grading plus Compose retry case | 3e48399 / run 46209725162 |
| MG-029 | P8 | Implement matching and ordering | Verified | AssessmentQuestion; AssessmentCard | Matching and ordering Compose tests covered correct, reversed, incomplete and repeated choices | 58e2961 / run 46230251173 |
| MG-030 | P8 | Implement reviewed quiz feedback, retry and review sessions | Partial | AssessmentCard; LearningProgress; CONTENT_POLICY | Internal multi-question review exercises all four formats, edits, feedback, retry, bounded history and single completion after process loss. Approved question bank and feedback, public integration and human acceptance remain pending | Integration PR #8 |
| MG-031 | P8 | Track personal goals and activity completion independently | Verified | GuideModel; HomeScreen | Navigation and restart suites | Baseline / see below |
| MG-032 | P9 | Use accessible, short activities and local child-friendly learning | Partial | HomeScreen; privacy | Existing local activity UI; curriculum draft includes age proposals and short reviews | Baseline / see below |
| MG-033 | P9 | Adopt age levels and optional local family profiles when approved | Partial | LocalLearnerProfiles | Private profiles use generated IDs, categorical levels, independent progress, bounded export and restore, and deletion. User-facing adoption awaits scope and suitability review | MG-034 and owner |
| MG-034 | P9 | Validate child suitability and shared-device behavior with people | Blocked | PRIVACY; ACCESSIBILITY | Human child/family review pending | Human or owner |
| MG-035 | P10 | Decide separately on new-Muslim pathway | Blocked | PROJECT_CHARTER | Optional pathway design and review intake documented; scope decision pending | Human or owner |
| MG-036 | P11 | Search module titles and activity titles/bodies offline | Verified | ModuleSearch; HomeScreen | ModuleSearchTest; GuideNavigationTest | Baseline / see below |
| MG-037 | P11 | Search lesson content and references with normalization confined to index | Verified | ModuleSearch; HomeScreen | Arabic verse forms and localized references verified. Added normalization regression cases for mixed scripts, digits, and supplementary marks | 9e90e6e / run 46208769230 |
| MG-038 | P11 | Provide search filters and categories | Verified | HomeScreen | Verse filter Compose semantics exercised on both APIs | 9e90e6e / run 46208769230 |
| MG-039 | P11 | Navigate from search results and maintain an offline source library | Verified | HomeScreen; VisualEvidenceTest | Direct verse result and source page inspected, including English and Arabic at 200% | 3e48399 / run 46209725162 |
| MG-040 | P11 | Maintain offline module favorites | Verified | HomeScreen; GuideModel | Navigation and process restart suites | Baseline / see below |
| MG-041 | P11 | Maintain separate bookmarks and last reading location | Verified | GuideModel; HomeScreen | Opened and removed a bookmark after Activity recreation; cursor and bookmark passed process restart and upgrade | 58e2961 / run 46230251173 |

## Local state and media

| ID | Stage | Requirement | Status | Implementation | Verification or remaining work | Revision / human gate |
| --- | --- | --- | --- | --- | --- | --- |
| MG-042 | P12 | Define pack ID, version, languages, coverage and compatibility | Verified | ContentPackVerifier; approved-content-packs.json | Schema and compatibility verified with synthetic fixture | 3e48399 / run 46209725162 |
| MG-043 | P12 | Validate file list, digests, licensing and trustworthy approval | Verified | ContentPackVerifier; CONTENT_PACKS | Pack pin and declared digest checked and invalid fixtures rejected | 3e48399 / run 46209725162 |
| MG-044 | P12 | Use document picker to install, update, remove and recover a content pack | Verified | ContentPacksScreen; ContentPackStore | Android document-result install/update/remove and rollback passed with local fixtures; external provider acceptance listed in HUMAN_ACCEPTANCE | 58e2961 / run 46230251173 |
| MG-045 | P13 | Render licensed inline images and illustrate modules | Partial | HomeScreen; NOTICE | Dashboard art present; lesson media and rights review pending | Baseline / see below |
| MG-046 | P13 | Confirm media rights and audio scope | Blocked | NOTICE; CONTENT_REVIEW | Rights and editorial review pending | Human or owner |
| MG-047 | P13 | Support accessible playback, pause, speed, repeat and audio focus if adopted | Partial | LocalAudioPlayer | Local engine and keyboard-accessible controls exercised with synthetic media and a text alternative. Public adoption and physical acceptance await approved media scope | MG-046 |
| MG-048 | P14 | Persist favorites, goals and activity completion through restart | Verified | GuideModel; ProcessRestartTest | Existing favorites, goals and activity state survived baseline CI | Baseline / see below |
| MG-049 | P14 | Persist lesson progress, quizzes, bookmarks, settings and read location | Verified | GuideModel; LearningProgressStore | Snapshot, cursor, reading, bookmark, synthetic quiz pass and retained appearance/locale behavior exercised | 58e2961 / run 46230251173 |
| MG-050 | P14 | Import/export local versioned learning progress and optional backup | Verified | LearningDataScreen; LearningProgress | Android document-result export/restore, confirmation, cancellation, corrupted input and file-size limits passed | 58e2961 / run 46230251173 |
| MG-051 | P14 | Migrate and validate progress, survive write failure and confirm deletion | Verified | LearningProgressStore; LearningDataScreen | Real upgrade, failed-write and staged-process-stop cases passed; confirmed clearing exercised | 58e2961 / run 46230251173 |
| MG-052 | P14 | Test rotation, locale, process death and app upgrades | Verified | Android test suites | Connected locale and rotation, staged process stop, and signed in-place version 1 to 2 Debug upgrade passed on both APIs | 58e2961 / run 46230251173 |

## Accessibility, language and interface

| ID | Stage | Requirement | Status | Implementation | Verification or remaining work | Revision / human gate |
| --- | --- | --- | --- | --- | --- | --- |
| MG-053 | P15 | Expose semantics, labels, focus order and status announcements | Partial | HomeScreen; MainActivity | Keyboard focus and result live region cover the synthetic lesson and assessment. The answer-review heading is absent before submission. Human focus order and spoken announcements remain pending | Draft PR #8 / acceptance worksheet |
| MG-054 | P15 | Ensure accessible navigation, search and assessment controls | Partial | HomeScreen; ACCESSIBILITY | Tab and Enter exercise the Library, lessons and all four assessment formats. D-pad evidence covers answer selection in the test host. Physical TalkBack and Switch Access acceptance remains pending | Draft PR #8 / acceptance worksheet |
| MG-055 | P15 | Provide high contrast, target sizes and 200% text | Partial | MainActivity; HomeScreen | Relative-luminance assertions cover text and control roles. Compact normal/enlarged and landscape cases assert 48 dp navigation controls. Low-vision review on physical devices remains pending | Draft PR #8 / acceptance worksheet |
| MG-056 | P15 | Exercise RTL/LTR, portrait/landscape, keyboard and media alternatives | Verified | Resources; visual and keyboard suites | Arabic/English and Urdu RTL/LTR, rotation and 200% rendering evidence plus a keyboard activation of the synthetic audio panel and always-available text alternative. Physical Switch Access and TalkBack remain separate | Connected and visual evidence |
| MG-057 | P15 | Conduct TalkBack acceptance on real devices with blind and low-vision users | Blocked | ACCESSIBILITY | Human sessions pending | Human or owner |
| MG-058 | P16 | Maintain eight nonempty matching resource sets with compatible format arguments | Verified | values resources; verify_foundation.py | Static locale audit | Baseline / see below |
| MG-059 | P16 | Verify plurals, dates, language switching and truncation | Verified | Locale resources; Sources; FoundationUiTest; VisualEvidenceTest | Eight language switches and native plural categories, locale-formatted source date, compact English/light and Arabic/dark date layout at 200% with no visual overflow. Linguistic acceptance remains MG-061 | Source and connected locale evidence |
| MG-060 | P16 | Distinguish available content languages and clearly label fallbacks | Verified | HomeScreen; AssessmentCard; ContentPacksScreen | English fallback identified on activity results and in reading flows. French connected case distinguishes English activity text from Arabic Quran. Assessment and pack cases exercise their language indicators | Connected language and synthetic fixture cases |
| MG-061 | P16 | Obtain human native-speaker review | Blocked | ACCESSIBILITY; RELEASE_CHECKLIST | Eight locale reviews pending | Human or owner |
| MG-062 | P17 | Provide dashboard, library, detail, search, favorites, goals, progress and settings | Verified | HomeScreen; MainActivity | Connected UI suites | Baseline / see below |
| MG-063 | P17 | Provide assessments, privacy, sources/licensing, help, about and contact screens | Verified | AssessmentCard; GuideInformationScreen; HomeScreen | GuideNavigationTest checks the offline routes and Erthi address; AssessmentCardTest exercises all formats with synthetic data. Passed on API 26 and 35 | 99fc632 / run 46235101181 |
| MG-064 | P17 | Support theme, high contrast, responsive/tablet layouts and state messages | Verified | MainActivity; HomeScreen; ContentPacksScreen | Light/dark and high-contrast rendering plus live import error, success and empty states. Compact and tablet layouts exercised by the API 35 visual suite | Connected theme/state cases and API 35 visual evidence |

## Security, stability and verification

| ID | Stage | Requirement | Status | Implementation | Verification or remaining work | Revision / human gate |
| --- | --- | --- | --- | --- | --- | --- |
| MG-065 | P18 | Use no sensitive permissions, accounts, analytics or cloud backup | Verified | Manifest; PRIVACY; FoundationUiTest | APK and Android permission checks | Baseline / see below |
| MG-066 | P18 | Audit exported components, private data, logging and dependency security | Verified | Manifest; SECURITY; DEPENDENCIES | Installed manifest and component audit, no direct application logging, private snapshot ownership and permission test, strict dependency verification and scoped OSV scan. Shared-device/provider acceptance remains MG-067 | Connected security case and build verification |
| MG-067 | P18 | Validate import, deletion and shared-device privacy controls | Partial | Local persistence and import | A non-exported instrumentation ContentProvider exercises revoked URI grants, interrupted pipe reads, malformed and oversized data, duplicate entries and confirmed restore. A partial-write ENOSPC fixture exercises atomic rollback and retry; cross-process CreateDocument export verifies written data and grant revocation. System-picker, shared-device and representative-provider acceptance remains pending | Draft PR #8 / acceptance worksheet |
| MG-068 | P19 | Keep minimum API 26 and targeted API 35 coverage | Verified | Gradle; Android workflow | Build and both emulator jobs | Baseline / see below |
| MG-069 | P19 | Measure startup, modules, search, resource use and APK size reproducibly | Verified | measure_emulator_startup.sh; Android workflow | Recorded cold starts, module/index loads, repeatable lookup samples, PSS and exact APK bytes on both emulators. The updated search harness also reports median and P95 | 58e2961 / run 46230251173 |
| MG-070 | P19 | Measure long sessions, low-end devices, ANR and memory on real devices | Blocked | Performance evidence | Physical devices pending | Human or owner |
| MG-071 | P20 | Run JVM, lint, instrumentation and process restart checks on baseline | Verified | Android workflow | Build and both emulator jobs | Baseline / see below |
| MG-072 | P20 | Cover semantics, Quran integrity, activity persistence, search and locale regression | Verified | Android and Python suites | Compose semantics, Quran asset and packaged hashes, state persistence, search, locales and restart exercised together | 58e2961 / run 46230251173 |
| MG-073 | P20 | Add engine, import, packs, upgrades, storage failure and performance tests | Verified | Test suites; TEST_PLAN | Engine, document, pack, in-place upgrade, write failure, restart and performance suites passed on both APIs | 58e2961 / run 46230251173 |
| MG-074 | P20 | Cover compact/tablet, orientation, 200% font and representative languages | Verified | Android suites | API 35 compact Arabic/English at 200% and 800×1280 tablet-sized entry to all 11 units passed. Connected rotation passed on both APIs | 5383fc3 / run 46235682529 |

## Rights, review and release

| ID | Stage | Requirement | Status | Implementation | Verification or remaining work | Revision / human gate |
| --- | --- | --- | --- | --- | --- | --- |
| MG-075 | P21 | Maintain notices, source provenance and dependency inventory | Verified | THIRD_PARTY_NOTICES; DEPENDENCIES; Gradle verification | Publisher-checked pins for 873 build/test metadata and artifact files, all 79 Debug runtime notices and exact provenance, strict Gradle verification. Rights acceptance remains MG-078 | Strict Gradle build, tests and lint |
| MG-076 | P21 | Pin trusted dependency digests and generate SBOM | Verified | app/build.gradle.kts; Android workflow | Official-publisher digests match 79 distinct runtime artifacts and resolved CycloneDX | 58e2961 / run 46230251173 build |
| MG-077 | P21 | Generate Debug APK SHA-256 and verify debug signature | Verified | Android workflow | Build job passed | Baseline / see below |
| MG-078 | P21 | Verify redistribution rights for artwork, fonts, translations and media | Blocked | NOTICE; CONTENT_REVIEW | Rights acceptance pending | Human or owner |
| MG-079 | P22 | Assemble review package with texts, source records, hashes, IDs and captures | Verified | CONTENT_REVIEW; prepare_content_review.py | Revision-matched source, hash, review worksheet and emulator capture archive produced | 58e2961 / run 46230251173 |
| MG-080 | P22 | Obtain scholarly and editorial decisions across all educational material | Blocked | CONTENT_REVIEW | Human review pending | Human or owner |
| MG-081 | P23 | Maintain developer, build, contributing, privacy and source documentation | Verified | README; DEVELOPER_GUIDE; CONTRIBUTING; PRIVACY; CONTENT_REVIEW | Executed the documented JDK/Gradle/SDK build, lint, JVM and inventory commands and checked the documentation links | 5e0a5a7 / run 46236846801 build and local checks |
| MG-082 | P23 | Complete Arabic/English user, family, teacher, TalkBack and data guides | Partial | USER_GUIDE; ACCESSIBILITY; HUMAN_ACCEPTANCE | Arabic and English guidance covers learner, family, teacher, sources, privacy, Switch Access, keyboard, bookmarks, review and recovery. Links resolve and human walkthrough remains pending | Draft PR #8 / acceptance worksheet |
| MG-083 | P24 | Capture real API 26/35 screenshots linked to tested revisions | Verified | Android workflow; VisualEvidenceTest | Revision markers, API 26/35 captures and English/Arabic 200% captures | 3e48399 / run 46209725162 |
| MG-084 | P25 | Commit, push, maintain draft PR and inspect CI | Verified | DEVELOPMENT_LOG; PR #8 | Remote ref, draft and the full CI run verified | 3e48399 / run 46209725162 |
| MG-085 | P26 | Use targeted tests and debug builds, preserve paid-service restriction | Verified | Android workflow; AGENTS | Targeted Debug tests, public standard CI and Android-only workflow tree inspected | 58e2961 / run 46230251173 |
| MG-086 | P27 | Document evidence and release acceptance status | Verified | RELEASE_CHECKLIST; FEATURE_PARITY | Release checklist and revision-matched reviewer archive record independent acceptance gates | 58e2961 / run 46230251173 |
| MG-087 | P27 | Obtain human/device/signing approvals and validate upgrade before candidate | Blocked | RELEASE_CHECKLIST | External acceptance pending | Human or owner |
| MG-088 | P27 | Build release APK/AAB, notes, checksums, SBOM and acceptance reports | Blocked | Release tooling | Production packaging gate active | Human or owner |
| MG-089 | P27 | Obtain explicit distribution authorization | Blocked | RELEASE_CHECKLIST | Owner approval pending | Human or owner |

## Proposed expansions

Track additional modules, a dedicated new-Muslim course, family profiles, and new media in proposals. Their discovery and approval gates are tracked above. Adding an approved implementation scope requires a recorded scope decision.
