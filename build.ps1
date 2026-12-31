# Requires PowerShell 7, JAVA_HOME (17), BT (Android build-tools 35),
# ANDROID_JAR and XPOSED_JAR (API 82) as absolute paths.
$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $true
Set-Location $PSScriptRoot
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
$bt = $env:BT
$cp = "$env:ANDROID_JAR;$env:XPOSED_JAR"
New-Item -Force -ItemType Directory build/classes,build/test,build/gen | Out-Null
& "$bt/aapt.exe" package -f -m -J build/gen -M AndroidManifest.xml -S res -I "$env:ANDROID_JAR"
javac -encoding UTF-8 --release 8 -cp $cp -d build/classes java/Rule.java java/Entry.java java/Clocks.java build/gen/local/clock/dualblack/R.java
javac -encoding UTF-8 --release 8 -cp build/classes -d build/test Test.java
java -ea -cp "build/classes;build/test" local.clock.dualblack.Test
jar cf build/module.jar -C build/classes .
java -cp "$bt/lib/d8.jar" com.android.tools.r8.D8 --min-api 26 --lib "$env:JAVA_HOME" --classpath "$env:ANDROID_JAR" --classpath "$env:XPOSED_JAR" --output build build/module.jar
& "$bt/aapt.exe" package -f -M AndroidManifest.xml -S res -A assets -I "$env:ANDROID_JAR" -F build/base.apk
Set-Location build
& "$bt/aapt.exe" add base.apk classes.dex
& "$bt/zipalign.exe" -f 4 base.apk aligned.apk
if (!(Test-Path local.p12)) {
    $env:KEYPW = [Guid]::NewGuid().ToString('N')
    $env:KEYPW | Set-Content key.txt -Encoding ascii
    keytool -genkeypair -keystore local.p12 -storepass:env KEYPW -alias clock -keyalg RSA -keysize 3072 -validity 10000 -dname "CN=Local Clock"
}
java -jar "$bt/lib/apksigner.jar" sign --ks local.p12 --ks-pass file:key.txt --out DualBlack.apk aligned.apk
java -jar "$bt/lib/apksigner.jar" verify --verbose DualBlack.apk
& "$bt/zipalign.exe" -c 4 DualBlack.apk
& "$bt/aapt.exe" list DualBlack.apk




