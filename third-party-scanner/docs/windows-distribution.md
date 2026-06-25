# Windows Distribution

## Portable Package

The portable Windows package is generated at:

```text
dist/windows/CRA-SBOM-Scanner-Windows-portable.zip
```

It contains:

```text
Start-Desktop.bat
Scan-CLI.bat
scanner-cli/
scanner-desktop/
README-Windows.txt
Build-Windows-Exe.ps1
Build-Windows-Installer.ps1
```

## Desktop App

On Windows, unzip the package and double-click:

```text
Start-Desktop.bat
```

## CLI

```bat
Scan-CLI.bat C:\path\to\app.apk C:\path\to\reports
```

Advanced:

```bat
scanner-cli\bin\scanner-cli.bat scan C:\path\to\app.apk --format all --output-dir C:\reports
```

## EXE Generation

macOS `jpackage` cannot cross-build Windows `.exe` files. To generate native Windows launchers, copy the portable package to a Windows machine with JDK 17+ and run:

```powershell
powershell -ExecutionPolicy Bypass -File Build-Windows-Exe.ps1
```

For an installer:

```powershell
powershell -ExecutionPolicy Bypass -File Build-Windows-Installer.ps1
```

