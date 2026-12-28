**正體中文** · [English](README.en.md)

# Expert RAW Interval

[下載 APK](https://github.com/in3310/ExpertRAW_Interval/releases) · [建置](BUILD.md) · [更新紀錄](CHANGELOG.md)

Interval 為三星 Expert RAW 加入間隔攝影，可與原廠 App 共存。逐張儲存照片，方便後續製作縮時影片或星軌。

**RAW 無損壓縮** 可節省約一半的 RAW 儲存空間。預設開啟，可在「設定 → 相片 → RAW 無損壓縮」中關閉。

**RAW 暗角校正與 RAW 畸變校正** 預設都開啟。可在「設定 → 相片」的「RAW 無損壓縮」下方分別關閉。關閉後，新拍的 Interval DNG 會省略對應的校正指令，方便自行後製，不改動 RAW 像素。

**只需下載 min35。** 最低安裝版本為 Android 15。已在 Galaxy S22+ 的 Android 16 實測，Android 15 尚未實測。

**五種格式都支援背景儲存。** 連拍 JPEG、RAW、RAW + JPEG、HEIF 或 RAW + HEIF 時，上一張還在存檔就能拍下一張。HEIF 編碼也在背景執行。

[查看各鏡頭與格式的連拍速度](TESTS.md)

## 開始拍攝

1. 選好鏡頭與曝光設定。要儲存 DNG，請選 RAW、RAW + JPEG 或 RAW + HEIF。只需要 HEIF 時可單選 HEIF。
2. 點鏡頭旁的計時器，開啟間隔拍攝。設定張數（預設 200 張，1～99,999，0 為無限）及間隔（0～3,600 秒）。
3. 收起面板，按快門開始，再按一次停止。每次開始間隔拍攝都會在 `DCIM/Interval/` 建立獨立子資料夾，例如 `20261219_063628_533_30d775/`。同一組的 RAW 與配對照片存放在一起，單拍則存於上層目錄。更新時會保留已有的張數設定。
4. 點右下角切換前後鏡頭。前鏡頭也可使用間隔拍攝。點左下角縮圖，在相簿查看 Interval 最新的照片。

## 天文攝影與星軌

**長曝光**決定每張照片收集星光的時間，**間隔攝影**決定下一張之前的等待時間。所有格式都在影像資料到齊後開始計時，存檔與下一次拍攝可同時進行。最多兩張待存，若寫入跟不上會暫停拍攝。進度只計入已存檔的照片。拍星軌時，可把手機固定在腳架上，先試拍 8 秒，依天空亮度調整 ISO，再將間隔設為 0 秒。每張 RAW（DNG）仍需處理和儲存。拍完後用**星軌疊圖**軟體合成，或把照片依序製成星空縮時影片。

[Open Camera](https://opencamera.org.uk/help.html) 的 Repeat 模式也能間隔拍攝。不過，在這支 Galaxy S22+ 上使用時，似乎無法選到拍星軌所需的長曝光時間。這可能與手機透過 Android Camera2 API 提供給第三方 App 的快門範圍有關，實際原因尚未確認。

## 介面示意

<p align="center">
  <img src="interval-settings.png" width="42%" alt="Interval shooting enabled for 120 shots with a 5-second delay">
  <img src="interval-dim.png" width="42%" alt="Dimmed display showing 24 of 120 saved, 96 left, 5 minutes 36 seconds elapsed, next shot in 4 seconds, 8s at ISO 800">
</p>

左圖為拍攝設定。右圖為省電畫面，顯示進度、剩餘張數、經過時間、倒數與曝光資訊。約 10 秒後螢幕自動調暗，點一下即可喚醒。拍攝時請勿鎖定手機。

## 相容機型

需支援三星 Expert RAW 與 Camera2 RAW。實際可用鏡頭依機型與韌體而異，† 表示推估依據較少。

| 系列 | 預期可用機型 |
| --- | --- |
| S21 | S21†, S21+†, S21 Ultra, S21 FE† |
| S22 | S22, S22+, S22 Ultra |
| S23 | S23, S23+, S23 Ultra, S23 FE† |
| S24 | S24, S24+, S24 Ultra, S24 FE† |
| S25 | S25, S25+, S25 Ultra, S25 Edge, S25 FE† |
| S26 | S26, S26+, S26 Ultra, S26 FE† |
| Z Fold | Z Fold3, Z Fold4, Z Fold5, Z Fold6, Z Fold Special Edition, Z Fold7, Z Fold8, Z Fold8 Ultra |
| Z Flip | Z Flip3†, Z Flip4†, Z Flip5†, Z Flip6, Z Flip7, Z Flip7 FE, Z Flip8 |
| Z TriFold | Z TriFold |
