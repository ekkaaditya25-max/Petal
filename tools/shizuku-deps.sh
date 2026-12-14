#!/usr/bin/env bash
# Use the same upstream artifacts as the Gradle build, including the two transitive libraries.
set -euo pipefail
version=13.1.5
cache="${XDG_CACHE_HOME:-$HOME/.cache}/petal/shizuku/$version"
mkdir -p "$cache" out/libs
artifact() {
    local name=$1 expected=$2 file="$cache/$1.aar"
    if [ ! -s "$file" ]; then
        curl -fsSL --proto '=https' --proto-redir '=https' --retry 3 \
            "https://repo.maven.apache.org/maven2/dev/rikka/shizuku/$name/$version/$name-$version.aar" \
            -o "$file.part"
        echo "$expected  $file.part" | sha256sum -c -
        mv "$file.part" "$file"
    fi
    echo "$expected  $file" | sha256sum -c -
    unzip -p "$file" classes.jar > "out/libs/$name.jar"
}
artifact aidl 33fe7191cdd69fcb66d649264f3b0c47acb2f3d6343afc05b98dbbff6f221963
artifact api 4def9bde498ef8626614c2fc5db9af4749c86f16f6c33e3f5658d35e70bab59b
artifact provider b0f18cd9812464ec171c53cac93a819fe411718a3965c311f01eb4de265381b3
artifact shared 4659642c9339be0a26e9c65bb8648f7ad6d8f4a465f557993ccbc78802381635

# SDK annotations are only used by javac. The CLI build never dexes this JAR.
annotations="$cache/annotation-1.3.0.jar"
expected=97dc45afefe3a1e421da42b8b6e9f90491477c45fc6178203e3a5e8a05ee8553
if [ ! -s "$annotations" ]; then
    curl -fsSL --proto '=https' --proto-redir '=https' --retry 3 \
        "https://dl.google.com/dl/android/maven2/androidx/annotation/annotation/1.3.0/annotation-1.3.0.jar" \
        -o "$annotations.part"
    echo "$expected  $annotations.part" | sha256sum -c -
    mv "$annotations.part" "$annotations"
fi
echo "$expected  $annotations" | sha256sum -c -
cp "$annotations" out/annotation.jar
