# Gamepad Tester

A simple, free, open-source gamepad tester for Android. Connect a controller over Bluetooth or USB, press buttons, and see exactly what Android receives.

<p align="center">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.jpg" alt="Gamepad Tester screenshot" width="300">
  <img src="docs/demo.gif" alt="Gamepad Tester demo" width="300">
</p>

## Features
- Live on-screen controller: buttons, D-pad, sticks and triggers light up as you press them
- Trigger values shown as 0-100%
- "Last button" and "Last axis" readouts show the raw Android keycode or axis value
- Live left and right stick values
- Collapsible info panel: device name, vendor/product ID, input sources and axes
- Battery level (Android 12+ only)
- No ads, no tracking, no network access, no special permissions

## Requirements
Android 7.0 (API 24) or newer. Pair Bluetooth controllers in Android's system settings first. Some controllers have several modes, and only some of them register as a gamepad (an Xbox or Android mode is usually best).

## Build
Open the project in Android Studio and run, or from a terminal:

    ./gradlew assembleDebug

## License
GPL-3.0-only. See [LICENSE](LICENSE). Third-party components and credits are listed in [ATTRIBUTION.md](ATTRIBUTION.md).
