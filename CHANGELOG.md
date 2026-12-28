# Changelog / 更新紀錄

## 2026-12-28T22:28:08+08:00 · v5.0.02.17-r3

- 加入獨立的 RAW 暗角校正與畸變校正開關，預設皆開。S22+ 四種組合實拍通過。更新中英文說明、測試、回歸測試程式及 APK 校驗碼。
- Added separate RAW vignette and distortion correction switches, both on by default. Verified all four combinations on the S22+. Updated documentation, regression tests and the APK checksum.

## 2026-12-19T18:19:55+08:00 · v5.0.02.17-r2

- 更新中英文說明，優先介紹縮時攝影。RAW 無損壓縮預設開啟，約節省一半 RAW 儲存空間。更新 min35 APK 校驗碼。
- Updated both READMEs and the min35 APK checksum. Lossless RAW compression is on by default and saves about half the storage for RAW files.

## 2026-12-19T18:13:30+08:00

- 「相片」第二項改為「RAW 無損壓縮」，使用原廠 camera_switch_layout 與 SwitchCompat，移除新增項目的說明文字。保留預設開啟及既有偏好。S22+ 已驗證點擊開關、整列及重進頁面。
- RAW lossless compression is now the second Pictures item, using the stock switch and row layout without a subtitle.

## 2026-12-19T17:58:02+08:00

- 將 DNG 無損壓縮從計時器移至「設定 → 相片」，未設定時預設開啟，沿用既有選擇。S22+ Android 16 已驗證點擊整列、開關與重新進入頁面後的狀態。
- Moved lossless DNG compression to Settings → Pictures. Enabled by default, preserving saved preferences. Added an APK check for the settings and encoder classes.

## 2026-12-19T17:34:40+08:00

- 新增「DNG 無損壓縮」開關，預設關閉。單拍與間隔拍攝共用，使用 JPEG Lossless SOF3，記憶體不足、版面不符或未縮小時保留未壓縮格式。更新建置與解碼驗證工具。
- S22+ Android 16 主鏡頭 RAW + JPEG 單拍及三張零間隔測試成功。單張 60 秒測試回報相機失敗，未開放此選項。新增實際曝光時間紀錄。
- Optional lossless DNG compression for single shots and sequences. The 60 s probe failed on the S22+ main camera and is excluded from the build.

## 2026-12-19T06:39:12.0795998+08:00

- Each interval session gets its own folder. The default is 200 shots. Updates keep saved preferences. The single min35 APK requires Android 15 or newer. Tested on Android 16 only.
- 每次間隔拍攝使用獨立資料夾，預設 200 張，更新保留原設定。只發布 min35，最低安裝版本為 Android 15，目前僅實測 Android 16。

## 2026-12-19T06:32:04.9843768+08:00

- JPEG, RAW and RAW + JPEG now save in the background alongside HEIF and RAW + HEIF. A burst reuses its capture template and pauses when two frames are pending. Updated both APK checksums and timing tables for all five formats.
- JPEG、RAW 和 RAW + JPEG 加入背景儲存，五種格式皆可邊拍邊存。同組連拍重用相機請求範本，兩張待存時暫緩拍攝。更新兩個 APK 校驗碼及五種格式的連拍測試表。

## 2026-12-19T06:07:01.6961012+08:00

- Added HEIF and RAW + HEIF with background encoding and saving. HEIF alone can save about half the space compared with JPEG, depending on the scene. Added current results for all five formats and four cameras.
- 新增 HEIF 和 RAW + HEIF，支援背景編碼與存檔。單獨拍攝 HEIF 相較 JPEG 可節省約一半空間，實際比例依場景而異。新增五種格式、四顆鏡頭的實測表。

## 2026-12-19T04:58:00.4315018+08:00

- Restored the camera switch, front camera interval controls and Gallery preview. Updated both guides and APK checksums.
- 恢復前後鏡頭切換、前鏡頭間隔拍攝控制與相簿回看，更新中英文說明及兩個 APK 的校驗碼。

## 2026-12-19T04:30:15.4055656+08:00

- Added star trail tips and a device-specific Open Camera note. / 新增星軌拍攝技巧與 Open Camera 使用觀察。


## 2026-12-19T04:27:11.3226439+08:00

- Use repository-relative preview images. / 改用專案內的相對圖片路徑。


## 2026-12-19T04:24:18.7401258+08:00

- 語言切換標籤改為「正體中文」。


## 2026-12-19T04:20:39+08:00

- Simplified both guides and release notes. / 精簡中英文使用說明及發行說明。

## 2026-12-19T04:19:25.1517993+08:00

- Pinned the updated preview images in both guides. / 固定兩份說明使用的新版圖片連結，避免顯示舊快取。


## 2026-12-19T04:17:52.3416573+08:00

- Updated both English previews using earlier phone screenshots. / 參照先前實機截圖更新英文設定與省電示意圖。


## 2026-12-18T20:14:51.468Z

- Added English previews of interval settings and the dimmed display. / 加入英文間隔設定及省電資訊示意圖。

## 2026-12-19T03:46:23+08:00

- Checked 43 Galaxy models against 5.0.02.17 and separated OS limits from estimates.
- 比對 43 款 Galaxy，補列摺疊機與系統限制，區分推估及實測。

## 2026-12-19T03:35:36.6917043+08:00

- 補入 S26、S26+、S26 Ultra 的 DEX 路徑與虛擬光圈代碼，標示 Ultra 長焦資料衝突，兩份表共 43 款。

## 2026-12-19T03:32:41.8734874+08:00

- 為 40 款手機的 CSV 與 Markdown 對照表新增 Expert RAW 4.0.06.3、5.0.02.17、6.0.02.8 欄位，分列各版機型 XML 與原生調校代碼。

## 2026-12-19T03:29:22.2543842+08:00

- 新增 Galaxy-camera-sensors.md 與 CSV，整理 40 款 Galaxy 的裝置代碼、後鏡頭元件及來源，補查 HI、OV 調校並標示有爭議的配置。

## 2026-12-19T03:22:30.9133834+08:00

- 新增 ExpertRAW-sensors.csv，比對原版 5.0.02.17 與 6.0.02.8 的 libMultiFrameProcessing40Tuning.camera.samsung.so。以 IMX 或 S5K 開頭、含 _ExpertRaw 的英數與底線字串去重，依元件與調校代碼分組。空白表示未匹配，不能據此判斷實機支援。兩版 Engine 後鏡頭常數相同，主鏡頭 0、超廣角 101、長焦 100、第二長焦 104。

## 2026-12-19T03:17:39+08:00

- Split the Chinese and English guides and simplified the Galaxy compatibility table. / 分開中英文說明，簡化 Galaxy 相容性表格。

## 2026-12-19 03:10 +08:00

- Added Galaxy Z foldables and OS limits. / 新增 Galaxy Z 摺疊機與系統限制。


## 2026-12-19 03:00 +08:00

- Added the S21–S26 compatibility table. / 新增 S21 至 S26 相容性表。


## 2026-12-19 02:30 +08:00

- Clarified expected compatibility and S22+ testing on Android 16. / 補充預期支援範圍與 S22+ 的 Android 16 實測環境。

## v5.0.02.17 · 2026-12-19T01:49:37.4883616+08:00

- Added Traditional Chinese, Simplified Chinese and English, with English fallback. Added remaining shots and localized countdowns on both displays.
- 新增繁體中文、簡體中文與英文，其他語言預設英文。一般及調暗畫面均顯示剩餘張數和倒數。
- Verified 12 DNGs and 12 JPEG entries across four locale tests on Android 16. Android 15 remains untested.
- Android 16 四組語言實測共 12 份 DNG 通過檢查，12 張 JPEG 已登錄。Android 15 尚待驗證。

## Initial preparation / 初始整理 · 2026-12-19T01:28:22.9424958+08:00

- Initial source release with interval controls, progress, dimming, RAW + JPEG output, Samsung lens mapping and Labs completion handling.
- 首次發布程式碼，包含間隔控制、進度、調暗、RAW 與 JPEG 雙存、三星鏡頭對照及實驗室完成回呼。
- Two builds with minimum API 35 and 36, both tested on Android 16. Android 15 is unverified.
- 最低 API 35 和 36 兩版皆在 Android 16 實測。Android 15 尚未驗證。

## 2026-12-19T01:52:59.2403035+08:00 · Single shots / 單拍
- Hide progress when interval shooting is off. Keep failure and timeout alerts.
- 關閉間隔拍攝時隱藏進度，保留失敗及逾時提示。
