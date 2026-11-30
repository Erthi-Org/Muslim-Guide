# Development log

## 1.0 owner acceptance handoff

The [final acceptance worksheet](https://github.com/Erthi-Org/Muslim-Guide/blob/work/release-readiness/docs/review/V1_FINAL_ACCEPTANCE.md) binds the existing internal APK and review archives to the owner decisions, physical-device journey, and release signing sequence. The executable source and the 89-row evidence matrix retain their verified baseline. No human gates changed.

## 1.0 stabilization and scope freeze

The owner froze functional expansion and requested the first-release acceptance package. The [1.0 scope](V1_RELEASE_SCOPE.md) inventories the current workflows, pending content, deferred features, required device evidence, candidate signing and Play checklist. The assessment fixtures stay inside instrumentation, and the existing production packaging gate stays active. The 89-row matrix retains its original scope and acceptance decisions.

An independent API 26 smoke check verified that a fresh process displayed Arabic after an ADB force-stop. The preceding local suite passed all 49 connected tests. Shipped source files and the manifest remain unchanged in this stabilization pass. The content-review assembly now keeps screenshot metadata separate from lesson metadata when generating per-unit archives with emulator evidence. The archive test covers both together.

The Play target policy requires API 36 for new phone and tablet submissions. Compile and target SDK move to 36 with the existing supported Android Gradle Plugin. API 26 remains the minimum. CI records the built target and verifies 16 KiB APK alignment. The API 26 and 35 instrumented lanes keep full coverage. The API 35 job also runs navigation, document-contract and viewport smoke cases on Android 16 and uploads their report separately. That run uses a phone viewport because Android 16 ignores app-requested orientation on screens with a smallest width of at least 600 dp. The landscape and favorites assertions remain active.

## Multi-question review and independent acceptance

The engineering starting point is `3f2da93994b6f0d7e9494c2fefd3a17d15800cd8` on `work/release-readiness`, draft PR #8 against `work/android-foundation`. The fixed scope starts at 62 Verified, 14 Partial and 13 Blocked. The prior run reported 46 connected tests on each emulator API, nine JVM tests and 22 source checks.

The internal review surface reuses the four existing question types. It saves a draft and question position through one private versioned atomic file, retains up to eight reviewed rounds, and preserves one completion milestone per session. The instrumentation package supplies the fixture and entry point. The distributed catalog remains empty. Production progress and backup schemas stay unchanged. For MG-030, approved questions, feedback and public integration still await editorial and human acceptance.

The provider case extends MG-067 with invalid schema rejection and real cross-process CreateDocument export. It reads the resulting document back, compares its contents to the committed snapshot and exercises write-grant revocation. The system picker and privacy acceptance on representative shared devices remain open.

The first-query report separates the cost of constructing a fresh index and checking the returned verse from the same query against a prebuilt index. It retains both Arabic and English cohorts, repeat timings and the controlled startup report. Per-unit archives carry the reviewed unit proposal, stable step order, source bytes and checksums. Synthetic test captures stay outside the content-review tracks.

Use the PR's current head and CI run for the exact tested revision and artifact. Resume with language persistence and selected-state accessibility evidence across real devices, followed by approved curriculum and question-bank acceptance. The existing prerequisite, media, child suitability, shared-device and signing decisions remain in the gate register.

## Document provider, accessibility and device handoff

This pass starts from `52a4dc355d3c494f02362b72895250bffd30cb48` on `work/release-readiness`, draft PR #8. The fixed scope starts at 62 Verified, 14 Partial and 13 Blocked. Use the published PR head and its CI run for the tested commit, APK, screenshots and current results.

| Partial row | Implemented and evidence | Required test or decision and acceptance owner |
| --- | --- | --- |
| MG-008 | Stable unit screens and bilingual review-only introductions and goals | Review public introductions and objectives with the curriculum editor and scholar (external). |
| MG-009 | 35 stable ordered steps and saved completion across 11 units | Review remaining sources and topic sequences with the curriculum editor and rights reviewer (external). |
| MG-025 | Synthetic lesson assessments, review and restart | Exercise approved questions and licensed lesson media with the curriculum and rights reviewers (external). |
| MG-026 | Ordered paths, assessment prerequisites, resume and an acyclic review map | Accept the proposed unit-level objectives and prerequisites with the curriculum owner (external). |
| MG-030 | Four question formats, feedback, review, retry and restored attempts | Verify reviewed bank sessions and approved feedback with curriculum and scholarly reviewers (engineering and external). |
| MG-032 | Short offline activities and a child review worksheet | Review instructions and activities with child-suitability specialists and supervising adults (external). |
| MG-033 | Private generated profiles, isolated snapshots and bounded transfers | Confirm deletion, sharing behavior and public scope with the owner and privacy reviewers (external). |
| MG-045 | Dashboard illustrations and source notices | Obtain and verify rights-cleared inline lesson imagery with rights and editorial reviewers (external). |
| MG-047 | Offline playback and synthetic controls with a text alternative | Verify intended deployed media, headset behavior and controls on hardware with scope, rights and accessibility reviewers (external). |
| MG-053 | Keyboard focus, result live region and a pre-submission answer-review check | Record spoken focus order and announcement duplication with physical-device accessibility reviewers (external). |
| MG-054 | Keyboard journey through the real lesson UI, assessment controls and retry | Verify navigation, D-pad, TalkBack and Switch Access with device accessibility reviewers (engineering and external). |
| MG-055 | WCAG ratio assertions on the color scheme and navigation-control size at 100%, 150% and 200% | Inspect visual hierarchy and reachability with low-vision reviewers on phones and tablets (external). |
| MG-067 | Instrumentation-only ContentProvider with actual grant revocation, interrupted pipe and snapshot comparisons | Test user-visible system picker, representative providers and shared Android devices with the privacy reviewer (external). |
| MG-082 | Arabic and English workflow notes for Switch Access, keyboard, favorites and review | Walk through the guide on an actual device with user-accessibility reviewers (external). |

The prior API 35 Arabic index build took 43.3 ms in the measured workload. The dashboard now defers full normalization and index construction until a nonblank search. Favorites uses registered verse references directly. The same-runner startup comparison uses the last published baseline. Audit the first-query and controlled launch timings before any further startup tuning. Resume with the D-pad and physical accessibility cases, provider tests on representative shared devices, and the [bilingual owner decisions](review/owner-acceptance.md).

## Final acceptance pass

Starting point is `fa055ba97ae0c5eda9bdeb0e4de85f91ff77184a` on `work/release-readiness`, draft PR #8. [Baseline CI](https://github.com/Erthi-Org/Muslim-Guide/actions/runs/46262218571) had four successful jobs and 41 connected cases on each Android API. The fixed matrix started this pass with 62 Verified, 14 Partial and 13 Blocked. See the current PR head and its CI run for published build identity and exact package digest.

| Rows | Engineering work | Remaining acceptance |
| --- | --- | --- |
| MG-053, MG-054, MG-055 | Assessment focus, hardware-key traversal and announcements, compact and tablet layouts, target sizes and contrast | Human focus, TalkBack, Switch Access and low-vision design on physical devices |
| MG-025, MG-030 | Synthetic four-format journey with edits, result, retry and persistent attempts | Licensed media, reviewed questions and feedback, and full reviewed question-bank sessions |
| MG-008, MG-009, MG-026 | Validate bilingual objective metadata and all 35 stable steps, path completion, resume and prerequisite consistency | Editorial acceptance of proposed unit introductions and goals and the content still awaiting sources |
| MG-032, MG-033 | Check existing short local activities and isolated profile storage | Child suitability, shared-device review and owner decision on family scope |
| MG-045, MG-047 | Preserve the current licensed dashboard and internal playback controls | Rights clearance for actual lesson images/audio and device playback approval |
| MG-067 | Exercise unavailable documents, bounded storage and existing atomic rollback | Real document-provider permission-loss and shared-device acceptance |
| MG-082 | Bilingual workflow and troubleshooting updates | Human walkthrough of the guides against the same build |

The Debug artifact includes a report derived from the actual APK with package ID, build version, size, certificate SHA-256, signature schemes, tested commit and CI run. The review bundle carries a gate decision form and checksums. The APK content register and translation/reviewer statuses retain their original approval requirements.

## Partial-requirement closure audit

Remote starting point is `cb6d9cc5d020e72f426785806fbc7ddba75a1abd` with [4/4 CI jobs](https://github.com/Erthi-Org/Muslim-Guide/actions/runs/46243539994), 36 connected cases per API, and 51 Verified, 25 Partial and 13 Blocked. Four rows start Ready for Verification and five Near Completion. Work proceeds through Quran display and language evidence, the lesson/editorial contracts, then dependency and device evidence. Scope and human acceptance remain with the original gates.

| Class | ID | Existing implementation and evidence | Remaining acceptance, test and dependency | Effort / independent closure |
| --- | --- | --- | --- | --- |
| Ready for Verification | MG-018 | All verse strings and directions already checked | Exercise verbatim clipboard and attributable reading against the registered file on both APIs | Small / yes, MG-019 separate |
| Ready for Verification | MG-060 | English fallback label and Arabic Quran label | Verify activity, search result, assessment, and installed-pack language context across locales | Small / yes |
| Ready for Verification | MG-064 | Theme assertions and tablet/compact CI screenshots | Verify high contrast and live empty/loading/error behavior; preserve responsive cases | Small / yes |
| Ready for Verification | MG-021 | Editorial schema already captures the requested Hadith fields | Validate isolated records, absent metadata and unsupported publication claims; MG-020 gates real intake | Small / technical support yes |
| Near Completion | MG-012 | Stable lesson paths and bilingual prompts | Connect every step to validated title, description, module, level and age metadata | Medium / engineering schema yes |
| Near Completion | MG-013 | Content registry and draft editorial metadata | Connect step objectives, provenance, locale, version, rights and update evidence | Medium / engineering schema yes |
| Near Completion | MG-014 | Review states and independent decisions defined | Enforce valid recorded decisions and transitions on the editorial side and test negative cases | Medium / yes |
| Near Completion | MG-059 | Eight locale settings passed | Exercise displayed format tokens, count variants and truncation; inventory actual date surfaces | Medium / yes with evidence |
| Near Completion | MG-082 | Bilingual guide set and acceptance cases | Exercise guide workflows and obtain requested human walkthrough | Small engineering / human acceptance pending |
| Requires Additional Development | MG-026 | Sequential paths and quiz prerequisites | Validate objectives, dependency order, and completion across all modules; review curriculum proposals separately | Medium / engineering subset |
| Requires Additional Development | MG-047 | Synthetic local player with focus | Stop/resume and accessible controls; approved public media, device acceptance under MG-046 | Medium / engineering subset |
| Requires Additional Development | MG-053 | Semantic labels and status announcements | Test focus and status across assessment/navigation; physical acceptance MG-057 | Medium / engineering subset |
| Requires Additional Development | MG-054 | Compose labels, roles and navigation cases | Keyboard search and assessment journey; physical TalkBack MG-057 | Medium / engineering subset |
| Requires Additional Development | MG-055 | 200% compact captures and theme proof | Verify touch sizes and contrast states; physical low-vision acceptance MG-057 | Medium / engineering subset |
| Requires Additional Development | MG-056 | RTL/LTR and rotation cases | Keyboard navigation and media alternatives with accessibility coverage | Medium / pending media scope |
| Requires Additional Development | MG-066 | Manifest audit, privacy controls and scoped OSV scan | Verify full build/test graph and app privacy logging, and capture device evidence | Medium / engineering subset |
| Requires Additional Development | MG-075 | 79 runtime pins, tooling inventory and 24 publisher pins | Verify complete build/test graph and audit third-party component notices | Large / engineering subset |
| Requires External Approval | MG-008 | 11 module routes and unit planning draft | Verify final introductions and educational objectives after editorial approval MG-080 | Medium / no |
| Requires External Approval | MG-009 | Stable step paths and sourced excerpt exercise | Verify complete approved learning content across units, including source intake MG-080 | Large / no |
| Requires External Approval | MG-025 | Four assessment formats and resumable attempts | Connected restoration edge cases, approved items and licensed media MG-046 and MG-080 | Large / no |
| Requires External Approval | MG-030 | Feedback, retry and persisted answers | Synthetic lifecycle cases and reviewed quiz content/session acceptance MG-080 | Medium / no |
| Requires External Approval | MG-032 | Short local activity UI | Validate age suitability and privacy acceptance with supervised representative users MG-034 | Medium / no |
| Requires External Approval | MG-033 | Isolated profile storage and deletion | Extend restart/failure tests; owner and child-suitability scope MG-034 for adoption | Medium / no |
| Requires External Approval | MG-045 | Illustrated modules and notice | Exercise approved inline lesson images after media rights decision MG-046 and MG-078 | Medium / no |
| Requires External Approval | MG-067 | Bounded imports, backup exclusions and deletion tests | Confirm actual document provider and shared-device behavior with MG-034; add isolated regression evidence | Medium / no |

The first group met the source and synthetic acceptance criteria for MG-012, MG-013, MG-014 and MG-021. It also introduced an explicit, localized copy action that copies the unchanged Quran record. The connected cases in the second group exercise clipboard bytes, French interface fallbacks, assessment and pack language labels, high-contrast theme colors, import announcements, profile write rejection and audio stop/resume. The controlled startup comparison runs on the same API 35 host and retains both app revisions in the raw report.

The six targeted cases passed on the local API 26 emulator at `9df171d`, supplying connected evidence for MG-018, MG-060 and MG-064. MG-075 adds independently verified Gradle checksums for 873 artifact and metadata files and the 79-component Debug runtime notice catalog. The second targeted API 26 run passed both the keyboard-accessible synthetic audio/text alternative and private state ownership cases. Together with the existing RTL/LTR, orientation, theme and manifest suites, this closes MG-056 and MG-066. The CI Central endpoint revealed additional parent/BOM files absent from the initial verification list. The six files matched across both publisher endpoints and the matched strict build fully passed locally. Native plural labels and a Sources update date derived from the registered file are now in the app. API 26 passed the eight locale/quantity cases and compact Arabic/English validation at 200%, including a real source-date layout overflow assertion. This supplies MG-059 engineering evidence. The isolated family transfer and forced-process assessment fixtures extend their rows without changing their approval gates. The local API 26 pass also confirms both isolated assessment phases across a real force-stop, profile-specific restore and keyboard activation through the main Library and Sources route. Resume at the latest hosted comparison, end-to-end assessment and Switch Access acceptance, approved curriculum and the human gate register. Keep all independent human and owner gates open.


Hosted Lint identified the French and Spanish `many` plural category for the two module counts. The locale resources now declare that category. Source checks require it and the connected locale test includes one million alongside everyday counts.

## Build-tool advisories and search follow-up

- The resolved build-plugin classpath was patched for the 48 initially matched OSV IDs. The Commons Compress update brought in an additional Commons Lang advisory, which was also addressed. The verified result had zero IDs across 144 build-plugin and 79 Debug-runtime Maven versions. Independent Maven Central downloads matched all 24 upgraded tool artifact hashes, and the CI workflow now checks the pinned hashes. See [dependency evidence](DEPENDENCIES.md).
- The search index now folds simple BMP case once and uses exact substring lookup on the folded strings. UTF-16 surrogate input retains the platform's case-insensitive comparison. A same-process JVM comparison against `a4d9420` used repository corpus fixtures, 80 warm-up batches and 51 interleaved samples. Median/P95 for 500 validated lookups was Arabic 17.20/35.15 ms before and 0.48/2.06 ms after, and English 10.84/11.69 ms before and 0.34/0.39 ms after. Hosted Android reproduction and device memory acceptance require their own runs.
- The picker test now identifies the missing status in assertion output, and the Android 15 audio test hosts its lifecycle exercise in a foreground activity. Bilingual [Work Profile cases](WORK_PROFILE.md) define the managed-device verification.

## Durable assessment attempts and optional engines

- Assessment selections and submission state persist with the versioned learning snapshot. Older schema 1 backups still load. The existing unit-review cursor remains separate from the learner's resume cursor. The packaged assessment registry is empty pending approved content.
- Added private family-profile storage and an offline local audio engine, with synthetic test fixtures and no new dependencies or permissions. User-facing adoption depends on the documented scope and acceptance decisions.
- On OpenJDK 21 with Kotlin 2.0.21, a same-process comparison used the checked-in Arabic and English titles, activities and verse index, 80 warm-up batches and 51 interleaved timed batches per variant. Median/P95 in ms for 500 validated lookups were Arabic 19.34/30.09 before and 19.21/34.69 after, and English 12.46/29.21 before and 12.86/21.21 after. Results matched for all Unicode scalar values embedded in a sample string and for the exercised index queries. This host comparison does not establish Android speedup or the cause of the earlier hosted-emulator difference.

## Search and document picker follow-up

- Compared the search index and benchmark source at `dff570b` and `a4d9420`. The source is identical across these revisions. The interval includes the Kotlin, Compose compiler and Gradle update. The baseline and reported slowdown came from separate hosted emulator runs, so the figures alone do not isolate a compiler or runtime effect.
- Removed the character list and generic join on every normalized query, reused blank results and reduced per-query result allocations. The original Quran text is still displayed and copied directly from the registered asset. The benchmark now keeps 21 measured batches per locale after 500 warm-up lookups and reports median and nearest-rank P95 alongside the raw samples.
- The first API 35 attempt timed out while waiting for a Compose status in the pack-picker test. The public job log does not identify which status was missing. The test now sets picker results on the UI thread, asserts that each click launched the contract and exercises cancellation. The remove test scrolls back to the status before waiting for it. This covers the latency between the result and the visible status and makes future failures easier to locate.

## 2026-11-29 integration baseline

- Main `7e833f3235e876df3508df08e3801bbe3a8b4880` contains the merged privacy/provenance PR #1. Android foundation `703040fec4e7a49d85d32987f6d2bce5ca23f223` remains in PR #2. PR #7 at `c321c278e55a821d52ad56f5771e24fe9abfa9b6` descends from the foundation and provides the initial path. Its [Android run](https://github.com/Erthi-Org/Muslim-Guide/actions/runs/44837417520) passed build and API 26/35 emulator jobs.
- PRs #4, #5 and #6 and their sibling unsubmitted Claude branch duplicate APK CLI work. The integration cherry-picked the test-bearing PR #6 change and fixed the inherited APK content check, which previously used an unrelated package ID and never checked Guide's Quran asset. PR #3 contains isolated Bedrock experiments outside app integration.
- Integration branch `work/release-readiness`, [draft PR #8](https://github.com/Erthi-Org/Muslim-Guide/pull/8). The APK integrity fix was committed at `5e254d2cffd67ac9541ba67a2480dab687b60b06`. Local source checks and twelve APK checker tests passed.
- The 16 Tanzil records matched the upstream source exactly. See [content review](CONTENT_REVIEW.md) and [requirements](FEATURE_PARITY.md).
- Existing gaps include fixed step counts, no persisted lesson cursor, positional activity IDs, search coverage limited to module/activity text, no portable progress data, no content pack install, and no accepted religious curriculum or human review.

## Data-driven lessons

- The existing 11 modules now use bundled lesson paths with stable activity and verse step identifiers. The supplications path exercises a different length by giving each existing verse its own step.
- Previous/next navigation, lesson resume and explicit reading confirmations use private storage. Existing activity and goal identifiers stay readable. Added locale fallback labels and a separate count for completed steps.
- Local source, schema, reference coverage and APK-checker tests passed. The connected lesson tests exercise reading confirmation and navigation, and process-restart coverage now includes reading and last step. Emulator results and capture are tracked in PR #8.

## Offline discovery

- Search now indexes the existing verse text and surah/ayah references, including Arabic-Indic digits, and provides module, activity and verse filters. A verse result opens the referenced excerpt with Tanzil attribution. The library provides a local sources and licenses page with explicit pending scholarly review.
- A duplicate resource key detected during source review was removed. The locale verifier now catches duplicate keys across all eight resources.

## Portable learning data

- Learning state now has a versioned JSON backup via Android's document picker. Import and deletion require confirmation. Files are limited to 32 KiB and validated before committing a replacement atomically to existing keys.
- Verse bookmarks are distinct from module favorites and can be reopened from Favorites. Backups include both, plus goals, activity and reading confirmations, and resume positions. Appearance and language remain per device.
- Added instrumentation coverage for backup round trips, invalid inputs, foundation-state compatibility and deletion. The Android run provides build and device evidence.

## Visual, privacy and dependency checks

- Lesson steps use separate scrollable content and controls. CI now captures prayer and source views in English/light and Arabic/dark at 200% system font.
- Android 12+ backup and device transfer rules explicitly exclude private data in addition to the existing backup switch. The source gate verifies both policies.
- Debug CI generates CycloneDX inventory and emulator cold-start samples, and records the actual checkout SHA in screenshot artifacts.

## Offline content packs

- Added a local picker and supplementary resource library for trusted ZIP packs. Format validation includes version, compatibility, module coverage, file digests, license and review reference. Whole-archive digests must appear in the application registry.
- The verifier bounds archive and entry sizes, and atomic storage preserves existing packs when rejected updates fail validation. Installation, upgrade and removal have nonreligious Android test fixtures. The bundled approval list is empty while content review is pending.

## Assessment engine

- Added assessment IDs and prerequisites in lesson paths, editable answer choices, retry and feedback, and durable passed state independent of readings, activities and goals.
- Choice, true/false, matching and ordering use a single evaluator and an offline Compose entry point. The catalog permits only approved referenced entries, and currently contains zero questions. Tests use synthetic prompts.

## Review packet and offline help

- The unit overview explains reading and practice objectives. Local privacy, help and about pages cover learning data, accessible controls and Erthi contact.
- Android CI now assembles the exact source and license assets alongside API 26 and 35 emulator images, verifies screenshot revision markers, and uploads the packet for reviewers. The package records open scholarly, language, rights and physical-device approval.

## Evidence and large text

- The [full integration run](https://github.com/Erthi-Org/Muslim-Guide/actions/runs/46209725162) passed build and connected API 26 and 35 tests, including pack and assessment fixtures. API 35 also passed the separate 200% test. Screenshots record the tested merge revision `bf0df17ea745cbb0b664fef4ec4da25593e68dd3` from PR head `3e4839950da17a7202839b0efe8b4ba6df803771`.
- Inspection exposed mid-word wrapping in the five-tab bar at 200%. Enlarged fonts now use a full-width button and a scrollable destination menu. The 200% scenario exercises this entry point.

- Status and navigation bar icon contrast now follow the app's chosen theme, with Android theme assertions. AGP configuration disables creation of production release variants while the review gate is active.

- [Android run 46210277672](https://github.com/Erthi-Org/Muslim-Guide/actions/runs/46210277672) passed on PR head `d6d0d4c72ddadb9f0dd40f884537a22efb2f355b`. Both emulator artifacts and the revision-matched content review archive are available. Independent inspection of its Debug APK confirmed the package ID, app-local AndroidX permission, signature, 80-component SBOM and registered content digests.

## Continuation of PR #8

- Resumed from PR head `a461ffbeccf40747375adc385dd613322ca9cd02` and its [verified Android run](https://github.com/Erthi-Org/Muslim-Guide/actions/runs/46210714712). The requirement scope remains 89.
- Added connected cases for all quiz formats, bookmark reopening, Android document-result backup and pack flows, invalid inputs, and write failure. Synthetic captures are retained in engineering artifacts and excluded from the human content packet.
- Learning progress now uses a private atomic snapshot. Migration reads the version 1 preferences, preserves a durable copy before deletion of the old preferences and is exercised by an in-place Debug upgrade. The process harness stops the app while a replacement is staged.

- Extracted the stable 11-module registry and reusable offline index. Added a sourced-content outline and a five-step supplications regression without changing curriculum asset bytes.
- Added compact 320×640-equivalent emulator coverage for search, lesson and sources in RTL/LTR at 200% font, and raw search, stability, memory and APK measurements. The review packet carries a private-record acceptance worksheet.
- Verified the 79 distinct Debug runtime artifacts against bytes from the official Maven publishers and recorded POM license declarations. The SBOM now removes the one identical duplicate AndroidX Core artifact and fails on conflicting identities.

- The first continuation build passed. API 26 reported one ambiguous bookmark selector; the test now targets the clickable search result. The second continuation run exercises the revised test and records performance and dependency evidence.
- Added a harmless duplicate-entry pack fixture, strict manifest integer checks, assessment boundary assertions and explicit traversal semantics. Debug upgrade evidence includes both APK digests and preservation of prior appearance settings.

- [Continuation run 46230251173](https://github.com/Erthi-Org/Muslim-Guide/actions/runs/46230251173) passed all four jobs at PR head `58e296149d5df2e6a2fcd496d36fafc32d6e8425`. Both emulators passed the real in-place Debug upgrade from `a461ffb` and staged progress/pack write interruption. The artifact's checkout SHA is `e9b95a6ea7c0546a817f5ba83871b209de781f00`.
- In the API 26 continuation sample, median warm lookup times with result checks were 110.0 ms for 500 Arabic lookups and 62.5 ms for 500 English lookups. Instrumented PSS was 25,325–25,530 KiB. The sampled Debug APK was 17,479,436 bytes. Raw rows, startup and uninstrumented app memory reports are in the [API 26 artifact](https://github.com/Erthi-Org/Muslim-Guide/actions/runs/46230251173/artifacts/15297443287).
- The updated requirement table records the exact run for promotions. Provider behavior, physical-device performance and TalkBack, children's suitability, all human content and rights decisions, and release approval remain open.

## Release-readiness resumption audit

- The live Git branch and draft PR #8 both resolved to `dff570b967273fe24f972aee022d4488364b8f4f`. The read-only remote inventory includes `main`, `work/android-foundation`, the lesson feature and privacy foundation branches, and the separate cloud experiment branches. The draft PR targets `work/android-foundation`. [PR #8](https://github.com/Erthi-Org/Muslim-Guide/pull/8)
- Inspected the tracked manifest and backup rules, sources and test entry points, content registry, Gradle configuration, dependency inventory and project/release policies. The framework launcher is the app-owned exported entry point. The release-variant gate is active. The checked runtime inventory covers Debug dependencies and records 79 distinct artifacts. Build-tool provenance and human rights review remain open.
- Traced Compose navigation in `MainActivity` and `HomeScreen`, asset reads in `GuideContentRepository`, grading in `AssessmentQuestion`, state mutations in `GuideModel`, and snapshot commits in `LearningProgressStore`. The [architecture notes](ARCHITECTURE.md) record the flow. The resumption run passed build, API 26, API 35 and reviewer packaging. [Reference run](https://github.com/Erthi-Org/Muslim-Guide/actions/runs/46230786124)
- Exercised the fixed matrix and source checks locally. Added connected navigation checks for privacy, help, about, the Erthi support address, offline attribution and licenses. The existing assessment tests supply synthetic data for four formats. Connected evidence for the new cases is pending.

## Unit review and bilingual curriculum intake

- Added a unit review showing the existing step order and completion status. Reopening a step in review uses its own position and leaves the saved lesson cursor available when the learner returns. Completion is derived from the existing persisted reading, activity and assessment records. The backup schema and original activity IDs are unchanged.
- Added connected checks for review, completion, the original verse text and all eight app locale selectors. The compact 200% run captures the review in Arabic and English. The repository contains a bilingual user guide and a review-only map for all 11 modules with stable path references, proposed objectives and source/rights intake.
- The review archive includes the new drafts and an internal SHA-256 manifest. Production variant settings and bundled learning, Quran, question and pack assets were preserved.
- The resumption build hit Maven Central HTTP 429 responses while resolving existing build dependencies. GitHub-hosted CI selects Maven Central's alternate repo1 hostname. Local builds retain the standard endpoint and existing runtime pins. [Resumption run](https://github.com/Erthi-Org/Muslim-Guide/actions/runs/46234709666)

## Review tracks and device evidence

- Added an editorial item schema with general source/review fields and optional hadith intake tied to edition, narrator, chapter, numbering, recorded grade, grading source, translation and rights. The schema lives outside Android assets. A local schema check accepted a synthetic draft and rejected incomplete approval and hadith records.
- Added independent linguistic, rights and accessibility/child review archives alongside the unified packet. The linguistic track includes an eight-locale resource table. All archives receive per-file checksums. Local tests verified checksums and matching screenshot revisions and confirmed that synthetic captures stay out of human review.
- Added tablet-sized API 35 coverage for entry into all eleven units and captures tied to the tested revision. Added per-question reviewed feedback to the assessment renderer and an engineering-only synthetic test. The assessment catalog remains empty.
- Recorded the external reviewer, evidence and acceptance criteria for each blocked requirement in the release gate register.
- The source and Debug APK validators now require a registered record for each bundled asset, while retaining per-file digest checks. A test-only unregistered file is rejected. The draft review folder stays outside Android assets.

## Unit review verification

- All four jobs passed in [run 46235101181](https://github.com/Erthi-Org/Muslim-Guide/actions/runs/46235101181) for PR head `99fc632e4c538e728b7950b51bc7d29b507cf4f9`, checked out as merge revision `b6d594c87aa1f7869a6f8c7fbb93a1bb84c0e20a`. This supplies evidence for MG-001, MG-006, MG-011 and MG-063. Engineering verification is 49/89.
- In the [API 26 result](https://github.com/Erthi-Org/Muslim-Guide/actions/runs/46235101181/artifacts/15300400074), median 500-lookup batches with result checking took 100.9 ms in Arabic and 59.3 ms in English. Instrumented PSS ranged from 25,670 to 25,857 KiB. The APK measured 17,499,248 bytes. Cold start on the emulator was 978–1169 ms across five samples.

## Storage and supply-chain checks

- Preflight the UTF-8 size of a valid learning snapshot before writing. An oversized replacement now leaves the previous snapshot readable. The connected regression uses synthetic paths and an isolated cache file. The storage schema is unchanged.
- Added Gradle build-plugin classpath inventory with SHA-256, and documented the scoped public OSV lookup for the 79 pinned Debug runtime versions. Individual notices and independent verification of build-tool artifacts remain open.
- Added the Arabic and English developer guide with the actual SDK/Gradle requirements, verification commands and review workflow.
- Inspected the merged Debug APK manifest. The Compose instrumentation helper's empty activity was exported by its dependency manifest. The app now makes this test host private and checks component visibility after install. The AndroidX Profile Installer receiver is permitted with its platform DUMP permission.
- Added an explicit Quran content-language label in the eight interface locales and retained the source verse bytes.

## Tablet and reviewer archive verification

- All four jobs passed in [run 46235682529](https://github.com/Erthi-Org/Muslim-Guide/actions/runs/46235682529) at PR head `5383fc38105f22eb3b7ef974951e4ed8a9b511c1`, merge revision `c0247175b62db99c16f1555a031dbf9c4e6b93fb`. The [API 35 artifact](https://github.com/Erthi-Org/Muslim-Guide/actions/runs/46235682529/artifacts/15300330677) records Arabic/English compact 200% and tablet-sized screenshots of the eleven unit entry points. MG-074 is verified for engineering emulator coverage. Independent physical-device acceptance remains in MG-057 and MG-070.
- The [review artifact](https://github.com/Erthi-Org/Muslim-Guide/actions/runs/46235682529/artifacts/15299857821) contains the unified archive and independent language, rights, and accessibility/child archives. The [Debug APK](https://github.com/Erthi-Org/Muslim-Guide/actions/runs/46235682529/artifacts/15300165797) passed the unregistered-asset gate.

## Kotlin build-tool update

- All four jobs passed in [run 46236220553](https://github.com/Erthi-Org/Muslim-Guide/actions/runs/46236220553) at PR head `32e918ea39e0652754cc62a3a4496e39fd974c62`. The built APK and its 79 pinned runtime artifacts were independently checked, and the API 26/35 suites covered the private Compose host and oversized snapshot rejection.
- The public build-classpath advisory review identified Kotlin Gradle plugin GHSA-r937-wjx7-w2jp. Updated Kotlin and the Compose compiler to 2.4.21, migrated JVM target configuration to the typed DSL and raised Gradle to 8.14.4. Independently checked the publisher bytes and Apache-2.0 POM for the changed Kotlin standard library pin. The original set remains recorded in Git history.

## Quran display and reviewer references

- Re-fetched the registered Tanzil source and compared the bundled records by surah and verse. All 16 text fields matched byte for byte, and the bundled file has its original registered digest.
- Added a connected test that opens every registered verse through offline search, checks the exact text and checks the separate RTL verse and LTR reference directions in Compose. Added real privacy, help and About captures to the existing connected navigation cases.
- The unified reviewer archive includes the project charter, architecture, contributor, build, security and test references used by the release gate register. Build-classpath advisory triage remains open after the Kotlin update. A local AGP 8.13.2 inventory probe did not reduce the remaining OSV matches.
- Validated the bilingual developer documentation against the JDK 17, Gradle 8.14.4 and Android SDK 35 build and checked the relative links. MG-081 is verified. Human walkthroughs of the user and accessibility guides remain in MG-082.
