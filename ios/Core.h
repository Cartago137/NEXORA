#pragma once
#include <stdint.h>
#include <stdbool.h>

// One session, serialized on the display thread. Pixels valid until next frame.
bool nxOpen(const char *rom, const char *save);
void nxClose(void);
int nxWidth(void);
int nxHeight(void);
const uint32_t *nxFrame(unsigned keys);
int nxAudio(int16_t *stereo, int capacity);
bool nxState(const char *path, bool writeState);
