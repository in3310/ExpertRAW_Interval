[正體中文](README.md) · **English**

# Expert RAW Interval

[Download APK](https://github.com/in3310/ExpertRAW_Interval/releases) · [Build](BUILD.md) · [Changelog](CHANGELOG.md)

Interval adds interval shooting to Samsung Expert RAW and can be installed alongside the original app. Capture individual frames for time-lapse videos or star trails.

**Lossless RAW compression.** Save approximately 50% of RAW storage space without compromising image quality. Enabled by default and can be disabled under Settings → Pictures → Lossless RAW compression.

**RAW vignette correction and RAW distortion correction** are both on by default. In Settings → Pictures, you can turn either one off below Lossless RAW compression. Interval then omits the corresponding correction instructions from new DNGs without changing the RAW pixels.

**Download the min35 APK.** It requires Android 15 or newer. Tested on a Galaxy S22+ running Android 16. Android 15 has not been tested.

**All five formats support background saving.** With JPEG, RAW, RAW + JPEG, HEIF or RAW + HEIF, the next capture can start while the previous shot is being saved. HEIF encoding also runs in the background.

[See capture times for every lens and format](TESTS.en.md)

## Quick start

1. Choose a lens and exposure. Select RAW, RAW + JPEG or RAW + HEIF for DNG files. Choose HEIF for .heic files alone.
2. Tap the timer beside the lens selector. Enable interval shooting, then set the shot count (default 200, range 1–99,999 or 0 for unlimited) and delay (0–3,600 seconds).
3. Close the panel. Press the shutter to start and again to stop. Each interval session gets a separate folder under `DCIM/Interval/`, such as `20261219_063628_533_30d775/`. Paired files stay together. Single shots go directly into the parent folder. Updates preserve your saved shot count.
4. Tap the bottom-right button to switch between front and rear cameras. Interval shooting also works with the front camera. Tap the bottom-left thumbnail to open your latest Interval photo in Gallery.

## Astrophotography and star trails

**Long exposure** controls how long each frame collects starlight. For every format, the interval starts once the camera delivers the frame. The next shot can start while the previous frame is being saved. Capture pauses if two frames are waiting to finish saving. Progress counts saved shots only. For star trails, mount the phone on a tripod, try an 8-second exposure, adjust ISO for the sky brightness, and set the delay to 0 seconds. Processing and saving each RAW (DNG) frame still takes time. Stack the frames in star trail software or assemble them into a night-sky time-lapse.

[Open Camera](https://opencamera.org.uk/help.html) also supports interval shooting through Repeat mode. On the Galaxy S22+ used here, the long exposures needed for star trails appeared unavailable in Open Camera. The shutter speeds exposed to third-party apps through Android’s Camera2 API may be a factor, but the cause is unconfirmed.

## Interface previews

<p align="center">
  <img src="interval-settings.png" width="42%" alt="Interval shooting enabled for 120 shots with a 5-second delay">
  <img src="interval-dim.png" width="42%" alt="Dimmed display showing 24 of 120 saved, 96 left, 5 minutes 36 seconds elapsed, next shot in 4 seconds, 8s at ISO 800">
</p>

Left: shooting settings. Right: progress, shots left, elapsed time, countdown and exposure. The display dims after about 10 seconds. Tap to wake it and keep the phone unlocked.

## Compatibility

Samsung Expert RAW and Camera2 RAW are required. Lens access varies by device and firmware. † marks lower-confidence estimates.

| Series | Expected models |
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
