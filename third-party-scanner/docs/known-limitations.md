# Known Limitations

- APK-only scans cannot always recover exact versions after R8 or ProGuard.
- Flutter AOT builds do not preserve full Pub dependency metadata by default.
- React Native bundles can hide exact npm versions after minification.
- Native `.so` files are currently reported as low-confidence shipped files.
- The first milestone parser intentionally favors deterministic project metadata over heuristic binary recovery.

