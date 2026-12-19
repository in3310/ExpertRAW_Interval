# Run from the project root after building the patched Samsung DEX.
$ErrorActionPreference='Stop'
$PSNativeCommandUseErrorActionPreference=$true
if(!(Test-Path work/heif.aar)){Invoke-WebRequest https://dl.google.com/dl/android/maven2/androidx/heifwriter/heifwriter/1.1.0/heifwriter-1.1.0.aar -OutFile work/heif.aar}
if((Get-FileHash work/heif.aar).Hash -ne '6DC4D498E2763A626C04841E440529846CA50C872C81811AC05B51F0B7451C63'){throw 'HeifWriter checksum'}
New-Item work/heif -ItemType Directory -Force|Out-Null
tar -xf work/heif.aar -C work/heif classes.jar
java -jar work/ecj.jar -1.7 -encoding UTF-8 -proc:none -cp "work/api.jar;work/heif/classes.jar" -d work/classes outputs/Interval.java outputs/Planes.java outputs/Raw.java outputs/LosslessDng.java
java -cp work/dx.jar com.android.dx.command.Main --dex --output=work/classes4.dex work/classes work/heif/classes.jar
$key=Get-Content work/local.pass
python outputs/pack.py
python outputs/min35.py
java -Xmx1024m -jar work/signer.jar -a work/trail.apk --skipZipAlign --ks work/local.jks --ksAlias trail --ksPass $key --ksKeyPass $key -o work/signed --allowResign
python outputs/check.py
python outputs/min35.py --verify
Copy-Item work/signed/trail-signed.apk outputs/Interval-5.0.02.17-min35.apk
