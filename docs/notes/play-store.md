# Play Store (answers for Google's forms)

Audited 2026-12-28 against Google's policies of that day. They change, so check them again before publishing. Google decides; this isn't a guarantee.

- **Privacy policy URL:** `https://denu-spend.web.app/privacy`. **Delete account URL:** `https://denu-spend.web.app/privacy#delete`. The pages are in `web/denu-spend-public`; publish with `cd web && firebase deploy --only hosting` (free Spark plan).
- **When a screen starts saving something new, change the policy page and this list in the same PR.**
- **Permissions** (merged manifest): internet, network state, camera (asked only when taking a photo). `USE_BIOMETRIC`, `USE_FINGERPRINT` and `READ_GSERVICES` come from Google's sign-in libraries and need no form. No gallery permission: the Android photo picker needs none, and Google rejects `READ_MEDIA_IMAGES` in apps that aren't photo managers.
- **Data safety form:**
  - Collected: name, email address, user IDs; other financial info (balances, debts, allowances); purchase history (logged expenses); other user-generated content (titles and notes). Purpose: app functionality and account management. Required, not optional.
  - Not collected: photos (the file never leaves the phone), location, contacts, usage analytics, advertising ID.
  - Shared: no. Firebase processes it for the app (a service provider).
  - Encrypted in transit: yes. People can ask for deletion: yes, in the app and by email.
  - Before submitting, compare with Firebase's own list: https://firebase.google.com/docs/android/play-data-disclosure
- **Financial features form:** "My app doesn't provide any financial features". Google's page doesn't mention expense trackers, so read the options again when filling it in.
- **Account needs:** a new personal developer account must run a closed test with 12 testers for 14 days before production. Google shows the legal name, country and developer email.
- **What deleting an account removes** is in `profile.md`. Firestore rules were read on 2026-12-28: owner-only for every collection, and every delete is allowed.
- **Rule to tighten (not urgent):** `daily_history` checks the document id but not that its `userId` is the writer's own. Someone could write a day of their own with another person's `userId`; it would show in that person's History and block their account deletion. Fix: also require `request.resource.data.userId == request.auth.uid` on create and update.
