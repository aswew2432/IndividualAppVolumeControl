# Individual App Audio Volume Control

A root-required Android app + APatch module for per-app volume control, designed for Android 15 and intended to support older versions where possible.

## Features
- Active playback list with per-app volume sliders.
- Preset list with search, quick actions, and import/export.
- Volume-button overlay with per-app sliders (requires overlay permission).
- Quick settings tile + notification action to open the overlay.
- Manage Apps screen to add presets per profile (work/personal).
- Diagnostics screen with permission and hidden API status.

## Notes
- The app relies on hidden audio APIs to set per-player volume and therefore needs root + privileged installation.
- Volume control is applied per active playback configuration.
- Installed Android package name: `fuck.individualappaudiovolumecontrol.droidvendorssuck`.

## Quick start
- Build the app APK (see `docs/BUILD.md`).
- Install `IndividualAppAudioVolumeControl-apatch.zip` using APatch Manager (or build it with `module/package.sh`).
- APatch installs AndroidPatch Modules below `/data/adb/modules/<module-id>/` and overlays the module's `system/` tree at boot.
- On APatch versions using metamodules, install a compatible mount provider (OverlayFS, Magic Mount, or similar) and reboot before installing this module. Without a mount provider, the privileged APK and permission allowlist will not be applied.

## Status
- Core service, UI controls, diagnostics screen, and APatch module packaging script in place.

## Repository layout
- `app/`: Android app (system/privileged app)
- `module/`: APatch module that installs the app as a system-privileged app
- `docs/`: design, research, and build notes
- `docs/COMPATIBILITY.md`: device testing matrix
- `docs/PRESETS.md`: preset export/import format
- `TODO.md`: prioritized tasks
- `STATUS.md`: current work log
