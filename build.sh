#!/usr/bin/env bash
# Reproducible command-line build with Google's platform 36 and build tools 36.
set -euo pipefail
cd "$(dirname "$0")"
SDK="${ANDROID_HOME:-$HOME/Android/Sdk}"
TOOLS="${BUILD_TOOLS:-$SDK/build-tools/36.0.0}"
PLATFORM="${ANDROID_JAR:-$SDK/platforms/android-36/android.jar}"
M=app/src/main
python3 tools/legal.py --check
rm -rf out
mkdir -p out/{classes,gen,dex}
bash tools/shizuku-deps.sh
sed 's@<manifest @<manifest package="app.petal.wall" android:versionCode="6" android:versionName="2.4" @' "$M/AndroidManifest.xml" > out/AndroidManifest.xml
"$TOOLS/aapt2" compile -o out/res.zip --dir "$M/res"
"$TOOLS/aapt2" link -I "$PLATFORM" -o out/app.apk --manifest out/AndroidManifest.xml --min-sdk-version 28 --target-sdk-version 36 --java out/gen -A "$M/assets" -0 klck out/res.zip
find "$M/java" out/gen -name '*.java' > out/sources
javac --release 8 -encoding UTF-8 -classpath "$PLATFORM:out/libs/*:out/annotation.jar" -d out/classes @out/sources
jar cf out/code.jar -C out/classes .
"$TOOLS/d8" --release --lib "$PLATFORM" --min-api 28 --output out/dex out/code.jar out/libs/*.jar
(cd out/dex && zip -0q ../app.apk classes*.dex)
"$TOOLS/zipalign" -f -P 16 4 out/app.apk out/aligned.apk
KS="${PETAL_KEYSTORE:-$HOME/.petal/signing.p12}"
if [ ! -f "$KS" ]; then
  umask 077
  mkdir -p "$(dirname "$KS")"
  openssl rand -hex 32 > "$KS.pass"
  keytool -genkeypair -dname "CN=Petal Android" -alias petal -keystore "$KS" -validity 10000 -storepass:file "$KS.pass" -keyalg RSA -keysize 3072
fi
"$TOOLS/apksigner" sign --ks "$KS" --ks-pass "file:$KS.pass" --out out/Petal.apk out/aligned.apk
"$TOOLS/apksigner" verify --verbose out/Petal.apk
"$TOOLS/zipalign" -c -P 16 4 out/Petal.apk
