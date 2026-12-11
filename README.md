# GIF Wake — experimental Android prototype
Native Android Java, Android 9+, Viber only, no internet permission. Import one animated GIF (25 MB maximum), choose 1–10 seconds, preview, grant notification and overlay access, and enable Viber animations. Screen-off events only; group summaries and ongoing notifications ignored; 5-second cooldown. Black background, centered GIF. Tap to dismiss. Notification contents are not read or stored.
## Cloud build
This standalone prototype lives on the gif-wake branch; do not merge it into main. Open Actions → Build Android APK. Download GIF-Wake-debug from a successful run, unzip the artifact and install app-debug.apk. Sideloading may require allowing installation from your browser/file manager. Android may require allowing restricted settings for notification access in App info. Debug signatures on fresh runners may differ; updating may require uninstalling the old APK, which removes saved settings/GIF.
## First device test
1. Open GIF Wake, import a GIF and preview it.
2. Grant notification and overlay access, then enable animations.
3. Leave immediate lock OFF initially. Turn display off and send a Viber message from another device/account. Verify wake, animation and return to lock screen. Test AOD on/off.
4. If immediate lock is wanted, opt in separately. Device-admin lockNow may require PIN/password rather than biometrics afterward. Remove admin access before uninstalling if needed.
## Limitations
Background activity launch, Samsung restrictions, notification ordering (if Viber wakes the screen first), AOD, and exact screen-off behavior require testing. Without optional device admin, the system decides when to sleep. This app does not unlock or bypass the lock screen. No per-app GIF library yet; focus is Viber wake/play. No Gradle wrapper: CI installs Gradle 8.9 directly.
