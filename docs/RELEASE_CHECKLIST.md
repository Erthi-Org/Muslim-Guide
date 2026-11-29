# Alpha acceptance and remaining release work

Use the [frozen 1.0 scope and artifact checklist](V1_RELEASE_SCOPE.md) for the first public candidate. The long-term gate register also tracks deferred features.

- [ ] Full human scholarly inspection of every shipped religious text/display and teaching method.
- [ ] Verify exact ownership/private assignment requirements without publishing personal documents.
- [ ] Finish component-by-component notices and dependency verification against independent trusted digests.
- [ ] Native-speaker review of the eight interface translations. These are interface translations, not translations of Quran meanings.
- [ ] Physical Android ARM phones/tablets, 200% font, small screens, landscape, light/dark/high contrast.
- [ ] Real TalkBack navigation and feedback review by blind/low-vision users in RTL and LTR.
- [ ] Offline, storage failure, process death, upgrades, shared-device/child privacy review.
- [ ] Content/source registry with named reviewers stored privately where appropriate; public review status only.
- [ ] Secure release signing and reproducible distribution process; no private signing material in GitHub.

Debug is only for technical testing and is signed with a disposable Debug certificate. Production Gradle packaging is blocked. Debug APK availability does not mean the above gates passed. No real religious lessons are fabricated to fill empty screens.

See [the engineering matrix](FEATURE_PARITY.md) and [content review intake](CONTENT_REVIEW.md) for dated evidence and owners of the remaining checks.

The Android CI evidence distinguishes in-place Debug upgrade and local fixture-based document testing from provider and physical-device acceptance. The human review packet includes the [acceptance worksheet](HUMAN_ACCEPTANCE.md) and the declared-license and checksum inventory for Debug runtime.

The [external gate register](RELEASE_GATES.md) lists decisions, reviewers, tested materials and acceptance criteria for the 13 blocked requirements.
