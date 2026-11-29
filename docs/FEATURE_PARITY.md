# Requirements and engineering evidence

Engineering verification is **27/89 (30.3%)**. The denominator is the fixed original scope, including conditional gates until an explicit scope decision is recorded. The rows count engineering verification only. Independent religious, linguistic, rights, physical device and owner approvals are tracked in their corresponding rows.

- Baseline is PR #7 at `c321c278e55a821d52ad56f5771e24fe9abfa9b6`, with successful build, API 26 and API 35 jobs. Every baseline claim refers to that tested revision. [Baseline CI](https://github.com/Erthi-Org/Muslim-Guide/actions/runs/44837417520)
- Integration branch is `work/release-readiness`, based on the PR #7 head plus reusable tooling from PR #6. The APK check commit is `5e254d2cffd67ac9541ba67a2480dab687b60b06`. Its local source checks and 12 APK checker regression tests passed. See [integration PR](https://github.com/Erthi-Org/Muslim-Guide/pull/8) and [development log](DEVELOPMENT_LOG.md).
- Integration revision `9e90e6e2638109838a2c9faf8794628961e74f8b` passed the Debug build, lint, unit tests, APK packaging checks and both emulator jobs. [Integration evidence](https://github.com/Erthi-Org/Muslim-Guide/actions/runs/46208769230)
- PR head `3e4839950da17a7202839b0efe8b4ba6df803771` passed the Debug build, both emulator jobs and the 200% font case. The captures name the checked-out merge revision `bf0df17ea745cbb0b664fef4ec4da25593e68dd3`. [Integration CI and artifacts](https://github.com/Erthi-Org/Muslim-Guide/actions/runs/46209725162)
- PR head `d6d0d4c72ddadb9f0dd40f884537a22efb2f355b` passed the build, API 26/35 and review packet jobs. [CI](https://github.com/Erthi-Org/Muslim-Guide/actions/runs/46210277672) · [Review packet](https://github.com/Erthi-Org/Muslim-Guide/actions/runs/46210277672/artifacts/15289057539)
- Human review is pending for all religious curriculum and accessibility acceptance, regardless of engineering status. Open technical work and its missing verification are listed in the matrix.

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
| MG-001 | P0 | Audit repository, branches, manifests, source, dependencies and tests | Implemented | DEVELOPMENT_LOG; ARCHITECTURE | Git inspection | Integration audit |
| MG-002 | P0 | Freeze requirement scope and publish development evidence | Implemented | FEATURE_PARITY; DEVELOPMENT_LOG | Document review | Integration audit |
| MG-003 | P1 | Integrate foundation, PR #7 and reusable later APK tooling | Implemented | Git tree; PR #8 | Integration present; build and emulator suites passed | a461ffb / run 46210714712 |
| MG-004 | P1 | Keep cloud AI workflows outside application integration | Implemented | Git tree | Branch comparison | 5e254d2 / local or PR |
| MG-005 | P2 | Kotlin, Material 3, Compose, ViewModels and offline startup | Verified | MainActivity; HomeScreen | Build and connected suites | Baseline / see below |
| MG-006 | P2 | Separate UI, content repository, domain and local persistence | Implemented | GuideModel; GuideContentRepository; LearningProgressStore | Module registry and search index extracted; content, state and UI remain independently testable | Integration PR #8 |
| MG-007 | P2 | Versioned, validated content schema independent of UI | Verified | GuideContentRepository; lesson-paths.json | Schema 1, stable IDs and coverage passed in CI | 9e90e6e / run 46208769230 |

## Original curriculum

| ID | Stage | Requirement | Status | Implementation | Verification or remaining work | Revision / human gate |
| --- | --- | --- | --- | --- | --- | --- |
| MG-008 | P3 | Preserve 11 modules with unit introductions and objectives | Partial | HomeScreen; resources | Original module titles and sourced-content counts; tailored educational descriptions pending | Integration PR #8 |
| MG-009 | P3 | Cover the units with sequential, sourced lessons | Partial | HomeScreen; content registry | LessonPathTest exercises prayer path | Baseline / see below |
| MG-010 | P3 | Provide 22 initial bilingual activity prompts | Verified | learning-activities.json | Source checks and activity navigation | Baseline / see below |
| MG-011 | P3 | Provide unit reviews and per-unit lesson completion | Missing | HomeScreen | Pending domain and UI tests | — |
| MG-012 | P4 | Track stable lesson ID, module, title, description, level and age | Partial | HomeScreen; learning assets | Pending schema coverage | Baseline / see below |
| MG-013 | P4 | Track lesson objectives, sources, language, version, license and updates | Partial | CONTENT_REGISTRY; learning assets | Registry validation for excerpt | Baseline / see below |
| MG-014 | P4 | Record scholarly and linguistic states and transitions | Partial | CONTENT_POLICY; CONTENT_REGISTRY | Registry checks support limited states | Integration audit |
| MG-015 | P4 | Gate production packaging pending content approval | Verified | app/build.gradle.kts | Release task dependency source inspection | Local source verification |
| MG-016 | P5 | Verify all 16 Quran references and underlying text against Tanzil | Verified | Quran asset; CONTENT_REVIEW | Exact upstream matches | Local source verification |
| MG-017 | P5 | Preserve registered Quran asset hash in source and packaged test APK check | Verified | CONTENT_REGISTRY; check_apk.py | Source verifier and 12 checker tests | 5e254d2 / local or PR |
| MG-018 | P5 | Check exact visual Quran display, direction, attribution and references | Partial | HomeScreen; CONTENT_REVIEW | Emulator prayer test verifies attribution/reference | Baseline / see below |
| MG-019 | P5 | Obtain human Quran display and context review | Blocked | CONTENT_REVIEW | Physical/rendering and scholarly acceptance pending | Human or owner |
| MG-020 | P6 | Establish approved scope for hadith, remembrance and supplication material | Blocked | CONTENT_POLICY; CONTENT_REVIEW | Rights and scholarly intake pending | Human or owner |
| MG-021 | P6 | Support sourced Hadith attribution, grading, numbering and translation metadata when approved | Missing | Content schema | Pending scope and schema | — |

## Education and discovery

| ID | Stage | Requirement | Status | Implementation | Verification or remaining work | Revision / human gate |
| --- | --- | --- | --- | --- | --- | --- |
| MG-022 | P7 | Render variable-length, data-driven lesson steps | Implemented | GuideContentRepository; lesson-paths.json; HomeScreen | Added a five-step path case alongside the three-step prayer case; continuation CI pending | Integration PR #8 |
| MG-023 | P7 | Navigate previous/next and resume a step after restart | Verified | HomeScreen; GuideModel | Prior/next and cursor resume passed on both APIs | 9e90e6e / run 46208769230 |
| MG-024 | P7 | Render text, verses and activities inside paths | Partial | HomeScreen | LessonPathTest | Baseline / see below |
| MG-025 | P7 | Include licensed lesson media, assessments and review steps where approved | Missing | Content schema; lesson UI | Pending content and tests | — |
| MG-026 | P8 | Define learning paths, prerequisites and objectives | Partial | GuideContentRepository; HomeScreen | Paths and prerequisites implemented; full per-unit objectives and pedagogy pending | Integration PR #8 |
| MG-027 | P8 | Distinguish lesson opened, reading, activities, quizzes and goals | Verified | GuideModel; LearningProgress | Separate persisted activity, reading and goal state, plus assessed pass semantics | 3e48399 / run 46209725162 |
| MG-028 | P8 | Implement multiple choice and true/false | Verified | AssessmentQuestion; AssessmentCard | Synthetic choice/true-false grading plus Compose retry case | 3e48399 / run 46209725162 |
| MG-029 | P8 | Implement matching and ordering | Implemented | AssessmentQuestion; AssessmentCard | Four-format Compose tests include incomplete, wrong, correct and retry paths; continuation CI pending | PR #8 continuation |
| MG-030 | P8 | Implement reviewed quiz feedback, retry and review sessions | Partial | AssessmentCard; CONTENT_POLICY | Feedback and retry implemented; reviewed items and review sessions pending | Integration PR #8 |
| MG-031 | P8 | Track personal goals and activity completion independently | Verified | GuideModel; HomeScreen | Navigation and restart suites | Baseline / see below |
| MG-032 | P9 | Use accessible, short activities and local child-friendly learning | Partial | HomeScreen; privacy | Existing local activity UI | Baseline / see below |
| MG-033 | P9 | Adopt age levels and optional local family profiles when approved | Missing | Content schema; settings | Pending family scope and tests | — |
| MG-034 | P9 | Validate child suitability and shared-device behavior with people | Blocked | PRIVACY; ACCESSIBILITY | Human child/family review pending | Human or owner |
| MG-035 | P10 | Decide separately on new-Muslim pathway | Blocked | PROJECT_CHARTER | Scope and content intake pending | Human or owner |
| MG-036 | P11 | Search module titles and activity titles/bodies offline | Verified | ModuleSearch; HomeScreen | ModuleSearchTest; GuideNavigationTest | Baseline / see below |
| MG-037 | P11 | Search lesson content and references with normalization confined to index | Verified | ModuleSearch; HomeScreen | Arabic verse forms and localized references verified | 9e90e6e / run 46208769230 |
| MG-038 | P11 | Provide search filters and categories | Verified | HomeScreen | Verse filter Compose semantics exercised on both APIs | 9e90e6e / run 46208769230 |
| MG-039 | P11 | Navigate from search results and maintain an offline source library | Verified | HomeScreen; VisualEvidenceTest | Direct verse result and source page inspected, including English and Arabic at 200% | 3e48399 / run 46209725162 |
| MG-040 | P11 | Maintain offline module favorites | Verified | HomeScreen; GuideModel | Navigation and process restart suites | Baseline / see below |
| MG-041 | P11 | Maintain separate bookmarks and last reading location | Implemented | GuideModel; HomeScreen | Bookmark reopening and removal after Activity recreation; continuation CI pending | PR #8 continuation |

## Local state and media

| ID | Stage | Requirement | Status | Implementation | Verification or remaining work | Revision / human gate |
| --- | --- | --- | --- | --- | --- | --- |
| MG-042 | P12 | Define pack ID, version, languages, coverage and compatibility | Verified | ContentPackVerifier; approved-content-packs.json | Schema and compatibility verified with synthetic fixture | 3e48399 / run 46209725162 |
| MG-043 | P12 | Validate file list, digests, licensing and trustworthy approval | Verified | ContentPackVerifier; CONTENT_PACKS | Pack pin and declared digest checked and invalid fixtures rejected | 3e48399 / run 46209725162 |
| MG-044 | P12 | Use document picker to install, update, remove and recover a content pack | Implemented | ContentPacksScreen; ContentPackStore | Document result contract, valid update, error, removal and write rollback cases; continuation CI pending | PR #8 continuation |
| MG-045 | P13 | Render licensed inline images and illustrate modules | Partial | HomeScreen; NOTICE | Dashboard art present; lesson media and rights review pending | Baseline / see below |
| MG-046 | P13 | Confirm media rights and audio scope | Blocked | NOTICE; CONTENT_REVIEW | Rights and editorial review pending | Human or owner |
| MG-047 | P13 | Support accessible playback, pause, speed, repeat and audio focus if adopted | Missing | Media services | Pending scope and device tests | — |
| MG-048 | P14 | Persist favorites, goals and activity completion through restart | Verified | GuideModel; ProcessRestartTest | Existing favorites, goals and activity state survived baseline CI | Baseline / see below |
| MG-049 | P14 | Persist lesson progress, quizzes, bookmarks, settings and read location | Partial | GuideModel; LearningProgressStore | Private snapshot, cursor, reading, bookmarks and fixture quiz persistence; settings kept per device; continuation CI pending | PR #8 continuation |
| MG-050 | P14 | Import/export local versioned learning progress and optional backup | Implemented | LearningDataScreen; LearningProgress | Document result contracts with fixture files, restore confirmation and malformed input; continuation CI pending | PR #8 continuation |
| MG-051 | P14 | Migrate and validate progress, survive write failure and confirm deletion | Partial | LearningProgressStore; LearningDataScreen | Atomic migration, write failure, retry, confirmation and deletion cases; continuation CI pending | PR #8 continuation |
| MG-052 | P14 | Test rotation, locale, process death and app upgrades | Partial | Android test suites | Rotation, locale and restart coverage extended with real Debug APK upgrade; continuation CI pending | PR #8 continuation |

## Accessibility, language and interface

| ID | Stage | Requirement | Status | Implementation | Verification or remaining work | Revision / human gate |
| --- | --- | --- | --- | --- | --- | --- |
| MG-053 | P15 | Expose semantics, labels, focus order and status announcements | Partial | HomeScreen; MainActivity | Added announced empty search state and distinct matching-choice labels; human focus order review pending | Baseline / see below |
| MG-054 | P15 | Ensure accessible navigation, search and assessment controls | Partial | HomeScreen; ACCESSIBILITY | Search, navigation, sources and quiz UI instrumentation; physical TalkBack acceptance tracked separately | Baseline / see below |
| MG-055 | P15 | Provide high contrast, target sizes and 200% text | Partial | MainActivity; HomeScreen | Compact 200% search, lesson and source cases; tabletop and physical evidence pending | a461ffb / run 46210714712 |
| MG-056 | P15 | Exercise RTL/LTR, portrait/landscape, keyboard and media alternatives | Partial | Resources; Android suites | RTL and orientation cases; keyboard/media pending | Baseline / see below |
| MG-057 | P15 | Conduct TalkBack acceptance on real devices with blind and low-vision users | Blocked | ACCESSIBILITY | Human sessions pending | Human or owner |
| MG-058 | P16 | Maintain eight nonempty matching resource sets with compatible format arguments | Verified | values resources; verify_foundation.py | Static locale audit | Baseline / see below |
| MG-059 | P16 | Verify plurals, dates, language switching and truncation | Partial | Resources; FoundationUiTest | Arabic/English/Urdu/German switching | Baseline / see below |
| MG-060 | P16 | Distinguish available content languages and clearly label fallbacks | Partial | HomeScreen; content assets | UI and content coverage differ | Baseline / see below |
| MG-061 | P16 | Obtain human native-speaker review | Blocked | ACCESSIBILITY; RELEASE_CHECKLIST | Eight locale reviews pending | Human or owner |
| MG-062 | P17 | Provide dashboard, library, detail, search, favorites, goals, progress and settings | Verified | HomeScreen; MainActivity | Connected UI suites | Baseline / see below |
| MG-063 | P17 | Provide assessments, privacy, sources/licensing, help, about and contact screens | Implemented | AssessmentCard; GuideInformationScreen; HomeScreen | Assessment, sources/licensing, privacy, help, about and contact surfaces; connected test pending | Integration PR #8 |
| MG-064 | P17 | Support theme, high contrast, responsive/tablet layouts and state messages | Partial | MainActivity; HomeScreen | Theme, contrast and search-empty coverage | Baseline / see below |

## Security, stability and verification

| ID | Stage | Requirement | Status | Implementation | Verification or remaining work | Revision / human gate |
| --- | --- | --- | --- | --- | --- | --- |
| MG-065 | P18 | Use no sensitive permissions, accounts, analytics or cloud backup | Verified | Manifest; PRIVACY; FoundationUiTest | APK and Android permission checks | Baseline / see below |
| MG-066 | P18 | Audit exported components, private data, logging and dependency security | Partial | Manifest; SECURITY; DEPENDENCIES | Manifest inspected; full dependency audit pending | Integration audit |
| MG-067 | P18 | Validate import, deletion and shared-device privacy controls | Partial | Local persistence and import | Import and confirmed deletion regression tests added; physical shared-device review pending | PR #8 continuation |
| MG-068 | P19 | Keep minimum API 26 and targeted API 35 coverage | Verified | Gradle; Android workflow | Build and both emulator jobs | Baseline / see below |
| MG-069 | P19 | Measure startup, modules, search, resource use and APK size reproducibly | Implemented | measure_emulator_startup.sh; Android workflow | Cold starts, index/load lookup timings, PSS and APK size recorded by emulator runner; continuation CI pending | Integration PR #8 |
| MG-070 | P19 | Measure long sessions, low-end devices, ANR and memory on real devices | Blocked | Performance evidence | Physical devices pending | Human or owner |
| MG-071 | P20 | Run JVM, lint, instrumentation and process restart checks on baseline | Verified | Android workflow | Build and both emulator jobs | Baseline / see below |
| MG-072 | P20 | Cover semantics, Quran integrity, activity persistence, search and locale regression | Partial | Android and Python suites | Existing suites cover subsets | 5e254d2 / local or PR |
| MG-073 | P20 | Add engine, import, packs, upgrades, storage failure and performance tests | Implemented | Test suites; TEST_PLAN | Engine, document, pack, interruption, upgrade and resource tests added; continuation CI pending | PR #8 continuation |
| MG-074 | P20 | Cover compact/tablet, orientation, 200% font and representative languages | Partial | Android suites | Baseline RTL/LTR API 35 captures at 200% and connected rotation; broader tablet matrix pending | a461ffb / run 46210714712 |

## Rights, review and release

| ID | Stage | Requirement | Status | Implementation | Verification or remaining work | Revision / human gate |
| --- | --- | --- | --- | --- | --- | --- |
| MG-075 | P21 | Maintain notices, source provenance and dependency inventory | Partial | NOTICE; CONTENT_REGISTRY; app/build.gradle.kts | Component POM declarations and Debug inventory archived; individual redistribution notices pending | Baseline / see below |
| MG-076 | P21 | Pin trusted dependency digests and generate SBOM | Implemented | app/build.gradle.kts; Android workflow | 79 unique Debug runtime SHA-256 pins checked against official publishers; CI gate pending | Integration PR #8 |
| MG-077 | P21 | Generate Debug APK SHA-256 and verify debug signature | Verified | Android workflow | Build job passed | Baseline / see below |
| MG-078 | P21 | Verify redistribution rights for artwork, fonts, translations and media | Blocked | NOTICE; CONTENT_REVIEW | Rights acceptance pending | Human or owner |
| MG-079 | P22 | Assemble review package with texts, source records, hashes, IDs and captures | Verified | CONTENT_REVIEW; prepare_content_review.py | Prior review archive passed; continuation adds a privacy-preserving acceptance worksheet | d6d0d4c / run 46210277672 |
| MG-080 | P22 | Obtain scholarly and editorial decisions across all educational material | Blocked | CONTENT_REVIEW | Human review pending | Human or owner |
| MG-081 | P23 | Maintain developer, build, contributing, privacy and source documentation | Partial | README; CONTRIBUTING; PRIVACY; TEST_PLAN | Build process and source links present | Integration audit |
| MG-082 | P23 | Complete Arabic/English user, family, teacher, TalkBack and data guides | Missing | Documentation | Pending features and human workflow validation | — |
| MG-083 | P24 | Capture real API 26/35 screenshots linked to tested revisions | Verified | Android workflow; VisualEvidenceTest | Revision markers, API 26/35 captures and English/Arabic 200% captures | 3e48399 / run 46209725162 |
| MG-084 | P25 | Commit, push, maintain draft PR and inspect CI | Verified | DEVELOPMENT_LOG; PR #8 | Remote ref, draft and the full CI run verified | 3e48399 / run 46209725162 |
| MG-085 | P26 | Use targeted tests and debug builds, preserve paid-service restriction | Implemented | Android workflow; AGENTS | Workflow and branch inspection | Integration audit |
| MG-086 | P27 | Document evidence and release acceptance status | Partial | RELEASE_CHECKLIST; FEATURE_PARITY | Open gates recorded | Integration audit |
| MG-087 | P27 | Obtain human/device/signing approvals and validate upgrade before candidate | Blocked | RELEASE_CHECKLIST | External acceptance pending | Human or owner |
| MG-088 | P27 | Build release APK/AAB, notes, checksums, SBOM and acceptance reports | Blocked | Release tooling | Production packaging gate active | Human or owner |
| MG-089 | P27 | Obtain explicit distribution authorization | Blocked | RELEASE_CHECKLIST | Owner approval pending | Human or owner |

## Proposed expansions

Track additional modules, a dedicated new-Muslim course, family profiles, and new media in proposals. Their discovery and approval gates are tracked above. Adding an approved implementation scope requires a recorded scope decision.
