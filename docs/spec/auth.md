# Auth spec (prefix AUTH)
Google sign-in next to the existing email and password, working the same as DenuAnime.
Also covers Profile actions that ask for a password, which a Google-only account doesn't have.

| ID | Requirement | Why | Status | Proven by |
|---|---|---|---|---|
| AUTH-1 | Tapping the Google button on Login or Register opens the Google account picker, and choosing an account signs the user in. | the button was hidden because it did nothing | done | manual: choose an account → the app opens |
| AUTH-2 | A first-time Google user gets an account without the Register form, with the name, email and photo from Google, then goes through wallet setup like any new user. | one tap, no form | done | manual: new Google account → wallet setup, with name and photo |
| AUTH-3 | Closing the Google picker returns to the same screen with no error message. | cancelling isn't a failure | done | `GoogleSignInTest` "AUTH-3 …"; emulator: closing Google's screen on Login and Register |
| AUTH-4 | While a sign-in is running, the Google button and the email button are both disabled. | a double tap starts two sign-ins | done | `GoogleSignInTest` "AUTH-4 …"; emulator: double tap opens one picker |
| AUTH-5 | A failed Google sign-in (offline, no Google account on the phone, setup or Firebase error) shows a short friendly message with no raw exception text. | same as email login | done | `GoogleSignInTest` "AUTH-5 …"; emulator: airplane mode (Google's own screen) |
| AUTH-6 | Signing out also clears the Google choice, so the next Google sign-in asks which account to use. | the old account must not be reused silently | done | manual: sign out, tap Google → asks which account |
| AUTH-7 | Signing in with Google using the email of an existing email/password account opens that same account, with its transactions and wallets. | no lost data or duplicate accounts | done | manual: existing email account with a transaction, then Google with the same email → same data |
| AUTH-8 | If that existing account's email was already verified, Google is added to it and the password keeps working. | tie the two together | done | manual: same with a verified email → the password still works |
| AUTH-9 | If that existing account's email was not verified, Google takes over: the email becomes verified and the old password stops working. | Google proves who owns the email | done | manual: same with an unverified email → old password refused |
| AUTH-10 | The top bar and Profile show the Google photo, or the current placeholder when there is none or it fails to load. | nicer than an icon | done | `GoogleSignInTest` "AUTH-10 …"; manual: photo shows |
| AUTH-11 | A user with no password deletes their account by choosing their Google account again, then sliding to confirm; choosing a different Google account deletes nothing. | the current delete sheet needs a password they don't have | done | manual: Google-only throwaway: a different account is refused, the right one plus slide deletes |
| AUTH-12 | Profile hides Update password and Update email for a user with no password. | both ask for a password they don't have, and the email belongs to Google | done | `GoogleSignInTest` "AUTH-12 …"; manual: Google-only account → both rows hidden |
| AUTH-13 | A wrong password, or no internet, while deleting an account shows a short friendly message and deletes nothing. | raw Firebase text was shown | done | manual: wrong password in the delete sheet → friendly message |
| AUTH-14 | A wrong password, or no internet, when confirming it's you before changing the password or email shows a short friendly message and changes nothing. | raw Firebase text was shown | done | `FirebaseProfileServiceImpl.reauthenticateUser`; manual: type a wrong password when asked to confirm it's you |
