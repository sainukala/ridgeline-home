#!/bin/bash
# Builds build/ridgeline-home.apk with the Android SDK and a JDK (17+) only. Nothing is downloaded.
# Your own sounds: set RH_SOUNDS to a folder with click.wav and tick.wav.
# Signing: set RH_KEYSTORE and RH_PASS_FILE for a release; otherwise a throwaway key is made in build/.
set -euo pipefail
cd "$(dirname "$0")"
VERSION_NAME=1.2.0
VERSION_CODE=3
SDK=${ANDROID_HOME:-$HOME/Library/Android/sdk}
TOOLS=$(ls -d "$SDK"/build-tools/* | sort -V | tail -1)
JAR=$(ls -d "$SDK"/platforms/android-*/android.jar | sort -V | tail -1)
JBIN=${JAVA_HOME:+$JAVA_HOME/bin/}

mkdir -p build; rm -rf build/work; mkdir -p build/work/{gen,classes,test,dex}
W=build/work

"${JBIN}javac" -nowarn -d $W/test src/app/ridgelinehome/tv/{Order,Signal}.java test/app/ridgelinehome/tv/OrderTest.java
"${JBIN}java" -cp $W/test app.ridgelinehome.tv.OrderTest

cp -R res $W/res
[ -z "${RH_SOUNDS:-}" ] || cp "$RH_SOUNDS"/{click,tick}.wav $W/res/raw/
"$TOOLS/aapt2" compile --dir $W/res -o $W/res.zip
"$TOOLS/aapt2" link -I "$JAR" --manifest AndroidManifest.xml --java $W/gen --min-sdk-version 26 --target-sdk-version 36 \
    --version-name $VERSION_NAME --version-code $VERSION_CODE -o $W/raw.apk $W/res.zip
"${JBIN}javac" -Xlint:-options --release 11 -classpath "$JAR" -d $W/classes $(find src $W/gen -name '*.java')
"$TOOLS/d8" --release --min-api 26 --lib "$JAR" --output $W/dex $(find $W/classes -name '*.class')
(cd $W/dex && zip -q -X ../raw.apk classes.dex)
"$TOOLS/zipalign" -f -p 4 $W/raw.apk $W/aligned.apk

if [ -n "${RH_KEYSTORE:-}" ]; then
    KEY=$RH_KEYSTORE; PASS=$RH_PASS_FILE
else
    KEY=build/debug.p12; PASS=build/debug.pass
    [ -f $KEY ] || { echo throwaway > $PASS; "${JBIN}keytool" -genkeypair -keystore $KEY -storetype PKCS12 -storepass:file $PASS \
        -alias ridgelinehome -keyalg RSA -keysize 3072 -validity 10000 -dname "CN=Ridgeline Home debug" >/dev/null 2>&1; }
fi
"$TOOLS/apksigner" sign --ks "$KEY" --ks-key-alias ridgelinehome --ks-pass "file:$PASS" --out build/ridgeline-home.apk $W/aligned.apk

# The promise this app makes: it may see the Wi-Fi state and nothing else. Above all, no internet access.
ASKS=$("$TOOLS/aapt2" dump permissions build/ridgeline-home.apk | grep -v '^package:' || true)
if [ "$ASKS" != "uses-permission: name='android.permission.ACCESS_NETWORK_STATE'" ]; then
    echo "FAILED: unexpected permissions: $ASKS"; rm build/ridgeline-home.apk; exit 1
fi
echo "Only the Wi-Fi state permission, no internet: ok"; ls -l build/ridgeline-home.apk
