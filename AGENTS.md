# Muslim Guide development

- Preserve the offline-first Kotlin and Compose application, Android API 26 minimum, Erthi identity, and all eight UI locales.
- Keep Quran asset bytes unchanged. Check content provenance and review status before inclusion. Preserve the production packaging gate and use Debug for engineering tests.
- Run `python3 tools/verify_foundation.py`, `python3 -m unittest discover -s tools`, and the relevant Android CI checks. Record the exact commit and distinguish human review from automated evidence.
- Record work in `docs/DEVELOPMENT_LOG.md` and update the fixed scope in `docs/FEATURE_PARITY.md`. Keep private reviewer records, credentials, and signing material outside the repository.
- Keep integration changes on feature branches and follow repository pull request protections.
