"""Composes and renders the dance music: python3 tools/make_music.py [track ...]

Every tune is original, except for three that are old enough to belong to everybody (Can-Can, Cossack Kick, start of Ballerina). Only the mood of each dance (tempo, groove, major or minor) is a reference, no melody
is quoted. The sound is that of an 8-bit console with a few expansion chips: pulse, triangle and noise channels, a
small band of sampled-sounding instruments, volume in 16 steps, 60 updates a second. The melody is carried by a
"singer": a synthetic voice humming vowels, no words. Needs numpy and ffmpeg.

Tempo is given in game ticks per beat and must match Dance.java. A loop is 64 beats; notes ringing past the end
wrap around to the start, so it repeats without a gap.
"""
import subprocess
import sys
from pathlib import Path

import numpy as np

RATE = 44100
OVER = 4  # oversampling, so high square waves do not alias
FRAME = 1 / 60  # envelopes and arpeggios move once per console frame
BEATS = 64
OUT = Path(__file__).resolve().parent.parent / "src/main/resources/assets/silvanplus/sounds/dance"

SCALES = {
    "major": [0, 2, 4, 5, 7, 9, 11],
    "minor": [0, 2, 3, 5, 7, 8, 10],
    "dorian": [0, 2, 3, 5, 7, 9, 10],
    "mixo": [0, 2, 4, 5, 7, 9, 10],
    "penta": [0, 2, 4, 7, 9],
    "blues": [0, 3, 5, 6, 7, 10],
}


class Track:
    """key: midi note of degree 0. chords: one scale degree of a seven note scale per bar, 4 bars for A and 4 for B.
    band: instrument of the second voice, instrument answering the singer in the gaps, and strings or not.
    a, b: melodies of 16 beats as "degree:length" with r for rests, ' and , for an octave up or down.
    bass, drums: patterns of sixteenths for one bar. comp: how the second pulse fills in."""

    def __init__(self, ticks, key, scale, chords, a, b, bass, drums, comp="arp", duty=0.25, chord_scale=None, swing=0.0):
        self.ticks, self.key, self.scale, self.chords = ticks, key, SCALES[scale], chords
        self.chord_scale = SCALES[chord_scale or ("major" if scale == "penta" else "minor" if scale == "blues" else scale)]
        self.a, self.b, self.bass, self.drums, self.comp, self.duty = a, b, bass, drums, comp, duty
        self.swing = swing


# drums: k kick, s snare, h closed hat, o open hat, K kick+hat, S snare+hat, . nothing
# bass: r root, o octave, f fifth, t third, . hold/rest, - stop
TRACKS = {
    # Bouncy and a bit cheeky, half-time drums with rolling hats.
    "griddy": Track(8, 57, "minor", [0, 5, 3, 4, 5, 6, 0, 4],
        "0:.5 r:.25 0:.25 2:.5 4:.5 3:.5 r:.5 2:.5 1:.5 | 0:.5 r:.25 0:.25 2:.5 5:.5 4:1.5 r:.5 | 3:.5 r:.25 3:.25 5:.5 3:.5 2:.5 r:.5 3:.5 2:.5 | 1:.75 2:.75 1:.5 4,:1 r:1",
        "4:.5 4:.5 r:.5 5:.5 7:1 5:1 | 6:.75 5:.75 4:.5 3:1 r:1 | 2:.5 3:.5 4:.5 2:.5 0:1 r:1 | 1:.5 r:.5 1:.5 2:.5 4:.5 3:.5 1:1",
        "r..r..o...r.f...", "K.hhh.hhS.hhhkhh", "stab", 0.25),
    # Sunny, straight-ahead funk.
    "floss": Track(9, 60, "penta", [0, 3, 0, 4, 5, 3, 1, 4],
        "4:.5 3:.5 2:.5 3:.5 r:.5 2:.5 0:1 | 1:.5 2:.5 r:.5 4:1 3:.5 2:1 | 4:.5 3:.5 2:.5 5:.5 r:.5 4:.5 3:1 | 2:.5 2:.5 1:.5 0:.5 1:1 r:1",
        "5:1 4:.5 3:.5 5:1 r:1 | 4:.5 3:.5 2:.5 3:.5 4:1 r:1 | 1:.5 2:.5 3:.5 4:.5 5:1 6:1 | 4:.75 4:.75 3:.5 2:.5 1:.5 r:1",
        "r.o.r.o.r.f.o.f.", "K.h.S.hkK.k.S.h.", "off", 0.5),
    # Off-beat chords, lazy whistling lead.
    "citrus_shuffle": Track(9, 62, "mixo", [0, 6, 3, 0, 3, 0, 6, 4],
        "2:.5 4:.5 r:.5 4:.5 5:.5 4:.5 2:1 | 1:.5 3:.5 r:.5 3:.5 4:.5 3:.5 1:1 | 0:.5 2:.5 3:.5 5:1 4:.5 3:1 | 2:.5 r:.5 1:.5 r:.5 0:1 r:1",
        "7:.5 r:.5 6:.5 5:.5 3:1 5:1 | 4:.5 r:.5 2:.5 4:.5 7:1 r:1 | 6:.5 5:.5 3:.5 1:.5 3:1 6:1 | 4:.5 5:.5 4:.5 3:.5 1:1 r:1",
        "r...f...r..rf.t.", "k.h.s.h.k.hks.h.", "off", 0.125, swing=0.12),
    # Smug little fairground march.
    "loser_kick": Track(8, 65, "major", [0, 4, 4, 0, 3, 0, 1, 4],
        "4:.5 2:.5 0:.5 2:.5 4:.5 4:.5 5:1 | 3:.5 1:.5 6,:.5 1:.5 3:.5 3:.5 4:1 | 3:.5 4:.5 5:.5 6:.5 5:.5 3:.5 1:1 | 2:.5 1:.5 0:.5 r:.5 0:.5 r:.5 0:1",
        "5:1 5:.5 7:.5 5:1 3:1 | 4:1 4:.5 5:.5 4:1 2:1 | 3:.5 2:.5 3:.5 5:.5 8:1 5:1 | 4:.5 r:.5 3:.5 r:.5 1:.5 6,:.5 4,:1",
        "r...f...r...f...", "k.h.S.h.k.h.S.hh", "off", 0.5),
    # Laid-back disco funk with octave bass.
    "classic_groove": Track(11, 57, "dorian", [0, 0, 3, 0, 5, 6, 0, 4],
        "0:.75 2:.25 r:.5 3:.5 4:.5 r:.5 6:.5 4:.5 | r:.5 3:.5 4:.5 3:.25 2:.25 0:1 r:1 | 3:.75 5:.25 r:.5 5:.5 7:.5 r:.5 5:.5 3:.5 | r:.5 4:.5 2:.5 1:.5 0:1 r:1",
        "7:1 5:.5 4:.5 5:1.5 r:.5 | 8:1 6:.5 5:.5 6:1.5 r:.5 | 4:.5 6:.5 7:.5 6:.5 4:.5 3:.5 2:1 | 1:.5 2:.5 4:.5 r:.5 1:1 r:1",
        "r.or..o.r.of..o.", "K.h.S.h.K.kkS.oh", "stab", 0.25),
    # Cold sequencer steps.
    "robot": Track(10, 52, "minor", [0, 0, 5, 6, 3, 3, 5, 4],
        "0:.25 0:.25 7:.25 0:.25 r:.5 4:.5 r:1 3:.5 4:.5 | 0:.25 0:.25 7:.25 0:.25 r:.5 6:.5 r:1 5:.5 4:.5 | 2:.25 2:.25 7:.25 2:.25 r:.5 5:.5 r:1 4:.5 2:.5 | 1:.25 1:.25 8:.25 1:.25 r:.5 3:.5 1:1 r:1",
        "7:1 r:.5 5:.5 3:1 r:1 | 7:.5 8:.5 9:.5 7:.5 5:1 r:1 | 5:1 r:.5 4:.5 2:1 r:1 | 4:.5 4:.5 r:.5 4:.5 6:.5 8:.5 6:1",
        "r.r.o.r.r.r.o.f.", "k.h.S.h.k.k.S.hh", "arp", 0.125),
    # Eighties sitcom swagger.
    "fresh_swing": Track(11, 60, "major", [0, 5, 3, 4, 3, 4, 2, 5],
        "4:.5 5:.5 4:.5 2:1 r:.5 0:.5 2:.5 | 5:.5 4:.5 2:.5 0:1 r:1.5 | 3:.5 4:.5 5:.5 7:1 r:.5 5:.5 3:.5 | 4:.5 3:.5 1:.5 4,:.5 1:1 r:1",
        "7:.75 5:.75 3:.5 5:1 r:1 | 8:.75 6:.75 4:.5 6:1 r:1 | 6:.5 4:.5 2:.5 4:.5 6:.5 7:.5 8:1 | 7:.5 5:.5 4:.5 2:.5 0:1 r:1",
        "r..rr.f.r..ro.f.", "k.hhS.h.k.hkS.o.", "stab", 0.5, swing=0.1),
    # Crowd warmer: short riff, answers, big stabs.
    "hype_hop": Track(8, 55, "blues", [0, 0, 3, 6, 5, 3, 0, 4],
        "0:.5 0:.25 1:.25 r:.5 2:.5 1:.5 0:.5 r:1 | 0:.5 0:.25 1:.25 r:.5 4:.5 2:.5 1:.5 r:1 | 2:.5 2:.25 3:.25 r:.5 4:.5 5:.5 4:.5 r:1 | 6:.5 5:.5 4:.5 1:.5 2:1 r:1",
        "6:.5 r:.5 6:.5 5:.5 4:1 r:1 | 5:.5 r:.5 5:.5 4:.5 2:1 r:1 | 4:.25 4:.25 5:.5 4:.5 2:.5 1:.5 2:.5 0:1 | 4:.5 5:.5 6:.5 8:.5 10:1 r:1",
        "r.....r.o..r..f.", "K.hhS.hkh.K.S.hh", "stab", 0.25),
    # Four on the floor, galloping bass.
    "pony_ride": Track(9, 59, "minor", [0, 0, 5, 6, 3, 0, 5, 4],
        "0:.5 0:.5 2:.5 0:.5 r:.5 4:.5 3:.5 2:.5 | 0:.5 0:.5 2:.5 0:.5 r:.5 3:.5 2:.5 1:.5 | 2:.5 2:.5 5:.5 2:.5 r:.5 5:.5 4:.5 2:.5 | 3:.5 3:.5 1:.5 3:.5 4:.5 r:.5 4:1",
        "7:1.5 5:.5 3:1 5:1 | 4:1.5 2:.5 0:1 2:1 | 5:1 7:1 9:1 7:1 | 6:.5 6:.5 8:.5 6:.5 4:.5 4:.5 8:1",
        "r.rrr.rrr.rro.of", "K.o.S.o.K.o.S.oh", "off", 0.5),
    # Power chords and a widdly solo.
    "air_guitar": Track(8, 52, "blues", [0, 0, 6, 3, 5, 6, 0, 4],
        "0:.5 0:.25 0:.25 1:.5 0:.5 2:.5 1:.5 0:1 | 0:.5 0:.25 0:.25 4:.5 3:.25 2:.25 1:.5 0:.5 r:1 | 5,:.5 5,:.25 5,:.25 0:.5 1:.5 2:1 2:1 | 2:.5 4:.5 5:.5 4:.25 2:.25 1:.5 2:.5 0:1",
        "6:.25 5:.25 4:.25 5:.25 6:.25 5:.25 4:.25 5:.25 8:1 6:1 | 7:.25 6:.25 5:.25 6:.25 7:.25 6:.25 5:.25 6:.25 8:1 8:1 | 6:.25 5:.25 4:.25 2:.25 4:.25 2:.25 1:.25 0:.25 1:.5 2:.5 4:1 | 5:.5 5:.5 4:.5 4:.5 2:.5 1:.5 4:1",
        "r.rrr.r.r.rrr.f.", "K.h.S.h.KkK.S.h.", "power", 0.5),
    # Electro breakbeat.
    "break_spin": Track(10, 55, "dorian", [0, 0, 3, 0, 6, 3, 0, 4],
        "r:.5 4:.25 4:.25 r:.25 6:.25 4:.5 2:.5 0:.5 r:1 | r:.5 4:.25 4:.25 r:.25 7:.25 6:.5 4:.5 2:.5 r:1 | r:.5 5:.25 5:.25 r:.25 7:.25 5:.5 3:.5 5:.5 r:1 | 4:.25 3:.25 2:.25 1:.25 0:.5 r:.5 0:.5 r:.5 6,:1",
        "8:.5 6:.5 r:.5 6:.5 8:.5 9:.5 8:1 | 7:.5 5:.5 r:.5 5:.5 7:.5 8:.5 7:1 | 4:.25 6:.25 7:.25 6:.25 4:.25 6:.25 7:.25 6:.25 4:1 r:1 | 1:.5 4:.5 6:.5 8:.5 6:1 r:1",
        "r..r..r.o.r..f..", "K.h.S.hk.kK.Shhh", "arp", 0.125),
    # Off-beat hats and octave bass under a mirror ball.
    "disco_point": Track(10, 57, "minor", [0, 3, 6, 2, 5, 3, 4, 4],
        "4:1 2:.5 4:.5 r:.5 5:.5 4:.5 2:.5 | 3:1 5:.5 7:.5 r:.5 5:.5 3:1 | 6:1 5:.5 3:.5 r:.5 1:.5 3:.5 5:.5 | 4:1.5 3:.5 2:1 r:1",
        "7:.5 5:.5 7:.5 9:.5 r:.5 7:.5 5:1 | 7:.5 5:.5 3:.5 5:.5 r:.5 7:.5 10:1 | 8:.5 6:.5 4:.5 6:.5 r:.5 8:.5 6:1 | 4:.5 4:.5 6:.5 6:.5 8:.5 8:.5 11:1",
        "r.o.r.o.r.o.r.o.", "K.o.S.o.K.o.S.oo", "arp", 0.25),
    # Smooth and dark, bass creeping along.
    "moonwalk": Track(10, 54, "dorian", [0, 0, 3, 3, 5, 6, 0, 4],
        "r:1 4:.5 6:.5 r:.5 4:.5 3:.5 2:.5 | r:.5 0:.5 2:.5 0:.5 6,:1 0:1 | r:1 5:.5 7:.5 r:.5 5:.5 3:.5 5:.5 | r:.5 4:.5 3:.5 1:.5 0:1 r:1",
        "7:1.5 9:.5 7:1 5:1 | 8:1.5 6:.5 4:1 6:1 | 4:.5 2:.5 r:.5 4:.5 7:1 6:.5 4:.5 | 1:.5 3:.5 4:.5 r:.5 8:1 r:1",
        "r.t.f.t.r.t.f.o.", "k.h.S.h.k.h.S.hh", "stab", 0.125),
    # Latin beach party.
    "macarena": Track(12, 62, "major", [0, 3, 4, 0, 5, 3, 1, 4],
        "4:.75 4:.25 2:.5 4:.5 5:.5 4:.5 r:1 | 5:.75 5:.25 3:.5 5:.5 7:.5 5:.5 r:1 | 6:.5 5:.5 4:.5 3:.5 1:.5 3:.5 4:1 | 2:.5 r:.5 0:.5 2:.5 0:1 r:1",
        "7:1 r:.5 9:.5 7:.5 5:.5 2:1 | 5:1 r:.5 7:.5 5:.5 3:.5 0:1 | 1:.5 3:.5 5:.5 8:.5 7:.5 5:.5 3:1 | 4:.5 4:.5 6:.5 6:.5 8:1 r:1",
        "r..rf...r..rf.o.", "K.hkS.hkK.hkS.hh", "off", 0.25),
    # Oompah with clucking grace notes.
    "chicken_dance": Track(10, 67, "major", [0, 0, 4, 4, 3, 0, 4, 0],
        "2:.25 2:.25 4:.5 2:.25 2:.25 4:.5 0:.25 0:.25 2:.25 0:.25 r:1 | 2:.25 2:.25 4:.5 2:.25 2:.25 5:.5 4:.25 2:.25 0:.5 r:1 | 1:.25 1:.25 4:.5 1:.25 1:.25 4:.5 6,:.25 6,:.25 1:.25 6,:.25 r:1 | 4:.25 3:.25 1:.5 3:.25 1:.25 6,:.5 4,:1 r:1",
        "5:1 7:.5 5:.5 3:1 5:1 | 4:1 7:.5 4:.5 2:1 4:1 | 3:.5 4:.5 6:.5 4:.5 8:1 6:1 | 7:.5 4:.5 2:.5 4:.5 0:1 r:1",
        "r...f...r...f...", "k.h.s.h.k.h.s.hh", "off", 0.5),
    # The real thing: "Korobeiniki", a Russian folk song from the 1860s (public domain).
    "cossack_kick": Track(8, 57, "minor", [4, 0, 4, 0, 3, 0, 4, 0],
        "4:1 1:.5 2:.5 3:1 2:.5 1:.5 | 0:1 0:.5 2:.5 4:1 3:.5 2:.5 | 1:1.5 2:.5 3:1 4:1 | 2:1 0:1 0:1 r:1",
        "r:.5 3:1 5:.5 7:1 6:.5 5:.5 | 4:1.5 2:.5 4:1 3:.5 2:.5 | 1:1 1:.5 2:.5 3:1 4:1 | 2:1 0:1 0:1 r:1",
        "r.f.r.f.r.f.r.f.", "k.S.k.S.k.S.kSSS", "off", 0.25),
    # Garden hose funk.
    "sprinkler": Track(11, 58, "mixo", [0, 0, 6, 3, 3, 0, 6, 4],
        "0:.25 0:.25 0:.25 0:.25 2:.25 2:.25 2:.25 2:.25 4:1 r:1 | 4:.25 4:.25 4:.25 4:.25 5:.25 5:.25 5:.25 5:.25 7:1 r:1 | 6:.5 5:.5 r:.5 3:.5 1:.5 3:.5 6,:1 | 5:.5 3:.5 r:.5 2:.5 0:1 r:1",
        "7:.5 r:.25 7:.25 5:.5 3:.5 5:1 r:1 | 4:.5 r:.25 4:.25 2:.5 0:.5 2:1 r:1 | 8:.5 r:.25 8:.25 6:.5 5:.5 3:.5 5:.5 6:1 | 4:.5 5:.5 4:.5 3:.5 1:1 r:1",
        "r..or.r..f.or.t.", "K.hhS.hhKkhhS.ho", "stab", 0.25),
    # Low and wobbly.
    "worm": Track(10, 50, "dorian", [0, 6, 3, 0, 5, 3, 6, 4],
        "0:.5 1:.5 2:.5 3:.5 4:.5 3:.5 2:.5 1:.5 | 6,:.5 0:.5 1:.5 2:.5 3:.5 2:.5 1:.5 0:.5 | 3:.5 4:.5 5:.5 6:.5 7:.5 6:.5 5:.5 3:.5 | 4:.5 2:.5 1:.5 6,:.5 0:1 r:1",
        "5:.5 7:.5 9:.5 7:.5 5:.5 7:.5 4:1 | 3:.5 5:.5 7:.5 5:.5 3:.5 5:.5 2:1 | 6:.5 5:.5 6:.5 8:.5 10:.5 8:.5 6:1 | 4:.5 6:.5 8:.5 6:.5 4:1 r:1",
        "r.r.o.r.r.r.o.f.", "k.h.S.h.k.k.S.h.", "arp", 0.5),
    # Early nineties house piano feel.
    "running_man": Track(9, 56, "minor", [0, 5, 6, 0, 3, 6, 5, 4],
        "4:.75 4:.75 4:.5 2:.75 0:.75 r:.5 | 5:.75 5:.75 5:.5 4:.75 2:.75 r:.5 | 3:.75 3:.75 3:.5 6:.75 5:.75 r:.5 | 4:.75 2:.75 1:.5 0:1 r:1",
        "7:.75 9:.75 7:.5 5:1 r:1 | 8:.75 10:.75 8:.5 6:1 r:1 | 9:.75 7:.75 5:.5 7:1 r:1 | 8:.5 6:.5 4:.5 6:.5 8:.5 r:.5 8:1",
        "..r...r...r...ro", "K.o.S.o.K.o.SkoS", "stab", 0.5),
    # Relentless rave.
    "shuffle": Track(8, 52, "minor", [0, 0, 5, 6, 3, 6, 0, 4],
        "0:.25 r:.25 2:.25 0:.25 r:.25 4:.25 r:.25 0:.25 3:.25 r:.25 2:.25 r:.25 0:1 | 0:.25 r:.25 2:.25 0:.25 r:.25 6:.25 r:.25 0:.25 4:.25 r:.25 3:.25 r:.25 2:1 | 5:.25 r:.25 7:.25 5:.25 r:.25 9:.25 r:.25 5:.25 7:.25 r:.25 5:.25 r:.25 4:1 | 6:.25 r:.25 8:.25 6:.25 r:.25 8:.25 r:.25 6:.25 4:.25 r:.25 3:.25 r:.25 1:1",
        "9:1 7:.5 5:.5 2:1 7:1 | 8:1 6:.5 5:.5 3:1 6:1 | 7:1 4:.5 2:.5 0:1 4:1 | 8:.25 6:.25 4:.25 6:.25 8:.25 6:.25 4:.25 6:.25 8:.5 8:.5 11:1",
        "..rr..rr..rr..ro", "K.o.K.o.K.o.K.oS", "arp", 0.25),
    # Sugar rush.
    "bunny_hips": Track(7, 64, "major", [3, 4, 5, 2, 3, 4, 0, 4],
        "5:.5 5:.5 3:.5 5:.5 7:1 5:1 | 6:.5 6:.5 4:.5 6:.5 8:1 6:1 | 7:.5 6:.5 5:.5 4:.5 2:1 5:1 | 4:.5 2:.5 1:.5 2:.5 4:1 r:1",
        "7:.5 r:.5 10:.5 7:.5 5:.5 7:.5 5:1 | 8:.5 r:.5 11:.5 8:.5 6:.5 8:.5 6:1 | 9:.5 7:.5 4:.5 7:.5 9:.5 7:.5 11:1 | 8:.5 6:.5 8:.5 6:.5 4:1 r:1",
        "r.o.r.o.r.o.r.o.", "K.o.S.o.K.o.S.oS", "arp", 0.25),
    # Graveyard groove.
    "zombie_shuffle": Track(10, 49, "minor", [0, 0, 5, 4, 3, 0, 5, 4],
        "0:.5 r:.5 0:.5 2:.5 r:.5 1:.5 0:1 | 4:.5 r:.5 4:.5 5:.5 r:.5 4:.5 2:1 | 5:.5 r:.5 5:.5 7:.5 r:.5 5:.5 4:.5 2:.5 | 1:1 3:.5 1:.5 4,:1 r:1",
        "7:1.5 5:.5 3:1 5:1 | 4:1.5 2:.5 0:1 2:1 | 7:.5 5:.5 2:.5 5:.5 7:.5 9:.5 7:1 | 8:1 6:1 4:1 r:1",
        "r..r..o.r..r.f.o", "K.h.S.h.KkhkS.h.", "stab", 0.125),
    # The real thing: main theme of Offenbach's "Galop infernal" (1858, public domain). The second half is new.
    "can_can": Track(8, 62, "major", [0, 0, 4, 0, 3, 0, 1, 4],
        "0:2 1:.5 3:.5 2:.5 1:.5 | 4:1 4:1 4:.5 5:.5 2:.5 3:.5 | 1:1 1:1 1:.5 3:.5 2:.5 1:.5 | 0:.5 7:.5 6:.5 5:.5 4:.5 3:.5 2:.5 1:.5",
        "5:.5 7:.25 5:.25 3:.5 5:.5 10:.5 7:.5 5:1 | 4:.5 7:.25 4:.25 2:.5 4:.5 9:.5 7:.5 4:1 | 3:.25 5:.25 8:.25 5:.25 3:.25 5:.25 8:.25 5:.25 10:.5 8:.5 5:1 | 4:.25 6:.25 8:.25 6:.25 4:.25 6:.25 8:.25 6:.25 11:1 r:1",
        "r.o.f.o.r.o.f.o.", "k.S.k.S.k.S.k.SS", "off", 0.5),
    # Heavy, slow half-time with space for the pose.
    "dab": Track(9, 53, "minor", [0, 0, 5, 6, 3, 5, 0, 4],
        "0:.5 0:.5 r:.5 7:1 r:.5 4:.5 2:.5 | 0:.5 0:.5 r:.5 6:1 r:.5 4:.5 3:.5 | 2:.5 2:.5 r:.5 7:1 r:.5 5:.5 4:.5 | 3:.5 3:.5 r:.5 8:1 r:.5 6:.5 3:.5",
        "9:.5 r:.5 7:.5 5:.5 r:1 2:1 | 7:.5 r:.5 5:.5 9:.5 r:1 5:1 | 4:.25 5:.25 4:.25 2:.25 0:.5 r:.5 7:1 r:1 | 8:.5 6:.5 4:.5 1:.5 4:1 r:1",
        "r.....r.o...r.f.", "K.hhh.hhS.hkhhhh", "stab", 0.25),
    # Dark trap bounce, two notes tossed back and forth.
    "67": Track(10, 53, "minor", [0, 0, 5, 4, 3, 5, 6, 4],
        "4:.5 5:.5 r:1 4:.5 5:.5 r:1 | 4:.5 4:.25 4:.25 5:.5 4:.5 2:1 r:1 | 2:.5 5:.5 r:1 2:.5 5:.5 r:1 | 3:.5 3:.25 3:.25 1:.5 3:.5 4:1 r:1",
        "7:1 5:.5 3:.5 5:1 r:1 | 7:.5 5:.5 4:.5 2:.5 5:1 r:1 | 8:1 6:.5 5:.5 3:1 r:1 | 4:.5 5:.5 r:.5 4:.5 5:.5 r:.5 8:1",
        "r.....r...r.o...", "K.h.h.hkS.h.hkh.", "stab", 0.25),
    # Night drive: cowbell riff over a growling bass.
    "sigma": Track(9, 49, "minor", [0, 0, 5, 4, 3, 5, 0, 4],
        "0:.5 0:.25 2:.25 r:.5 4:.5 3:.5 2:.5 0:.5 r:.5 | 0:.5 0:.25 2:.25 r:.5 6:.5 4:.5 3:.5 2:.5 r:.5 | 5:.5 5:.25 4:.25 r:.5 2:.5 4:.5 5:.5 2:1 | 1:.5 1:.25 3:.25 r:.5 4:.5 3:.5 1:.5 4,:1",
        "7:.75 7:.25 5:.5 3:.5 5:1 r:1 | 7:.75 7:.25 9:.5 7:.5 5:1 r:1 | 4:.25 r:.25 4:.25 r:.25 7:.5 4:.5 2:.5 4:.5 0:1 | 8:.5 6:.5 4:.5 3:.5 1:1 4:1",
        "r..r..r.r..r..o.", "K..hS..kK.khS.hh", "power", 0.25),
    # Quiet and smug.
    "mewing": Track(12, 57, "dorian", [0, 3, 0, 4, 5, 3, 6, 4],
        "0:.5 r:.5 2:.5 4:.5 r:1 6:.5 4:.5 | 3:.5 r:.5 5:.5 3:.5 r:1 2:.5 3:.5 | 4:.5 r:.5 2:.5 0:.5 r:1 2:.5 4:.5 | 1:1 4:.5 3:.5 1:1 r:1",
        "7:1.5 5:.5 3:1 r:1 | 5:1.5 3:.5 0:1 r:1 | 6:.5 8:.5 6:.5 5:.5 3:1 r:1 | 4:.5 3:.5 1:.5 3:.5 4:1 r:1",
        "r..f..o.r..t..f.", "k..hs..hk.khs..h", "stab", 0.125, swing=0.12),
    # Calm river, unbothered.
    "aura_farm": Track(11, 55, "minor", [5, 6, 0, 0, 3, 6, 5, 4],
        "2:.75 4:.75 5:.5 4:1 2:1 | 3:.75 4:.75 6:.5 3:1 1:1 | 4:.75 2:.75 0:.5 2:1 4:1 | 4:.5 3:.5 2:.5 0:.5 0:1 r:1",
        "7:1 5:.5 7:.5 5:1 3:1 | 8:1 6:.5 5:.5 3:1 1:1 | 7:1 5:.5 4:.5 2:1 0:1 | 1:.5 3:.5 4:.5 6:.5 8:1 r:1",
        "r..r..o...r.r.f.", "K.hkS.h.h.kkS.hh", "arp", 0.125),
    # Everything flashes, everybody wins.
    "jackpot": Track(8, 57, "major", [5, 3, 0, 4, 3, 4, 5, 4],
        "7:.5 r:.25 7:.25 5:.5 7:.5 9:1 7:1 | 7:.5 r:.25 7:.25 5:.5 3:.5 5:1 3:1 | 4:.5 r:.25 4:.25 2:.5 4:.5 7:1 4:1 | 6:.5 5:.5 4:.5 1:.5 4:1 r:1",
        "10:1 9:.5 7:.5 5:1 7:1 | 8:1 6:.5 8:.5 11:1 8:1 | 9:.5 7:.5 5:.5 7:.5 9:.5 7:.5 12:1 | 11:.5 8:.5 6:.5 8:.5 4:1 r:1",
        "r.r.r.r.r.r.r.r.", "K.h.K.hkK.h.K.kS", "off", 0.5),
    # Opens with Tchaikovsky's "Dance of the Sugar Plum Fairy" (1892, public domain), the answers are new.
    "ballerina": Track(10, 64, "minor", [0, 3, 0, 4, 5, 3, 0, 4],
        "2:.25 0:.25 2:.5 1:.5 6,+:.5 0:.5 6,:.25 6,:.25 6,:.5 5,+:.25 5,+:.25 | 5,+:.5 5,:.25 5,:.25 5,:.5 4,:.25 0:.25 5,:.25 0:.25 4,:1.5 | 4:.25 2:.25 4:.5 2:.5 0:.5 2:.5 4:.25 4:.25 7:1 | 6:.5 4:.25 3:.25 1:.5 3:.5 4,:1 r:1",
        "7:1 5:.5 4:.5 2:1 5:1 | 3:1 5:.5 7:.5 5:1 3:1 | 2:.5 4:.5 7:.5 4:.5 2:.5 4:.5 0:1 | 1:.5 3:.5 4:.5 6:.5 4:1 r:1",
        "r...f...r...f...", "k...h...k...h.h.", "arp", 0.125),
    # Cute, tiptoeing, made for paws.
    "paw_pop": Track(10, 67, "penta", [0, 5, 3, 4, 3, 2, 1, 4],
        "0:.5 r:.5 2:.5 r:.5 4:.25 3:.25 2:.5 0:1 | 4,:.5 r:.5 0:.5 r:.5 2:.25 1:.25 0:.5 4,:1 | 3,:.5 r:.5 0:.5 r:.5 1:.25 2:.25 3:.5 4:1 | 3:.5 2:.5 1:.5 r:.5 1:1 r:1",
        "5:.5 4:.5 r:.5 5:.5 7:.5 5:.5 r:1 | 4:.5 3:.5 r:.5 4:.5 6:.5 4:.5 r:1 | 3:.5 2:.5 1:.5 2:.5 3:.5 4:.5 5:1 | 6:.25 5:.25 4:.25 3:.25 4:.5 r:.5 1:1 r:1",
        "r...f...r...f.t.", "k.h.s.h.k.h.s.hh", "arp", 0.125, swing=0.08),
    # Sneaky bass riff, giggling answers.
    "wiggle_butt": Track(9, 53, "blues", [0, 0, 3, 0, 5, 5, 0, 4],
        "0:.25 r:.25 0:.25 r:.25 3:.5 2:.5 r:.5 6:.25 6:.25 r:1 | 0:.25 r:.25 0:.25 r:.25 3:.5 2:.5 r:.5 5:.25 6:.25 r:1 | 2:.25 r:.25 2:.25 r:.25 5:.5 4:.5 r:.5 8:.25 8:.25 r:1 | 4:.5 3:.5 2:.5 1:.5 0:.5 r:.5 6:.25 6:.25 r:.5",
        "6:.5 7:.5 6:.5 4:.5 5:1 r:1 | 5:.5 6:.5 5:.5 4:.5 2:1 r:1 | 0:.25 1:.25 2:.25 3:.25 4:.25 3:.25 2:.25 1:.25 0:1 r:1 | 4:.25 r:.25 4:.25 r:.25 5:.25 r:.25 5:.25 r:.25 10:1 r:1",
        "r.r.t.f...r.o.f.", "k.hks.h.kkh.s.hh", "off", 0.25),
    # Runaway chase music.
    "zoomies": Track(7, 62, "major", [0, 3, 4, 0, 5, 1, 4, 4],
        "0:.25 1:.25 2:.25 3:.25 4:.5 2:.5 4:.5 7:.5 4:1 | 5:.25 4:.25 3:.25 4:.25 5:.5 3:.5 5:.5 8:.5 5:1 | 6:.25 5:.25 4:.25 5:.25 6:.5 4:.5 8:.5 6:.5 4:1 | 7:.25 6:.25 5:.25 4:.25 3:.25 2:.25 1:.25 6,:.25 0:1 r:1",
        "9:.5 7:.5 5:.5 7:.5 9:.25 8:.25 7:.25 6:.25 5:1 | 8:.5 5:.5 3:.5 5:.5 8:.25 7:.25 6:.25 5:.25 3:1 | 4:.25 5:.25 6:.25 7:.25 8:.25 7:.25 6:.25 5:.25 4:.5 6:.5 8:1 | 11:.5 8:.5 6:.5 4:.5 1:.25 2:.25 3:.25 4:.25 6:1",
        "r.f.r.f.r.f.r.f.", "K.hhS.hhK.hhS.hh", "arp", 0.5),
}


# name: (chords, answers, strings, percussion on top, vowels sung one after the other)
BAND = {
    "griddy": ("brass", "marimba", False, "clap", "aoae"),
    "floss": ("guitar", "brass", False, "clap", "aeao"),
    "citrus_shuffle": ("organ", "marimba", False, "bell", "ouao"),
    "loser_kick": ("organ", "brass", False, "tamb", "aaeo"),
    "classic_groove": ("guitar", "brass", True, "clap", "aoea"),
    "robot": ("organ", "guitar", False, "clap", "oioe"),
    "fresh_swing": ("brass", "organ", True, "clap", "aoua"),
    "hype_hop": ("brass", "guitar", False, "clap", "aeoa"),
    "pony_ride": ("guitar", "brass", True, "bell", "eoea"),
    "air_guitar": ("guitar", "guitar", False, "tamb", "aeaa"),
    "break_spin": ("organ", "brass", False, "bell", "oaoe"),
    "disco_point": ("guitar", "brass", True, "tamb", "aoao"),
    "moonwalk": ("brass", "marimba", True, "clap", "oueo"),
    "macarena": ("guitar", "brass", False, "bell", "aeoa"),
    "chicken_dance": ("organ", "marimba", False, "tamb", "aeae"),
    "cossack_kick": ("guitar", "organ", True, "tamb", "oaoa"),
    "sprinkler": ("brass", "guitar", False, "bell", "aoae"),
    "worm": ("organ", "marimba", True, "clap", "ouoa"),
    "running_man": ("organ", "brass", True, "clap", "aeao"),
    "shuffle": ("brass", "organ", True, "clap", "eoeo"),
    "bunny_hips": ("marimba", "brass", True, "tamb", "aiao"),
    "zombie_shuffle": ("organ", "marimba", True, "bell", "ouoo"),
    "can_can": ("brass", "marimba", True, "tamb", "aeaa"),
    "dab": ("brass", "marimba", True, "clap", "oaoe"),
    "67": ("brass", "marimba", True, "clap", "iee"),
    "sigma": ("guitar", "brass", True, "clap", "oaoa"),
    "mewing": ("guitar", "marimba", False, "snap", "uouo"),
    "aura_farm": ("marimba", "guitar", True, "clap", "oaou"),
    "jackpot": ("brass", "marimba", True, "clap", "aeia"),
    "ballerina": ("marimba", "organ", True, "tamb", "uouo"),
    "paw_pop": ("marimba", "guitar", False, "bell", "oueu"),
    "wiggle_butt": ("guitar", "marimba", False, "bell", "ueuo"),
    "zoomies": ("guitar", "marimba", True, "tamb", "aeio"),
}

# What makes a genre recognisable. bass: kind of bass, lead: instrument on the melody (the voice sings if missing),
# double: instrument supporting the voice, perc: extra percussion, shout: beats of a bar where the crowd yells "hey".
STYLE = {
    "griddy": dict(bass="808", perc=("rolls",), double="marimba"),
    "67": dict(bass="808", perc=("rolls",), shout=(1.5, 3.5)),
    "dab": dict(bass="808", perc=("rolls",), shout=(1,)),
    "aura_farm": dict(bass="808", perc=("rolls", "snap")),
    "mewing": dict(bass="808", perc=("snap",)),
    "hype_hop": dict(bass="808", shout=(1, 3)),
    "sigma": dict(bass="growl", lead="cowbell", perc=("rolls",)),
    "moonwalk": dict(bass="slap", perc=("snap", "shaker")),
    "zombie_shuffle": dict(bass="slap", perc=("shaker",), double="brass"),
    "classic_groove": dict(bass="slap", perc=("shaker",), double="brass"),
    "sprinkler": dict(bass="slap", perc=("conga",)),
    "floss": dict(bass="slap", perc=("snap",)),
    "fresh_swing": dict(bass="slap", perc=("snap",), double="brass"),
    "macarena": dict(bass="slap", perc=("conga", "shaker"), shout=(3.5,)),
    "disco_point": dict(bass="slap", perc=("shaker",), double="strings"),
    "pony_ride": dict(bass="growl", double="supersaw", shout=(1.5, 3.5)),
    "shuffle": dict(bass="growl", double="supersaw", perc=("shaker",)),
    "running_man": dict(bass="growl", double="supersaw", shout=(3,)),
    "bunny_hips": dict(bass="growl", double="supersaw", perc=("shaker",)),
    "jackpot": dict(bass="growl", double="supersaw", shout=(1, 3)),
    "break_spin": dict(bass="growl", perc=("conga",)),
    "robot": dict(bass="growl", double="cowbell"),
    "air_guitar": dict(bass="growl", double="guitar"),
    "cossack_kick": dict(shout=(3.5,), double="organ"),
    "chicken_dance": dict(double="brass"),
    "loser_kick": dict(double="brass"),
    "ballerina": dict(lead="noteblock", double="marimba"),
    "worm": dict(bass="slap", perc=("conga",)),
    "wiggle_butt": dict(bass="slap", perc=("conga",)),
}

# Resonances of the vocal tract in Hz with their strength
VOWELS = {
    "a": ((750, 1.0), (1150, 0.6), (2600, 0.16)),
    "e": ((480, 1.0), (1650, 0.42), (2450, 0.2)),
    "i": ((320, 1.0), (2100, 0.3), (2800, 0.18)),
    "o": ((480, 1.0), (850, 0.55), (2500, 0.08)),
    "u": ((330, 1.0), (720, 0.35), (2300, 0.05)),
}
# The singer stays between A3 and C5, whole melodies move by octaves to fit.
VOICE_CENTER = 63


def hz(midi):
    return 440.0 * 2 ** ((midi - 69) / 12)


def pitch(scale, degree):
    octave, step = divmod(degree, len(scale))
    return 12 * octave + scale[step]


def parse(melody):
    notes, beat = [], 0.0
    for token in melody.replace("|", " ").split():
        name, length = token.split(":")
        length = float(length)
        if name != "r":
            # ' and , are octaves, + is a semitone up
            octave = name.count("'") - name.count(",") + name.count("+") / 12
            notes.append((beat, length, int(name.rstrip("',+")), octave))
        beat += length
    if abs(beat - 16) > 1e-6:
        raise ValueError(f"melody is {beat} beats long, not 16: {melody}")
    return notes


class Song:
    def __init__(self, track):
        self.track = track
        self.beat = track.ticks / 20
        self.samples = round(BEATS * self.beat * RATE) * OVER
        self.mix = np.zeros(self.samples)
        self.rng = np.random.default_rng(len(track.a) * 31 + track.key)

    def add(self, beat, wave, level):
        """Adds a sound, wrapping past the end of the loop."""
        step = beat * 4
        if self.track.swing and round(step) % 2 == 1:
            beat += self.track.swing / 4
        start = int(beat * self.beat * RATE * OVER)
        index = (start + np.arange(len(wave))) % self.samples
        self.mix[index] += wave * level

    def envelope(self, seconds, attack, decay, sustain):
        """Volume per console frame, rounded to 16 steps like the real chips."""
        frames = max(1, int(np.ceil(seconds / FRAME)))
        t = np.arange(frames) * FRAME
        level = np.where(t < attack, (t + FRAME) / (attack + FRAME), sustain + (1 - sustain) * np.exp(-(t - attack) / decay))
        level[-1] *= 0.4
        level = np.round(np.clip(level, 0, 1) * 15) / 15
        n = int(seconds * RATE * OVER)
        out = np.repeat(level, int(FRAME * RATE * OVER) + 1)[:n]
        # half a millisecond of smoothing keeps the steps from clicking
        k = int(0.0005 * RATE * OVER)
        out = np.convolve(np.pad(out, (k, 0)), np.ones(k) / k, "same")[k:]
        fade = min(len(out), 2 * k)
        out[-fade:] *= np.linspace(1, 0, fade)
        return out

    def pulse(self, notes, seconds, duty, envelope, vibrato=0.0, slide=0.0):
        """notes: midi notes to cycle through frame by frame, one for a plain tone."""
        n = int(seconds * RATE * OVER)
        frame = (np.arange(n) / (FRAME * RATE * OVER)).astype(int)
        midi = np.asarray(notes, float)[frame // 2 % len(notes)]
        t = frame * FRAME
        if vibrato:
            midi = midi + vibrato * np.sin(2 * np.pi * 6 * t) * (t > 0.18)
        if slide:
            midi = midi - slide * np.clip(1 - t / 0.05, 0, 1)
        phase = np.cumsum(hz(midi)) / (RATE * OVER) % 1
        return (np.where(phase < duty, 1.0, -1.0) - (2 * duty - 1)) * envelope[:n]

    def voice(self, midi, seconds, vowel, previous=None, soft=False):
        """A sung vowel: harmonics of the note shaped by the resonances of an open mouth, sliding in from the last note."""
        n = int(seconds * RATE)
        t = np.arange(n) / RATE
        glide = 0.0 if previous is None else np.clip(previous - midi, -7, 7)
        pitch_now = midi + glide * np.exp(-t / 0.028) + 0.28 * np.sin(2 * np.pi * 5.6 * t) * np.clip((t - 0.16) / 0.15, 0, 1)
        f0 = hz(pitch_now)
        phase = 2 * np.pi * np.cumsum(f0) / RATE
        # The mouth opens from "oo" into the vowel, which makes every note start like a soft "wah"
        opening = 1 - np.exp(-t / 0.035)
        out = np.zeros(n)
        for k in range(1, int(4200 / hz(midi)) + 1):
            strength = np.zeros(n)
            for (fa, ga), (fb, gb) in zip(VOWELS["u"], VOWELS[vowel]):
                center = fa + (fb - fa) * opening
                gain = ga + (gb - ga) * opening
                width = 70 + center * 0.09
                strength += gain / (1 + ((k * f0 - center) / width) ** 2)
            out += (strength + 0.04) / k**0.35 * np.sin(k * phase + k * 0.7)
        attack, release = (0.09, 0.12) if soft else (0.022, 0.05)
        out *= np.minimum(1, t / attack) * np.minimum(1, (seconds - t) / min(release, seconds / 2)) * (0.75 + 0.25 * np.exp(-t / 0.25))
        out /= max(1e-6, np.sqrt(np.mean(out**2)) * 2.2)
        # 5 bit samples, the grit of a cartridge
        return np.repeat(np.round(np.clip(out, -1, 1) * 15) / 15, OVER)

    def instrument(self, name, notes, seconds):
        """One chord or note of the band."""
        n = int(seconds * RATE * OVER)
        t = np.arange(n) / (RATE * OVER)
        out = np.zeros(n)
        for i, midi in enumerate(notes):
            f = hz(midi)
            if name == "brass":
                # Two detuned saws that get brighter as they swell
                saw = sum((f * d * t + i * 0.3) % 1 - 0.5 for d in (0.997, 1.004))
                bright = np.clip(t / 0.05, 0.25, 1)
                pulse = np.where(f * t % 1 < 0.5, 0.5, -0.5)
                out += (saw * bright + pulse * (1 - bright)) * np.minimum(1, t / 0.015) * (0.6 + 0.4 * np.exp(-t / 0.15))
            elif name == "guitar":
                # Plucked: narrow pulse closing to a hum, strings struck one after the other
                late = t - i * 0.009
                duty = 0.12 + 0.3 * np.exp(-np.maximum(late, 0) / 0.06)
                out += np.where(f * t % 1 < duty, 0.7, -0.35) * np.exp(-np.maximum(late, 0) / 0.16) * (late > 0)
            elif name == "noteblock":
                # Round and woody, with the little knock of a note block
                out += (np.sin(2 * np.pi * f * t) + 0.3 * np.sin(2 * np.pi * 2 * f * t) * np.exp(-t / 0.08) + 0.35 * np.sin(2 * np.pi * 5.4 * f * t) * np.exp(-t / 0.012)) * np.exp(-t / 0.22)
            elif name == "marimba":
                out += (np.sin(2 * np.pi * f * t) + 0.45 * np.sin(2 * np.pi * 4 * f * t) * np.exp(-t / 0.03)) * np.exp(-t / 0.13)
            elif name == "cowbell":
                out += 0.5 * (np.sign(np.sin(2 * np.pi * f * t)) + np.sign(np.sin(2 * np.pi * 1.48 * f * t)) * 0.7) * (0.75 * np.exp(-t / 0.05) + 0.25 * np.exp(-t / 0.3))
            elif name == "supersaw":
                out += sum((f * d * t + d * 37) % 1 - 0.5 for d in (0.99, 0.996, 1.0, 1.005, 1.011)) * 0.5 * np.minimum(1, t / 0.006)
            elif name == "organ":
                out += 0.45 * sum(g * np.sign(np.sin(2 * np.pi * f * m * t)) for m, g in ((1, 1), (2, 0.5), (3, 0.25))) * np.minimum(1, t / 0.008)
            elif name == "strings":
                out += sum((f * d * t + i * 0.37 + d) % 1 - 0.5 for d in (0.994, 1.0, 1.007)) * 0.6
        if name == "strings":
            out *= np.minimum(1, t / 0.18) * np.minimum(1, (seconds - t) / 0.12)
        out *= np.minimum(1, (n - np.arange(n)) / (0.006 * RATE * OVER))
        return np.round(out / len(notes) ** 0.6 * 15) / 15

    def bass(self, name, midi, seconds, previous):
        """previous: the note before, the 808 slides over from it."""
        if name is None:
            return self.triangle(midi, seconds, 5) * 0.42
        n = int(seconds * RATE * OVER)
        t = np.arange(n) / (RATE * OVER)
        slide = 0 if previous is None or name != "808" else np.clip(previous - midi, -12, 12)
        phase = np.cumsum(hz(midi + slide * np.exp(-t / 0.03) + (10 * np.exp(-t / 0.012) if name == "808" else 0))) / (RATE * OVER)
        if name == "808":
            out = np.tanh(2.4 * np.sin(2 * np.pi * phase) * np.exp(-t / 0.5)) * 0.42
        elif name == "slap":
            out = (np.where(phase % 1 < 0.3, 0.7, -0.3) * np.exp(-t / 0.05) + 0.75 * (1 - 4 * np.abs(phase % 1 - 0.5)) * np.exp(-t / 0.3)) * 0.42
        else:
            # Growl: a saw with its octave, opening quickly
            out = ((phase % 1 - 0.5) + 0.5 * (phase * 1.006 % 1 - 0.5) + 0.8 * np.sin(2 * np.pi * phase)) * (0.5 + 0.5 * np.exp(-t / 0.09)) * 0.36
        out = np.round(out * 40) / 40
        return out * np.minimum(1, t / 0.002) * np.minimum(1, (seconds - t) / 0.008)

    def shout(self, beat, chord):
        """The crowd: three short voices with a breath in front."""
        self.add(beat, self.noise(0.05, 7000, 0.02), 0.09)
        for note in self.triad(chord, 55):
            self.add(beat, self.voice(note, 0.17, "e", note + 5), 0.11)

    def genre_bar(self, bar, chord, style):
        """Percussion and shouts typical for the kind of music."""
        start, perc = bar * 4, style.get("perc", ())
        if "rolls" in perc:
            # Trap hats: triplets or thirty-seconds at the end of every other half bar
            steps = 6 if bar % 2 == 0 else 8
            for i in range(steps):
                self.add(start + (3 if bar % 2 == 0 else 1) + i / steps, self.noise(0.025, 22000, 0.01), 0.035 + 0.03 * i / steps)
        if "snap" in perc:
            for beat in (1, 3):
                self.add(start + beat, self.noise(0.05, 5000, 0.012), 0.16)
                self.add(start + beat, self.triangle(86, 0.03, 4), 0.12)
        if "shaker" in perc:
            for i in range(16):
                self.add(start + i / 4, self.noise(0.04, 18000, 0.018), (0.045, 0.02, 0.032, 0.02)[i % 4])
        if "conga" in perc:
            for beat, note in ((0.5, 62), (0.75, 62), (1.5, 57), (2.5, 62), (3, 57), (3.25, 57), (3.5, 62)):
                self.add(start + beat, self.triangle(note, 0.09, 4), 0.2)
        for beat in style.get("shout", ()):
            self.shout(start + beat, chord)

    def percussion(self, name, beat, level=1.0):
        if name == "clap":
            for delay, strength in ((0, 0.5), (0.011, 0.6), (0.024, 1)):
                self.add(beat + delay / self.beat, self.noise(0.09, 6500, 0.03), 0.17 * strength * level)
        elif name == "bell":
            n = int(0.12 * RATE * OVER)
            t = np.arange(n) / (RATE * OVER)
            tone = np.sign(np.sin(2 * np.pi * 540 * t)) + np.sign(np.sin(2 * np.pi * 800 * t))
            self.add(beat, tone * np.exp(-t / 0.035), 0.055 * level)
        elif name == "tamb":
            self.add(beat, self.noise(0.07, 15000, 0.025), 0.09 * level)

    def triangle(self, midi, seconds, drop=0.0):
        n = int(seconds * RATE * OVER)
        t = np.arange(n) / (RATE * OVER)
        phase = np.cumsum(hz(midi + drop * np.exp(-t / 0.02))) / (RATE * OVER) % 1
        wave = np.round((1 - 4 * np.abs(phase - 0.5)) * 7.5) / 7.5
        fade = min(n // 2, int(0.003 * RATE * OVER))
        wave[:fade] *= np.linspace(0, 1, fade)
        wave[-fade:] *= np.linspace(1, 0, fade)
        return wave

    def noise(self, seconds, clock, decay):
        """A random level held for 1/clock seconds, like a shift register."""
        n = int(seconds * RATE * OVER)
        hold = np.arange(n) * clock // (RATE * OVER)
        bits = self.rng.choice([-1.0, 1.0], int(hold[-1]) + 1)
        t = np.floor(np.arange(n) / (FRAME * RATE * OVER)) * FRAME
        out = bits[hold.astype(int)] * np.exp(-t / decay)
        out[-200:] *= np.linspace(1, 0, 200)
        return out

    def kick(self, beat, level=1.0):
        n = int(0.14 * RATE * OVER)
        t = np.arange(n) / (RATE * OVER)
        phase = np.cumsum(45 + 170 * np.exp(-t / 0.018)) / (RATE * OVER) % 1
        self.add(beat, (1 - 4 * np.abs(phase - 0.5)) * np.exp(-t / 0.06) * np.minimum(1, (n - np.arange(n)) / 400), 0.62 * level)

    def snare(self, beat, level=1.0):
        self.add(beat, self.noise(0.16, 9000, 0.05), 0.26 * level)
        self.add(beat, self.triangle(57, 0.06, 7), 0.25 * level)

    def hat(self, beat, long=False):
        self.add(beat, self.noise(0.13 if long else 0.035, 22000, 0.05 if long else 0.012), 0.075 if long else 0.06)

    def drum_bar(self, bar, pattern, fill):
        for i, hit in enumerate(pattern):
            beat = bar * 4 + i / 4
            if fill and i >= 12:
                # Toms rolling down
                self.add(beat, self.triangle(57 - 4 * (i - 12), 0.11, 9), 0.5)
                self.snare(beat, 0.35)
                continue
            if hit in "kK":
                self.kick(beat)
            if hit in "sS":
                self.snare(beat)
            if hit in "hKS":
                self.hat(beat)
            if hit == "o":
                self.hat(beat, True)

    def bass_bar(self, bar, chord, kind):
        track, pattern, previous = self.track, self.track.bass, None
        for i, step in enumerate(pattern):
            if step in ".-":
                continue
            length = 1
            while i + length < 16 and pattern[i + length] == "." and length < 4:
                length += 1
            degree = {"r": 0, "o": 7, "f": 4, "t": 2}[step] + chord
            midi = track.key + pitch(track.chord_scale, degree)
            while midi - (12 if step == "o" else 0) >= 48:
                midi -= 12
            # An 808 rings until the next hit
            hold = next((k for k in range(1, 16 - i) if pattern[i + k] not in ".-"), 16 - i) if kind == "808" else length
            self.add(bar * 4 + i / 4, self.bass(kind, midi, hold / 4 * self.beat * (0.97 if kind == "808" else 0.88), previous), 1.0)
            previous = midi

    def triad(self, chord, low):
        """The chord as three midi notes with its root in the octave above low."""
        track = self.track
        notes = [track.key + pitch(track.chord_scale, chord + d) for d in (0, 2, 4)]
        shift = 12 * ((low - notes[0] + 11) // 12)
        return [m + shift for m in notes]

    def comp_bar(self, bar, chord, loud, instrument):
        track, triad, start = self.track, self.triad(chord, 48), bar * 4
        if track.comp == "arp":
            for i in range(8):
                note = triad[(0, 1, 2, 1, 0, 2, 1, 2)[i]]
                self.add(start + i / 2, self.instrument(instrument, [note], self.beat * 0.42), 0.15 * loud)
                self.add(start + i / 2, self.pulse([note], self.beat * 0.3, 0.25, self.envelope(self.beat * 0.3, 0, 0.06, 0.1)), 0.05 * loud)
            return
        patterns = {
            "off": ((0.5, 0.3), (1.5, 0.3), (2.5, 0.3), (3.5, 0.3)),
            "stab": ((0, 0.4), (1.5, 0.3), (2.75, 0.35)),
            "power": ((0, 0.45), (0.5, 0.2), (0.75, 0.2), (1.5, 0.45), (2, 0.9), (3, 0.45), (3.5, 0.45)),
        }
        notes = [triad[0], triad[2], triad[0] + 12] if track.comp == "power" else triad
        for beat, length in patterns[track.comp]:
            self.add(start + beat, self.instrument(instrument, notes, length * self.beat), 0.17 * loud)

    def melody(self, melody, center):
        """The melody as (beat, length, midi), moved by octaves so it sits around center."""
        track = self.track
        notes = [(beat, length, track.key + pitch(track.scale, degree) + 12 * shift) for beat, length, degree, shift in parse(melody)]
        weight = sum(length for _, length, _ in notes)
        average = sum(length * midi for _, length, midi in notes) / weight
        move = 12 * round((center - average) / 12)
        return [(beat, length, midi + move) for beat, length, midi in notes]

    def sing(self, start, notes, vowels, level):
        previous, last_end = None, -1
        for i, (beat, length, midi) in enumerate(notes):
            seconds = length * self.beat * (0.96 if length >= 0.5 else 0.88)
            joined = previous if beat - last_end < 0.3 else midi - 2
            self.add(start + beat, self.voice(midi, seconds, vowels[i % len(vowels)], joined), level)
            previous, last_end = midi, beat + length

    def answer(self, start, notes, chords, instrument, level):
        """A short lick in every gap the singer leaves."""
        ends = [beat + length for beat, length, _ in notes]
        for end, following in zip(ends, [beat for beat, _, _ in notes[1:]] + [16]):
            if following - end < 0.99:
                continue
            triad = self.triad(chords[min(3, int(end // 4))], 55)
            for i, note in enumerate((triad[2], triad[1], triad[0], triad[1])[: int((following - end) * 4)]):
                self.add(start + end + i / 4, self.instrument(instrument, [note], self.beat * 0.4), level)

    def render(self, name):
        track = self.track
        chord_instrument, answer_instrument, strings, extra, vowels = BAND[name]
        style = STYLE.get(name, {})
        first, second = self.melody(track.a, VOICE_CENTER), self.melody(track.b, VOICE_CENTER + 1)
        # Verse, verse with a second singer, chorus with a choir, verse with the whole band and a fill back into the start
        for part, (notes, chords) in enumerate(((first, track.chords[:4]), (first, track.chords[:4]), (second, track.chords[4:]), (first, track.chords[:4]))):
            start = part * 16
            for i, chord in enumerate(chords):
                bar = part * 4 + i
                self.drum_bar(bar, track.drums, i == 3 and part in (1, 3))
                self.bass_bar(bar, chord, style.get("bass"))
                if part > 0:
                    self.genre_bar(bar, chord, style)
                self.comp_bar(bar, chord, 0.8 if part == 0 else 1.0, chord_instrument)
                if strings and part > 0:
                    self.add(bar * 4, self.instrument("strings", self.triad(chord, 53), 4 * self.beat), 0.085)
                if part == 2:
                    for note in self.triad(chord, 50):
                        self.add(bar * 4, self.voice(note, 3.8 * self.beat, "a" if i % 2 == 0 else "o", None, True), 0.055)
                if part > 0:
                    for beat in {"clap": (1, 3), "snap": (), "bell": (0, 0.75, 1.5, 2.5, 3), "tamb": (0.5, 1, 1.5, 2.5, 3, 3.5)}[extra]:
                        self.percussion(extra, bar * 4 + beat)
            if "lead" in style:
                for beat, length, midi in notes:
                    self.add(start + beat, self.instrument(style["lead"], [midi], max(0.3, length * self.beat)), 0.27)
                if part == 2:
                    self.sing(start, [(b, n, m - 12) for b, n, m in notes], vowels, 0.13)
            else:
                self.sing(start, notes, vowels, 0.30)
            if "double" in style and part in (2, 3):
                for beat, length, midi in notes:
                    self.add(start + beat, self.instrument(style["double"], [midi], length * self.beat * 0.9), 0.11)
            for beat, length, midi in notes:
                self.add(start + beat, self.instrument("noteblock", [midi], min(0.6, max(0.25, length * self.beat))), 0.12)
            self.answer(start, notes, chords, answer_instrument, 0.17)
            if part in (1, 3) and "lead" not in style:
                # Second singer a third or fourth below, always on a note of the chord
                below = []
                for beat, length, midi in notes:
                    tones = [m + 12 * o for m in self.triad(chords[min(3, int(beat // 4))], 48) for o in (-1, 0, 1)]
                    below.append((beat, length, max(m for m in tones if m <= midi - 3)))
                self.sing(start, below, vowels[::-1], 0.13)
            if part == 3:
                for beat, length, midi in notes:
                    seconds = length * self.beat * 0.8
                    self.add(start + beat, self.pulse([midi], seconds, track.duty, self.envelope(seconds, 0, 0.2, 0.4)), 0.07)
        return self.finish()

    def finish(self):
        # Down to 44.1 kHz with a clean low-pass; the FFT treats the loop as periodic, which it is.
        spectrum = np.fft.rfft(self.mix)
        freqs = np.fft.rfftfreq(self.samples, 1 / (RATE * OVER))
        spectrum *= 1 / (1 + (freqs / 8500) ** 6)
        spectrum[freqs < 25] = 0
        n = self.samples // OVER
        out = np.fft.irfft(spectrum[: n // 2 + 1], n) / OVER
        out = np.tanh(out / np.sqrt(np.mean(out**2)) * 0.19 * 1.25) / 1.25
        return out / max(1.0, np.max(np.abs(out)) / 0.92)


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    for name in sys.argv[1:] or TRACKS:
        audio = Song(TRACKS[name]).render(name)
        pcm = (audio * 32767).astype("<i2").tobytes()
        # Mono, otherwise Minecraft would not fade it with distance.
        subprocess.run(
            ["ffmpeg", "-v", "error", "-y", "-f", "s16le", "-ar", str(RATE), "-ac", "1", "-i", "-", "-map_metadata", "-1",
             "-fflags", "+bitexact", "-flags:a", "+bitexact", "-c:a", "libvorbis", "-q:a", "3", str(OUT / f"{name}.ogg")],
            input=pcm, check=True)
        print(f"{name:16} {len(audio) / RATE:5.1f}s rms {np.sqrt(np.mean(audio**2)):.3f} peak {np.max(np.abs(audio)):.2f} seam {abs(audio[0] - audio[-1]):.3f}")


if __name__ == "__main__":
    main()
