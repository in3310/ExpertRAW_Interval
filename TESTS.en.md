# Interval 5.0.02.17 · S22+

Android 16, auto exposure, 0 s delay, six shots per group. Single min35 APK. Android 15 was not tested.

Spacing is the first-to-last sensor timestamp difference divided by five. Total time runs from the first request through the sixth save. Overlap counts requests sent before the previous save completed. Short bursts do not establish long-session reliability.

| Lens | Format | Spacing (s) | 6 shots (s) | Overlap |
|---|---|---:|---:|---:|
| UW 0.6× | JPEG | 0.741 | 4.74 | 5/5 |
| UW 0.6× | RAW | 0.759 | 4.99 | 5/5 |
| UW 0.6× | RAW + JPEG | 0.722 | 4.81 | 5/5 |
| UW 0.6× | HEIF | 0.779 | 5.29 | 5/5 |
| UW 0.6× | RAW + HEIF | 0.808 | 5.70 | 5/5 |
| W 1× | JPEG | 1.050 | 6.52 | 5/5 |
| W 1× | RAW | 1.176 | 7.40 | 5/5 |
| W 1× | RAW + JPEG | 1.059 | 6.81 | 5/5 |
| W 1× | HEIF | 1.178 | 7.56 | 5/5 |
| W 1× | RAW + HEIF | 1.175 | 7.78 | 5/5 |
| T 3× | JPEG | 0.880 | 5.27 | 5/5 |
| T 3× | RAW | 0.925 | 5.79 | 5/5 |
| T 3× | RAW + JPEG | 0.888 | 5.61 | 5/5 |
| T 3× | HEIF | 0.993 | 6.31 | 5/5 |
| T 3× | RAW + HEIF | 0.929 | 6.08 | 5/5 |
| Front | JPEG | 0.613 | 3.64 | 5/5 |
| Front | RAW | 0.759 | 4.57 | 5/5 |
| Front | RAW + JPEG | 0.639 | 4.06 | 5/5 |
| Front | HEIF | 0.762 | 4.84 | 5/5 |
| Front | RAW + HEIF | 0.696 | 4.72 | 5/5 |

Each of the 20 bursts saved to its own folder. All 168 files from 120 shots were verified. The checks covered sensor timestamps, paired files, JPEG and HEIF decoding, and DNG pixel data.

## Lossless DNG (development build)

On the S22+ main camera, Android 16, RAW + JPEG, one single shot and a three-frame burst with no added delay produced four 4080 × 3060 DNGs. Each went from 24,999,536 bytes to about 12.98 MB and decoded in LibRaw. Three previously saved DNGs at different resolutions matched pixel for pixel after conversion. A separate 60-second probe failed on camera 56. No override ships in this build.

## RAW correction switches (r3)

On a Galaxy S22+ running Android 16, we took four RAW + JPEG single shots with lossless RAW compression off. With both corrections on, vignette only, distortion only and both off, the DNG GainMap / WarpRectilinear counts were 4/1, 4/0, 0/1 and 0/0 respectively. LibRaw decoded all four at 4080 × 3060.

Separately, outputs/test_lens.py tested all eight combinations of compression and corrections on existing DNGs at three resolutions. All 24 outputs preserved the input Bayer values. Removing instructions cannot undo prior processing by the phone or prevent an editor from applying its own corrections.
