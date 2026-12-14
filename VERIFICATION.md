# Petal 2.4 preview checks

This preview is available from [downloads](downloads/README.md). The stable release is [Petal 2.2](https://github.com/ekkaaditya25-max/Petal/releases/tag/v2.2.0).

| Item | Verified value |
|---|---|
| Package | app.petal.wall |
| Version | 2.4, code 6 |
| Minimum / target | API 28 / API 36 |
| APK SHA-256 | 40f0b64974da82148e332e9ebcd295c8a9b146c408c1f504dfe06b9edb97f8de |
| Signing certificate SHA-256 | d272518c281fe0a5ae6f8164a16bf06f05b6781ca5006ef233b3841a5692df15 |

The CLI build used JDK 21, Android SDK 36 and Build Tools 36.0.0. APK Signature Scheme v3 passed. The signing certificate matches 2.2. zipalign checked 16 KiB native library and 4 byte alignment. The Rose Paper V2 archive in the APK matched the original bytes. The APK includes the Shizuku library licence.

The compiled manifest requests SET_WALLPAPER, CAMERA and moe.shizuku.manager.permission.API_V23. No Internet, overlay, accessibility or permanent WRITE_SECURE_SETTINGS permission is requested. The SDK provider is guarded by INTERACT_ACROSS_USERS_FULL. The settings helper is a Shizuku user service with fixed actions, and has no exported Android service entry.

## Automated results

- 35 JUnit tests passed with Robolectric API 36 and native graphics. These include document selection, digest persistence, unchanged source bytes, local formula edits and reset, positions, watch clipping, thumbnail comparison, lock surface selection, first-frame clock/date handling, swipe cancellation, shortcuts, Shizuku absence, fixed command validation and recovery with a simulated settings service.
- Six Python tests passed using a simulated ADB target. They check status reads, profile and device selection, backup validation, absent values, interrupted changes, restore and external edits.
- [Kustom interoperability checks](docs/kustom-compatibility.md) cover ten public builds and 55 example exports in addition to the KLCK tests. The tests check for visible rendering and known partial support. They cannot establish exact reproduction of a preset.
- Screenshots use simulated device details and battery levels. Some compiler warnings concern Java 8 compatibility and deprecated Android APIs.

The 2.4 checks cover first-run setup, navigation, reading all eight documents from the APK, cancellation and confirmation of the public GitHub link, opt-in counters, error data minimisation and protected wallpaper references during local cleanup. Files for cloud backup and device transfer are explicitly excluded on Android 12+. The CLI validates the bundled legal copies against their sources. The GitHub connector returned the repository issue search successfully. The app tests open a simulated intent and do not post a message.

## Still unverified

No physical phone was connected. First-wake timing, actual status bar behavior, system date, biometric flow, torch, camera and wallpaper placement on Nothing OS need device testing. Live Shizuku permission, binding, system changes and physical ADB restore have not been exercised on hardware. See [hardware checks](docs/build.md) and [optional controls](docs/system-controls.md).
