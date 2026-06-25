# Android CRA SBOM Workspace

This workspace contains a mixed Android demo app and a CRA-oriented SBOM scanner.

## What Has Been Set Up

- Android command-line tools were upgraded under `/Users/zhangbao/Library/Android/sdk/cmdline-tools/latest`.
- Both Gradle projects use Gradle Wrapper 8.7, so the old global Gradle 6.5 installation is not used for normal builds.
- `hybrid-demo-app` contains:
  - A Kotlin Android host app.
  - A Flutter module with Pub dependencies.
  - A React Native module with npm dependencies.
  - A ground-truth `dependency-manifest.json` embedded in the Android APK assets.
- `third-party-scanner` contains:
  - `scanner-core`.
  - `scanner-cli`.
  - CycloneDX JSON exporter.
  - SPDX JSON exporter.
  - Evidence JSON exporter.

## Build The Android App

```bash
cd hybrid-demo-app/android
./gradlew :app:assembleDebug
```

Generated APK:

```text
hybrid-demo-app/android/app/build/outputs/apk/debug/app-debug.apk
```

## Resolve Flutter Dependencies

```bash
cd hybrid-demo-app/flutter_module
flutter pub get
```

The local Flutter SDK is currently 3.0.3 with Dart 2.17.5, so Flutter dependencies are pinned to compatible versions.

## Scan The Project Directory

```bash
cd third-party-scanner
./gradlew :scanner-cli:run --args="scan /Users/zhangbao/Documents/codex-talk01/hybrid-demo-app --format all --output-dir /Users/zhangbao/Documents/codex-talk01/third-party-scanner/reports"
```

Generated files:

```text
third-party-scanner/reports/hybrid-demo-app.cdx.json
third-party-scanner/reports/hybrid-demo-app.spdx.json
third-party-scanner/reports/hybrid-demo-app.evidence.json
third-party-scanner/reports/hybrid-demo-app.components.xlsx
```

## Scan The Built APK

```bash
cd third-party-scanner
./gradlew :scanner-cli:run --args="scan /Users/zhangbao/Documents/codex-talk01/hybrid-demo-app/android/app/build/outputs/apk/debug/app-debug.apk --format all --output-dir /Users/zhangbao/Documents/codex-talk01/third-party-scanner/reports-apk"
```

Generated files:

```text
third-party-scanner/reports-apk/app-debug.cdx.json
third-party-scanner/reports-apk/app-debug.spdx.json
third-party-scanner/reports-apk/app-debug.evidence.json
third-party-scanner/reports-apk/app-debug.components.xlsx
```

## Export Only Excel

```bash
cd third-party-scanner
./gradlew :scanner-cli:run --args="scan /path/to/app.apk --format excel --output-dir reports"
```

The Excel workbook contains:

- `Summary`: total component count, confidence counts, and ecosystem counts.
- `Components`: one row per detected component.
- `Evidence`: one row per evidence item.

## Run The Desktop App

```bash
cd third-party-scanner
./gradlew :scanner-desktop:run
```

The desktop app supports choosing or dragging an APK, AAB, or Android project directory. It exports CycloneDX, SPDX, evidence JSON, and Excel files into the selected output directory.

## Current Milestone Notes

- The Android host builds successfully.
- Flutter dependency resolution succeeds with the local old Flutter SDK.
- Scanner CLI successfully scans both the source project and the generated APK.
- The desktop scanner shell exists in source form but is not included in Gradle settings yet, so the CLI/SBOM core remains fast and stable for the first milestone.
- Native Android currently keeps Hilt as a dependency for SBOM evidence but does not enable Hilt annotation processing, which avoids unnecessary KSP build cost in the fixture app.
