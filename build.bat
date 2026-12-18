@echo off
rem Compila o SoftCode e gera dist\SoftCode.jar (requer JDK 8 ou superior)
if exist build rmdir /s /q build
mkdir build\classes
if not exist dist mkdir dist
javac -encoding UTF-8 -source 8 -target 8 -nowarn -d build\classes src\softcode\*.java || exit /b 1
(echo Main-Class: softcode.App& echo Implementation-Title: SoftCode& echo Implementation-Version: 1.0)> build\MANIFEST.MF
jar cfm dist\SoftCode.jar build\MANIFEST.MF -C build\classes . || exit /b 1
echo Pronto: dist\SoftCode.jar
