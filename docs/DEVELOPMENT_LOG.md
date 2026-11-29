# Development log

## 2026-11-29 integration baseline

- Main `7e833f3235e876df3508df08e3801bbe3a8b4880` contains the merged privacy/provenance PR #1. Android foundation `703040fec4e7a49d85d32987f6d2bce5ca23f223` remains in PR #2. PR #7 at `c321c278e55a821d52ad56f5771e24fe9abfa9b6` descends from the foundation and provides the initial path. Its [Android run](https://github.com/Erthi-Org/Muslim-Guide/actions/runs/44837417520) passed build and API 26/35 emulator jobs.
- PRs #4, #5 and #6 and their sibling unsubmitted Claude branch duplicate APK CLI work. The integration cherry-picked the test-bearing PR #6 change and fixed the inherited APK content check, which previously used an unrelated package ID and never checked Guide's Quran asset. PR #3 contains isolated Bedrock experiments outside app integration.
- Integration branch `work/release-readiness`, [draft PR #8](https://github.com/Erthi-Org/Muslim-Guide/pull/8). The APK integrity fix was committed at `5e254d2cffd67ac9541ba67a2480dab687b60b06`. Local source checks and twelve APK checker tests passed.
- The 16 Tanzil records matched the upstream source exactly. See [content review](CONTENT_REVIEW.md) and [requirements](FEATURE_PARITY.md).
- Existing gaps include fixed step counts, no persisted lesson cursor, positional activity IDs, search coverage limited to module/activity text, no portable progress data, no content pack install, and no accepted religious curriculum or human review.
