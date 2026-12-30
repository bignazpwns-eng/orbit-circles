#!/usr/bin/env bash
# Builds the APK and the Play Store bundle. Needs Java 17+, Python 3, curl, zip and unzip (macOS or Linux).
# To sign, set KEYSTORE, KEY_ALIAS and KEY_PASSWORD. Without them the output is unsigned.
set -euo pipefail
cd "$(dirname "$0")"
VERSION=3.1.1; CODE=23
mkdir -p tools build
get() { [ -s "tools/$1" ] || curl -fsSL -o "tools/$1" "$2"; }
get apktool.jar https://github.com/iBotPeaches/Apktool/releases/download/v2.11.1/apktool_2.11.1.jar
get signer.jar https://github.com/patrickfav/uber-apk-signer/releases/download/v1.3.0/uber-apk-signer-1.3.0.jar
get bundletool.jar https://github.com/google/bundletool/releases/download/1.18.1/bundletool-all-1.18.1.jar
R8=${R8_JAR:-tools/r8.jar}
[ -s "$R8" ] || get r8.jar https://dl.google.com/dl/android/maven2/com/android/tools/r8/8.5.35/r8-8.5.35.jar

rm -rf build/*; mkdir -p build/classes build/dex
java -jar tools/apktool.jar d -f -p build/framework -o build/apk_orig base/OrbitCircles-3.0.4-RC5-Preview.apk
python3 patch/patch.py
find src compile-stubs-app compile-stubs-android -name '*.java' > build/sources.txt
javac -nowarn --release 11 -d build/classes @build/sources.txt
java -cp "$R8" com.android.tools.r8.D8 --min-api 31 --release --classpath build/classes --output build/dex build/classes/com/orbitcircles/widget/Trio*.class
java -jar tools/apktool.jar b -p build/framework -o build/unsigned.apk build/apk
cp build/dex/classes.dex build/classes2.dex
(cd build && zip -q -0 unsigned.apk classes2.dex)

case "$(uname)" in Darwin) A=prebuilt/macosx/aapt2_64;; *) A=prebuilt/linux/aapt2_64;; esac
unzip -q -o -j tools/apktool.jar "$A" -d build; AAPT=build/aapt2_64; chmod +x "$AAPT"
"$AAPT" compile --dir build/apk/res -o build/res.zip
"$AAPT" link --proto-format -o build/proto.apk -I build/framework/1.apk --manifest build/apk/AndroidManifest.xml \
  --min-sdk-version 31 --target-sdk-version 36 --version-code $CODE --version-name $VERSION \
  --compile-sdk-version-code 36 --compile-sdk-version-name 16 --auto-add-overlay build/res.zip
mkdir -p build/base/manifest build/base/dex build/base/assets
unzip -q -o build/proto.apk -d build/base; mv build/base/AndroidManifest.xml build/base/manifest/
unzip -q -o build/unsigned.apk classes.dex classes2.dex -d build/base/dex; cp -R build/apk/assets/. build/base/assets/
(cd build/base && zip -q -r ../base.zip .)
java -jar tools/bundletool.jar build-bundle --modules=build/base.zip --output=build/OrbitCircles-$VERSION.aab --overwrite

if [ -n "${KEYSTORE:-}" ]; then
  java -jar tools/signer.jar -a build/unsigned.apk --ks "$KEYSTORE" --ksAlias "$KEY_ALIAS" --ksPass "$KEY_PASSWORD" --ksKeyPass "$KEY_PASSWORD" -o build/signed
  mv build/signed/*.apk build/OrbitCircles-$VERSION.apk
  jarsigner -keystore "$KEYSTORE" -storepass:env KEY_PASSWORD -keypass:env KEY_PASSWORD -sigalg SHA256withRSA -digestalg SHA-256 build/OrbitCircles-$VERSION.aab "$KEY_ALIAS"
else
  echo "No KEYSTORE set: build/unsigned.apk and the .aab are unsigned."
fi
