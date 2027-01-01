#include "Core.h"
#include <assert.h>
#include <stdio.h>
#include <string.h>

int main(void) {
    unsigned char rom[32768] = {0};
    int16_t audio[4096];
    for (int i = 0; i < 3; i++) {
        const char *name = i == 2 ? "test.gba" : (i ? "test.gbc" : "test.gb");
        memset(rom, 0, sizeof rom);
        if (i == 2) {
            memcpy(rom, "\xfe\xff\xff\xea", 4);
            rom[0xb2] = 0x96;
        } else {
            memcpy(rom + 0x100, "\x18\xfe\0\0\xce\xed\x66\x66", 8);
            rom[0x143] = i ? 0x80 : 0;
        }
        FILE *out = fopen(name, "wb");
        assert(out && fwrite(rom, 1, sizeof rom, out) == sizeof rom);
        fclose(out);
        assert(nxOpen(name, "test.sav"));
        assert(nxWidth() == (i == 2 ? 240 : 160));
        assert(nxHeight() == (i == 2 ? 160 : 144));
        int samples = 0;
        for (int j = 0; j < 120; j++) {
            assert(nxFrame(j & 1));
            samples += nxAudio(audio, 2048);
        }
        assert(samples > 80000 && samples < 92000);
        assert(nxState("test.state", true));
        nxFrame(0);
        assert(nxState("test.state", false));
        printf("%s %dx%d %d stereo frames OK\n", name, nxWidth(), nxHeight(), samples);
        nxClose();
        remove(name);
        remove("test.sav");
        remove("test.state");
    }
    assert(!nxOpen("absent.gb", "test.sav"));
}
