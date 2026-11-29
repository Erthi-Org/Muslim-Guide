# External release gates

The [requirements matrix](FEATURE_PARITY.md) records the engineering baseline and exact evidence. Record each decision against the reviewed revision and asset or build digest in the private acceptance system. Public status can reference the decision without exposing personal records.

| Requirement | Current evidence and materials | Reviewer and acceptance criterion |
| --- | --- | --- |
| MG-019 | The registered Tanzil excerpt passed reference and digest checks. See [Quran intake](CONTENT_REVIEW.md) and the revision-matched emulator captures. | Scholar and device reviewers compare text, reading order, copy, attribution and context against the source on physical RTL and LTR devices. Record decisions for all 16 references. |
| MG-020 | The [item schema](review/item.schema.json) supports sourced hadith intake. The packaged quiz and supplemental registries are empty. | Owner, scholar and rights reviewer agree on collections, editions, grading sources and distribution terms before accepting any material. |
| MG-034 | Local progress, confirmation and deletion were exercised with synthetic data. See [privacy](../PRIVACY.md) and [cases C1–C2](review/acceptance-track.md). | A child-suitability reviewer and adults supervising representative learners confirm prompt suitability and expected shared-device visibility. |
| MG-035 | The project charter fixes the initial 11-unit scope. The [optional scope proposal](review/scope-proposals.md) identifies reusable entry points and decisions. | Owner approves scope, language and audience for a separate new-Muslim pathway. Scholars approve planned materials before release use. |
| MG-046 | Dashboard artwork and offline assets are listed in [NOTICE](../NOTICE.md). Proposed media await source intake. | Owner and rights reviewer decide audio/image scope and document permissions, exact files and attributions. |
| MG-057 | Compose and emulator rendering evidence covers compact Arabic and English at 200%. See [cases A1–A3](review/acceptance-track.md). | Blind and low-vision testers confirm meaningful focus order and labels on real phones and tablets with TalkBack and record any blocking journeys. |
| MG-061 | Source checks cover eight resource sets and formatting tokens. See the [linguistic worksheet](review/linguistic-track.md). | Native speakers approve each exact interface locale. Religious translations need their own source and decision. |
| MG-070 | [Test-plan measurements](TEST_PLAN.md) cover emulator samples. | Device testers run D2 on representative physical hardware. The owner reviews measured startup, memory and stability against agreed limits. |
| MG-078 | The [rights worksheet](review/rights-track.md) links current provenance and digests. | Rights reviewer clears exact distributed resources and component notices, and records exclusions where clearance is unavailable. |
| MG-080 | The [curriculum draft](review/curriculum.json) links all units to existing steps and intake gaps. The [decision form](review/item-decision.md) records item-level reviews. | Scholars and editors record explicit decisions for each selected version and return any required changes for re-review. |
| MG-087 | The [test plan](TEST_PLAN.md) records Debug upgrade and recovery coverage. Production variants are gated in Gradle. | Owner reviews signed-build custody and the scholarly, language, rights, child, privacy, accessibility and physical-device evidence before enabling candidate packaging. |
| MG-088 | CI produces Debug APK checksums and a runtime SBOM. | Authorized release maintainer builds a signed candidate APK/AAB and records matching signatures, digests, reports and release notes after MG-087. |
| MG-089 | The [release checklist](RELEASE_CHECKLIST.md) records distribution as an owner gate. | Owner gives explicit authorization for the exact version and channels before any public distribution. |

The [bilingual owner decision sheet](review/owner-acceptance.md) links the scope choices and evidence for all 13 gates. The [device performance plan](review/device-performance.md) proposes thresholds for owner review and records the matched protocol.

## Record a gate decision

Copy this form to the private review system for each of the 13 rows. Use the tested revision in the packet’s `REVIEW_STATUS.txt` and the SHA-256 values in its `SHA256SUMS`. For device and build decisions, attach the device/API and exact APK and certificate SHA-256 from the associated CI run. For production decisions, record the candidate APK/AAB and signing certificate after the owner authorizes candidate production packaging.

| Field | Reviewer entry |
| --- | --- |
| Gate ID and current status | |
| Tested repository revision | |
| Item, device or build under review | |
| Relevant asset or artifact SHA-256 | |
| Criterion and observed result | |
| Date and reviewer role | |
| Evidence reference | |
| Decision | Pending / Accepted / Changes required / Rejected |
| Actions still required and responsible role | |

لإثبات قرار أي بوابة، انسخ النموذج إلى سجل المراجعة الخاص وسجّل معرّف البوابة وحالتها، ومعرّف النسخة المختبرة، وبصمة المادة أو الحزمة، ونتيجة الاختبار، ودور المراجع وتاريخ القرار والإجراءات المتبقية. تحفظ المراجعة أدلة الأجهزة والتوقيع مع النسخة التي اختُبرت فعليًا.
