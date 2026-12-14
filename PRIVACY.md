# Petal privacy policy

Effective 14 December 2026 · Petal 2.4 preview · app.petal.wall

Petal is an offline Android wallpaper app maintained by @ekkaaditya25-max. This policy covers the original Petal app. A separate optional computer tool is described below.

## What leaves your phone

Petal has no account, server, ads, Internet permission, remote analytics or crash reporting SDK. The app does not send your themes or usage data to its maintainer. The maintainer does not sell your data or share it with advertisers.

Your Android system, document provider, keyboard, optional Shizuku manager, camera app and browser operate separately. A cloud provider may download a document you select. The support button opens a public GitHub page only after confirmation.

## Imports and wallpaper

When you select a preset, Android gives Petal a read stream. Petal computes a SHA-256 digest of the file and makes a temporary private copy for extraction. Supported artwork, photos in the preset, fonts, thumbnails, formulas, titles and the digest are stored in the app’s private directory. The original file stays unchanged. Petal does not save the document URI or request access to your entire photo library.

Local preferences remember selected and applied themes, layout and formula edits, shortcut choices, gesture settings and whether you have seen the setup guide. When applied, Android receives the wallpaper image or displays a live surface. Android can retain a wallpaper identifier.

Anyone looking at your locked phone may see the pictures, text or information shown by a theme. Preview it before applying. Avoid sensitive information on your lock screen.

## Device data and permissions

Petal uses local time, date, time zone, language, display information, clock settings, device model, battery level and charging state. Supported formulas can also read uptime, power saving, dark mode, lock state, battery temperature and voltage, and memory or storage totals. These values help render the design on the device.

Set wallpaper applies a still lock wallpaper. The system picker handles live wallpaper. The optional swipe session uses touch positions and timing in memory. Android handles authentication. Petal receives the result and never requests your PIN, password, face or fingerprint data.

Camera permission is requested only for the optional Torch control. Petal uses the light and does not capture photos, video or audio. The Camera shortcut opens a separate camera app. To revoke camera access, open Android Settings → Apps → Petal → Permissions.

Petal does not ask for contacts, microphone, precise location, messages, notifications, accessibility access or permission to draw over other apps. It does not request your name, phone number or email to run.

## Optional system controls

Shizuku access is optional and powerful. Petal asks when you choose Connect Shizuku. A local ADB-mode helper receives fixed setting identifiers and validated values for battery percentage, status clock seconds or animator duration. Petal saves prior and attempted values privately for restore. Presets cannot invoke this service. Closing the panel releases the helper. Revoke access in Shizuku when finished.

The separate desktop ADB helper reads the current profile and connection serial on an authorised computer to identify the device. It uses a hash of that serial as the filename for settings backups under ~/.petal-appearance on that computer. It communicates with the phone using ADB. Restore from the same computer and connection. A successful full restore removes that backup.

## Optional local diagnostics

Diagnostics are off by default. If you turn them on, Petal stores aggregate counts of app starts, imports, confirmed wallpaper selections and handled errors by category. There are no timestamps, account identifiers, filenames, captured screens, stack traces or event histories in these counters. They stay in local preferences. Turning diagnostics off erases them. You can also reset them under Help & privacy → Data controls.

## Retention and deletion

Petal keeps selected, recent and applied imports. It can remove older unused copies as you switch themes. Clear unused imports in Data controls to remove unreferenced copies and their local edits. Active, selected and pending themes stay protected. App preferences otherwise persist until you clear storage or uninstall. Android app backup is disabled. On Android 12 and later Petal also asks Android to exclude internal files and preferences from cloud backups and device transfers. Device behavior can vary by manufacturer.

To remove all local app data, restore optional phone settings first with the method you used to change them. Select another wallpaper in Android, then open Android Settings → Apps → Petal → Storage → Clear storage, or uninstall. Android may retain still images and settings until replaced. The original preset, external photos, downloaded files and separate ADB backups are outside Petal storage.

## Support and updates

For general questions or a private contact request, use https://github.com/ekkaaditya25-max/Petal/issues

GitHub is a separate service. Opening it can share normal browser connection information with GitHub. Petal attaches no data or report. Anything you post in a public issue, including your GitHub username, can be seen by others and may remain visible until edited or removed there. Never post private information, device identifiers, security details, screenshots with notifications or personal files. Ask for a private channel if needed.

Material changes will be reflected in a dated policy in the app and release package.
