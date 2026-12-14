# Kustom compatibility in Petal 2.4

**Your files stay unchanged.** Petal asks Android for a read stream. It computes the SHA-256 of the selected bytes while making a temporary private copy. It parses supported assets under generated names, discards the temporary archive and keeps the digest in a private index. The information button shows the digest for new imports. Petal saves formula edits, size, placement and colour choices in its own preferences. Old imports without a digest still open. Reimport creates a separate copy.

Tap the preview and choose **Source** to see an embedded thumbnail when available. A matching hash describes the original archive. Petal draws its own interpretation of the design. The render can differ in typography, spacing, data, animations and gestures. Always check the preview.

## What the formats do

| Input | Petal use | Limits |
|---|---|---|
| KLCK | Lock wallpaper and optional in-app swipe session | The first-lock time layout suppresses theme dates. Android controls system date, icons, authentication and which frame appears on wake. |
| KLWP | Single-page live wallpaper | Selected rotations, groups, text, shapes, series, images and progress. Launcher page transitions and complex animations may differ. |
| KWGT | Resizable design on a wallpaper | Use Layout to move and resize. No Android launcher widget registration. |
| KOMP | Standalone component on a wallpaper | Reads a KomponentModule from komponent.json or preset.json. Host globals and linked components can be absent. |
| KWCH | Round watch design on a phone wallpaper | Uses a square layout inside a circular mask. No Wear OS installation or watch sensor access. |

Open one export at a time, optionally with a trailing .zip extension. If a document provider hides the extension, some hints can be missing. Encrypted and locked exports stay protected. External network feeds, messages, arbitrary commands and actions from a preset cannot reach system controls. Unavailable data may show as a dash or be omitted. Formula Lab lists known limitations.

## Static comparison

The review covered ten Android package builds linked from the Kustom download pages. The comparison used the Android manifest, the ZIP directory, DEX class counts and format strings. The packages were never run or installed. No upstream application code, APKs, commercial content or sample presets are bundled. This is a targeted interoperability review. It does not establish complete coverage of every Kustom app, build or formula.

The four manifest counts are activities, services, receivers and providers in that order. Each marker digit denotes a literal found in DEX data. 1 means preset.json, 2 means komponent.json, 3 means RootLayerModule, 4 means viewgroup_items. Marker presence alone cannot establish execution or file support. Archive counts are top-level package entries matched by suffix, including entries in asset directories.

| Build source | Android package | Version | Manifest | DEX classes | Markers | Sample entries |
|---|---|---|---|---|---|---|
| [Lock editor](https://docs.kustom.rocks/docs/downloads/download-klck/) | org.kustom.lockscreen | 3.82b621115 | 58/21/9/11 | 62053 | 1234 | 2 klck, 16 komp |
| [Wallpaper editor](https://docs.kustom.rocks/docs/downloads/download-klwp/) | org.kustom.wallpaper | 3.82b621115 | 57/21/8/11 | 62384 | 1234 | 9 klwp, 16 komp |
| [Widget editor](https://docs.kustom.rocks/docs/downloads/download-kwgt/) | org.kustom.widget | 3.82b621115 | 58/20/14/11 | 60345 | 1234 | 16 komp, 24 kwgt |
| [Watch face editor](https://docs.kustom.rocks/docs/downloads/download-kwch/) | org.kustom.watchface | 3.77b435216 | 49/23/14/9 | 52195 | 1234 | 16 komp, 6 kwch |
| [Wear companion](https://docs.kustom.rocks/docs/downloads/download-kwear/) | org.kustom.watchface | 0.01b509908 | 12/20/12/8 | 43551 | 1234 | — |
| [Weather companion](https://docs.kustom.rocks/docs/downloads/download-kweather/) | org.kustom.weather | 1.31b518508 | 5/7/3/2 | 21498 | — | — |
| [Konsole](https://docs.kustom.rocks/docs/downloads/download-konsole/) | org.kustom.konsole | 1.47 | 10/9/5/3 | 40719 | — | — |
| [Unread companion](https://docs.kustom.rocks/docs/downloads/download-kunread/) | org.kustom.unread | 1.1 | 1/0/0/1 | 1510 | — | — |
| [Booster](https://docs.kustom.rocks/docs/downloads/download-kbooster/) | org.kustom.booster | 1.1.1 | 4/7/3/3 | 20953 | — | — |
| [APK Maker](https://docs.kustom.rocks/docs/downloads/download-kustom-apk-maker/) | org.kustom.apkmaker | 0.22b020908 | 4/3/1/2 | 7899 | 12 | — |

## Rendering checks

The Android 16 Robolectric run included three external KLCK files plus the included Rose Paper V2. It separately inspected 55 sample exports spanning four other formats. The table tracks whether a 360 × 800 simulated wallpaper had at least one drawn layer and a sampled pixel different from the corner. A changing background or incomplete UI can pass this smoke test. The counts measure basic drawing, not visual fidelity.

| Format | Attempted | Drawn | No visible layers | Protected |
|---|---:|---:|---:|---:|
| KLWP | 9 | 9 | 0 | 0 |
| KOMP | 16 | 3 | 1 | 12 |
| KWCH | 6 | 6 | 0 | 0 |
| KWGT | 24 | 23 | 1 | 0 |

TopNews.kwgt and WeatherDetailsKompakt.komp had no supported visible layers. They depend on protected components or unavailable data. The importer leaves the existing wallpaper in place if no usable compact design is found. Twelve protected components were skipped.

The four original examples in the examples folder test the Android file picker, import digest, private edits, reset, file bytes and preview. No phone, lock-screen firmware, live Shizuku connection or physical ADB connection was involved. See the build guide for the device checklist.

## APK fingerprints for the static comparison

The publisher can replace files behind a download link. Each row below identifies the exact binary inspected, using SHA-256.

~~~
0ea1e31d5004b467d3bce64c1cf4af0bca7c7d60d5c8178814368eb8b6773cb0  klck 3.82b621115
0af1179c14d5801ddb24f4e7620401ea804fa409a9836db1ea3a564654451319  klwp 3.82b621115
481ee09b353028726ce08f59fec3c64d7e80b02e741b125b9c1dbfe3720a0071  kwgt 3.82b621115
c52e67f0a68370a430b9e52610c5f0fa27f5bf9ee471862087b8632e2140bcc2  kwch 3.77b435216
392d3e53fd99e28ef3052b9b2a1821362136b965d447d38a2e071c5d51ae8fdf  kwear 0.01b509908
db52d697af25a20b16cadb7fb68c77ec8b0bac432e93ec2cd216403d01090cf8  kweather 1.31b518508
5d54d030eacb12610a7b2e39fd664207ed9ec3a5aa31d66d08bb008e6d5fe643  konsole 1.47
1f8288fe64a2fce9ffade3ca839a171d97d8b3a2ddd802c1b17487d8590a5d8b  kunread 1.1
ec06d9fc53d9e8de77da91778963c251d5992f613e6f609ca8a944dbcf56b0b1  kbooster 1.1.1
c1c974bfc1d4ebf873e81784d4827329338184d3d3ee2cc59a910ebafbce436a  maker 0.22b020908
~~~
