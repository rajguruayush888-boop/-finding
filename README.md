# FINDING — Android Social App Starter

FINDING is a Kotlin + Jetpack Compose Android social app starter with a black-and-gold visual theme and Firebase integration.

## Included now
- Email/password sign-up and sign-in
- Phone OTP authentication flow
- Firebase Firestore text-post publishing
- Starter home feed, explore, create, inbox and profile screens
- Firebase security-rule starting points
- GitHub Actions workflow to build a debug APK

## Important feature status
This is a starter repository, not a finished Instagram/Facebook clone.
- Google sign-in UI and Credential Manager token exchange still need to be configured and completed with your Firebase Web OAuth client ID.
- Photo/video picker and Firebase Storage upload are not included yet.
- Stories, reels playback, real-time chat, likes/comments, follow requests, notifications and production moderation are future implementation tasks.
- The private-account toggle is a UI preview only. Do not publish private user content until follow-request logic and server-side Firestore rules are implemented and tested.
- The example Firestore rules are a restrictive starting point, not a complete production policy.

## Requirements
- Android Studio (Ladybug or newer recommended)
- JDK 17
- Firebase project
- Android device or emulator

## Firebase setup
1. Create a Firebase project at https://console.firebase.google.com/
2. Add an Android app with package name `com.finding.social`.
3. Download `google-services.json` and place it in the `app/` folder. Do not commit this file to a public repository.
4. In Firebase Authentication, enable Email/Password and Phone providers. Configure authorized domains and phone test numbers as appropriate.
5. Enable Cloud Firestore and Firebase Storage.
6. Publish `firestore.rules` in Firestore Rules and `storage.rules` in Storage Rules.
7. For Google sign-in, enable Google provider, add your SHA-1 and SHA-256 fingerprints in Firebase project settings, configure the OAuth consent/client setup, and complete Credential Manager sign-in using the Web client ID. Never put a server secret in the Android app.

## Build locally
Open the project folder in Android Studio and allow Gradle sync. Then choose Build > Build Bundle(s) / APK(s) > Build APK(s).

Or from a terminal with Android SDK and JDK 17:
```bash
gradle assembleDebug
```
APK output:
`app/build/outputs/apk/debug/app-debug.apk`

## Build with GitHub Actions
1. Create a GitHub repository named `FINDING`.
2. Upload the contents of this folder to the repository root.
3. Add `google-services.json` only as a private local file for local builds, or set up a secure CI secret workflow if you later need Firebase-enabled CI builds. It is ignored by `.gitignore`.
4. Open Actions → Build FINDING APK → Run workflow.
5. Download the `FINDING-debug-apk` artifact from the completed workflow run.

Note: this starter currently expects the Firebase config file for Firebase runtime initialization. Do not distribute a public APK until Firebase providers, rules, privacy policy, reporting, blocking, moderation and account deletion have been completed and tested.

## Safety and privacy checklist before public launch
- Provide clear privacy policy and terms.
- Add report, block, mute and appeal flows.
- Add server-enforced private-account follow approvals.
- Restrict direct messages to appropriate audiences and add message controls.
- Add age-appropriate defaults, moderation and abuse-response processes.
- Provide account deletion and data deletion.
- Do not expose phone numbers, email addresses or private profile data publicly.
