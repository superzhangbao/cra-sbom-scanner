#!/bin/zsh
cd "$(dirname "$0")/third-party-scanner" || exit 1
./scanner-desktop/build/install/scanner-desktop/bin/scanner-desktop
