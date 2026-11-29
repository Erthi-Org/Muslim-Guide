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

CI records five emulator cold-start samples per API using `am start -W` TotalTime. Compare runner distributions conservatively. The artifact also includes the debug APK checksum and runtime SBOM. Search latency, memory pressure, ANR review and measurements on physical devices remain open.
