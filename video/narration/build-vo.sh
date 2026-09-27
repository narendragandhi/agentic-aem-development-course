#!/usr/bin/env bash
# Build the voice-over track for every composition.
#
#   ./narration/build-vo.sh            # synthesise with macOS `say` (offline, free)
#   ./narration/build-vo.sh --recorded # use your own recordings, skip synthesis
#
# Recorded mode expects one file per line id at:
#   narration/recorded/<Composition>-<NN>-<id>.(wav|m4a|mp3)
# Anything missing falls back to the synthesised take, so you can re-record one
# line at a time without redoing the set.
#
# Either way the script normalises loudness, writes public/vo/*.mp3 and
# regenerates src/vo-timings.json, which is what re-times the slides.
set -euo pipefail

cd "$(dirname "$0")/.."
VOICE="${VO_VOICE:-Samantha}"      # `say -v '?'` lists the installed voices
RATE="${VO_RATE:-170}"           # words per minute
RECORDED_MODE="${1:-}"

mkdir -p public/vo narration/synth narration/recorded

python3 - "$RECORDED_MODE" "$VOICE" "$RATE" <<'PY'
import json, os, subprocess, sys, shutil, glob

recorded_mode = sys.argv[1] == '--recorded'
voice, rate = sys.argv[2], sys.argv[3]
lines = json.load(open('narration/lines.json'))
timings = {}

def run(cmd):
    subprocess.run(cmd, check=True, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)

def duration(path):
    out = subprocess.run(
        ['ffprobe', '-v', 'error', '-show_entries', 'format=duration',
         '-of', 'default=nw=1:nk=1', path],
        capture_output=True, text=True, check=True)
    return round(float(out.stdout.strip()), 3)

for comp, items in lines.items():
    timings[comp] = []
    for i, item in enumerate(items):
        stem = f"{comp}-{i:02d}-{item['id']}"
        mp3 = f"public/vo/{stem}.mp3"

        # A real recording always wins over the synthesised take.
        takes = [p for ext in ('wav', 'm4a', 'mp3', 'aiff')
                 for p in glob.glob(f"narration/recorded/{stem}.{ext}")]
        if takes:
            source, origin = takes[0], 'recorded'
        else:
            if recorded_mode:
                print(f"  !  no recording for {stem}, falling back to synth")
            aiff = f"narration/synth/{stem}.aiff"
            run(['say', '-v', voice, '-r', rate, '-o', aiff, item['text']])
            source, origin = aiff, 'synth'

        # -16 LUFS is the usual target for spoken web video.
        run(['ffmpeg', '-y', '-v', 'error', '-i', source,
             '-af', 'loudnorm=I=-16:TP=-1.5:LRA=11',
             '-ar', '44100', '-b:a', '160k', mp3])

        secs = duration(mp3)
        timings[comp].append({'id': item['id'], 'file': f"vo/{stem}.mp3",
                              'seconds': secs, 'origin': origin})
        print(f"  {origin:8} {stem:44} {secs:6.2f}s")

with open('src/vo-timings.json', 'w') as fh:
    json.dump(timings, fh, indent=2)

total = sum(t['seconds'] for v in timings.values() for t in v)
print(f"\nwrote src/vo-timings.json — {total:.1f}s of narration across {len(timings)} compositions")
PY
