# SODIUM for Android — starter project

This is an Android-native companion implementation based on the uploaded SODIUM V2 desktop project.

## What is included
- Dark SODIUM-inspired mobile interface
- Android WebView browser engine
- Address/search bar
- Back, forward, reload and home actions
- Multiple tabs (tap a tab to switch; long-press a tab to close)
- Quick-access website tiles and News Desk
- Basic bookmarks and browsing history saved on-device

## Build an APK on Linux Mint
1. Install Android Studio (official Android developer site).
2. Open this extracted `SODIUM-Android` folder in Android Studio.
3. Allow Gradle sync and install Android SDK Platform 35 if prompted.
4. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. Android Studio will show the APK location, usually `app/build/outputs/apk/debug/app-debug.apk`.

For a terminal build after Android Studio has installed the SDK and Gradle:
`gradle assembleDebug`

## Important
- This is a new Android-native implementation, not a binary conversion of the PySide6 desktop app.
- The app uses Android System WebView; browsing behavior and compatibility depend on the Android WebView version on the phone.
- This is an early starter build. Test on your own device before sharing.
- A Play Store release needs a signed release build, store listing, privacy policy, and review of Google Play requirements.
