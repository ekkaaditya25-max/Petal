# Petal privacy policy

**Effective 14 December 2026 · Android app 2.2 · `app.petal.wall`**

Petal is an offline wallpaper app maintained by [@ekkaaditya25-max](https://github.com/ekkaaditya25-max). This policy covers the signed Petal 2.2 APK in this package. Other apps, forks, file providers and GitHub have their own policies.

## What stays on your device

Petal has no account system or server. The APK requests no Internet permission. It includes no advertising, analytics or third-party crash reporting SDK. Petal does not upload, sell or share your data with the maintainer or advertisers.

| When you use | What Petal processes | Where it goes |
|---|---|---|
| Theme import | The file you choose, preset text and formulas, images, thumbnails and fonts | Android supplies the chosen file. Petal makes a temporary copy and extracts supported contents into app-private storage. |
| Formula Lab and preferences | Edited formulas, local theme IDs, layout choices, gesture direction and shortcut settings | Local files and app preferences |
| Wallpaper and previews | Time, date, time zone, language, display and clock settings, device model, battery and charging state | Computed on the device. Android receives the wallpaper image or renders the live surface and may retain the chosen wallpaper identifier. |
| Other supported formulas | Depending on the theme, Android version and build, device uptime, dark mode, power-saving or lock state, battery temperature and voltage, memory and storage totals | Used locally to calculate values and draw the theme |
| Swipe session | Touch positions, timing and progress | Handled in memory. Android performs authentication. Petal receives a result and never asks for or reads your PIN, password or biometric data. |

**Lock screens are visible to other people.** Review a theme before applying it. Its pictures, text, device label or formula output may appear before you unlock. Never put credentials or other sensitive details in a theme.

## Permissions and Android services

- **Set wallpaper** lets Petal apply a still lock wallpaper. Android controls the live wallpaper picker. The live service is protected by Android's `BIND_WALLPAPER` requirement.
- **Camera** is requested at runtime only if you enable the optional Torch shortcut. Petal uses Android's torch controls. It does not capture, store or transmit photos or video. Denying this permission leaves the rest of Petal available. To revoke it, open Android Settings → Apps → Petal → Permissions → Camera.
- The optional Camera button opens an external camera app through Android. That app handles any photos you take. The Home button uses Android's normal unlock process when required.
- Petal does not request location, microphone, contacts, broad file access, notification access, an accessibility service or permission to draw over other apps. A preset may contain fields for weather, location or other unsupported data. Petal does not fetch those feeds.

A cloud document provider may download a file when you choose it. Your Android system, keyboard, file provider and camera app operate separately from Petal.

## Retention and deletion

Petal keeps local copies to render selected, recent or applied themes. Older unused imports can be removed when you switch themes. Preferences and edits may remain until you clear app storage or uninstall. Petal disables Android app backup in its manifest. Device transfer and system wallpaper behavior depend on Android and the device maker.

To remove Petal data, first select a different wallpaper in Android. Then use **Settings → Apps → Petal → Storage → Clear storage** or uninstall Petal. A still wallpaper can remain in Android until replaced. Your original theme files, downloads and external camera photos are separate. You can delete them in their respective apps.

## Questions and updates

For general questions, use the [Issues tab](https://github.com/ekkaaditya25-max/Petal/issues) on the maintainer’s Petal repository. Issues are public. Keep names, notifications, photos, private themes and device identifiers out of reports. See [security reporting](SECURITY.md) for sensitive issues. This document will be updated here if the app's data practices change.
