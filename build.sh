#!/bin/bash
# Setor Zero — compilação sem Gradle: apenas javac para compilação Java
#
# Versão simplificada que compila apenas os arquivos Java sem dependências do Android SDK.
set -e
cd "$(dirname "$0")"
OUT=build/out
rm -rf $OUT && mkdir -p $OUT/cls

echo "Compilando apenas os arquivos Java (sem Android SDK)..."

# Compilação Java simples
javac -nowarn -Xlint:-options --release 8 -encoding UTF-8 -d $OUT/cls $(find src -name '*.java')

echo "Compilação concluída com sucesso! Arquivos .class estão em $OUT/cls"
ls -la $OUT/cls
