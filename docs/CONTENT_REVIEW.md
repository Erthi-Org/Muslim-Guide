# Content review | مراجعة المحتوى

Scholarly, linguistic and redistribution review remain open for the existing curriculum. Review each item against its original source, version, rights and displayed form. Record the module or lesson ID, asset digest, reviewer decision, date, unresolved differences and evidence. Keep reviewer identities and correspondence private where appropriate.

## Quran intake

The bundled asset SHA-256 is `08f04afce3d58d22f7e487a7cb2f7c75bb3e20ec43d29164bb70079f0cdf0fd5`. On 2026-11-29 all 16 reference/text pairs matched the 6,236-record Tanzil Uthmani 1.1 download byte for byte within each record, including optional pause characters and tatweel. This includes the exact source representation for 112:1. The reference download SHA-256 was `6933e133dd56db778c801bf738848454e43648105a151e8d84d86a7cae39ec5f`. Review placement, RTL display, pronunciation/accessibility and learner-facing context on devices. [Tanzil download used](https://tanzil.net/pub/download/index.php?quranType=uthmani&outType=txt-2&marks=true&sajdah=true&tatweel=true)

References reviewed technically are 2:43, 2:110, 2:183, 2:201, 7:23, 12:111, 13:28, 14:40, 22:27, 31:13, 33:21, 49:11 and 112:1–4.

Review the 22 original prompts and both language variants in [the activities asset](../app/src/main/assets/learning-activities.json). Capture app screenshots with the tested commit. Use [the registry](CONTENT_REGISTRY.json) for asset hashes and recorded provenance.

## Reviewer packet

The CI artifact `content-review` contains the source registry, licenses, exact bundled texts and prompt assets, all eight interface string sets, curriculum links, and emulator captures with matching API and commit evidence. The artifact is for review. It carries no approval from any institution.

Read the module list in [the engineering matrix](FEATURE_PARITY.md). Use the step IDs in [the lesson paths](../app/src/main/assets/lesson-paths.json) and activity ordering in [the bilingual prompts](../app/src/main/assets/learning-activities.json) to identify the item in a decision. For each module:

1. Compare the exact Quran text and reference with the licensed Tanzil source.
2. Review why each verse appears in its module, what the activities teach, any implications or open jurisprudential questions, and the suitability of the exercise for beginners and children.
3. Review Arabic and English wording separately. Record scope, missing translations and whether each activity and source notice accurately describes its status.
4. Inspect Android screenshots and record any display issues separately from the religious accuracy of the text.
5. Record rights, scholarly and language decisions against the exact asset digest and reviewed revision. Leave unresolved items pending.

The quiz and supplementary pack catalogs remain empty for this review package. Review any future questions, responses, translations and pack resources against their own version and approved record before adding them.

Use the [human acceptance worksheet](HUMAN_ACCEPTANCE.md) for review prompts, decision fields and privacy handling. The Debug runtime check records publisher URLs and POM license declarations. Asset redistribution, actual component notices and human acceptance remain open. Engineering-only synthetic captures remain in the instrumentation artifact.


The archive also contains the [11-unit curriculum map](review/curriculum.json) and [item schema](review/item.schema.json). The map identifies source and rights gaps before new lessons enter review. The companion linguistic, rights and device/child archives carry their own worksheets and SHA-256 manifests for independent handoff.
