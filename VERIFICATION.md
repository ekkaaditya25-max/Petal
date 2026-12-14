# Petal 2.2 release checks

This documentation release reuses the same signed APK as Petal 2.2. The app, permissions and signing certificate are unchanged.

Android SDK Platform 36 and Build Tools 36.0.0. Released APK SHA-256 is aa2b3b1740bd381db21137e72d44879238e1af33fe680b68024715dd70ee2a6e.

- Package app.petal.wall, version code 4, minimum API 28 and target API 36.
- apksigner verified APK Signature Scheme v3. zipalign checked 16 KiB native library and 4 byte alignment. Petal 2.1 and 2.2 signing certificate SHA-256 digests both equal d272518c281fe0a5ae6f8164a16bf06f05b6781ca5006ef233b3841a5692df15.
- SET_WALLPAPER and CAMERA are declared. Torch is an opt-in feature. No network, accessibility or draw-over-other-apps permission.
- The Rose Paper archive in the APK matches the supplied Rose Paper V2 download byte for byte.
- 18 JUnit tests passed under Robolectric 4.16.1 with Android API 36 and native graphics. They cover archive validation and compatibility, layout and rendering, formula edits, live picker handoff and cancellation, static lock-only selection, an Android 16 wallpaper callback, gestures, screen destinations, sampled pixels in the Rose clock region, missing torch permission, a simulated wake cycle, demo safety and shortcut layout. First-lock tests verify time changes between 01:11 and 01:12, the absence of both Rose date groups, simulated wallpaper destination changes, theme persistence, shading and an imported time/date example. Tests check a secure camera intent while locked and Home with a simulated authentication cancellation and success.
- Sample archives were Rose Paper V1, Rose Paper V2, Micro and Swipe Dark. Reading these samples does not guarantee full KLCK compatibility. Screenshots use a simulated device label and battery level.

The build used JDK 21 and the included build.sh with Android SDK 36. The CLI pipeline produced out/Petal.apk and continued through verification and the tests/run.sh stage. The first-lock checks include a simulated initial SurfaceHolder canvas post before the wallpaper destination is known. The screenshot is a simulated wallpaper frame without the phone's system UI.

A physical installation, actual flash operation, system camera, biometric flow, Nothing OS rendering, customisation panel, and first-wake timing have not been verified. See the [device checklist](docs/build.md) for hardware checks.

## Public download verification

The [Petal 2.2 release](https://github.com/ekkaaditya25-max/Petal/releases/tag/v2.2.0) uses [tagged source 91e3966](https://github.com/ekkaaditya25-max/Petal/tree/91e39665655f9584f5cfad66cb6efd805676ab7d). The [upload job](https://github.com/ekkaaditya25-max/Petal/actions/runs/49204642616) checked the APK and PDF before attaching the files to a draft. The maintainer can inspect the job in the run history.

On 14 December 2026, all six release files downloaded successfully without a GitHub login. The APK passed signature verification and matched the SHA-256 above. Each of the 12 files inside the shareable ZIP matched its counterpart in the tagged source.

| Download | SHA-256 |
|---|---|
| [Shareable ZIP](https://github.com/ekkaaditya25-max/Petal/releases/download/v2.2.0/Petal-2.2-Share.zip) | `f31848d3243c5a76d67878a97852249ceec018febac0fdc226d05c782481918f` |
| [Illustrated PDF](https://github.com/ekkaaditya25-max/Petal/releases/download/v2.2.0/Petal-2.2-Blueprint.pdf) | `af90ff44a5b34be4db6866220db294dfa567c0ae85d8040a42e89b8154e4c58c` |
