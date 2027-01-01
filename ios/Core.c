#include "Core.h"
#include <mgba/core/core.h>
#include <mgba/core/blip_buf.h>
#include <mgba/core/serialize.h>
#include <mgba-util/vfs.h>

static struct mCore *core;
static color_t video[256 * 224];
static unsigned width, height;
_Static_assert(sizeof(color_t) == 4, "RGBA required");

void nxClose(void) {
    if (!core) return;
    core->unloadROM(core);
    mCoreConfigDeinit(&core->config);
    core->deinit(core);
    core = NULL;
    width = height = 0;
}

bool nxOpen(const char *rom, const char *save) {
    nxClose();
    core = mCoreFind(rom);
    if (!core) return false;
    mCoreInitConfig(core, NULL);
    if (!core->init(core)) {
        mCoreConfigDeinit(&core->config);
        core->deinit(core);
        core = NULL;
        return false;
    }
    struct mCoreOptions options = {.volume = 96, .useBios = true};
    mCoreConfigLoadDefaults(&core->config, &options);
    mCoreConfigSetIntValue(&core->config, "sgb.borders", 0);
    mCoreLoadForeignConfig(core, &core->config);
    core->setVideoBuffer(core, video, 256);
    core->setAudioBufferSize(core, 4096);
    if (!mCoreLoadFile(core, rom)) goto fail;
    core->reset(core);
    core->desiredVideoDimensions(core, &width, &height);
    if (!((width == 160 && height == 144) || (width == 240 && height == 160))) goto fail;
    if (!mCoreLoadSaveFile(core, save, false)) goto fail;
    for (int i = 0; i < 2; i++)
        blip_set_rates(core->getAudioChannel(core, i), core->frequency(core), 44100);
    return true;
fail:
    nxClose();
    return false;
}

int nxWidth(void) { return width; }
int nxHeight(void) { return height; }

const uint32_t *nxFrame(unsigned keys) {
    if (!core) return NULL;
    core->setKeys(core, keys);
    core->runFrame(core);
    return video;
}

int nxAudio(int16_t *stereo, int capacity) {
    if (!core || capacity <= 0) return 0;
    blip_t *l = core->getAudioChannel(core, 0);
    blip_t *r = core->getAudioChannel(core, 1);
    int count = blip_samples_avail(l);
    if (count > blip_samples_avail(r)) count = blip_samples_avail(r);
    if (count > capacity) count = capacity;
    blip_read_samples(l, stereo, count, 2);
    blip_read_samples(r, stereo + 1, count, 2);
    return count;
}

bool nxState(const char *path, bool writeState) {
    if (!core) return false;
    struct VFile *f = VFileOpen(path, writeState ? O_RDWR | O_CREAT | O_TRUNC : O_RDONLY);
    if (!f) return false;
    int flags = SAVESTATE_SAVEDATA | SAVESTATE_RTC | SAVESTATE_METADATA;
    bool ok = writeState ? mCoreSaveStateNamed(core, f, flags) : mCoreLoadStateNamed(core, f, flags);
    return f->close(f) && ok;
}
