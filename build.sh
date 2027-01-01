# Nawigacja 45 v1.55 - nawigacja motorowerowa + pogoda + widok 3D.
#!/bin/bash
# Budowa reczna: aapt2 -> javac -> d8 -> zipalign -> apksigner.
# Od v4.0 dolacza biblioteki z tools/deps (Car App Library dla Android
# Auto + zaleznosci pobrane z Maven jako AAR/JAR). Gradle w tym
# srodowisku nie dziala (daemon przez localhost socket jest uszkodzony),
# wiec AAR-y linkujemy recznie: zasoby przez aapt2 --extra-packages,
# klasy przez d8.
set -euo pipefail
cd "$(dirname "$0")"
export JAVA_HOME="$PWD/tools/jdk17"
export PATH="$JAVA_HOME/bin:$PATH"
SDK="$PWD/tools/android-sdk"
BT="$SDK/build-tools/34.0.0"
AJAR="$SDK/platforms/android-34/android.jar"
B="$PWD/build"
DEPS="$PWD/tools/deps"
LOCAL_DEPS="$PWD/deps-local"
rm -rf "$B" && mkdir -p "$B/compiled" "$B/gen" "$B/classes" "$B/dex" "$B/libs"

echo "== rozpakowywanie bibliotek (tools/deps) =="
EXTRA_PACKAGES=""
LIB_JARS=""
for aar in "$DEPS"/*.aar "$LOCAL_DEPS"/*.aar; do
  [ -e "$aar" ] || continue
  name="$(basename "$aar" .aar)"
  mkdir -p "$B/libs/$name"
  (cd "$B/libs/$name" && unzip -q -o "$aar")
  if [ -f "$B/libs/$name/classes.jar" ]; then
    LIB_JARS="$LIB_JARS $B/libs/$name/classes.jar"
  fi
  # pakiet biblioteki z jej manifestu (dla klas R)
  pkg="$(grep -m1 -o 'package="[^"]*"' "$B/libs/$name/AndroidManifest.xml" 2>/dev/null | cut -d'"' -f2 || true)"
  if [ -n "$pkg" ]; then
    if [ -z "$EXTRA_PACKAGES" ]; then EXTRA_PACKAGES="$pkg";
    else EXTRA_PACKAGES="$EXTRA_PACKAGES:$pkg"; fi
  fi
done
for jar in "$DEPS"/*.jar "$LOCAL_DEPS"/*.jar; do
  [ -e "$jar" ] || continue
  LIB_JARS="$LIB_JARS $jar"
done
echo "pakiety bibliotek: $EXTRA_PACKAGES"

echo "== aapt2 compile (aplikacja + biblioteki) =="
"$BT/aapt2" compile --dir app/res -o "$B/compiled/app.zip"
COMPILED="$B/compiled/app.zip"
for d in "$B"/libs/*/; do
  if [ -d "$d/res" ] && [ -n "$(find "$d/res" -type f -print -quit)" ]; then
    out="$B/compiled/$(basename "$d").zip"
    "$BT/aapt2" compile --dir "$d/res" -o "$out"
    COMPILED="$COMPILED $out"
  fi
done

echo "== aapt2 link =="
"$BT/aapt2" link -o "$B/app-unsigned.apk" \
  -I "$AJAR" \
  --manifest app/AndroidManifest.xml \
  -A app/assets \
  --java "$B/gen" \
  --extra-packages "$EXTRA_PACKAGES" \
  --auto-add-overlay \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 56 --version-name 1.55 \
  $COMPILED

echo "== aidl (usluga aktualizacji Shizuku) =="
"$BT/aidl" -I app/src -o "$B/gen" app/src/pl/marecki/nawigacja45/IUpdateService.aidl

echo "== javac =="
CP="$AJAR"
for j in $LIB_JARS; do CP="$CP:$j"; done
find app/src "$B/gen" -name '*.java' > "$B/sources.txt"
javac -source 17 -target 17 -encoding UTF-8 -cp "$CP" -d "$B/classes" @"$B/sources.txt"

echo "== R8 (minify) =="
# reguly: wlasne + konsumenckie z bibliotek (Android Auto itd.)
cat app/proguard-rules.pro > "$B/rules.pro"
for f in "$B"/libs/*/proguard.txt; do
  [ -f "$f" ] && cat "$f" >> "$B/rules.pro"
done
java -cp "$BT/lib/d8.jar" com.android.tools.r8.R8 \
  --release --min-api 26 --lib "$AJAR" \
  --pg-conf "$B/rules.pro" \
  --output "$B/dex" \
  $(find "$B/classes" -name '*.class') $LIB_JARS

echo "== pakowanie dex =="
cp "$B/app-unsigned.apk" "$B/app-with-dex.apk"
(cd "$B/dex" && zip -q "$B/app-with-dex.apk" *.dex)

echo "== zipalign =="
"$BT/zipalign" -f -p 4 "$B/app-with-dex.apk" "$B/app-aligned.apk"

echo "== keystore debug =="
if [ ! -f debug.keystore ]; then
  keytool -genkeypair -keystore debug.keystore -storepass android -keypass android \
    -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Android Debug,O=Android,C=US" >/dev/null 2>&1
fi

echo "== apksigner sign =="
"$BT/apksigner" sign --ks debug.keystore --ks-pass pass:android --key-pass pass:android \
  --ks-key-alias androiddebugkey --out "$B/nawigacja-45-v1.55.apk" "$B/app-aligned.apk"

mkdir -p ~/workspace/your_files
cp "$B/nawigacja-45-v1.55.apk" ~/workspace/your_files/nawigacja-45-v1.55.apk

echo "== verify =="
"$BT/apksigner" verify --verbose --print-certs ~/workspace/your_files/nawigacja-45-v1.55.apk
echo "== badging =="
"$BT/aapt2" dump badging ~/workspace/your_files/nawigacja-45-v1.55.apk > "$B/badging.txt"
head -8 "$B/badging.txt"
ls -la ~/workspace/your_files/nawigacja-45-v1.55.apk
