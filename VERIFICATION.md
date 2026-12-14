# Petal 2.4 preview checks

[Petal 2.4 preview](https://github.com/ekkaaditya25-max/Petal/releases/tag/v2.4.0-preview.1) is available with nine downloadable files. The stable release is [Petal 2.2](https://github.com/ekkaaditya25-max/Petal/releases/tag/v2.2.0).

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

## Public GitHub downloads

The [publication job](https://github.com/ekkaaditya25-max/Petal/actions/runs/49261771655) checked the signed APK, its checksum and the bundled legal documents against [the release source](https://github.com/ekkaaditya25-max/Petal/tree/d0f8270e28f9ed5586faae84ce0696e14c701a62). It downloaded all nine public attachments without authentication, compared each file to the staged copy and checked the digests. The 2.2 stable release was left in place.

| Attachment | Bytes | SHA-256 |
|---|---:|---|
| [Petal-2.4-Licence.txt](https://github.com/ekkaaditya25-max/Petal/releases/download/v2.4.0-preview.1/Petal-2.4-Licence.txt) | 2,593 | `0dc578443078dcf48b7fa94e308d24a6b9232f0aa749c361b0a6058df39aff40` |
| [Petal-2.4-Pack.zip](https://github.com/ekkaaditya25-max/Petal/releases/download/v2.4.0-preview.1/Petal-2.4-Pack.zip) | 14,142,627 | `5d13710eab5102c7510f42a1d65b416cc5d5f0d5813c4391d1c8428011da2fd2` |
| [Petal-2.4-Privacy-and-Licences.html](https://github.com/ekkaaditya25-max/Petal/releases/download/v2.4.0-preview.1/Petal-2.4-Privacy-and-Licences.html) | 62,008 | `59571a558a02ecf2c1b1ee93dcd575ff56938f7a84c275c163c37155da2c2a4a` |
| [Petal-2.4-Privacy.md](https://github.com/ekkaaditya25-max/Petal/releases/download/v2.4.0-preview.1/Petal-2.4-Privacy.md) | 5,677 | `2a7c391d52083a27599ff4aca64efe451c64bd22e6b62ff7144e71d8926901ab` |
| [Petal-2.4-Source.zip](https://github.com/ekkaaditya25-max/Petal/releases/download/v2.4.0-preview.1/Petal-2.4-Source.zip) | 10,626,749 | `a584c0a55acc7e98a1bb117db91d8422331c8ae223651fe2f772fe61524b4800` |
| [Petal-2.4-Terms.md](https://github.com/ekkaaditya25-max/Petal/releases/download/v2.4.0-preview.1/Petal-2.4-Terms.md) | 2,933 | `1d105f2802c28511b97ef049c4a994a932b57bb8c18039cefa0caa55e55a8045` |
| [Petal-2.4.apk](https://github.com/ekkaaditya25-max/Petal/releases/download/v2.4.0-preview.1/Petal-2.4.apk) | 3,650,861 | `40f0b64974da82148e332e9ebcd295c8a9b146c408c1f504dfe06b9edb97f8de` |
| [Petal-2.4.apk.sha256](https://github.com/ekkaaditya25-max/Petal/releases/download/v2.4.0-preview.1/Petal-2.4.apk.sha256) | 80 | `0f5be7f72e915ed096f7a03092e3ea8cccf703efe9c61b696a8b8fd3823a4891` |
| [SHA256SUMS](https://github.com/ekkaaditya25-max/Petal/releases/download/v2.4.0-preview.1/SHA256SUMS) | 614 | `d4c6c3cd3c169bc68066c8f270d8c9273452f705a606f4dc1945bac36cd56fab` |
