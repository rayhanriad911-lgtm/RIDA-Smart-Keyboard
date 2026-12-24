# RIDA Smart Keyboard

RIDA is a native Android keyboard built with Java and Android's Input Method Framework (IME).

## Current implementation

- Three input modes: English QWERTY, Bengali layout, and Avro phonetic.
- Avro phonetic conversion with 256 pattern rules and a 671-entry Banglish dictionary.
- Local Bengali candidate suggestions.
- English prefix suggestions and a small offline autocorrection dictionary.
- Number and symbol layouts, Shift, Space, Enter, Backspace, emoji panel.
- Toolbar actions for Cut, Copy, Paste, Undo shortcut, Select All and cursor movement.
- Long-press X/C/V/Z shortcuts for Cut/Copy/Paste/Undo shortcut.
- Mechanical-style keycaps with perspective tilt, spring-back animation and RGB border cycling.
- Theme, accent colour, key sound, vibration, keyboard height, spacing and opacity settings.
- Voice typing through the Android speech-recognition provider installed on the device.
- No INTERNET permission is declared. Voice recognition is handled by the external Android speech provider, whose privacy behavior is separate from RIDA.

## Important behavior and limitations

- The Avro engine is an offline adaptation of MPL-2.0-licensed pattern and dictionary data. See `THIRD_PARTY_NOTICES.md` and `LICENSE-MPL-2.0.txt`.
- English autocorrection currently covers a limited set of common typing mistakes; it is not a full predictive language model.
- Undo sends the standard Ctrl+Z shortcut. Whether it works depends on the text editor app.
- Voice typing depends on a compatible speech-recognition provider and its installed language support. It may use network processing according to that provider.
- Key animation uses Android view perspective transforms; it is a mechanical-style visual effect, not a rendered 3D model.
- Build and unit tests do not replace testing on a physical Android device. Device-specific IME behavior still needs to be verified on target phones.

## Package and Android support

- Application ID: `com.rida.smartkeyboard`
- Minimum Android: API 23
- Compile SDK: 35
- Java: 17
- Android Gradle Plugin: 8.7.3
- Gradle: 8.9

## Build

GitHub Actions runs unit tests, builds the debug APK, and uploads the APK artifact.

Expected APK: `app/build/outputs/apk/debug/app-debug.apk`

## Enable the keyboard

1. Install the APK.
2. Open Android Settings → System / Languages & input → On-screen keyboard.
3. Enable **RIDA Smart Keyboard**.
4. Select RIDA from the keyboard switcher in a text field.

Menu names may differ by Android manufacturer.
