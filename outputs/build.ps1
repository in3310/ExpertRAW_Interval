# PowerShell 7，從專案根目錄執行，工具放在 work
$ErrorActionPreference='Stop'
$PSNativeCommandUseErrorActionPreference=$true
if((Get-FileHash outputs/ExpertRAW.apk).Hash -ne '42D719C63DF2DD7BD3D7E0B92A5746788262AEE916CEC6A461DFE9EE3328E168'){throw '原檔版本不符'}
if(!(Test-Path work/src/apktool.yml)){java -Xmx1000m -jar work/apktool.jar d -j 2 -p work/framework -o work/src outputs/ExpertRAW.apk}
python outputs/patch.py
java -Xmx1050m -jar work/apktool.jar b -j 2 work/build -o work/code.apk
java -jar work/ecj.jar -1.7 -proc:none -d work/stubs outputs/Image.java
if(!(Test-Path work/heif.aar)){Invoke-WebRequest https://dl.google.com/dl/android/maven2/androidx/heifwriter/heifwriter/1.1.0/heifwriter-1.1.0.aar -OutFile work/heif.aar}
if((Get-FileHash work/heif.aar).Hash -ne '6DC4D498E2763A626C04841E440529846CA50C872C81811AC05B51F0B7451C63'){throw 'HeifWriter checksum'}
New-Item work/heif -ItemType Directory -Force|Out-Null
tar -xf work/heif.aar -C work/heif classes.jar
java -jar work/ecj.jar -1.7 -encoding UTF-8 -proc:none -cp "work/api.jar;work/heif/classes.jar" -d work/classes outputs/Interval.java outputs/Planes.java outputs/Raw.java outputs/LosslessDng.java
java -cp work/dx.jar com.android.dx.command.Main --dex --output=work/classes4.dex work/classes work/heif/classes.jar
python outputs/pack.py
python outputs/min35.py
if(!(Test-Path work/local.jks)){
 $key=[guid]::NewGuid().ToString('N')
 $key | Set-Content work/local.pass
 & 'C:\Program Files (x86)\Java\jre-1.8\bin\keytool.exe' -genkeypair -alias trail -keystore work/local.jks -storepass $key -keypass $key -keyalg RSA -keysize 3072 -validity 10000 -dname 'CN=Local Trail Test'
}
$key=Get-Content work/local.pass
java -Xmx1024m -jar work/signer.jar -a work/trail.apk --skipZipAlign --ks work/local.jks --ksAlias trail --ksPass $key --ksKeyPass $key -o work/signed --allowResign
python outputs/check.py
python outputs/min35.py --verify
Copy-Item work/signed/trail-signed.apk outputs/Interval-5.0.02.17-min35.apk


