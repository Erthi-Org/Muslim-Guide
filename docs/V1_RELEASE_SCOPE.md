# Muslim Guide 1.0 release scope

The owner’s feature freeze limits 1.0 to stabilization, fixes, security, content and data integrity, and release preparation. The candidate currently available is the internal Android Debug build `org.erthi.guide` 0.1.0-alpha.1, version code 2, with Android 8.0 (API 26) as its minimum. Production packaging remains gated.

## Available in the current Debug build

| Area | User workflow | Disposition for 1.0 |
| --- | --- | --- |
| Offline learning | Home and Library open the existing 11 units and 35 ordered steps. Lessons show readings, activities and sources. Learners can mark progress, resume and revisit steps in unit review. | Preserve stable IDs, progress and lesson order. The curriculum editor and scholarly reviewers must clear the exact material selected for public use. |
| Search and favorites | Local search covers packaged modules, activities and Quran references. Favorites retains saved units and verse bookmarks. | Verify relevant Arabic and English results, lesson and verse navigation, exact copied verse text, and behavior offline. |
| Local data | Progress, bookmarks and preferences stay on the device. Learning data supports user-selected JSON backup, confirmed restore and deletion. | Verify upgrade, recovery, cancellation, grant loss, preservation after rejection, and deletion on representative devices. An exported copy stays in the user’s chosen storage. |
| Interface | Arabic, English, French, Turkish, Urdu, Indonesian, German and Spanish. Light, dark and high contrast appearance, large text, RTL and LTR, and keyboard navigation. | Obtain native-speaker decisions and exercise core journeys with assistive services on physical phones and tablets. |
| Sources and help | Sources, privacy, help and about pages are visible. The content-pack screen uses an empty approval registry. | Verify attribution, notices, privacy claims and support instructions against the exact candidate. |

The current Debug content contains 16 Tanzil Uthmani verses with pinned verbatim bytes, 22 original Arabic/English alpha activities and the 35 ordered lesson steps. The public scholarly and editorial decisions for these exact versions are pending. The registry records provenance, rights declarations and hashes. The 1.0 build must use only items cleared for redistribution and approved for the intended audience, with unresolved material kept in internal review. Review the effect of any exclusion on the usable lesson sequence before candidate packaging. [Registry](CONTENT_REGISTRY.json) · [Content intake](CONTENT_REVIEW.md) · [Rights review](review/rights-track.md)

## Deferred or inactive in 1.0

The assessment engine is retained for internal testing. Its public question catalog is empty. The release scope excludes unapproved assessments, supplemental packs, new educational media, expanded family profiles, the new-Muslim pathway, added units or languages, cloud synchronization, expanded teacher functions, advanced analytics and redesign. Unit review of existing steps remains available. If the owner later changes the assessment scope, each question, answer and feedback version needs scholarly, language and rights approval before activation.

The [89-requirement engineering matrix](FEATURE_PARITY.md) continues to track long-term work, including these deferred requirements. Its verification and implementation counts are independent of the 1.0 release decision. MG-020, MG-035 and MG-046 may remain open while their respective content, pathway and new media are excluded. The expanded family feature can remain deferred. Child suitability and shared-device privacy for any learning flows used by children still need review under MG-034 and MG-067. The curriculum and published content still require MG-019, MG-078 and MG-080 decisions.

## Acceptance checklist

| Required before public release | Evidence and owner |
| --- | --- |
| One identifiable candidate | Release maintainer records the PR head, checkout, Git tree, CI run, APK or AAB SHA-256 and signer. All four CI jobs succeed. Build evidence includes JVM, source, Lint, both API reports and the actual screenshot archives. |
| Basic workflows stable | Engineering verifies offline navigation, search, sources, progress/resume, favorites, preferences and unit review. Engineering verifies Debug upgrade, actual process interruption and restoration, malformed backup rejection, and installed package boundaries. Resolve functional and security defects that could block those journeys. |
| Devices and privacy | Device testers use a compact phone, tablet and representative low-, medium- and high-tier hardware. Verify cold/warm start, first search, sustained navigation, force-stop and relaunch, in-place upgrade, system OpenDocument and CreateDocument providers, revoked grants, restore confirmation and deletion on a shared device. Record device/API, artifact and certificate, raw measurements, observed result and reviewer. |
| Accessibility | Assistive-technology reviewers exercise Home through lessons, search, sources, bookmarks, review and backup in RTL and LTR with TalkBack and Switch Access. Check focus, large text at 150% and 200%, high contrast, rotation, keyboard/D-pad and error/confirmation announcements. Record service versions and any blocked journey. |
| Content and language | Scholarly and editorial reviewers clear the exact shipped corpus and verify the 16 verses visually against Tanzil. Native speakers clear each interface locale. Obtain a separate rights decision for each distributed asset and its attribution. Record exact versions and digests in the private decision log. |
| Production candidate and distribution | Owner authorizes the signing plan and enables production packaging only after prerequisites clear. Authorized maintainer then verifies the signed AAB/APK, certificate continuity, upgrade eligibility, exact digests and release notes. Owner clears the store declarations and authorizes the exact version and channel. |

First-query timings collected inside the search implementation characterize index construction on the emulator. Actual search-to-screen time, startup, sustained use, real provider behavior, shared-device privacy, accessibility services and signed-upgrade acceptance remain risks until the applicable device cases pass. The external gate register and private worksheets track the remaining decisions. [Device performance protocol](review/device-performance.md) · [Human acceptance](HUMAN_ACCEPTANCE.md) · [Owner decisions](review/owner-acceptance.md) · [Release gates](RELEASE_GATES.md)

## Internal acceptance package

Use the run attached to the exact head of [PR #8](https://github.com/Erthi-Org/Muslim-Guide/pull/8). Download `TEST-ONLY-debug-apk` for the APK, SHA-256, certificate and build identity, permission report, CycloneDX SBOM, dependency inventory and declared licenses. Download `android-reports` for JVM and Lint, the two instrumentation artifacts for test XML, ADB restart/upgrade reports and real screenshots, and `content-review` for source, language, rights, unit and decision packets. Test-only assessment screenshots belong in the instrumentation artifacts. Consult the [security report](SECURITY.md), [privacy policy](../PRIVACY.md), [third-party notices](THIRD_PARTY_NOTICES.md) and [Arabic and English user guide](USER_GUIDE.md).

### Release notes and signing

Draft 1.0 scope for owner review. Muslim Guide is an offline Android learning guide. Browse the accepted lesson paths, consult source-linked readings, save progress and favorites on the device, and export or restore learning progress through Android’s file picker. Interface languages and accessibility settings follow the workflows above. Finalize these notes against the approved content and exact candidate.

Keep signing material in the owner’s approved private key custody. Before first use, record the responsible maintainer, backup and recovery procedure, signing algorithms, key and certificate fingerprints, and planned app-signing and upload-key custody. After approval, use a controlled release build, verify the package and certificate lineage, test an in-place upgrade from any supported signed predecessor, and archive the AAB/APK digest, associated reports and release notes. Debug keys are disposable and can vary between CI runs.

Before the owner authorizes a Play submission, verify the current Play target API and AAB requirements, App Signing and upload-key plan, support contact, privacy URL, Data Safety disclosures, target audience and applicable Families rules, content rating, accessibility materials, store listing and release notes. Match each declaration to the verified candidate and approved assets. [Release checklist](RELEASE_CHECKLIST.md) · [Distribution gates](RELEASE_GATES.md)
