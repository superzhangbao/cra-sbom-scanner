# Build And Run

## Environment

The project is pinned to Gradle Wrapper 8.7 and Android Gradle Plugin 8.5.2. Do not use the global Gradle 6.5 installation directly.

Android SDK command-line tools were installed at:

```text
/Users/zhangbao/Library/Android/sdk/cmdline-tools/latest
```

## Android Host

```bash
cd hybrid-demo-app/android
./gradlew :app:assembleDebug
```

## Flutter Module

The local Flutter SDK is 3.0.3. Dependency versions in `flutter_module/pubspec.yaml` are intentionally conservative for this SDK.

```bash
cd hybrid-demo-app/flutter_module
flutter pub get
```

## React Native Module

```bash
cd hybrid-demo-app/rn_module
npm install
npm run bundle:android
```

