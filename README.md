# iGallery | م — Android Gallery

**Version:** 1.0.0 (expanded functional implementation; build verification pending)  
**Application ID:** `com.igallery.m`  
**Minimum Android:** Android 8.0 / API 26  
**Compile / target SDK:** 36  
**Language / UI:** Kotlin, Jetpack Compose, Material 3  
**Architecture:** Activity + ViewModel + Repository + Android MediaStore / app-private storage  
**Build:** AGP 8.13.2, Kotlin 2.3.21, Gradle 8.13, JDK 17

## Project structure

```text
.
├── .github/workflows/build-apk.yml
├── app/
│   ├── src/main/AndroidManifest.xml
│   ├── src/main/java/com/igallery/m/MainActivity.kt
│   ├── src/main/java/com/igallery/m/data/
│   │   ├── Models.kt
│   │   ├── GallerySearch.kt
│   │   ├── GalleryRepository.kt
│   │   └── GalleryViewModel.kt
│   ├── src/main/java/com/igallery/m/security/VaultSecurity.kt
│   ├── src/main/java/com/igallery/m/editor/ImageEditor.kt
│   ├── src/main/java/com/igallery/m/ui/IGalleryApp.kt
│   └── src/test/java/com/igallery/m/data/GallerySearchTest.kt
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

## Features implemented in this source

- MediaStore image indexing; API 26+ storage permission handling and Android 14+ selected-photo access permission.
- Compose gallery with 2/3/4 column grid, photo previews, selected-item mode, name/type/folder search, date ranges, newest/oldest/name/size sorting.
- Offline EXIF GPS coordinate search (numeric coordinates embedded in EXIF only; on Android 10+ the app requests `ACCESS_MEDIA_LOCATION` only when the user enables this search; no geocoding or network lookup).
- Full-screen viewer with pinch zoom, previous/next swipe, favorite, information/EXIF panel, Android Sharesheet, wallpaper action, hide action, and timed slideshow.
- Persistent favorite, app-local hidden and soft-trash states.
- Album creation, rename and deletion; add/copy selected photos to an album; move selected photos between albums; manual item order using up/down controls while inside an album.
- Non-destructive editor: square crop, 90-degree rotation, brightness, contrast, saturation, text overlay, finger drawing, preview/original toggle, and saving edited copies to `Pictures/iGallery`.
- Batch application of the editor's crop/rotation/tone/text settings to selected photos (freehand strokes are not included in batch operations).
- Private vault: files imported through Android document picker are encrypted with AES-256-GCM; key material is generated and stored in Android Keystore; PIN is stored as a PBKDF2-HMAC-SHA256 salted verifier; biometric/device credential unlock is available through AndroidX BiometricPrompt; export decrypts to a user-selected destination.
- Local backup ZIP includes app metadata and encrypted vault blobs; restore imports those files and metadata.
- Theme choices (system/light/dark), language selector (Arabic/English/French), grid size, sort, haptic preference, slideshow duration, and local settings.
- About screen with developer `@mouhamed_ma` and `https://t.me/illctil`.
- Privacy policy link is exactly `https://igallery-m-privacy.mouhamed-support.workers.dev/`.
- Share-with-friends uses `ACTION_SEND` / Android Chooser and includes the app name, channel, and privacy policy.
- No `INTERNET` permission, advertisements, analytics or tracking SDKs are included. Gallery operations are local.

## Important data and security behaviour

- **Hidden** is an app-local visibility flag. It does not move or encrypt the original media file.
- **Trash** is an app-local soft-delete marker. It does not delete the original file. Permanent deletion is a separate Android MediaStore consent request (Android 11 / API 30+). On older Android releases, use the system file manager/gallery for permanent deletion.
- The vault encrypts imported files at rest with AES-GCM. Do not confuse hidden items or the trash with the encrypted vault.
- The vault key is protected by Android Keystore and is device/install scoped. A backup containing encrypted vault files is restorable only where the matching Keystore key remains available. Reinstalling the app, clearing app data, or migrating the ZIP to a different device can make vault ciphertext unrecoverable. Keep independent originals before relying on a backup.
- The PIN verifier is one-way salted PBKDF2-HMAC-SHA256; five incorrect attempts cause a 30-second delay. The vault locks when the app enters the background. Losing the PIN does not provide an account recovery path.
- GPS search matches the numeric latitude/longitude text embedded in EXIF. It does not convert coordinates into city/street names.
- Editor saves a new JPEG copy; the source photo is not overwritten. Large inputs are decoded at a capped preview/edit dimension to reduce memory pressure; very high-resolution originals may therefore be saved from a downsampled editor bitmap.
- Batch editing applies numeric adjustments, rotation/crop and text overlay. Freehand drawing is saved for a single-image edit only.
- Arabic/English/French labels are translated for the primary gallery/navigation/settings flows. Some detailed dialogs and explanatory notices remain Arabic in this baseline.

## GitHub Actions — build APK

The workflow is `.github/workflows/build-apk.yml`. It runs on a push to `main`, pull requests targeting `main`, or manually through `workflow_dispatch`. It installs JDK 17, Gradle 8.13 and Android SDK Platform 36 / Build Tools 36.0.0, then runs unit tests and builds a Debug APK. Android SDK tools are provisioned with `android-actions/setup-android@v4`, and build/test outputs are published with `actions/upload-artifact@v7`. Kotlin 2.3 uses the typed `compilerOptions` DSL for the JVM 17 target.

### Upload the project

You can upload the extracted project tree, or use the ZIP-only method which is easier from a phone.

**Method A — upload the extracted source tree**

1. Download and extract this archive. Enable “show hidden files” so `.github` is visible.
2. Create an empty GitHub repository (for example `iGallery-M`). Do not add a README, license, or `.gitignore` during repository creation.
3. Upload the **contents of the extracted project root** to the repository root. The `.github` folder must remain at the repository root, beside `app`, `build.gradle.kts`, and `settings.gradle.kts`.
4. Commit the files to the `main` branch.

**Method B — phone-friendly ZIP upload**

1. Upload this archive itself to the repository root, keeping the filename `iGallery_M_1.0.0_AndroidStudio_GitHubActions.zip`, then commit it to `main`.
2. In GitHub choose **Add file → Create new file** and enter the path `.github/workflows/build-apk.yml`.
3. Copy the contents of the supplied `iGallery_build_apk.yml` file into the editor and commit it to `main`. The workflow detects the ZIP, extracts the source into the runner, then tests and builds it. This method stores the source ZIP in the repository; the extracted working tree exists during the build job.

### Run and download the APK

1. Open the repository's **Actions** tab. If GitHub displays a message that Actions are disabled, open **Actions → General** and enable actions for the repository.
2. Select **iGallery Android - Test and Build APK**. A push to `main` starts the workflow automatically; you can also press **Run workflow → Run workflow**.
3. Open the latest run. Verify the **Run JVM unit tests** and **Build Debug APK** steps are green.
4. Under **Artifacts**, download the `app-debug.apk` artifact. The workflow publishes the APK as a direct single-file artifact, so no extra source ZIP extraction is needed for the APK itself.
5. Transfer the APK to Android and allow installation from the file manager/browser source when Android asks.

### APK path

`app/build/outputs/apk/debug/app-debug.apk`

This is a **debug-signed** installable APK for testing. A public Play Store release requires release signing with a private keystore and a separate release workflow; do not commit the keystore or passwords to the repository.

## Arabic quick upload guide

See [`UPLOAD_AR.md`](UPLOAD_AR.md) for a phone-friendly, step-by-step GitHub upload and APK download guide.

## Build locally in Android Studio

1. Install Android Studio with Android SDK Platform 36 and Build Tools 36.0.0.
2. Open the extracted project root (the folder containing `settings.gradle.kts`).
3. Set Gradle JDK to 17 and use Gradle 8.13.
4. This archive intentionally relies on the GitHub Actions Gradle installer and does not contain a Gradle Wrapper JAR. For a local command-line build, install Gradle 8.13 and generate a wrapper once with `gradle wrapper --gradle-version 8.13`, then run `./gradlew :app:testDebugUnitTest :app:assembleDebug`.
5. Allow Gradle sync to download Android and Maven dependencies.

## Scope and limitations to review

This is an expanded functional baseline, not a certified release. It does not implement every item in the original brief at production depth: EXIF location search matches numeric coordinates only and does not resolve place names; the editor provides square crop rather than a free-form crop tool; batch editing does not include freehand strokes; some detailed notices remain Arabic in English/French mode; image browsing is for still images (not video); and the visual glass treatment uses translucent Compose surfaces rather than a device-wide real-time blur effect. The current test suite focuses on pure search/filter/sort logic; it is not a full end-to-end UI or device test suite.

## Verification status

The source archive is prepared with a GitHub Actions workflow and JVM tests. This packaging environment did not contain Android SDK / Gradle, so a successful Android build, emulator run, UI test or physical-device test has **not** been verified here. Treat the GitHub Actions result as the first authoritative compile/test result; fix any build errors shown in the run before installation or release.
