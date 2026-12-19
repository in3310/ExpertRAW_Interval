# Build notes / 建置說明

This repository contains the Interval additions and patch scripts. Supply your own matching stock Expert RAW 5.0.02.17 as `outputs/ExpertRAW.apk`. The build checks the exact SHA-256 in `outputs/build.ps1`. Start with a clean work directory. The scripts are specific to this build.

本庫收錄 Interval 新增的程式及修改腳本。請將相符的原廠 5.0.02.17 放在 `outputs/ExpertRAW.apk`，雜湊值須符合建置腳本。請使用乾淨的 work 目錄，其他原廠版本需重新對照修改位置。

## Tools / 工具

Use PowerShell 7, Python 3.11 and Java. Place Apktool 2.10.0, Eclipse ECJ with Java 7 source support, Android API 35 android.jar, Android DX and Uber APK Signer 1.3.0 in `work/` as `apktool.jar`, `ecj.jar`, `api.jar`, `dx.jar` and `signer.jar`. Adjust the Windows keytool path in build.ps1 for your Java installation. Keep local.jks and local.pass private and backed up.

使用 PowerShell 7、Python 3.11 與 Java。依上列順序將工具重新命名並放入 work，依環境調整 build.ps1 的 keytool 路徑。自行建置會產生本機簽署金鑰，請妥善備份金鑰及密碼，勿提交至 Git。

## Build from repository root / 從儲存庫根目錄執行

~~~powershell
$ErrorActionPreference='Stop'
$PSNativeCommandUseErrorActionPreference=$true
./outputs/build.ps1
~~~

`Interval.java` manages timing and controls. `Raw.java` handles capture and storage. `patch.py` connects the Samsung callbacks. `pack.py` packages the app. Use `python outputs/verify_dng.py a.dng b.dng` for interval frames and `python outputs/verify_labs.py lab.dng` for Labs files. Labs verification requires FFmpeg with libjxl.

Interval.java 負責計時與控制，Raw.java 負責拍攝及儲存，patch.py 串接三星回呼，pack.py 負責封裝。一般間隔攝影檔案用 verify_dng.py 檢查，實驗室檔案用 verify_labs.py 檢查，後者需要支援 libjxl 的 FFmpeg。

## Repack / 重新封裝

After the first full build, run ./outputs/repack.ps1 to build the min35 APK after Java-only edits. Run the full build again if patch.py or LosslessPreference.smali changes. Release checksums apply to the published APKs, not locally signed builds.

首次完整建置後，若僅修改 Java，可執行 ./outputs/repack.ps1 重新產生 min35 APK。修改 patch.py 或 LosslessPreference.smali 後須重新完整建置。校驗碼適用於發布附件，自行簽署的檔案雜湊值會不同。

## HEIF

The build and repack scripts download AndroidX HeifWriter 1.1.0 from Google Maven, verify the AAR SHA-256 and extract classes.jar with tar. For offline builds, cache the same artifact in work/heif.aar.

建置及重新打包腳本會從 Google Maven 下載 AndroidX HeifWriter 1.1.0，驗證 SHA-256 後以 tar 解開。離線建置時可先放入 work/heif.aar。

Compressed DNG verification requires rawpy (LibRaw). Run python outputs/verify_dng.py separately for the original and its compressed copy and compare the decoded pixel hashes.
