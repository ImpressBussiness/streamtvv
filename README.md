# StreamTV — Android TV WebView starter

StreamTV is a configurable Android TV WebView shell. On first launch, enter an HTTP(S) website address. The address is saved locally and opened on subsequent launches. Website content is loaded live, so site-side content changes do not require rebuilding the APK.

## Build the APK

1. Install Android Studio (with Android SDK Platform 35).
2. Open this `StreamTV` folder in Android Studio.
3. Allow Gradle sync to finish.
4. Select **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
5. The debug APK is created at `app/build/outputs/apk/debug/app-debug.apk`.

Install the APK on an Android TV / Google TV device (allow installation from the file manager used to open it).

## Notes

- This is a starter project, not a prebuilt APK.
- It uses Android WebView; compatibility with video playback, DRM, pop-ups, and individual sites varies.
- It accepts only HTTP and HTTPS URLs, disables mixed content and local file access, and does not include ad-blocking or DRM bypass features.
- Android app-level changes require a new APK; website content updates are loaded from the live site.
