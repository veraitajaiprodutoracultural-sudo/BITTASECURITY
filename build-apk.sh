#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
: "${SDK:?Defina ANDROID_HOME para o Android SDK}"
PLATFORM="$SDK/platforms/android-35/android.jar"
BT="$SDK/build-tools/35.0.0"
if [ ! -f "$BT/aapt2" ]; then BT="$SDK/build-tools/android-15"; fi
test -f "$PLATFORM"; test -x "$BT/aapt2"
mkdir -p build/classes build/dex build/gen
rm -rf build/classes build/dex build/gen; mkdir -p build/classes build/dex build/gen
"$BT/aapt2" compile --dir app/src/main/res -o build/resources.zip
"$BT/aapt2" link -o build/unsigned-base.apk -I "$PLATFORM" --manifest app/src/main/AndroidManifest.xml --java build/gen -A app/src/main/assets --min-sdk-version 30 --target-sdk-version 34 --auto-add-overlay -R build/resources.zip
if command -v javac >/dev/null; then
 javac --release 8 -encoding UTF-8 -classpath "$PLATFORM" -d build/classes $(find app/src/main/java build/gen -name '*.java')
else
 : "${ECJ_JAR:?Instale um JDK ou defina ECJ_JAR}"
 java -jar "$ECJ_JAR" -8 -encoding UTF-8 -classpath "$PLATFORM" -d build/classes $(find app/src/main/java build/gen -name '*.java')
fi
"$BT/d8" --lib "$PLATFORM" --min-api 30 --output build/dex $(find build/classes -name '*.class')
cp build/unsigned-base.apk build/unsigned.apk
(cd build/dex && zip -q -j ../unsigned.apk classes.dex)
"$BT/zipalign" -p -f 4 build/unsigned.apk build/aligned.apk
# A chave fica FORA do projeto. Na primeira vez, ela é criada aqui e a senha é pedida na tela.
KS="${BITTA_KEYSTORE:-$HOME/assinatura-bitta/bittasecurity.jks}"
case "$(cd "$(dirname "$KS")" 2>/dev/null && pwd || echo fora)" in "$PWD"*) echo "Guarde a chave fora da pasta do projeto."; exit 1;; esac
if [ ! -f "$KS" ]; then mkdir -p "$(dirname "$KS")"; echo "Crie a senha da sua chave. Sem ela não dá para atualizar o aplicativo."; keytool -genkeypair -keystore "$KS" -alias bittasecurity -keyalg RSA -keysize 4096 -validity 10950 -dname "CN=BITTASecurity,O=BITTARELLO,C=BR"; fi
"$BT/apksigner" sign --ks "$KS" --ks-key-alias bittasecurity --out build/BITTASecurity-0.3.0.apk build/aligned.apk
"$BT/apksigner" verify --verbose --print-certs build/BITTASecurity-0.3.0.apk
"$BT/aapt2" dump badging build/BITTASecurity-0.3.0.apk | head -12
