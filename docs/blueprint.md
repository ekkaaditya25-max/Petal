# The Petal blueprint

[Illustrated Hinglish PDF](Petal-blueprint.pdf) · [Project home](../README.md) · [Build from source](build.md) · [Formula examples](../FORMULAS.md) · [Test record](../VERIFICATION.md)

## The design problem

Rose Paper started with a specific composition. A bold clock occupies the white paper at the top, a small set of instruments sits below it and a torn paper edge reveals pink roses. On a Nothing Phone (3a) Lite running Android 16, the system clock could overlap the theme clock. With a second lock-screen app running, one swipe could lead to another lock screen.

The goal became a single wallpaper that looks right as soon as the phone wakes. The design had to keep the phone’s normal PIN, fingerprint and face unlock. Three decisions followed.

1. Let Android own the wallpaper surface. Petal does not need an overlay permission or an activity launched on each wake.
2. Choose a clock layout **before** drawing. A shared Home + Lock wallpaper may use a single buffer. Waiting for an unlock event would be too late to prevent a duplicate first frame.
3. Keep gesture experiments separate. An optional foreground activity can animate a swipe and ask Android to dismiss its keyguard. Normal wallpaper use needs no second gesture.

## How the design evolved

| Version | What changed | Why |
|---|---|---|
| 2.0 | Local KLCK import, live and still wallpaper paths, Formula Lab and a foreground swipe session | Make a preset usable outside the editor and let Android handle security. |
| 2.1 | Reserve the main time area for Android when a wallpaper includes Lock, add optional shading and individually controlled shortcuts | Avoid two large clocks competing for one position. |
| 2.2 | Add **Theme clock on first lock**. With Rose, remove the Chinese date and five-day calendar while keeping the theme clock. | A phone with its main clock hidden can show Rose’s time on the first frame Petal supplies. The upper gap accommodates a remaining compact system row. |
| 2.3 preview | Read five Kustom formats, show embedded thumbnails, fit compact designs and expose optional appearance settings. | Keep the input stream read-only and phone settings separate from presets. |
| 2.4 preview | Add a skippable guide, a local document reader, storage controls and opt-in counters. | Make the app understandable and auditable on an offline device. |

## Map of the code

Petal uses the Android SDK, Java and Canvas. The release targets API 36 and supports API 28 onward. All source below lives in `app/src/main/java/app/petal/wall/`.

| Stage | Where to read | Responsibility |
|---|---|---|
| Select and preview | [MainActivity](../app/src/main/java/app/petal/wall/MainActivity.java), [ArtworkView](../app/src/main/java/app/petal/wall/ArtworkView.java) | Launch the system document picker, load previews off the UI thread, remember per-theme choices and present a wallpaper destination. |
| Help & privacy | HelpCenter, Diagnostics, tools/legal.py | Present setup, read bundled policies, confirm public support links, and keep optional counters separate from themes. |
| Appearance | SystemControls, Appearance, PetalSettingsService | Handle manual permission, a restricted local service and restore records. The standalone computer helper keeps a separate backup. |
| Fit designs | PresetKind, WidgetFit, Series | Fit a widget, standalone component or circular watch layout into a phone wallpaper. |
| Import | [Scene](../app/src/main/java/app/petal/wall/Scene.java) | Copy the selected file, parse its ZIP and JSON, validate paths, store assets under generated names and track selected and applied themes. |
| Adapt | [Adapt](../app/src/main/java/app/petal/wall/Adapt.java) | Index editable text, animation rules, gestures and unsupported functions. Apply saved local text overrides. |
| Calculate | [Kode](../app/src/main/java/app/petal/wall/Kode.java), [NativeFunctions](../app/src/main/java/app/petal/wall/NativeFunctions.java) | Evaluate a bounded set of expressions against local values. Track date and time reads separately. |
| Lay out and draw | [LockLayout](../app/src/main/java/app/petal/wall/LockLayout.java), [Renderer](../app/src/main/java/app/petal/wall/Renderer.java) | Choose visible layers, calculate anchor positions, measure text and draw a 720-unit portrait design on the available surface. |
| Keep time | [PetalWallpaper](../app/src/main/java/app/petal/wall/PetalWallpaper.java) | Run a WallpaperService engine, refresh the surface on relevant changes and stop the timer while hidden. |
| Edit and interact | [Workbench](../app/src/main/java/app/petal/wall/Workbench.java), [Motion](../app/src/main/java/app/petal/wall/Motion.java), [SwipeActivity](../app/src/main/java/app/petal/wall/SwipeActivity.java), [Shortcuts](../app/src/main/java/app/petal/wall/Shortcuts.java) | Check formulas, map touch regions, animate supported actions, route enabled shortcuts and ask Android to authenticate. |

## What happens after Apply

```mermaid
sequenceDiagram
    participant U as User
    participant P as Petal
    participant A as Android picker
    participant W as Wallpaper engine
    U->>P: Choose theme clock and tap Apply
    P->>P: Stage theme ID and layout
    P->>A: Request live wallpaper preview
    A->>W: Create preview
    W->>W: Load preset and draw the selected layout
    alt User confirms
        U->>A: Select destination
        A->>W: Apply wallpaper
        W->>W: Store choice and render visible frames
    else User cancels
        U->>A: Close preview
        A-->>P: Cancel selection
        P->>P: Discard pending choice
    end
```

On Android 16, Petal can persist the selected variant through `WallpaperDescription`. It also keeps a local preference for devices that use the older picker flow. The first-lock clock choice stays consistent across unreported, lock-only, shared and home-only destination flags. In phone-clock mode, a separate Home surface can show the complete theme on Android 14 or newer.

A still wallpaper follows a shorter path. Petal renders a bitmap, limits the output to about 4.9 megapixels, then calls `WallpaperManager.setBitmap` with `FLAG_LOCK`. A sample Android clock appears only in the preview.

## A frame at 01:11

1. The bundled [Rose Paper V2](../app/src/main/assets/rose.klck) supplies the Garden image, paper artwork, fonts, instruments and layer positions. The custom Rose Noire font contains clock digits. The illustration and app were developed with AI assistance. See the [asset notices](../THIRD_PARTY_NOTICES.md).
2. In the first-lock layout, Petal skips Rose’s upper date and mini-calendar groups. The clock expression `$df(hh:mm)$` supplies the time. A separate expression, `$bi(level)$%`, supplies battery level. A missing AQI value becomes a dash.
3. Canvas lays out the remaining layers. The large black time sits below the area used by the compact system row. No swipe prompt is added to the wallpaper by Petal.
4. At 01:12 the visible engine renders a new frame. A test fixes the other inputs and checks that the time changes while the lower design stays in place. Other presets that use recognized seconds formats may request one-second updates.

## What can fail

- **The theme is protected or too large.** The importer rejects protected archives and enforces limits including 80 MiB input, 120 MiB of extracted assets, 800 entries, 3 MiB of JSON and 900 modules. Use a trusted, unlocked export.
- **Some content is missing.** Formula Lab lists detected functions and unsupported sources. Complex animations, remote data and some typography are approximate or unavailable. A combined time-and-date field may be removed as one layer. Dates painted into an image remain part of the image.
- **A small date still appears.** Android can draw a compact time or date over the wallpaper. Petal cannot remove system UI. Turn off the theme clock if the phone always supplies a large one.
- **The phone asks for credentials.** This is normal Android authentication. A cancelled request keeps the device locked.

## How to verify a change

Before changing Petal, [request permission](../PERMISSIONS.md). For verification, use the [build instructions](build.md) and [test suite](../tests/PetalTest.java). For a clock change, inspect the service’s first canvas submission before the destination flags arrive. Then try Lock and Home + Lock, cancel the picker once and test the minute transition. For a gesture change, test the demo, locked camera route and a cancelled Home request. Check the result on a physical phone before making device-specific claims.
