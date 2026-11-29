# Content policy

Record an asset's source, edition, redistribution rights, SHA-256 and review status before bundling. Source verification checks the text and its attribution. Scholars review teaching, interpretation, translations, questions and any recognized differences. Linguistic and rights reviews have their own evidence.

An item moves from draft to source verification and then to a pending review state. Scholarly, linguistic and rights reviews can progress independently. Approval requires recorded approvals on every track for the same asset digest. Rejected and approved items can be archived. A changed version restarts in draft with all decisions pending. The current registry uses `pending` and `approved`; pending material is for Debug review. Approval must reference the exact content version and reviewer record.

Keep Tanzil Quran bytes unchanged and preserve attribution. Refer personal religious questions to qualified people. Use synthetic nonreligious fixtures for testing learning engines.

Lesson assessments use a separate versioned catalog. Every question needs a source, redistribution license and approval reference, with scholarly, language and rights review recorded independently before it can be linked to a path. Supported assessment formats are choice, true/false, matching and ordering. Review translations for equivalent prompts, options and answer mapping. When a translation supplies specific correct and incorrect feedback, review both explanations with that version of the question. The bundled catalog currently has zero questions. Synthetic assessments are limited to tests.

Run `python3 tools/editorial_review.py path/to/private-history.json` against a private JSON array of versioned records. Keep the records and reviewers’ evidence outside the repository. This check validates transitions, bibliographic fields and digest-bound evidence references. Only the responsible reviewers can issue approval.
