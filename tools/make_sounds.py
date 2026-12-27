"""Makes res/raw/click.wav and tick.wav from scratch, so the sounds are covered by this project's licence."""
import array, math, pathlib, wave

RATE = 48000

def write(name, ms, peak_db, tones):
    n = RATE * ms // 1000
    v = [sum(a * math.sin(2 * math.pi * f * i / RATE) * math.exp(-i / RATE / d) for f, a, d in tones)
         * min(1, i / 24) * min(1, (n - i) / 240) for i in range(n)]
    k = 32767 * 10 ** (peak_db / 20) / max(map(abs, v))
    out = pathlib.Path(__file__).parent.parent / "res" / "raw" / name
    with wave.open(str(out), "wb") as w:
        w.setparams((1, 2, RATE, 0, "NONE", ""))
        w.writeframes(array.array("h", [round(x * k) for x in v]).tobytes())

# (frequency in Hz, strength, fade time in seconds)
write("click.wav", 90, -14, [(620, 1, 0.016), (1460, 0.6, 0.007), (3100, 0.25, 0.002)])
write("tick.wav", 35, -23, [(1250, 1, 0.006), (2900, 0.4, 0.002)])
