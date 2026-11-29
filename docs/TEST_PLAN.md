# Engineering verification

| Area | Evidence |
| --- | --- |
| Source assets, locales and manifest | `python3 tools/verify_foundation.py` |
| APK checker | `python3 -m unittest discover -s tools`, then APK signature, manifest permissions and registered asset digests in CI |
| JVM and lint | `:app:testDebugUnitTest :app:lintDebug` |
| UI and process restart | API 26 and 35 connected tests and separate process-stop test in Android CI |
| Screenshots | API-specific instrumentation artifacts in the Android Actions run; record its tested commit |
| Physical devices | Small phones and tablets, portrait/landscape, 200% fonts, RTL/LTR, upgrade, offline, device transfer, storage failure |
| Acceptance | Accessibility, native-speaker, scholarly, rights, child suitability and performance reviews with documented owners and evidence |

Match every result to the run's tested tree. A PR run can use GitHub's synthetic merge revision. Record missing reports and screenshots as pending.

CI records five emulator cold-start samples per API using `am start -W` TotalTime. Compare runner distributions conservatively. The artifact also includes the debug APK checksum and runtime SBOM. The separate search and memory reports use emulator samples. Memory pressure, ANR review and physical-device measurements remain open.

The warm-start report recreates the launch activity using Android's clear-task and new-task flags. It records ten TotalTime measurements with the app process kept alive, verifies the same PID after each launch, and retains Android's launch-state label when provided.

## Recovery and upgrade

- API 26 and 35 exercise all four quiz formats with synthetic inputs. The catalog remains empty pending human approval.
- The document-flow suite exercises the real AndroidX activity result contracts, file I/O, import confirmation, corruption, cancellation, export and deletion. It supplies fixture files at the OS picker boundary. Physical document-provider and shared-device behavior remain separate acceptance checks.
- The process-stop suite starts an actual staged private-file write, force-stops the app from ADB and verifies the last committed snapshot after restart.
- The upgrade suite builds Debug version 1 from `a461ffbeccf40747375adc385dd613322ca9cd02`, seeds its learning state, installs Debug version 2 in place with the same ephemeral key, migrates the snapshot and verifies it after a new process starts.
- Corruption and limit tests cover bounded UTF-8 and ZIP reads, the pack root-entry allowlist, duplicate approvals/modules, incompatible updates, retry and preservation of the earlier file. The regression fixtures contain no religious content.

## Search and resource measurements

The emulator report captures the API and ABI, index-build and content-load times, five deterministic batches of 500 warm lookups per locale, and instrumented-process PSS. Its workload verifies every returned result and covers Arabic-Indic references, exact references, activity and module titles, and misses. The runner also records the app process's `dumpsys meminfo` after startup, the Debug APK byte count, five cold starts, and the tested revision. These samples characterize emulator behavior. Physical-device thermal, memory-pressure, long-session and ANR acceptance use the [human acceptance packet](HUMAN_ACCEPTANCE.md).


The storage suite also checks a syntactically valid learning snapshot over the 32 KiB limit. Saving it must preserve the last committed progress rather than write a file the loader will reject.


The connected Quran display case finds all 16 registered excerpts through the search entry point. It checks the exact text in the rendered Compose node and checks paragraph directions independently for the verse and its numeric reference.


### Controlled emulator startup

API 35 runs `tools/compare_emulator_startup.sh` after the stateful checks. It builds the recorded pre-slowdown revision with the same SDK, JDK and Gradle as the candidate. The two APKs share a disposable emulator and signer. The ABBA order uses four batches, one discarded launch per batch, and ten measured process-cold starts per version after a data reset per batch. The report preserves revisions and sample order. Compare its results separately from the independent hosted runs and physical-device acceptance.

The restart harness seeds a separate synthetic assessment snapshot, force-stops the process, then verifies the exact partial answers and resume step before cleaning that fixture. Family fixtures additionally exercise a bounded export/restore for one generated ID while checking the other profile and the last valid snapshot.

The keyboard assessment case moves through Home, Library and the lesson with Tab and Enter. It checks the prerequisite, four question formats, answer changes, submission, correct-response review, retry, and completion without adding a second pass. The restart runner also saves a choice with those keys, verifies process termination through ADB, then opens the lesson with the keyboard and submits the restored attempt. The independent path check records and reloads progress for all 35 packaged steps. The tablet pass checks the objectives on all 11 unit pages.

## Android lint review

The 40 warnings in the reference build fall into these groups. The goal summary now uses locale plurals, and appearance preferences use the existing AndroidX edit extension.

| Category | Reference findings | Disposition |
| --- | --- | --- |
| Localization | One `PluralsCandidate` and one Indonesian `UnusedTranslation` | Goal counts use the total goal count's plural category. The resource qualifier `values-in` is Android's legacy Indonesian alias. The locale switch exercises `id` on API 26 and API 35. |
| Compatibility | One `OldTargetApi` and one `UnusedAttribute` | The alpha baseline targeted API 35. The 1.0 build targets API 36 for Play submission. Android 13 and later consume `localeConfig`. AppCompat provides in-app language selection on API 26. |
| Maintainability | Nine `GradleDependency`, 25 `UnusedResources`, and two `UseKtx` | Upgrades require verification against current resolved pins. Dormant translation keys are retained during editorial review. The two preference writes now use KTX with asynchronous apply. |
| Security, accessibility, correctness and performance | No warnings with those categories in the reference lint report | Their regression suites and human acceptance continue independently. |

## Document-provider and display fixtures

The instrumentation APK owns a non-exported ContentProvider with platform URI grant support. The app receives its content URI through the OpenDocument contract test boundary, then reads the real cross-process stream using ContentResolver. The grant is issued and revoked by the provider package. The interrupted fixture writes a prefix, revokes the grant and closes the reliable pipe with an error. Each rejected operation compares the on-disk snapshot bytes and confirms that the replacement dialog stays closed. The positive case requires explicit replacement confirmation. The system picker interface and shared-device policy still require their device acceptance cases.

The contrast regression exercises the WCAG relative-luminance ratio for selected text roles and control outlines in the normal and high-contrast palettes. The emulator display script measures 48 dp navigation controls at 100%, 150% and 200% in compact portrait and 150% in landscape. Physical TalkBack, Switch Access and low-vision acceptance use the human worksheet. The device plan records proposed performance thresholds and steps for three hardware tiers.

Capture sidecars record Android API, active BCP 47 locale, app viewport width and height in dp, and font scale. The PNG provides pixel dimensions. The API artifact identifies the tested Git revision. The reviewer bundle keeps the metadata beside its matching capture.

The local-storage suite also injects ENOSPC after a partial real staged-file write. It checks exact pre-existing bytes, deletion of the staging file and a successful retry. No filesystem is filled by the test.

The assessment keyboard case covers leaving the search field for the destination bar and uses D-pad Up and Center to change and select an answer. It checks that the correct-response review heading is absent before submission.


## Multi-question session and document export

The connected review test covers question ordering, navigation before submission, answer editing, whole-round grading, correct-response visibility after submission, retry and on-screen history. A separate ADB case waits for the active instrumentation process to save a partially answered session, force-stops that process while the review screen is still mounted, and then opens the persisted session in a new process. The test completes the round and checks a single completion milestone. Other cases reject stale concurrent updates, malformed or incompatible records and changes to catalog order.

The provider fixture adds an unsupported backup schema case and exports through a real ContentResolver descriptor in the provider package. The test verifies the exported backup and rejects a subsequent write open after the OS write grant is removed.

The search diagnostic records ten paired first-query samples with and without index construction for each of Arabic and English. The comparison measures index and lookup time in an instrumented process and retains the existing 500-query verification. Rendering and user-perceived timing need their own device measurements.

Capture metadata now also includes the app theme, pixel dimensions read from the PNG, and the capture scenario. The artifact's tested revision applies to each row. Synthetic captures remain confined to instrumentation artifacts.
