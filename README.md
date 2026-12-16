# Patrick Cat

A simple Android app by tandw1: tap the animated red button for a cat dance surprise. The app keeps a play counter on your device and shows a five-second theatrical loading screen (or longer if the video is still preparing). It works offline and requests no permissions.

## Get the APK from GitHub Actions

1. Push this project to GitHub. Open the repository's **Actions** tab and select **Build Android APK**. The workflow runs on pushes and pull requests; you can also start it with **Run workflow**.
2. Open a successful run, download the **patrick-cat-debug-apk** artifact, and unzip it to find `app-debug.apk`.
3. Transfer the APK to an Android device (Android 6.0 or newer) and open it to install. Android may ask you to allow installation from the app you use to open the APK.

The workflow builds a **debug-signed** APK intended for testing, not a Play Store release. Google Play Protect and Android control their own warnings and installation decisions; no app or workflow can guarantee they won't flag or remove an APK. Do not disable Play Protect to install it. For public distribution, build a release signed with your own securely stored key and consider publishing through Google Play. APKs signed with a different key cannot update an existing installation without first uninstalling it.

## Build locally

Install JDK 17, Android SDK Platform 35 and Gradle 8.9, then run `gradle :app:assembleDebug`. The output is `app/build/outputs/apk/debug/app-debug.apk`. The build copies `catdancepatrick.mp4` from the repository root into the app's generated resources.
