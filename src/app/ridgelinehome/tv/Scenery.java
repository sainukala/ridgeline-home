package app.ridgelinehome.tv;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;

import java.util.Random;

/** Mountain scenery, drawn by code: no picture files and nothing to download. */
final class Scenery {
    static final String[] NAMES = {"Dusk", "Night", "Dawn", "Forest"};

    // Sky from top to horizon, then glow, then far-to-near ridges (top and foot colour).
    private static final int[][] SKY = {
            {0xFF16294D, 0xFF46588A, 0xFFC08A8A, 0xFFF0BA8C, 0xFFF8D9AC},
            {0xFF05070F, 0xFF0B1328, 0xFF182648, 0xFF2B3F69, 0xFF45598A},
            {0xFF5F86B4, 0xFF93B1CF, 0xFFCFD3DC, 0xFFF3DCC8, 0xFFFBE9D2},
            {0xFF0D2A33, 0xFF1F4F56, 0xFF5B8A80, 0xFFB4C39A, 0xFFE9DFB0}};
    private static final int[] GLOW = {0xFFE2B0, 0x8FA8E0, 0xFFF3DC, 0xFFF0C0};
    private static final int[][] RIDGES = {
            {0xFFA98391, 0xFFDBA890, 0xFF79657F, 0xFFB58688, 0xFF4D4A6B, 0xFF80677D, 0xFF2C3152, 0xFF4B4766, 0xFF141A33, 0xFF1B2140},
            {0xFF324670, 0xFF43588A, 0xFF24345A, 0xFF324672, 0xFF182444, 0xFF24345A, 0xFF0F1830, 0xFF182444, 0xFF070B18, 0xFF0C1224},
            {0xFFA9B3C6, 0xFFE0D3CC, 0xFF8595B0, 0xFFB9BBC6, 0xFF63779A, 0xFF8E9BB2, 0xFF435A80, 0xFF667B9C, 0xFF263B5E, 0xFF334A6E},
            {0xFF7FA08C, 0xFFB9C6A0, 0xFF557F76, 0xFF86A48C, 0xFF335F5C, 0xFF558076, 0xFF1D4346, 0xFF33605C, 0xFF0B2529, 0xFF12333A}};
    private static final float[][] SHAPE = { // base line, height, stretch
            {600, 58, 2.1f}, {665, 74, 2.6f}, {745, 84, 2.2f}, {850, 92, 1.9f}, {985, 90, 1.7f}};

    private Scenery() {}

    static Bitmap draw(int which, int w, int h) {
        float s = h / 1080f, gx = w * 0.69f, gy = h * 0.52f, reach = 1f / (h * h * 0.2f);
        int[] sky = SKY[which];
        int glow = GLOW[which], seed = 7;
        int[] px = new int[w * h];
        for (int y = 0, i = 0; y < h; y++) {
            float t = Math.min(1f, y / (h * 0.74f)) * (sky.length - 1);
            int k = Math.min(sky.length - 2, (int) t);
            float f = t - k;
            float r = mix(sky[k] >> 16, sky[k + 1] >> 16, f), g = mix(sky[k] >> 8, sky[k + 1] >> 8, f), b = mix(sky[k], sky[k + 1], f);
            float dy2 = (y - gy) * (y - gy);
            for (int x = 0; x < w; x++, i++) {
                float a = 0.6f / (1f + ((x - gx) * (x - gx) * 0.55f + dy2 * 1.6f) * reach * 6f);
                a *= a * 1.6f;
                seed = seed * 1664525 + 1013904223;
                float grain = (seed >>> 24) / 255f; // hides colour bands on a big screen
                px[i] = 0xFF000000 | c(r, glow >> 16, a, grain) << 16 | c(g, glow >> 8, a, grain) << 8 | c(b, glow, a, grain);
            }
        }
        Bitmap out = Bitmap.createBitmap(px, w, h, Bitmap.Config.ARGB_8888).copy(Bitmap.Config.ARGB_8888, true);
        Canvas canvas = new Canvas(out);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        Random random = new Random(21 + which * 13L);
        for (int n = 0; n < SHAPE.length; n++) {
            float base = SHAPE[n][0] * s, height = SHAPE[n][1] * s, stretch = SHAPE[n][2];
            double[] phase = new double[9];
            for (int o = 0; o < 9; o++) phase[o] = random.nextDouble() * 99;
            Path path = new Path();
            path.moveTo(0, h);
            for (float x = 0; x <= w + 2; x += 2) {
                double y = 0, amp = height, freq = stretch / (900 * s);
                for (int o = 0; o < 9; o++, amp /= 1.95, freq *= 2) y += (1 - 2 * Math.abs(Math.sin(x * freq + phase[o]))) * amp;
                path.lineTo(x, (float) (base - y));
            }
            path.lineTo(w, h);
            path.close();
            paint.setShader(new LinearGradient(0, base - height * 1.4f, 0, base + 260 * s,
                    RIDGES[which][n * 2], RIDGES[which][n * 2 + 1], Shader.TileMode.CLAMP));
            canvas.drawPath(path, paint);
        }
        Bitmap fast = out.copy(Bitmap.Config.HARDWARE, false);
        return fast != null ? fast : out;
    }

    /** Several sceneries side by side in one small picture. */
    static Bitmap strips(int w, int h, int... which) {
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        for (int i = 0; i < which.length; i++) {
            c.save();
            c.clipRect(w * i / which.length, 0, w * (i + 1) / which.length, h);
            c.drawBitmap(draw(which[i], w, h).copy(Bitmap.Config.ARGB_8888, false), 0, 0, null);
            c.restore();
        }
        return out;
    }

    private static float mix(int a, int b, float f) {
        return (a & 255) + ((b & 255) - (a & 255)) * f;
    }

    private static int c(float v, int glow, float a, float grain) {
        return Math.max(0, Math.min(255, (int) (v + ((glow & 255) - v) * a + grain)));
    }
}
