# APatch module

Installs the app as a privileged system app and includes the matching `privapp-permissions` allowlist. This package targets APatch's AndroidPatch Module (APM) manager; it is not a Magisk package.

## Install

1. Build the signed modern APK and APatch ZIP using `./gradlew :app:build`, or run `scripts/build-module.sh`.
2. Install `IndividualAppAudioVolumeControl-apatch.zip` from the APatch Manager's module installer. APatch modules are installed through the Manager, not custom recovery.
3. On APatch versions that use metamodules, install and reboot with an OverlayFS, Magic Mount, or other compatible metamodule first. Without a mount provider, the APK and permission XML under `system/` will not be overlaid.
4. Reboot after installing the module so Android scans the APK as a privileged app and applies the permission allowlist.

`module/package.sh` validates the APK package and privileged permission allowlist, packages the module directory, and refreshes the bundled copy used by the app installer.

The module requests `MODIFY_AUDIO_ROUTING`, `INTERACT_ACROSS_USERS`, and `INTERACT_ACROSS_USERS_FULL`. These permissions can be boot-sensitive on enforcing ROMs; test on the target ROM before daily use. `service.sh` logs boot diagnostics and attempts best-effort grants for cross-user permissions, but the real requirement is a successful privileged-app mount and allowlist.
