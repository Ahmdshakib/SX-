# SX APP CHANGER — Android Studio starter

This project contains two Android application modules:

- `:app` — SX App Changer (applicationId `com.firebdtour.bd`)
- `:admin` — SX Admin Panel (applicationId `com.sxapp.admin`)

Both modules use Firebase Android SDK dependencies. The User app uses the supplied `google-services.json` for Firebase project **firebdtour**. The Admin module initializes the same Firebase project using the values in that supplied file.

## Important current scope

This is a source-code starter/demo, not compiled APKs. It currently:

- shows a premium dark/gold UI;
- performs Firebase anonymous sign-in;
- writes only the User app's own device status under `/sxappchanger/devices/{uid}`;
- opens Android's Notification Access settings screen when the user taps the permission button;
- shows Admin connection status and explains the secure pairing requirement.

It does **not** collect notification contents, stream a screen, or remotely control the phone. Those features require explicit Android consent, visible foreground indicators, secure one-time device pairing, and a trusted backend. Do not enable public read/write database rules.

## Build

Open this folder in Android Studio (recent version with Android Gradle Plugin 8.7.3 support), allow Gradle sync, then:

- Build > Build Bundle(s) / APK(s) > Build APK(s) for `app`;
- select the `admin` run configuration/module and build its APK separately.

The current execution environment did not have Android SDK/Gradle installed, so APK compilation was not performed here.

## Database rules

The starter writes only the signed-in user's own UID node. A secure production deployment should start with deny-by-default rules and add narrowly scoped rules after implementing trusted pairing. Example baseline:

```json
{
  "rules": {
    ".read": false,
    ".write": false
  }
}
```

Do not use open rules such as `.read: true` or `.write: true`.

## Build APKs in GitHub Actions (no Android Studio on your phone needed)

This repository includes `.github/workflows/build-apks.yml`. After the project is pushed to a GitHub repository, the workflow builds both debug APKs automatically on a GitHub-hosted Android build machine.

1. Connect the GitHub integration in ChatGPT so the repository can be created/published with your approval, or upload this project ZIP to a new GitHub repository.
2. Push the project to the `main` or `master` branch (or run the workflow manually from the Actions tab).
3. Open the repository's **Actions** tab, select **Build SX APP CHANGER APKs**, and open the successful run.
4. Download the `SX-APP-CHANGER-APKs` artifact ZIP. It contains `SX-App-Changer-debug.apk` and `SX-Admin-Panel-debug.apk`.

These are debug/test builds, not Play Store release builds. The current apps are starter demos: the User app reports its own Firebase status and opens Android Notification Access settings; the Admin app shows Firebase connection status. They do not yet implement notification-content forwarding, live screen streaming, remote control, or secure device pairing. Those require additional consent-based implementation and backend authorization.
