# FAHED CLIENT Android prototype (source)

This is an early Android overlay prototype, not a finished Minecraft mod and not an already-built APK.

## Included
- Android launcher screen with an overlay-permission step.
- Floating FAHED corner button.
- Tap the button to open/close the Main Window.
- 50 category headings and 1,000 ON/OFF switches (the feature names are placeholders).
- Turning a switch ON creates a draggable demo widget near the centre of the screen; turning it OFF removes it.
- Switch states and widget positions are saved locally.

## Important limits
- The 1,000 switch labels are placeholders, not the final detailed feature catalogue.
- Demo widgets are visual overlays. They do not read Minecraft data or change gameplay.
- Android overlay permission must be granted by the device owner.
- HONOR Pad 10 / Android 16 behaviour has not yet been tested.
- This source has not been compiled into an APK in this environment.

## Build an APK using GitHub Actions
1. Create a GitHub repository and upload the contents of this project folder (`fahed_client_android`) to the repository root. Keep the `.github/workflows/build-apk.yml` file.
2. Open the repository on GitHub and select **Actions**.
3. Choose **Build FAHED CLIENT APK** and press **Run workflow** (or push to the `main` branch).
4. Wait for the workflow to finish. A green check means the build completed.
5. Open the completed workflow run, scroll to **Artifacts**, and download `FAHED-CLIENT-debug-APK`.
6. Extract the downloaded artifact ZIP. It contains `app-debug.apk`.
7. Only install it on your own tablet if you trust the source and Android shows the expected app name. Android may ask permission to install apps from the browser/files app.

## Build locally
Open this folder in Android Studio, allow Gradle sync, then choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**. Android SDK 35 and internet access for dependencies may be required.
