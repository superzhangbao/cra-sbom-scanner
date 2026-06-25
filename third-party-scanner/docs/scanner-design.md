# ThirdPartyScanner Design

The scanner is split into three modules:

- `scanner-core`: input detection, dependency evidence collection, normalized component model, SBOM exporters.
- `scanner-cli`: command-line interface for CI and repeatable scans.
- `scanner-desktop`: desktop shell for a later drag-and-drop GUI.

## Current Inputs

- Android project directory.
- APK archive.
- AAB archive.

## Current Outputs

- CycloneDX 1.6 JSON.
- SPDX 2.3 JSON.
- Evidence JSON.
- Excel `.xlsx` component workbook.

## CLI

```bash
cd third-party-scanner
./gradlew :scanner-cli:run --args="scan ../hybrid-demo-app --format all --output-dir reports"
```
