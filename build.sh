#!/bin/sh
# Compila o SoftCode e gera dist/SoftCode.jar (requer JDK 8 ou superior)
set -e
rm -rf build && mkdir -p build/classes dist
javac -encoding UTF-8 -source 8 -target 8 -nowarn -d build/classes src/softcode/*.java
printf "Main-Class: softcode.App\nImplementation-Title: SoftCode\nImplementation-Version: 1.0\n" > build/MANIFEST.MF
jar cfm dist/SoftCode.jar build/MANIFEST.MF -C build/classes .
echo "Pronto: dist/SoftCode.jar"
