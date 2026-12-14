# NEXORA Android 0.6.1 — framebuffer synchronization candidate

**Base:** user-confirmed 0.6.0 / versionCode 17, source line `beta/0.6.0`.
**Candidate:** 0.6.1 / versionCode 18.
**Status:** diagnostic/fix candidate; not yet validated on the user's device.

## Video pipeline change
- Added a shared lock around writes to the mutable Android game-frame Bitmap and Compose Canvas reads from that same bitmap.
- This removes the unsynchronized concurrent read/write identified in the 0.6.0 game screen.
- Native mGBA framebuffer dimensions, 256-pixel native pitch, packed JNI output, RGB channel conversion, emulation settings and BIOS options are intentionally unchanged.

## Diagnostic reasoning
- The exact user ROM was confirmed to run in My Boy; its recorded SHA-256 is `1756df8fd521fbc27e778884ed25114650e98ece673240b6eb67cb3f20c03a94` and CRC32 is `BF81FAD2`.
- The old mGBA issue #1711 was specifically reported with the OpenGL renderer and was fixed in mGBA 0.9.0 by making HLE BIOS calls interruptible. NEXORA pins mGBA 0.10.5 and builds the software renderer, so changing BIOS/renderer settings without evidence would be speculative.
- The actual unsynchronized Bitmap access in the 0.6.0 Compose path is a concrete presentation-layer race and is addressed here. Whether it fully explains the user's repeated-tile corruption remains subject to the same-ROM device retest.

## Compatibility
- Retains the 0.6.0 application ID, minimum SDK, ABI filters, existing library/game features, mascot/icon resources, battery saves and five Save State slots.
- Release signing must match the existing installed app. The user's supplied 0.6.0 APK certificate SHA-256 is recorded in `docs/PROJECT_CONTINUITY.md`; compare the new artifact certificate before delivery.

## Validation
- Automated CI: pending.
- APK metadata and signing certificate inspection: pending.
- Physical Motorola G54 test with the exact Final Fantasy ROM and Pokémon FireRed regression: pending.
- Do not mark this issue resolved until the user confirms the graphics are correct in-game.
