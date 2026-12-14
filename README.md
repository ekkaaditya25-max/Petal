<p align="center"><img src="docs/images/icon.png" width="92" alt="Petal launcher icon"></p>

# Petal 2.4 preview

**Turn an open Kustom preset into an Android wallpaper with a live clock.** Use the included Rose Paper theme, or open a preset of your own. Petal works offline, without an account, ads or a subscription.

**[Download Petal 2.4 preview APK](https://raw.githubusercontent.com/ekkaaditya25-max/Petal/main/downloads/Petal-2.4.apk)** · [SHA-256](downloads/Petal-2.4.apk.sha256) · [Installation and verification](downloads/README.md) · [All releases](https://github.com/ekkaaditya25-max/Petal/releases)

See the [five-format compatibility report](docs/kustom-compatibility.md), [example presets](examples/) and [optional phone controls](docs/system-controls.md). This preview has passed simulated Android tests. Real-device testing is pending.

Stable release · **[Download Petal 2.2 APK](https://github.com/ekkaaditya25-max/Petal/releases/download/v2.2.0/Petal-2.2.apk)** · [Shareable ZIP with notices](https://github.com/ekkaaditya25-max/Petal/releases/download/v2.2.0/Petal-2.2-Share.zip) · [Release notes](https://github.com/ekkaaditya25-max/Petal/releases/tag/v2.2.0)

[Setup in Hinglish](docs/hinglish.md) · [Screenshots and controls](docs/screens.md) · [App blueprint](docs/blueprint.md) · [Privacy](PRIVACY.md) · [Licence](LICENSE)

Android 9+ · Petal 2.4 preview · `app.petal.wall`

**Free for everyone to use.** Customise themes inside Petal freely. [Ask the maintainer in writing](PERMISSIONS.md) before modifying the app itself.

<p align="center">
  <img src="docs/images/petal.png" width="215" alt="Petal preview with the first-lock clock enabled">
  &nbsp;
  <img src="docs/images/rose-clock.png" width="215" alt="Rose Paper wallpaper with the theme clock and no theme dates">
  &nbsp;
  <img src="docs/images/swipe.png" width="215" alt="Separate foreground swipe session with the calendar and three shortcuts enabled">
</p>

*Simulated examples, from left to right — setup, live wallpaper and a separate swipe session. Android adds its own system elements.*

## Download and use

Anyone can install and use Petal for free on a compatible Android phone. The signed APK is included so you can start without Android Studio or the KLCK app.

1. **Download.** Save [Petal-2.4.apk](https://raw.githubusercontent.com/ekkaaditya25-max/Petal/main/downloads/Petal-2.4.apk) and [verify the file and signer](SECURITY.md). The stable Petal 2.2 release remains available above.
2. **Install.** Open the APK on your phone and follow Android’s installer prompts. The signing certificate matches the original Petal 2.2 release.
3. **Pick a theme.** Try **Rose Paper V2** or tap **Import preset** to import a trusted, unlocked theme. Tap the picture to inspect the preview.
4. **Apply.** Choose **Live theme → Apply live theme**. In Android's picker choose **Lock screen** if offered. **Home + Lock** changes both wallpapers. **Still image → Apply to lock screen** applies static artwork to Lock only.
5. **Wake your phone.** The wallpaper works without starting Swipe session. If another lock screen appears after Android's own unlock, turn off **Lock Screen** in KLCK if it is active. Keep your normal phone security enabled.

## New in 2.4

A skippable welcome guide covers preview and application. Open the information button or **Privacy, terms & support** for the offline legal reader. Find the [privacy policy](PRIVACY.md), [terms of use](TERMS.md), [data safety summary](DATA_SAFETY.md), [licence](LICENSE), and the individual font and library notices in the app. A [single HTML page](docs/privacy.html) includes the same documents.

**Data controls** lets you remove unused imports and their edits while protecting the current selection, pending preview and active wallpapers. Optional aggregate counters start off, remain on the phone and are erased when disabled. **Support on GitHub** asks before opening the public issues page and attaches no data. See the [launch review](docs/launch-checklist.md).

<p align="center">
  <img src="docs/images/welcome24.png" width="200" alt="First run guide">
  <img src="docs/images/help24.png" width="200" alt="Help and privacy">
  <img src="docs/images/data24.png" width="200" alt="Optional local counts enabled for demonstration">
</p>

## Import and appearance tools

- Import one unlocked KLCK, KLWP, KWGT, KOMP or KWCH export. Check the SHA-256 in the information panel for new imports. Tap the preview and then **Source** to see the embedded thumbnail when available.
- Try Dusk, Sorbet, Orbit or Night. **Layout** controls the size, position and backdrop for a widget, component or circular watch design on a phone wallpaper.
- **System** offers optional battery percentage, clock seconds and animation duration via Shizuku. The [computer ADB tool](tools/petal-adb.py) works independently. Restore with the method used to change a setting.

<p align="center">
  <img src="docs/images/dusk.png" width="185" alt="Dusk sunset wallpaper">
  <img src="docs/images/sorbet.png" width="185" alt="Sorbet clock design">
  <img src="docs/images/orbit.png" width="185" alt="Orbit charge ring">
  <img src="docs/images/night.png" width="185" alt="Night watch design">
</p>

## What can I edit?

<p align="center">
  <img src="docs/images/formula-lab.png" width="305" alt="Formula Lab with a 24-hour clock expression, output and restore button">
  &nbsp;&nbsp;
  <img src="docs/images/shortcuts.png" width="245" alt="Gesture direction, optional Camera, Home and Torch shortcuts and swipe feedback">
</p>

- **Formula Lab** lets you choose a text layer, change its text or formula, check the output, save locally and restore the original. Try `$df(HH:mm)$` for a 24-hour clock or `$bi(level)$%` for battery level.
- **Wallpaper controls** switch between still and live, choose the phone or theme clock, and shade the area behind system text. Tap the picture for a larger preview.
- **Swipe session** lets you choose Auto, up, down, left or right. Set Camera, Home, Torch and swipe feedback independently. **Try gesture** runs a demo.
- **The original preset stays intact.** Layer positions, fonts and artwork come from the preset. Petal 2.4 has no drag-and-drop layout editor or preset exporter.

[See all screens and controls](docs/screens.md) · [Illustrated guide in Hinglish (PDF)](https://github.com/ekkaaditya25-max/Petal/releases/download/v2.2.0/Petal-2.2-Blueprint.pdf) · [Formula reference](FORMULAS.md)

## Why Petal exists

The first design was a sheet of white paper over pink roses, with a large black clock. On a Nothing Phone (3a) Lite, waking the phone showed Android’s white time and date over the black digits. A swipe could reveal another themed screen. The design looked right in the editor and wrong at the moment it mattered.

Petal puts the artwork on Android’s wallpaper surface. That lets the renderer draw Rose’s clock in the first frame it supplies, while Android handles authentication. The clock switch gives users a choice when their phone also draws a clock.

| What you want | What to choose |
|---|---|
| Large Rose clock without the theme dates | Enable **Theme clock on first lock**. This is Rose’s default. Hide the large phone clock in device customisation if supported. Android may still show a small time or date row. |
| Android’s clock above live artwork | Turn **Theme clock on first lock** off. Petal leaves room for the phone clock on lock and shared wallpaper surfaces. |
| More contrast behind system text | Enable **Shade behind system row**. This changes the background colour. |
| Custom gestures and shortcuts | Open **Swipe session → Try gesture** to preview. Start a foreground session for actual use. Camera, Home and Torch are optional and initially off. |

**Android controls the date, status icons, fingerprint prompt, navigation and wake timing.** A compact system row may remain. Petal cannot remove it or guarantee which frame the phone presents first.

## How it was built

Petal is a native Java Android app. Its file reader imports a local preset, a small expression engine evaluates supported formulas and Android Canvas draws the result. The included Rose theme goes through the same pipeline as a user import.

```mermaid
flowchart TD
    A["Rose Paper or selected preset"] --> B["Scene · validate and load local assets"]
    B --> C["Adapt · index layers, formulas and gestures"]
    C --> D["Kode · evaluate supported expressions"]
    D --> E["Renderer · draw the layout"]
    E --> F["In-app preview"]
    E --> G["Still lock wallpaper"]
    E --> H["Android live wallpaper"]
    E --> I["Optional swipe session"]
    I --> J["Android authentication"]
```

Read the [app blueprint](docs/blueprint.md) for the source map, design decisions and first-lock rendering sequence. [Formula Lab](FORMULAS.md) explains how to edit a layer. [Build and test](docs/build.md) covers Android SDK setup and local builds.

## Compatibility and testing

Petal reads five open formats with preset.json or komponent.json, including a trailing .zip extension. It supports common text, images, shapes, groups, anchors, selected functions and gestures. Protected presets, online feeds, private notification data and arbitrary theme actions are unsupported. Some effects and calendars may render differently. The unavailable AQI value in Rose is shown as a dash.

The Android API 36 simulation suite passed 35 tests, including first-frame rendering, time changes, wallpaper selection, gesture cancellation and shortcut behavior. Hardware and vendor-specific lock screens still need physical testing. See the [verification record](VERIFICATION.md).

## Privacy and permissions

The APK has no Internet permission. Themes and edits stay on the device. Petal requests camera permission only if you enable Torch. The separate Camera shortcut opens an external camera app. System requests optional Shizuku access when you connect. See the [privacy policy](PRIVACY.md) and [security notes](SECURITY.md).

## Licence

Anyone may download, install and use the original app free of charge under the [Petal licence](LICENSE). You can share the original release unchanged with its notices. The source is available for inspection, building and testing. **Get prior written permission from [@ekkaaditya25-max](https://github.com/ekkaaditya25-max) before modifying Petal**, even for private use. [How to request permission](PERMISSIONS.md).

The bundled Inter and Noto Sans SC fonts keep their [SIL Open Font License terms](THIRD_PARTY_NOTICES.md). Imported themes remain subject to their owners’ terms.

Petal is independent of Kustom Industries and Nothing.
