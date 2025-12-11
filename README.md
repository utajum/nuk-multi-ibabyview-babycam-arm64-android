# NUK Multi

Recompiled NUK iBabyView baby monitor app for modern Android devices (64-bit support).

## Download

**[Download APK from Releases](https://github.com/utajum/nuk-multi-ibabyview-babycam-arm64-android/releases/latest)**

## Background

The original [NUK Multi App](https://apkpure.com/nuk-multi-app/com.es.nuk.ibabyview) by MAPA GmbH (v1.6r2, Jan 2016) only supported 32-bit Android. Modern Android devices require 64-bit apps, making the original app unusable on newer phones.

The original app is no longer available on the manufacturer's website or Google Play Store.

This project is a **decompiled and fixed version** that:
- Adds 64-bit (arm64-v8a) native library support
- Targets Android SDK 33
- Fixes compatibility issues with modern Android versions

## Compatible Cameras

- NUK Smart Control Multi 310
- IVM-180
- IVM-200
- Other NUK/iBaby P2P cameras using TUTK SDK

## What it does

Connects to P2P baby monitor cameras via TUTK SDK for live video streaming and two-way audio.

## 64-bit Native Libraries

The original app only included 32-bit (armeabi-v7a) native libraries. The 64-bit (arm64-v8a) libraries were extracted from [tinyCam PRO](https://play.google.com/store/apps/details?id=com.alexvas.dvr.pro) which uses the same TUTK SDK.

### Libraries included:
| Library | Purpose |
|---------|---------|
| `libIOTCAPIs.so` | TUTK IOTC SDK - P2P connectivity |
| `libAVAPIs.so` | TUTK AV SDK - Audio/video streaming |
| `libTUTKGlobalAPIs.so` | TUTK Global APIs - Core dependency |
| `libffmpeg.so` | FFmpeg - Video decoding |

### Tested functionality:
- App launches on 64-bit Android devices
- Camera connection via P2P (TUTK IOTC)
- Live video streaming
- QR code scanning (with camera permission)

## Requirements

- Android SDK 33
- Java 11

## Build

```bash
./gradlew assembleDebug
```

## Install

```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```
