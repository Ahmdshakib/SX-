# SX Super App + SX Admin Panel

Two separate Android applications in one Android Studio project.

## User App
- Firebase email/password sign-in.
- Device model and Android version display.
- Admin-controlled Device Information, Network Tools and Notification Center switches.
- In-app announcements from Firebase Realtime Database.
- Android 13+ notification permission request after the user taps Allow.
- Accessibility settings shortcut and enabled/disabled status.
- Optional accessibility service deliberately does not inspect screen content or collect messages, passwords, OTPs or notifications.

## Admin App
- Separate admin login; verifies `users/{uid}/role == "admin"`.
- Overview, user list, feature switches, announcement publishing and activity log viewer.
- Feature switches write to `settings/features`.
- Announcements write to `announcements`.

## Firebase setup
1. Copy `firebase-config.properties.example` to `firebase-config.properties` in the project root.
2. Fill in your real Firebase Web API key and Android App ID. Existing values:
   - Project: `get99bet`
   - RTDB: `https://get99bet-default-rtdb.firebaseio.com`
3. Enable Firebase Authentication Email/Password and Realtime Database.
4. Create the admin account in Firebase Authentication. Set `users/{ADMIN_UID}/role` to `admin` from Firebase Console or a trusted Admin SDK. Never allow a client to set its own admin role.
5. Review `firebase-database.rules.example.json`, adapt it, and deploy secure rules.

## Limits
- This is source code, not built APKs. Build APKs in Android Studio.
- Admin can enable/disable app features, but cannot remotely grant Android permissions. Users must grant system permissions themselves.
- Announcements appear in-app. True push notifications when the app is closed need Firebase Cloud Messaging, token registration and a trusted server/Cloud Function; not included here.
- Activity viewer displays only records written under `activity`. No hidden surveillance.
