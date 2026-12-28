# Legal pages spec (prefix LEG)
The Privacy Policy and Terms pages for DenuSpend, linked from Google's sign-in screen and later from the Play Store.

| ID | Requirement | Why | Status | Proven by |
|---|---|---|---|---|
| LEG-1 | A public Privacy Policy page says what DenuSpend stores, why, where, who processes it, how long, and how to delete it, and every statement matches what the app does. | Google's sign-in screen and the Play Store need it | done | manual: compare with `docs/notes/play-store.md` |
| LEG-2 | A public Terms page says DenuSpend is a personal tracker, not a bank, lender, payment or financial advice service. | sets the right expectation | done | `web/denu-spend-public/terms.html` |
| LEG-3 | The Privacy Policy explains deleting an account in the app, and how to ask for deletion without the app. | the Play Store asks for a way to delete without the app | done | `web/denu-spend-public/privacy.html` "Deleting your account and data" |
| LEG-4 | Both pages read well on a phone, in light and dark mode, and link to each other. | most people open them from the sign-in screen | done | checked in a phone-size browser, light and dark |
| LEG-5 | DenuSpend collects no usage analytics and no advertising ID. | Firebase Analytics was included but never used (user, 2026-12-28) | done | the built APK has no analytics or `AD_ID` |
