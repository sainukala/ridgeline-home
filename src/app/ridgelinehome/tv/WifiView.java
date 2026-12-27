package app.ridgelinehome.tv;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

/** Wi-Fi strength as a ring, a fan and four dots: green is good, yellow medium, red weak, grey not connected.
 *  On a cable: two arrows with dots between them, green, or yellow while the cable gives no internet. */
final class WifiView extends View {
    private static final int GREEN = 0xFF4CD15A, YELLOW = 0xFFF7CE3E, RED = 0xFFF0383F;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int level = Signal.NONE;

    WifiView(Context c) {
        super(c);
        setFocusable(true);
    }

    void show(int level) {
        this.level = level;
        invalidate();
    }

    @Override public void setSelected(boolean on) {
        super.setSelected(on);
        animate().scaleX(on ? 1.2f : 1).scaleY(on ? 1.2f : 1).setDuration(160);
        invalidate();
    }

    @Override protected void onDraw(Canvas c) {
        float u = getWidth() / 100f;
        boolean unknown = level == Signal.UNKNOWN;
        int off = isSelected() ? 0xFFBDBABC : 0xFF7F8596;
        int on = unknown ? (isSelected() ? 0xFF1A2033 : 0xFFFFFFFF) : level >= 2 ? GREEN : level == 1 ? YELLOW : RED;
        int steps = unknown ? 4 : level;

        p.setStyle(Paint.Style.FILL);
        p.setColor(isSelected() ? 0xFFFFFFFF : 0xB3101628);
        c.drawCircle(50 * u, 50 * u, 50 * u, p);
        if (level >= Signal.WIRED) { wired(c, level == Signal.WIRED ? GREEN : YELLOW, u); return; }
        for (int i = 0; i < 4; i++) {
            double a = Math.toRadians(new int[]{127, 102, 78, 53}[i]);
            p.setColor(i < steps ? on : off);
            c.drawCircle((float) (50 + 36 * Math.cos(a)) * u, (float) (50 + 36 * Math.sin(a)) * u, 4.6f * u, p);
        }

        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(8 * u);
        arc(c, 50, 50, 36, 153, 234, off, u);
        if (level >= 0) arc(c, 50, 50, 36, 153, new float[]{26, 72, 117, 184, 234}[steps], on, u);
        p.setStrokeWidth(6.5f * u);
        arc(c, 50, 62, 24, 228, 84, steps >= 4 ? on : off, u);
        arc(c, 50, 62, 13, 228, 84, steps >= 3 ? on : off, u);
        p.setStyle(Paint.Style.FILL);
        p.setColor(steps >= 2 ? on : off);
        c.drawCircle(50 * u, 60 * u, 4.8f * u, p);
        if (level == Signal.NONE) {
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(5 * u);
            p.setColor(isSelected() ? 0xFF1A2033 : 0xFFFFFFFF);
            c.drawLine(34 * u, 34 * u, 66 * u, 66 * u, p);
        }
    }

    private void wired(Canvas c, int color, float u) {
        p.setColor(color);
        for (int x = 39; x <= 61; x += 11) c.drawCircle(x * u, 50 * u, 4 * u, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(8 * u);
        for (int side = -1; side <= 1; side += 2)
            c.drawLines(new float[]{(50 + side * 18) * u, 32 * u, (50 + side * 34) * u, 50 * u,
                    (50 + side * 34) * u, 50 * u, (50 + side * 18) * u, 68 * u}, p);
    }

    private void arc(Canvas c, float x, float y, float r, float from, float sweep, int color, float u) {
        p.setColor(color);
        c.drawArc((x - r) * u, (y - r) * u, (x + r) * u, (y + r) * u, from, sweep, false, p);
    }
}
