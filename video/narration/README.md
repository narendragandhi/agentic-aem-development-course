# Narration

The videos re-time themselves around the voice-over. Scene lengths are computed
in `src/vo.ts` from `src/vo-timings.json`, so a longer line stretches its slide
instead of being cut off — you never hand-edit a frame count.

```
narration/lines.json      the spoken text, one entry per scene   <- edit this
narration/script.md       the same lines with timing budgets, for reading aloud
narration/build-vo.sh     synthesises or normalises the takes
narration/recorded/       your own recordings (git-ignored)
narration/synth/          macOS `say` output (git-ignored)
public/vo/*.mp3           normalised audio the compositions play
src/vo-timings.json       generated: file + measured duration per line
```

## Scratch track (default)

```bash
./narration/build-vo.sh
npm run render:all
```

Uses the macOS `say` voice — offline, free, and nothing leaves the machine. It
sounds synthetic, and it is there so the pacing can be judged before anyone
stands in front of a microphone. Pick a different voice with
`VO_VOICE=Daniel ./narration/build-vo.sh` (`say -v '?'` lists them);
`VO_RATE=160` slows it down.

## Your own voice

Record one file per line and drop it in `narration/recorded/`, named after the
line it replaces — the build script prints the exact stem for every line:

```
narration/recorded/CourseIntro-00-title.wav
narration/recorded/CourseIntro-01-build.wav
...
```

`.wav`, `.m4a`, `.mp3` and `.aiff` are all accepted. Then:

```bash
./narration/build-vo.sh --recorded
npm run render:all
```

A real recording always wins over the synthesised take, and anything you have
not recorded yet falls back to `say`, so the set stays renderable while you work
through it. Re-record a single line by replacing one file and running the script
again.

Recording notes: read from `script.md`, leave roughly half a second of silence at
the head and tail of each take, and don't worry about matching the old timing —
the slide follows you. Loudness is normalised to -16 LUFS on the way in, so takes
recorded on different days still sit at the same level.

## Changing what is said

Edit `narration/lines.json`, re-run the build script, re-render. Keep
`script.md` in step for whoever reads it aloud.

Spelling for the synthesiser: write initialisms with spaces (`A E M`, `M C P`,
`S D K`) and numbers as words (`two hundred thirty three`) or `say` mangles them.
A human reader can ignore that; the file is written for the machine.
