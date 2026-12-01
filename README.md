# Life Is Strange Pocket Edition

A Java ME companion app designed for the Nokia 302 (320x240, MIDP 2.0 / CLDC 1.1).

## Features
- Cinematic, original Arcadia Bay-inspired home screen.
- Memories gallery with six image slots and a built-in illustrated fallback.
- Soundtracks player (four MP3 slots).
- Max / Chloe voice clip player (four MP3 slots).
- D-pad, center/select and keypad navigation.

## Add your own media
This repository intentionally does not include copyrighted game screenshots, soundtrack recordings, or character voice recordings. Add media you have the rights and permission to use.

### Gallery
Put up to six PNG images in `res/gallery/` using these exact names:
`01.png`, `02.png`, `03.png`, `04.png`, `05.png`, `06.png`.

Use modest image dimensions (ideally around 240x150) to keep the JAR small. PNG is recommended.

### Music
Put MP3 files in `res/audio/`:
- `music01.mp3`
- `music02.mp3`
- `music03.mp3`
- `music04.mp3`

### Voice clips
Put MP3 clips in `res/audio/`:
- `max01.mp3`
- `max02.mp3`
- `chloe01.mp3`
- `chloe02.mp3`

The audio player uses Java ME MMAPI. Audio codec support varies by handset firmware. The Nokia 302 should be tested with short MP3 files first. If playback is unavailable, the app reports it rather than crashing.

## Controls
- Home: Up / Down to choose; Center or 5 to open.
- Gallery: Left / Right to browse; Center to advance; Down to return.
- Audio: Up / Down to choose; Center or 5 to play/stop; Left to return.
- 0: Return home.

## Build
Push to `main` or run the **Build Life Is Strange (Java ME)** workflow manually. GitHub Actions compiles, preverifies and packages the MIDlet, then uploads JAR and JAD as a workflow artifact.

## Install
Download both `LifeIsStrange.jar` and `LifeIsStrange.jad` from the successful Actions artifact and transfer them to the phone. Install/open the JAD (or JAR if your phone prompts for it).
