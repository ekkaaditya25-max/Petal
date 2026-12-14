# Asset and dependency notices

## Fonts in Rose Paper V2

The bundled Rose Paper V2 preset is stored as rose.klck. This ZIP archive also contains the two original licence texts in its licenses/ directory. The SIL Open Font License 1.1 continues to govern the following fonts independently of the application code.

GardenText.ttf and GardenSemi.ttf are derived from Inter. The fonts were subsetted, fixed to specific weights, adjusted for metrics and renamed. See the Inter licence for details.
https://github.com/rsms/inter

GardenCalendar.ttf is a subset of Noto Sans SC, fixed to a single weight and renamed. See the Noto Sans SC licence.
https://github.com/notofonts/noto-cjk

Inter's embedded font metadata credits Copyright 2016 The Inter Project Authors. The accompanying licence file credits Copyright 2020 The Inter Project Authors. Both notices are preserved. The calendar font credits Copyright 2014–2021 Adobe, with Reserved Font Name “Source”.

Keep the copyright notices and OFL texts with redistributed copies of the fonts, including modified versions. The fonts cannot be sold by themselves. See the linked terms for the full conditions.

## Theme and artwork

Rose Noire is a custom display font drawn for the project. The Rose Paper layout, clock, icons and paper treatment were assembled for Petal with AI assistance. The rose garden artwork is AI-generated. Decorative lettering in the bitmaps is rendered artwork. The underlying script font files are not shipped. The Petal licence covers the project’s own code, documentation, design and original assets to the extent the contributors hold rights in them. The third-party fonts above retain their OFL terms. No rights in third-party trademarks or imported themes are granted.

KLCK and Kustom are names used to describe file compatibility. Petal is independent of Kustom Industries, Nothing and OpenAI. The original preset metadata includes an AI author label. No affiliation or endorsement is implied. Users keep the rights to their own imported themes and should only redistribute assets they are entitled to share.

## Build and test tools

The Android app uses the platform APIs. The build uses Android SDK tools or the Android Gradle plugin. Robolectric (https://github.com/robolectric/robolectric) and JUnit 4 (https://github.com/junit-team/junit4) are development dependencies declared in tests/pom.xml. Their binaries, Android platform jars and third-party compatibility samples are excluded from this repository and the APK.

## Optional Shizuku integration

The APK includes Shizuku API (https://github.com/RikkaApps/Shizuku-API) 13.1.5 (api, provider, shared and aidl), copyright © 2021 RikkaW, under the MIT licence. The full text is embedded in assets/licenses/Shizuku.txt. Shizuku Manager is separate. The command-line build uses AndroidX annotation 1.3.0 at compile time only.

KLWP, KWGT, KOMP and KWCH identify compatible export formats. Petal examples were created for this project. The Kustom application packages and external test samples are excluded.
