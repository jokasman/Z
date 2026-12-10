#!/bin/bash
# Dedinho — compilação sem Gradle: aapt2 -> javac -> d8 -> zipalign -> apksigner (igual ao Setor Zero).
#
# Corre a partir de qualquer pasta; usa a raiz do repositório. Partilha com o Setor Zero as interfaces Gfx e Store
# (src/pt/setorzero/core/Gfx.java e Store.java) e a chave de assinatura (KEYSTORE, KS_PASS, KS_ALIAS).
# Gera build/Dedinho.apk.
set -e
cd "$(dirname "$0")/.."
: "${ANDROID_HOME:?Defina ANDROID_HOME com o caminho do Android SDK}"
KEYSTORE=${KEYSTORE:-release.jks}
KS_ALIAS=${KS_ALIAS:-setorzero}
OUT=build/dedinho-out
rm -rf $OUT && mkdir -p $OUT/cls $OUT/gen $OUT/dex

BT=$(ls -d "$ANDROID_HOME"/build-tools/* | sort -V | tail -1)
AJAR=$(ls "$ANDROID_HOME"/platforms/android-*/android.jar | sort -V | tail -1)
echo "SDK: $BT · $AJAR"

"$BT/aapt2" compile --dir dedinho/res -o $OUT/res.zip
"$BT/aapt2" link -I "$AJAR" --manifest dedinho/AndroidManifest.xml -o $OUT/base.apk --java $OUT/gen $OUT/res.zip --auto-add-overlay
javac -nowarn -Xlint:-options --release 8 -encoding UTF-8 -cp "$AJAR" -d $OUT/cls \
  src/pt/setorzero/core/Gfx.java src/pt/setorzero/core/Store.java $(find dedinho/src $OUT/gen -name '*.java')
"$BT/d8" --release --min-api 26 --lib "$AJAR" --output $OUT/dex $(find $OUT/cls -name '*.class')
cp $OUT/base.apk $OUT/unaligned.apk
(cd $OUT/dex && zip -q -j ../unaligned.apk classes.dex)
"$BT/zipalign" -f -p 4 $OUT/unaligned.apk $OUT/aligned.apk

if [ ! -f "$KEYSTORE" ]; then
  echo "Aviso: $KEYSTORE não existe — a criar uma chave nova."
  keytool -genkeypair -keystore "$KEYSTORE" -storepass "${KS_PASS:?Defina KS_PASS}" -keypass "$KS_PASS" -alias "$KS_ALIAS" \
    -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Setor Zero, C=PT"
fi
"$BT/apksigner" sign --ks "$KEYSTORE" --ks-pass "pass:${KS_PASS:?Defina KS_PASS}" --ks-key-alias "$KS_ALIAS" --out build/Dedinho.apk $OUT/aligned.apk
"$BT/apksigner" verify build/Dedinho.apk && ls -la build/Dedinho.apk
