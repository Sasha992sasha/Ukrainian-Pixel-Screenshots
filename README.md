# Ukrainian Pixel Screenshots

[Українська версія](README.uk.md)

Minimal Xposed module that adds the runtime-confirmed `Cyrl` script identifier to the Google Pixel Screenshots OCR allowlist. It does not add models, translate text, modify OCR output, change thresholds, or modify AICore.

## Why this exists

Native Kiki OCR already recognized Cyrillic text, but Pixel Screenshots rejected the OCR result before language identification because the runtime allowlist omitted `Cyrl`. The module copies the actual protobuf allowlist from the `jpm` OCR processor, adds `Cyrl` without duplicates, and replaces only that processor's allowlist.

The original runtime list observed during testing was `en,und-Latn,und-Latn-t-i0-handwrit,am,und,de,ja`. The module does not hardcode that list; it preserves whatever the running version provides.

## Verified test

Verified by the user on Pixel 9 Pro: Ukrainian, English, mixed Ukrainian-English, and automatic processing after restart. Ukrainian OCR confidence was 97.26% minimum and 99.59% average; LangId returned `uk` at 99.96% confidence. These confidence values are model confidence, not measured transcription accuracy. Russian was also tested; other Cyrillic languages are not guaranteed.

## Compatibility

Verified environment: Pixel 9 Pro (`caiman`), Android 17 QPR2, build CP4A.261205.008.B2, Pixel Screenshots 1.26.371.04.pixel.release (versionCode 5476), KernelSU, Zygisk Next, Vector 2.2 with PCC patch, system language English (United States). Other devices, releases, Android versions, and injection frameworks are unverified.

## Installation

1. Install the APK: `adb install -r app-debug.apk`.
2. Enable the module in Vector/LSPosed.
3. Scope it only to `com.google.android.apps.pixel.agent`.
4. Restart the Pixel Screenshots process (or reboot if required by the injector).
5. Create or open a Ukrainian-text screenshot and verify processing.

Removal is reversible: disable the module, restart Pixel Screenshots, then uninstall the APK. Existing generated descriptions remain in Pixel Screenshots data unless removed by the application itself.

## Safety

The module has one hook: the `jpm` constructor. Failures are caught and leave original behavior unchanged. It requests no permissions, root, network access, services, model changes, DeviceConfig changes, or database access.

## Build

```bash
./gradlew :app:assembleDebug
```

The compile-only Xposed declarations are local compatibility stubs for the Vector legacy bridge and are not bundled into the APK.

## License

GPL-3.0-only. The module contains no Google APK, decompiled Google source, proprietary model, private log, key, or Pixel Unbound code.
