package app.ridgelinehome.tv;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.view.View;

/**
 * The greeting at the top left on a special day. Words and artwork are drawn once into a picture; each
 * frame copies it and adds a few small moving shapes. It rests after a minute, so the TV can too.
 */
final class Greeting extends View {
    static final int W = 1060, H = 188;
    private static final int LEFT = 176, REST_AFTER = 60_000, GOLD = 0xFFFFC94A;
    private static final int[] PARTY = {0xFFFF4F8B, 0xFFFFC83D, 0xFF3DDC84, 0xFF41B6FF, 0xFFB07CFF, 0xFFFF7A3D};
    private static final int[] TRICOLOUR = {0xFFFF9933, 0xFFFFFFFF, 0xFF27A745};

    private final float s;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG), copy = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Path path = new Path();
    private Days.Day day;
    private Bitmap still;
    private float wide;
    private long since, awake;

    Greeting(Context c, float s) {
        super(c);
        this.s = s;
        setVisibility(GONE);
    }

    void show(Days.Day d, int year) {
        if (d == day) return;
        day = d;
        animate().cancel();
        if (d == null) { setVisibility(GONE); still = null; return; }
        String text = d.look == Days.NEW_YEAR ? d.text + " " + year : d.text;
        still = Bitmap.createBitmap(Math.round(W * s), Math.round(H * s), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(still);
        c.scale(s, s);
        art(c, d.look);
        words(c, text, d.note, d.look);
        setContentDescription(text);
        setVisibility(VISIBLE);
        setAlpha(0);
        animate().alpha(1).setDuration(500);
        since = SystemClock.uptimeMillis();
        wake();
    }

    /** Moves again for a while. */
    void wake() {
        awake = SystemClock.uptimeMillis();
        if (day != null) invalidate();
    }

    // ---- words ----

    private void words(Canvas c, String text, String note, int look) {
        p.reset();
        p.setAntiAlias(true);
        p.setTypeface(Typeface.create(calm(look) ? "serif" : "cursive", Typeface.BOLD));
        p.setTextSize(calm(look) ? 60 : 80);
        float room = W - LEFT - 30, w = p.measureText(text);
        if (w > room) { p.setTextSize(p.getTextSize() * room / w); w = room; }
        wide = w;
        float base = note.isEmpty() ? 116 : 98;
        p.setColor(0xFFFFFFFF);
        p.setShadowLayer(12, 0, 4, 0xB0000000);
        c.drawText(text, LEFT, base, p);
        p.clearShadowLayer();
        int[] colours = ink(look);
        boolean across = look == Days.HOLI;
        p.setShader(new LinearGradient(LEFT, base - 56, across ? LEFT + w : LEFT, across ? base - 56 : base + 12, colours, null, Shader.TileMode.CLAMP));
        c.drawText(text, LEFT, base, p);
        p.setShader(null);
        if (!note.isEmpty()) {
            p.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            p.setTextSize(36);
            p.setColor(0xFFFFFFFF);
            p.setShadowLayer(8, 0, 2, 0x99000000);
            c.drawText(note, LEFT + 6, base + 54, p);
            p.clearShadowLayer();
        }
    }

    private static boolean calm(int look) { return look == Days.GOOD_FRIDAY || look == Days.MUHARRAM || look == Days.GANDHI; }

    private static int[] ink(int look) {
        switch (look) {
            case Days.REPUBLIC: case Days.INDEPENDENCE: return new int[]{0xFFFFA84D, 0xFFFFFFFF, 0xFFFFFFFF, 0xFF6EE08A};
            case Days.HOLI: return new int[]{0xFFFF6FA5, 0xFFFFC83D, 0xFF5BE38F, 0xFF56C1FF, 0xFFC39BFF};
            case Days.EID: case Days.BAKRID: return new int[]{0xFFFFFFFF, 0xFFA9F0C6};
            case Days.JANMASHTAMI: return new int[]{0xFFFFF0B8, 0xFF6FE0E6};
            case Days.RAM_NAVAMI: case Days.DUSSEHRA: return new int[]{0xFFFFF0B8, 0xFFFF9A3D};
            case Days.BUDDHA: case Days.MAHAVIR: return new int[]{0xFFFFFFFF, 0xFFFFD6E4};
            case Days.CHRISTMAS: return new int[]{0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFD0D0};
            case Days.GOOD_FRIDAY: case Days.MUHARRAM: case Days.GANDHI: return new int[]{0xFFFFFFFF, 0xFFE3E6F0};
            default: return new int[]{0xFFFFF6D0, GOLD};
        }
    }

    // ---- artwork, in a 150 x 150 box that starts at 12, 18 ----

    private void art(Canvas c, int look) {
        c.save();
        c.translate(12, 18);
        p.reset();
        p.setAntiAlias(true);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        switch (look) {
            case Days.CHRISTMAS: santa(c); break;
            case Days.NEW_YEAR:
                burst(c, 74, 72, 66, 18, 1, 0xFFFFC94A);
                burst(c, 74, 72, 42, 12, 1, 0xFFFF5F8F);
                burst(c, 74, 72, 22, 8, 1, 0xFFFFFFFF);
                break;
            case Days.EID:
                glow(c, 66, 74, 74, 0x55FFE9A8);
                crescent(c, 62, 76, 52, GOLD);
                star(c, 92, 66, 17, GOLD);
                lantern(c, 128, 0, 62);
                break;
            case Days.BAKRID: mosque(c); break;
            case Days.MUHARRAM: glow(c, 74, 76, 70, 0x40DDE6FF); crescent(c, 76, 76, 50, 0xFFE8ECF8); break;
            case Days.HOLI: splash(c); break;
            case Days.GOOD_FRIDAY:
                glow(c, 75, 66, 75, 0x70FFE2B0);
                fill(0xFFF4E6CF);
                c.drawRoundRect(67, 12, 83, 140, 4, 4, p);
                c.drawRoundRect(36, 42, 114, 58, 4, 4, p);
                break;
            case Days.RAM_NAVAMI: glow(c, 76, 74, 74, 0x55FFB04D); bow(c); break;
            case Days.DUSSEHRA: glow(c, 90, 60, 74, 0x66FF7A2E); bow(c); break;
            case Days.MAHAVIR: glow(c, 75, 80, 74, 0x55FFFFFF); lotus(c, 75, 116, 1.05f, 0xFFFFFFFF, 0xFFFFE3EC); break;
            case Days.BUDDHA: wheel(c); break;
            case Days.JANMASHTAMI: feather(c); break;
            case Days.GANDHI: glasses(c); break;
            case Days.DIWALI: glow(c, 75, 60, 75, 0x70FFB347); lamp(c, 75, 104, 1); break;
            case Days.NANAK:
                glow(c, 75, 74, 75, 0x80FFC45A);
                p.setTypeface(Typeface.DEFAULT_BOLD);
                p.setTextAlign(Paint.Align.CENTER);
                p.setTextSize(90);
                if (p.hasGlyph("\u0A74")) { fill(GOLD); c.drawText("\u0A74", 72, 106, p); } else lamp(c, 75, 104, 1);
                p.setTextAlign(Paint.Align.LEFT);
                break;
            default: break; // the flag moves, so it is drawn live
        }
        c.restore();
    }

    private void santa(Canvas c) {
        fill(0xFFFFFFFF);
        c.drawCircle(75, 104, 38, p);
        for (int[] b : new int[][]{{42, 92}, {108, 92}, {46, 114}, {104, 114}, {62, 132}, {88, 132}, {75, 138}}) c.drawCircle(b[0], b[1], 14, p);
        fill(0xFFF6C6A2);
        c.drawOval(43, 58, 107, 110, p);
        fill(0xFFD8232F);
        path.rewind();
        path.moveTo(38, 66);
        path.cubicTo(42, 28, 66, 6, 92, 10);
        path.cubicTo(116, 14, 128, 30, 130, 48);
        path.cubicTo(120, 38, 112, 36, 106, 38);
        path.lineTo(112, 66);
        path.close();
        c.drawPath(path, p);
        fill(0x33000000);
        path.rewind();
        path.moveTo(106, 38);
        path.cubicTo(98, 40, 94, 50, 94, 66);
        path.lineTo(112, 66);
        path.close();
        c.drawPath(path, p);
        fill(0xFFFFFFFF);
        c.drawRoundRect(32, 54, 118, 75, 10, 10, p);
        c.drawCircle(131, 52, 11, p);
        fill(0x66F0707A);
        c.drawCircle(54, 94, 7, p);
        c.drawCircle(96, 94, 7, p);
        fill(0xFF2A2230);
        c.drawCircle(63, 85, 4, p);
        c.drawCircle(87, 85, 4, p);
        fill(0xFFB5303A);
        c.drawOval(67, 104, 83, 116, p);
        fill(0xFFFFFFFF);
        for (int side = -1; side <= 1; side += 2) {
            c.save();
            c.rotate(side * 16, 75, 102);
            c.drawOval(side < 0 ? 47 : 73, 96, side < 0 ? 77 : 103, 109, p);
            c.restore();
        }
        fill(0xFFEE9C82);
        c.drawCircle(75, 95, 6, p);
    }

    private void crescent(Canvas c, float x, float y, float r, int color) {
        path.rewind();
        path.addCircle(x, y, r, Path.Direction.CW);
        Path cut = new Path();
        cut.addCircle(x + r * 0.42f, y - r * 0.12f, r * 0.82f, Path.Direction.CW);
        path.op(cut, Path.Op.DIFFERENCE);
        fill(color);
        c.drawPath(path, p);
    }

    private void star(Canvas c, float x, float y, float r, int color) {
        path.rewind();
        for (int i = 0; i < 10; i++) {
            double a = -Math.PI / 2 + i * Math.PI / 5;
            float q = i % 2 == 0 ? r : r * 0.42f, px = x + (float) Math.cos(a) * q, py = y + (float) Math.sin(a) * q;
            if (i == 0) path.moveTo(px, py); else path.lineTo(px, py);
        }
        path.close();
        fill(color);
        c.drawPath(path, p);
    }

    private void lantern(Canvas c, float x, float top, float drop) {
        line(0xFFE8C26A, 2.5f);
        c.drawLine(x, top, x, drop, p);
        glow(c, x, drop + 28, 34, 0x90FFC45A);
        fill(0xFF1F8A5B);
        path.rewind();
        path.moveTo(x - 12, drop + 10);
        path.lineTo(x, drop);
        path.lineTo(x + 12, drop + 10);
        path.lineTo(x + 16, drop + 28);
        path.lineTo(x + 10, drop + 46);
        path.lineTo(x - 10, drop + 46);
        path.lineTo(x - 16, drop + 28);
        path.close();
        c.drawPath(path, p);
        fill(0xFFFFE08A);
        c.drawOval(x - 8, drop + 14, x + 8, drop + 42, p);
    }

    private void mosque(Canvas c) {
        glow(c, 75, 66, 75, 0x55FFE9A8);
        crescent(c, 108, 34, 24, GOLD);
        fill(0xFFF3F6EE);
        c.drawRect(38, 98, 112, 140, p);
        path.rewind();
        path.moveTo(42, 98);
        path.cubicTo(36, 70, 66, 64, 75, 44);
        path.cubicTo(84, 64, 114, 70, 108, 98);
        path.close();
        fill(0xFF35B27A);
        c.drawPath(path, p);
        fill(0xFFF3F6EE);
        for (int x = 14; x <= 122; x += 108) {
            c.drawRect(x, 72, x + 14, 140, p);
            path.rewind();
            path.moveTo(x - 3, 72);
            path.quadTo(x + 7, 60, x + 7, 48);
            path.quadTo(x + 7, 60, x + 17, 72);
            path.close();
            c.drawPath(path, p);
        }
        fill(0xFF1D3B4A);
        for (int[] d : new int[][]{{64, 86, 110}, {45, 57, 118}, {93, 105, 118}}) {
            path.rewind();
            path.moveTo(d[0], 140);
            path.lineTo(d[0], d[2] + 6);
            path.quadTo((d[0] + d[1]) / 2f, d[2] - 8, d[1], d[2] + 6);
            path.lineTo(d[1], 140);
            path.close();
            c.drawPath(path, p);
        }
    }

    private void splash(Canvas c) {
        float[][] blobs = {{52, 58, 34}, {98, 48, 30}, {106, 94, 32}, {60, 104, 34}, {80, 76, 26}};
        for (int i = 0; i < blobs.length; i++) {
            float x = blobs[i][0], y = blobs[i][1], r = blobs[i][2];
            fill(PARTY[i] & 0x00FFFFFF | 0xE6000000);
            path.rewind();
            for (int k = 0; k <= 72; k++) {
                double a = k * Math.PI / 36;
                double q = r * (0.8 + 0.12 * Math.sin(a * 7 + i) + 0.12 * Math.sin(a * 4 + i * 2));
                float px = x + (float) (Math.cos(a) * q), py = y + (float) (Math.sin(a) * q);
                if (k == 0) path.moveTo(px, py); else path.lineTo(px, py);
            }
            c.drawPath(path, p);
            for (int k = 0; k < 5; k++) {
                double a = i * 1.3 + k * 1.26;
                c.drawCircle(x + (float) Math.cos(a) * r * 1.25f, y + (float) Math.sin(a) * r * 1.25f, 2.5f + rnd(i * 9 + k) * 4, p);
            }
        }
    }

    private void bow(Canvas c) {
        c.save();
        c.rotate(-35, 75, 75);
        line(0xFFF2B33D, 8);
        path.rewind();
        path.moveTo(58, 8);
        path.cubicTo(104, 30, 104, 120, 58, 142);
        c.drawPath(path, p);
        line(0xFFFFF3D0, 2.5f);
        path.rewind();
        path.moveTo(58, 8);
        path.lineTo(30, 75);
        path.lineTo(58, 142);
        c.drawPath(path, p);
        line(0xFFFFE3A0, 5);
        c.drawLine(30, 75, 128, 75, p);
        fill(0xFFFFFFFF);
        path.rewind();
        path.moveTo(146, 75);
        path.lineTo(122, 64);
        path.lineTo(128, 75);
        path.lineTo(122, 86);
        path.close();
        c.drawPath(path, p);
        c.restore();
    }

    private void lotus(Canvas c, float x, float y, float k, int light, int deep) {
        for (int pass = 0; pass < 2; pass++) {
            int n = pass == 0 ? 6 : 5;
            for (int i = 0; i < n; i++) {
                c.save();
                c.rotate((i - (n - 1) / 2f) * (pass == 0 ? 27 : 24), x, y);
                float h = (pass == 0 ? 78 : 66) * k, w = 17 * k;
                path.rewind();
                path.moveTo(x, y);
                path.cubicTo(x - w * 1.5f, y - h * 0.4f, x - w, y - h * 0.8f, x, y - h);
                path.cubicTo(x + w, y - h * 0.8f, x + w * 1.5f, y - h * 0.4f, x, y);
                p.reset();
                p.setAntiAlias(true);
                p.setShader(new LinearGradient(x, y, x, y - h, pass == 0 ? 0xFFE58BAA : 0xFFF3A9C2, pass == 0 ? deep : light, Shader.TileMode.CLAMP));
                c.drawPath(path, p);
                p.setShader(null);
                c.restore();
            }
        }
        p.setStrokeCap(Paint.Cap.ROUND);
        line(0xFF7FD0B0, 5);
        path.rewind();
        path.moveTo(x - 46 * k, y + 8);
        path.quadTo(x, y + 24, x + 46 * k, y + 8);
        c.drawPath(path, p);
    }

    private void wheel(Canvas c) {
        glow(c, 75, 70, 75, 0x90FFF3C8);
        line(GOLD, 9);
        c.drawCircle(75, 64, 44, p);
        line(GOLD, 5);
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4;
            float dx = (float) Math.cos(a), dy = (float) Math.sin(a);
            c.drawLine(75 + dx * 10, 64 + dy * 10, 75 + dx * 42, 64 + dy * 42, p);
            fill(GOLD);
            c.drawCircle(75 + dx * 53, 64 + dy * 53, 5, p);
            line(GOLD, 5);
        }
        fill(GOLD);
        c.drawCircle(75, 64, 11, p);
        lotus(c, 75, 134, 0.42f, 0xFFFFFFFF, 0xFFFFD9E5);
    }

    private void feather(Canvas c) {
        glow(c, 84, 56, 66, 0x5540E0D0);
        line(0xFFD9A441, 9);
        c.drawLine(14, 134, 136, 104, p);
        fill(0xFF5A3510);
        for (int i = 0; i < 5; i++) c.drawCircle(62 + i * 14, 122.2f - i * 3.44f, 2.4f, p);
        c.save();
        c.rotate(18, 75, 75);
        line(0xFF8FBF5A, 3);
        c.drawLine(75, 60, 75, 140, p);
        line(0xFF2E9E6B, 2.4f);
        for (int i = 0; i < 26; i++) {
            double a = Math.toRadians(-205 + i * 9.2);
            float r = 46 + 6 * (i % 2);
            c.drawLine(75, 62, 75 + (float) Math.cos(a) * r * 0.86f, 48 + (float) Math.sin(a) * r, p);
        }
        int[] eye = {0xFF3DBE7C, 0xFFE2B33C, 0xFF1FB5C9, 0xFF1B2A78};
        float[] w = {30, 23, 16, 9}, h = {38, 30, 21, 12};
        for (int i = 0; i < 4; i++) {
            fill(eye[i]);
            c.drawOval(75 - w[i], 44 - h[i] + i * 3, 75 + w[i], 44 + h[i] + i * 3, p);
        }
        c.restore();
    }

    private void glasses(Canvas c) {
        glow(c, 75, 75, 75, 0x40FFFFFF);
        fill(0x30FFFFFF);
        c.drawCircle(43, 80, 27, p);
        c.drawCircle(107, 80, 27, p);
        line(0xFFF3E3BE, 5);
        c.drawCircle(43, 80, 27, p);
        c.drawCircle(107, 80, 27, p);
        path.rewind();
        path.moveTo(68, 72);
        path.quadTo(75, 62, 82, 72);
        path.moveTo(17, 74);
        path.quadTo(8, 60, 14, 48);
        path.moveTo(133, 74);
        path.quadTo(142, 60, 136, 48);
        c.drawPath(path, p);
    }

    private void lamp(Canvas c, float x, float y, float k) {
        p.setShader(new LinearGradient(x, y - 10 * k, x, y + 36 * k, 0xFFE08A3C, 0xFF8A3E17, Shader.TileMode.CLAMP));
        p.setStyle(Paint.Style.FILL);
        path.rewind();
        path.moveTo(x - 58 * k, y - 10 * k);
        path.cubicTo(x - 40 * k, y + 48 * k, x + 40 * k, y + 48 * k, x + 58 * k, y - 10 * k);
        path.quadTo(x, y + 12 * k, x - 58 * k, y - 10 * k);
        path.close();
        c.drawPath(path, p);
        p.setShader(null);
        line(0xFFFFD98A, 4 * k);
        path.rewind();
        path.moveTo(x - 58 * k, y - 10 * k);
        path.quadTo(x, y + 12 * k, x + 58 * k, y - 10 * k);
        c.drawPath(path, p);
        fill(0xFFFFE7B0);
        for (int i = -2; i <= 2; i++) c.drawCircle(x + i * 15 * k, y + (18 - i * i * 2.4f) * k, 3 * k, p);
    }

    // ---- what moves ----

    @Override protected void onDraw(Canvas c) {
        if (still == null) return;
        long now = SystemClock.uptimeMillis();
        float t = (now - since) / 1000f;
        boolean quiet = calm(day.look);
        c.save();
        c.translate(0, (float) Math.sin(t * 1.3) * (quiet ? 1.5f : 4) * s);
        c.drawBitmap(still, 0, 0, copy);
        c.scale(s, s);
        p.reset();
        p.setAntiAlias(true);
        p.setStrokeCap(Paint.Cap.ROUND);
        switch (day.look) {
            case Days.CHRISTMAS: fall(c, t, 20, new int[]{0xFFFFFFFF}, false); break;
            case Days.NEW_YEAR: fireworks(c, t); break;
            case Days.REPUBLIC: case Days.INDEPENDENCE: flag(c, t); fall(c, t, 10, TRICOLOUR, true); break;
            case Days.HOLI: fall(c, t, 20, PARTY, false); break;
            case Days.EID: case Days.BAKRID: twinkle(c, t, 0xFFFFE9A8); break;
            case Days.BUDDHA: case Days.MAHAVIR: fall(c, t, 8, new int[]{0xFFFFC4D6, 0xFFFFFFFF}, true); break;
            case Days.RAM_NAVAMI: fall(c, t, 9, new int[]{0xFFFFA62B, 0xFFFFC83D, 0xFFFF7A1F}, true); break;
            case Days.JANMASHTAMI: fall(c, t, 9, new int[]{0xFFFFD257, 0xFF5BD6E0}, true); break;
            case Days.DUSSEHRA: flame(c, 144, 62, 0.62f, t); embers(c, t); break;
            case Days.DIWALI: flame(c, 87, 116, 1, t); embers(c, t); break;
            case Days.NANAK: twinkle(c, t, 0xFFFFD98A); break;
            default: break;
        }
        c.restore();
        if (now - awake < REST_AFTER && isShown()) postInvalidateOnAnimation();
    }

    private float end() { return LEFT + wide + 20; }

    private void fall(Canvas c, float t, int n, int[] colours, boolean petals) {
        p.setStyle(Paint.Style.FILL);
        for (int i = 0; i < n; i++) {
            float at = (rnd(i) + t * (0.06f + 0.06f * rnd(i + 50))) % 1f;
            float x = rnd(i + 100) * end() + (float) Math.sin(t * 0.9 + i) * 12, y = at * H;
            p.setColor(colours[i % colours.length]);
            p.setAlpha((int) (230 * Math.min(1, 5 * Math.min(at, 1 - at))));
            float r = 2 + rnd(i + 150) * 3;
            if (!petals) { c.drawCircle(x, y, r, p); continue; }
            c.save();
            c.rotate((t * 60 + i * 50) % 360, x, y);
            c.drawOval(x - r * 1.9f, y - r, x + r * 1.9f, y + r, p);
            c.restore();
        }
    }

    private void fireworks(Canvas c, float t) {
        for (int i = 0; i < 3; i++) {
            float turn = t / 2.4f + i * 0.33f, at = turn % 1f;
            int n = (int) turn * 3 + i;
            burst(c, LEFT + rnd(n) * wide, 34 + rnd(n + 31) * 110, 26 + 50 * rnd(n + 77), 14, at, PARTY[n % PARTY.length]);
        }
    }

    /** One firework: {@code at} runs from 0, the spark, to 1, open. On its way it also fades, except when still. */
    private void burst(Canvas c, float x, float y, float r, int rays, float at, int color) {
        float out = 1 - (1 - at) * (1 - at) * (1 - at);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(3);
        p.setColor(color);
        if (at < 1) p.setAlpha((int) (255 * (1 - at)));
        for (int i = 0; i < rays; i++) {
            double a = i * 2 * Math.PI / rays;
            float dx = (float) Math.cos(a) * r * out, dy = (float) Math.sin(a) * r * out;
            c.drawLine(x + dx * 0.55f, y + dy * 0.55f, x + dx, y + dy, p);
        }
        p.setStyle(Paint.Style.FILL);
        for (int i = 0; i < rays; i++) {
            double a = (i + 0.5) * 2 * Math.PI / rays;
            c.drawCircle(x + (float) Math.cos(a) * r * out * 0.86f, y + (float) Math.sin(a) * r * out * 0.86f, 2.6f, p);
        }
    }

    private void twinkle(Canvas c, float t, int color) {
        for (int i = 0; i < 10; i++) {
            float glow = (float) Math.sin(t * (0.8 + rnd(i)) + i * 2);
            if (glow <= 0) continue;
            float x = rnd(i + 20) * end(), y = 12 + rnd(i + 60) * 164, r = (4 + 6 * rnd(i + 90)) * glow;
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(2);
            p.setColor(color);
            p.setAlpha((int) (240 * glow));
            c.drawLine(x - r, y, x + r, y, p);
            c.drawLine(x, y - r, x, y + r, p);
        }
    }

    private void embers(Canvas c, float t) {
        for (int i = 0; i < 15; i++) {
            float at = (rnd(i) + t * (0.12f + 0.12f * rnd(i + 40))) % 1f;
            p.setStyle(Paint.Style.FILL);
            p.setColor(i % 3 == 0 ? 0xFFFFF0B0 : i % 3 == 1 ? 0xFFFFB347 : 0xFFFF7A2E);
            p.setAlpha((int) (235 * Math.min(1, 4 * Math.min(at, 1 - at))));
            c.drawCircle(rnd(i + 80) * end() + (float) Math.sin(t * 1.4 + i) * 9, H * (1 - at), 1.6f + 2.2f * rnd(i + 120), p);
        }
    }

    private void flame(Canvas c, float x, float y, float k, float t) {
        float tall = (float) (1 + 0.07 * Math.sin(t * 9) + 0.05 * Math.sin(t * 14.3)), lean = (float) Math.sin(t * 3.1) * 4;
        int[] colours = {0xFFFF8A1F, 0xFFFFC23D, 0xFFFFF6D0};
        p.setStyle(Paint.Style.FILL);
        for (int i = 0; i < 3; i++) {
            float q = k * (1 - i * 0.27f), h = 74 * q * tall, w = 21 * q;
            p.setColor(colours[i]);
            path.rewind();
            path.moveTo(x, y);
            path.cubicTo(x - w * 1.5f, y - h * 0.15f, x - w * 0.7f, y - h * 0.55f, x + lean * k, y - h);
            path.cubicTo(x + w * 0.7f, y - h * 0.55f, x + w * 1.5f, y - h * 0.15f, x, y);
            c.drawPath(path, p);
        }
    }

    private void flag(Canvas c, float t) {
        c.save();
        c.translate(12, 18);
        line(0xFFE3E6EE, 5);
        c.drawLine(12, 6, 12, 146, p);
        fill(GOLD);
        c.drawCircle(12, 5, 5, p);
        int[] colours = {0xFFFF9933, 0xFFFFFFFF, 0xFF138808};
        for (int b = 0; b < 3; b++) {
            fill(colours[b]);
            path.rewind();
            for (int i = 0; i <= 20; i++) {
                float x = 15 + i * 6, y = 14 + b * 27 + wave(x, t);
                if (i == 0) path.moveTo(x, y); else path.lineTo(x, y);
            }
            for (int i = 20; i >= 0; i--) path.lineTo(15 + i * 6, 14 + (b + 1) * 27 + wave(15 + i * 6, t));
            path.close();
            c.drawPath(path, p);
        }
        float x = 75, y = 54.5f + wave(75, t);
        line(0xFF000080, 1.8f);
        c.drawCircle(x, y, 11, p);
        p.setStrokeWidth(0.9f);
        for (int i = 0; i < 24; i++) {
            double a = i * Math.PI / 12;
            c.drawLine(x, y, x + (float) Math.cos(a) * 10.4f, y + (float) Math.sin(a) * 10.4f, p);
        }
        c.restore();
    }

    private static float wave(float x, float t) { return (float) Math.sin(x * 0.055 - t * 2.6) * 6 * Math.min(1, (x - 15) / 60); }

    // ---- small helpers ----

    private void fill(int color) { p.setStyle(Paint.Style.FILL); p.setColor(color); }

    private void line(int color, float width) { p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(width); p.setColor(color); }

    private void glow(Canvas c, float x, float y, float r, int color) {
        fill(0xFFFFFFFF);
        p.setShader(new RadialGradient(x, y, r, color, color & 0x00FFFFFF, Shader.TileMode.CLAMP));
        c.drawCircle(x, y, r, p);
        p.setShader(null);
    }

    /** The same "random" number from 0 to 1 for the same n. */
    private static float rnd(int n) {
        n = n * 0x27D4EB2D ^ 0x165667B1;
        n = (n ^ n >>> 15) * 0x5BD1E995;
        return ((n ^ n >>> 13) & 0xFFFF) / 65536f;
    }
}
