# NEXORA Android 0.5.2 — Portrait gameplay refresh

## Included
- GBA SP-inspired clamshell layout for portrait gameplay.
- Opaque console shell with upper display bezel, hinge, speaker details, lower controls and MENU/SELECT/START/TURBO.
- User-selectable shell colors: green, purple, graphite, silver, red and blue. Highlight/shadow lighting follows the selected base color.
- TURBO shortcut toggles between 1x and 3x; the in-game function menu retains 1x, 1.5x, 2x and 3x.
- GB/GBC and GBA continue to use their active native frame dimensions and aspect ratios; zoom is clipped to the screen bezel.
- Existing GBA, GB and GBC support, library, folders, save-state, audio and Link Cable work are retained from the unified development line.

## Validation status
- Source changes are committed to `integration/save-state-audio-unified` and remain isolated from `main`.
- GitHub Actions build and JVM tests: pending for this commit.
- Physical-device validation on Motorola G54: pending. Test Pokémon Yellow, Pokémon Red and one GBA title, including centering, scaling, screen crop, wallpaper isolation, controls, audio and saves.
- Do not treat a successful CI build as proof of device behavior. Do not merge to `main` without the user's explicit approval.
