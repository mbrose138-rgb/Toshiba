# Toshiba CT-8069 Remote

Android IR remote app for the Toshiba CT-8069 remote. Every button is in one scrolling list.

- Uses the phone's built-in IR blaster (`ConsumerIrManager`), Toshiba NEC protocol (address 0x40).
- Power, Mute, 0-9, Volume and Channel use the standard Toshiba codes. Other buttons are best-effort: long-press any button in the app to change its hex command code.
- The APK is built by GitHub Actions on every push. Download it from the Releases page.
