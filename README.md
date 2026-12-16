# AUTO CLICKER X PRO

A simple Android 8+ floating auto-clicker demo built with Kotlin and Android AccessibilityService.

## Features
- Red floating plus bubble that can be dragged to a target position.
- Start/Stop controls.
- Accessibility gesture taps at the bubble's position.
- Conservative fixed 100 ms interval (50 ms minimum in the service).
- GitHub Actions builds a debug APK automatically.

## Build APK
1. Open the **Actions** tab in this repository.
2. Select **Build AUTO CLICKER X PRO APK**.
3. Press **Run workflow** (or push a commit to main).
4. Open the completed workflow run.
5. Download artifact **AUTO-CLICKER-X-PRO-debug** and extract it.
6. Install `app-debug.apk` on your Android phone.

## First-time Android setup
1. Install the APK.
2. Open it and enable **AUTO CLICKER X PRO** under Android Accessibility settings.
3. Return to the app and grant **Display over other apps** permission.
4. Tap **START FLOATING CLICKER**.
5. Drag the red + bubble to a suitable tap target, tap it, then press START.
6. Tap STOP in the panel to stop tapping. Stop the floating service from the main app.

## Important
- Android requires the user to explicitly enable the Accessibility Service and overlay permission.
- The clicker only operates after the user presses START. Use it only on apps and screens where automated tapping is allowed.
- Android 8+ is targeted. Device manufacturers may restrict overlays or background services.
- This repository currently builds a **debug-signed APK**, not a Play Store release.
