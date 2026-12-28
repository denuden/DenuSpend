# CI spec (prefix CI)
Automatic checks on GitHub for every pull request. Releases stay manual: the user builds and signs in Android Studio.

| ID | Requirement | Why | Status | Proven by |
|---|---|---|---|---|
| CI-1 | Every PR to `main` runs the unit tests and builds the debug app on GitHub, and shows pass or fail on the PR. | catches a broken build before merging | done | the PR's own "Android checks" run |
| CI-2 | The check uses a placeholder Firebase file, so no key, keystore or secret is stored on GitHub. | the repo is public | done | `.github/google-services.placeholder.json` |
| CI-3 | The check stores no APK. | an app built with the placeholder can't sign in, and it would use storage | done | `.github/workflows/android.yml` has no upload step |
