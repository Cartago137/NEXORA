#include <windows.h>
#include <mmsystem.h>
#include "Core.h"

static HWAVEOUT device;
static WAVEHDR queue[6];
static int16_t samples[6][4096];
static unsigned pos;

void soundInit(void) {
    WAVEFORMATEX fmt = {WAVE_FORMAT_PCM,2,44100,176400,4,16,0};
    if (waveOutOpen(&device,WAVE_MAPPER,&fmt,0,0,CALLBACK_NULL) != MMSYSERR_NOERROR)
        device = NULL;
}

void soundFrame(int play) {
    WAVEHDR *h = &queue[pos];
    int freeSlot = !(h->dwFlags & WHDR_INQUEUE);
    int16_t discard[4096];
    int n = nxAudio(freeSlot ? samples[pos] : discard,2048);
    if (!device || !play || !freeSlot || !n) return;
    if (h->dwFlags & WHDR_PREPARED) waveOutUnprepareHeader(device,h,sizeof(*h));
    ZeroMemory(h,sizeof(*h));
    h->lpData=(LPSTR)samples[pos];
    h->dwBufferLength=n*4;
    if (!waveOutPrepareHeader(device,h,sizeof(*h))) waveOutWrite(device,h,sizeof(*h));
    pos=(pos+1)%6;
}

void soundStop(void) {
    if (!device) return;
    waveOutReset(device);
    for (int i=0;i<6;i++) {
        if (queue[i].dwFlags & WHDR_PREPARED)
            waveOutUnprepareHeader(device,&queue[i],sizeof(WAVEHDR));
    }
    waveOutClose(device);
    device=NULL;
}
