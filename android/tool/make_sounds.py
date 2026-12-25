"""Makes the bead click and the two signal sounds. Run: python3 tool/make_sounds.py"""
import math, random, struct, wave
from pathlib import Path

RATE = 44100
OUT = Path(__file__).parent.parent / "app/src/main/res/raw"


def save(name, samples):
    peak = max(abs(s) for s in samples)
    with wave.open(str(OUT / f"{name}.wav"), "wb") as f:
        f.setnchannels(1)
        f.setsampwidth(2)
        f.setframerate(RATE)
        f.writeframes(b"".join(struct.pack("<h", int(s / peak * 26000)) for s in samples))


def bead(length=0.07):
    """Two hard beads touching: a few inharmonic partials with a very fast decay."""
    rnd = random.Random(33)
    parts = [(2350, 1.0, 95), (3710, 0.6, 130), (5480, 0.35, 190), (1180, 0.4, 70)]
    out = []
    for i in range(int(RATE * length)):
        t = i / RATE
        s = sum(a * math.sin(2 * math.pi * f * t) * math.exp(-d * t) for f, a, d in parts)
        s += rnd.uniform(-1, 1) * 0.5 * math.exp(-900 * t)
        out.append(s)
    return out


def tone(freq, length, decay):
    parts = [(1, 1.0), (2.01, 0.35), (3.02, 0.12)]
    return [
        sum(a * math.sin(2 * math.pi * freq * m * i / RATE) for m, a in parts)
        * math.exp(-decay * i / RATE) * min(1, i / 180)
        for i in range(int(RATE * length))
    ]


def mix(notes, length):
    out = [0.0] * int(RATE * length)
    for start, samples in notes:
        at = int(start * RATE)
        for i, s in enumerate(samples):
            if at + i < len(out):
                out[at + i] += s
    return out


OUT.mkdir(parents=True, exist_ok=True)
save("bead", bead())
save("set_done", mix([(0, tone(587.3, 0.5, 9)), (0.11, tone(784, 0.6, 8))], 0.7))
save("complete", mix([(0, tone(523.3, 1.0, 5)), (0.16, tone(659.3, 1.0, 5)), (0.32, tone(784, 1.3, 3.6))], 1.6))
