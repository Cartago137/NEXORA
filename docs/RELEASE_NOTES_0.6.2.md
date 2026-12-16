# NEXORA 0.6.2 — Final Fantasy I & II BIOS/HLE diagnostic

**Purpose:** isolated test for the graphical corruption seen in the user's Brazilian Final Fantasy I & II GBA ROM.

## Baseline
- User-tested version: 0.6.1 / versionCode 18.
- Candidate: 0.6.2 / versionCode 19.
- Source: `test/ff1-2-hle-bios-0.6.2`, commit `699e9965236a1e48a496ddb9e92fdc1adb4024ed`.
- mGBA remains pinned to upstream 0.10.5.

## One diagnostic change
- `options.useBios = true`
- `options.skipBios = false`

This makes mGBA use its built-in HLE BIOS path when no external GBA BIOS is supplied. No framebuffer conversion, stride, renderer, synchronization, control, save or UI code was intentionally changed relative to the 0.6.1 baseline.

## Why this test exists
Upstream mGBA issue [#1711](https://github.com/mgba-emu/mgba/issues/1711) reports corrupted top rows in Final Fantasy I for GBA while talking to NPCs. The mGBA 0.9.0 release notes explicitly say “Make HLE BIOS calls interruptible” fixes #1711. NEXORA already includes that upstream fix via mGBA 0.10.5, but its prior launch configuration skipped the BIOS path. This candidate isolates whether using HLE BIOS changes the symptom.

Issue [#1919](https://github.com/mgba-emu/mgba/issues/1919) reports a similar but separate flicker around text-window transitions. No corresponding fix is identified in upstream release notes, so it is not treated as solved by this candidate.

## Build validation
- Actions run: #755 / `47714551730` — success.
- Unit tests: success.
- Signed Release APK: artifact `16015405052`.
- APK SHA-256: `4dfe5eec281dad0d26a20c74ece7e86162381c1b0727a71400af006f1e57823c`.
- Signing certificate SHA-256 matches 0.6.1: `c4ddcf69486c742aacb25c0bb47164207740a1837c3fa7329358c1632a3d1abc`.

## Status
**Build passed; device validation pending.** This is a diagnostic candidate, not a confirmed fix. Keep PR #48 open and unmerged until the user tests the same ROM. If the issue persists, move to pixel/framebuffer capture and comparison rather than changing BIOS settings again.
