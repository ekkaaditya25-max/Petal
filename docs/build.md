# Build Petal

You may build the unmodified source for your own use. [Request written permission](../PERMISSIONS.md) before modifying the app.

Use Android Studio with JDK 17 or 21, Gradle 8.13 and SDK 36, or use the command-line path below. The signed APK was built with the command-line script, JDK 21 and Android build tools 36.0.0. Android Studio can import the Gradle project with a local Gradle distribution.

```sh
export ANDROID_HOME="$HOME/Android/Sdk"
bash build.sh
```

The script uses aapt2, javac, d8, zipalign, apksigner, keytool, OpenSSL, zip and standard shell utilities. Set ANDROID_JAR and BUILD_TOOLS to override the SDK paths. It signs out/Petal.apk with a local key under ~/.petal, generating it on the first build. Keep signing material private. No signing key is distributed with the source. A build signed by a different key cannot update an installed copy in place.

## Tests

Build first. From the project root, use Maven and unzip to prepare Robolectric dependencies on Linux with JDK 21.

```sh
mvn -f tests/pom.xml org.apache.maven.plugins:maven-dependency-plugin:3.8.1:copy-dependencies -DoutputDirectory="$PWD/tests/deps"
for file in tests/deps/*.aar; do unzip -p "$file" classes.jar > "${file%.aar}.jar"; done
bash tests/run.sh
```

Optional SAMPLES points to a directory with Micro.klck, Swipe_Dark.klck and Rose_Paper_HC1000.klck for an additional compatibility run. The Kustom samples are not distributed with the project. The suite uses Robolectric API 36 with native graphics. It does not simulate the Nothing OS compositor, a physical fingerprint reader or OEM-specific picker policies.

## Physical device checks

- Turn off any active KLCK overlay. Apply Rose Paper in Still image mode and verify that the home wallpaper stays in place. Test wake immediately, after one minute, and after a reboot. Check the original phone swipe, PIN and biometrics.
- Try Live theme. Cancel once and confirm that the current wallpaper remains. Apply again, note the destinations actually offered, and check that the clock advances. With the theme clock enabled, check that theme dates stay hidden on the first and second wake. Note any Android date separately. Switch back to phone clock and compare the system bar and fingerprint placement. Test with and without shading.
- Try Swipe session in demo mode. Then start a session, press power, wake and complete the gesture. Verify Android authentication is requested as usual and Back closes the session. With shortcuts enabled test secure camera, flashlight permission denial and grant, pause cleanup, authentication cancellation and Home after a successful unlock.
- Import an unrelated open preset and compare the preview with the original. Check partial support notices before applying. Reverting to the bundled preset is under the information button.

[Release checks](../VERIFICATION.md) · [Architecture](blueprint.md) · [Project home](../README.md)
