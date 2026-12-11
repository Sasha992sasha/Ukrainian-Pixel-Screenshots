# Ukrainian Pixel Screenshots

[English version](README.md)

Мінімальний Xposed-модуль, який додає підтверджений runtime-ідентифікатор писемності `Cyrl` до OCR allowlist Google Pixel Screenshots. Модуль не додає моделей, не перекладає текст, не змінює OCR-результат або пороги та не втручається в AICore.

Нативний Kiki OCR розпізнавав кирилицю, але Pixel Screenshots відхиляв результат до LangId, оскільки runtime allowlist не містив `Cyrl`. Модуль копіює фактичний protobuf allowlist конкретного OCR-процесора `jpm`, додає `Cyrl` без дублікатів і замінює лише цей allowlist.

Початковий список під час тестування був `en,und-Latn,und-Latn-t-i0-handwrit,am,und,de,ja`, але він не хардкодиться.

Перевірено користувачем: українські, англійські та змішані скріншоти, автоматична обробка після перезапуску; додатково протестовано російську. Confidence українського OCR: 97,26% мінімум і 99,59% середнє; LangId: `uk`, 99,96%. Confidence не є виміряною точністю транскрипції.

Перевірене середовище: Pixel 9 Pro (`caiman`), Android 17 QPR2, CP4A.261205.008.B2, Pixel Screenshots 1.26.371.04.pixel.release versionCode 5476, KernelSU, Zygisk Next, Vector 2.2 із PCC patch. Інші конфігурації не перевірені.

Встановлення: встановіть APK, активуйте модуль у Vector/LSPosed, виберіть scope лише `com.google.android.apps.pixel.agent`, перезапустіть процес Pixel Screenshots і перевірте український скріншот. Видалення оборотне: вимкніть модуль, перезапустіть процес і видаліть APK.

Модуль має один hook конструктора `jpm`; помилки перехоплюються, тому оригінальна поведінка зберігається. Дозволи, root, мережа, сервіси, DeviceConfig, моделі та бази даних не використовуються.

Ліцензія: GPL-3.0-only.
