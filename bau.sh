#!/bin/bash
# Baut die APK nur mit Ubuntu-Paketen (kein Android Studio nötig):
#   apt install aapt aidl apksigner zipalign dalvik-exchange libandroid-23-java android-sdk-platform-23 default-jdk
set -euo pipefail
cd "$(dirname "$0")"
SDK=/usr/lib/android-sdk/platforms/android-23
rm -rf bau; mkdir -p bau/{gen,cls,dex}
for f in IHandler IKarooExtension IKarooSystem; do
  aidl -Iaidl -p$SDK/framework.aidl -obau/gen aidl/io/hammerhead/karooext/aidl/$f.aidl
done
aapt package -f -m -J bau/gen -M AndroidManifest.xml -S res -I $SDK/android.jar -F bau/roh.apk
javac -nowarn -Xlint:-options -encoding UTF-8 -source 8 -target 8 -bootclasspath $SDK/android.jar -d bau/cls \
  $(find src bau/gen -name '*.java')
dalvik-exchange --dex --min-sdk-version=26 --output=bau/dex/classes.dex bau/cls
(cd bau/dex && zip -q ../roh.apk classes.dex)
zipalign -f 4 bau/roh.apk bau/ausgerichtet.apk
SCHLUESSEL=${SCHLUESSEL:-schluessel.jks}
if [ ! -f "$SCHLUESSEL" ]; then
  keytool -genkeypair -keystore "$SCHLUESSEL" -storepass karoosat -keypass karoosat -alias karoosat \
    -keyalg RSA -keysize 2048 -validity 12000 -dname "CN=Karoo"
fi
apksigner sign --ks "$SCHLUESSEL" --ks-pass pass:karoosat --min-sdk-version 26 --out Eigener-Hintergrund.apk bau/ausgerichtet.apk
rm -f Eigener-Hintergrund.apk.idsig
apksigner verify --verbose --min-sdk-version 26 Eigener-Hintergrund.apk | head -6
ls -l Eigener-Hintergrund.apk
