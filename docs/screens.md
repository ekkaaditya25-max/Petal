# Inside Petal 2.4 preview

[2.4 preview APK](https://github.com/ekkaaditya25-max/Petal/releases/download/v2.4.0-preview.1/Petal-2.4.apk) · [Stable 2.2 APK](https://github.com/ekkaaditya25-max/Petal/releases/download/v2.2.0/Petal-2.2.apk) · [Setup in Hinglish](hinglish.md) · [Project blueprint](blueprint.md) · [Illustrated 2.2 PDF](Petal-blueprint.pdf)

<img src="images/icon.png" width="84" alt="Four pale petals on a plum launcher icon">

The icon uses the app’s [flower vector](../app/src/main/res/drawable/flower.xml) on its [plum background](../app/src/main/res/values/values.xml). The [adaptive icon](../app/src/main/res/mipmap-anydpi-v26/icon.xml) takes the launcher’s mask on a phone. [PNG](images/icon.png) · [SVG](images/icon.svg)

These are app views and wallpaper frames rendered in the Android API 36 simulation. The formula and gesture panels show their full scrolling content. Simulated clocks and battery readings can differ between captures.

## 1. Pick a wallpaper

<p>
  <img src="images/petal.png" width="215" alt="Petal home with the Rose Paper live clock selected">
  <img src="images/screen-still.png" width="215" alt="Still wallpaper mode with a simulated phone clock">
  <img src="images/rose-clock.png" width="215" alt="Rose wallpaper output with both theme dates hidden">
</p>

From left to right, the app shows a live preview, the still option and the first-lock wallpaper frame.

- **Import preset** opens the Android document picker. Start with the included Rose Paper V2 or select an open preset. A partial support label indicates that some content may be unavailable.
- **Tap the picture** to enlarge the preview. In phone-clock mode on supported Android versions you can compare **Lock** and **Home** when separate previews are available. **Done** closes the viewer.
- **Still image → Apply to lock screen** sends only the artwork to Lock. The sample phone clock shown in the preview is left out of the saved image.
- **Live theme → Apply live theme** opens Android’s wallpaper confirmation. Choose Lock when offered. Home + Lock changes both.
- **Info → Clock, shortcuts & preset details** explains the settings. Select **Load Rose Paper** while viewing an imported theme to return to the included preset. **Phone settings** opens the available system settings page.

## 2. Choose which clock to show

<p>
  <img src="images/screen-band.png" width="236" alt="Theme clock on with shading behind the system row">
  <img src="images/screen-live.png" width="236" alt="Theme clock off with a dark area for the simulated phone clock">
</p>

| Control | Effect |
|---|---|
| Theme clock on first lock | On the left, Rose supplies the large digits and drops its two date groups. Android may still show its date. Hide the large system clock in your phone’s settings if supported. |
| Shade behind system row | Darken the top band behind light status text. |
| Theme clock switched off | On the right, Petal leaves space for the phone’s large clock. |
| Shade behind white clock | Darken a larger area so light clock text is easier to see. |

The clock switch is shown for supported live layouts. The shade changes the background. System icons, date and shortcut placement remain under Android’s control.

## 3. Change a text layer

<img src="images/formula-lab.png" width="324" alt="Formula Lab panel editing Display clock, with a 24-hour result and save and restore controls">

1. Open **Formula Lab**. Read the import report for the layer count, canvas size, gestures, supported functions and missing sources.
2. Under **Text layer** choose a layer. On Rose choose **Display clock**. Replace `$df(hh:mm)$` with `$df(HH:mm)$` for a 24-hour clock. Use a layer with letters for plain text.
3. Check the result in the coloured preview box. **Save formula** stores a local override and selects live mode. A date layer may be hidden in the first-lock layout.
4. **Restore original** removes this layer’s override. The original preset is unchanged. Importing it again creates a separate app copy.

Try `$bi(level)$%` for battery or `$if(bi(charging), "Charging", "On battery")$` for a status label. See [all documented examples](../FORMULAS.md). Petal supports a subset of Kustom expressions. Positions, images, fonts and sizes are read from the theme. The app cannot drag layers, replace font files, export edited archives or fetch online weather and AQI.

## 4. Try a swipe and optional buttons

<p>
  <img src="images/shortcuts.png" width="245" alt="Swipe session controls, shortcuts initially off">
  <img src="images/swipe.png" width="236" alt="A separate sample swipe session with all three shortcuts enabled">
</p>

The left panel shows the initial settings. The right example has Camera, Home and Torch enabled. The session is a separate foreground screen. The live wallpaper works on its own.

| Option | What it does |
|---|---|
| Gesture | Use the imported direction automatically, or select up, down, left or right. |
| Camera | Open the system camera app. A locked device uses Android’s secure camera action. |
| Home | Request Android authentication as needed before opening Home. |
| Torch | Toggle the rear light on supported phones. Only this option requests camera permission. |
| Swipe feedback | Use haptic feedback, subject to the phone’s settings. |
| Try gesture | Test motion without unlocking, launching other apps or lighting the flash. |
| Start session | Keep Petal in front and use the power button to lock. Android controls wake behavior. Back exits. |
| Edit phone shortcuts | Open available phone settings. Manufacturer controls vary and the system shortcuts are separate. |

## 5. Compact designs and phone controls

<img src="images/layout.png" width="240" alt="Layout panel for width, placement and background">
<img src="images/system.png" width="240" alt="Optional phone controls with Shizuku disconnected">

Open **Layout** for a KWGT, KOMP or KWCH design. Tap the full preview and then **Source** to compare the embedded thumbnail if available. [System controls](system-controls.md) are independent of the preset. The images are simulated. The illustrated PDFs document 2.2.

## 6. Help and privacy

<img src="images/welcome24.png" width="200" alt="First run guide">
<img src="images/help24.png" width="200" alt="Help and privacy menu">
<img src="images/data24.png" width="200" alt="Local counters enabled for this demonstration">
<img src="images/legal24.png" width="200" alt="Licences and notices">

Open the information icon or **Privacy, terms & support**. Read the included documents offline. The screenshots show simulated panels, with counters explicitly enabled in the example. By default no usage or error counts are stored. The support link confirms before opening the public GitHub page.

## 7. What needs permission?

You can use all the controls above freely. [Ask for written permission](../PERMISSIONS.md) before changing Petal’s code, APK, icon or branding. Check the [privacy policy](../PRIVACY.md) before placing personal text on a lock screen.
