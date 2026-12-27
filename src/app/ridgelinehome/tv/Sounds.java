package app.ridgelinehome.tv;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;

/** The two short sounds: a tick for moving and a click for OK. Kept ready in memory, so they play at once. */
final class Sounds {
    private final SoundPool pool = new SoundPool.Builder().setMaxStreams(3).setAudioAttributes(new AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build();
    private final int tick, click;
    boolean on;

    Sounds(Context c, boolean on) {
        tick = pool.load(c, R.raw.tick, 1);
        click = pool.load(c, R.raw.click, 1);
        this.on = on;
    }

    void tick() { play(tick); }

    void click() { play(click); }

    private void play(int id) { if (on) pool.play(id, 1, 1, 1, 0, 1); }

    void release() { pool.release(); }
}
