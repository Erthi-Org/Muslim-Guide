# Device, accessibility and child-suitability review

Record the tested revision and APK digest, device model/API, orientation, locale, font scale and appearance. Use adult-managed test profiles and synthetic progress. Keep participant details and recordings private.

| Case | Exercise | Acceptance |
| --- | --- | --- |
| A1 | From Home, navigate Library → Sources with TalkBack in Arabic and English. Return to Library and switch to Progress. | Headings, destination names and the current selection are announced in a usable focus order. Attribution, license and review status are reachable. |
| A2 | At 200% font on a small phone, visit Unit review and reopen a reading. Read the step status and verse attribution, then mark the step complete. | Each row has a distinguishable name and state. Text remains reachable; reference order, copy and displayed Quran text match the registered source. The status update is understandable. |
| A3 | On a tablet and in landscape with TalkBack and hardware keyboard, repeat search, review, settings and document selection. Repeat in Urdu RTL and English LTR. | Focus can reach and exit every control. There is no clipping that prevents completion. Record the actual contrast setting and input used. |
| C1 | An adult helps a child use a short activity and recover the previous step from Unit review. | Prompts suit the age group, progress feedback is understandable, and there is no need to enter identifying information. |
| C2 | On a shared device, export synthetic progress, cancel a restore, restore the copy, then clear app learning data. Inspect the app and selected document provider. | Cancelled restore preserves data, confirmed clear removes local learning data and the exported file remains in the chosen location. Review visibility for other device users. |
| D1 | Upgrade Debug v1 to v2 and repeat recovery across process stop and actual document providers. | Existing checkpoints, bookmarks, preferences and completed work survive; rejected imports preserve the last committed state. Record both APK digests. |
| D2 | On supported lower-end hardware, repeat cold and warm launch, lookup and long offline sessions. | Record repeat counts, startup distribution, PSS, ANRs and failures. Assess against a threshold agreed with the owner before grading. |

Use the [decision form](item-decision.md) with the observed focus order and spoken labels. Screenshots from emulators supplement physical-device evidence.
