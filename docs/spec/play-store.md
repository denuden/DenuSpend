# Play Store spec (prefix PLAY)
What Google Play's policies need from DenuSpend. Audited 2026-12-28.

| ID | Requirement | Why | Status | Proven by |
|---|---|---|---|---|
| PLAY-1 | Choosing a profile photo from the gallery asks for no permission; only taking a photo asks for the camera. | Google allows gallery permissions only for apps like photo managers; this app would be rejected | done | manifest; `MediaPickerHelperCompose.openPhotoPicker`; manual: choose a photo, no permission prompt |
| PLAY-2 | The app declares only permissions it uses: none from unused libraries, and no advertising ID. | fewer questions in Google's review | done | the built APK's permission list |
| PLAY-3 | Privacy Policy and Terms open from Profile and from Sign In and Register. | Google wants the policy inside the app | done | `LegalLinks.kt`, `ProfileButtons.kt`; manual: open each link |
| PLAY-4 | After an account is deleted, its copy on the phone is gone too: offline records, the app's own photo copies and cached images, at the latest the next time the app opens signed out. The photo in the gallery's Denuspend album stays, because it's the user's. | records stay on the phone today | done | `LocalDataCleaner`; manual: delete a throwaway account, reopen the app |
| PLAY-5 | Android doesn't back up the app's data. | money records could come back from a backup after the account is deleted; they're already saved online | done | `android:allowBackup="false"`, `data_extraction_rules.xml` |
| PLAY-6 | If the connection drops while deleting an account, the app says so within 15 seconds and the user can try again. | it can load forever today | done | `FirebaseProfileServiceImpl.awaitOnline`; manual: turn on airplane mode while deleting |
| PLAY-7 | Every Profile row, Delete account included, can be reached in landscape, on a 320 dp phone and with the largest text. | the rows had no room there, so an account couldn't be deleted | done | manual: open Profile in landscape and scroll |
