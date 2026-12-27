package app.ridgelinehome.tv;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.FloatProperty;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/**
 * One app. Shadow, picture and shine are ready-made bitmaps, so a frame only copies them:
 * no live blur, clipping or see-through layers for the TV's graphics chip to work out.
 */
final class Tile extends View {
    static final int W = 320, H = 180, PAD = 72;
    static final float GROW = 1.14f;
    private static final DecelerateInterpolator EASE = new DecelerateInterpolator(1.8f);

    /** Drawn once and shared by all tiles. */
    static final class Art {
        final Bitmap shadow, shine;

        Art(float s) {
            shadow = Bitmap.createBitmap(Math.round((W + 2 * PAD) * s), Math.round((H + 2 * PAD) * s), Bitmap.Config.ALPHA_8);
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setMaskFilter(new BlurMaskFilter(24 * s, BlurMaskFilter.Blur.NORMAL));
            RectF r = new RectF(PAD * s, (PAD + 14) * s, (PAD + W) * s, (PAD + H + 14) * s);
            new Canvas(shadow).drawRoundRect(r, 16 * s, 16 * s, p);
            shine = Bitmap.createBitmap(Math.round(W * s), Math.round(H * s), Bitmap.Config.ARGB_8888);
            Paint q = new Paint(Paint.ANTI_ALIAS_FLAG);
            q.setShader(new LinearGradient(0, 0, W * s * 0.35f, H * s, new int[]{0x38FFFFFF, 0x00FFFFFF, 0x00FFFFFF},
                    new float[]{0, 0.5f, 1}, Shader.TileMode.CLAMP));
            new Canvas(shine).drawRoundRect(new RectF(0, 0, W * s, H * s), 16 * s, 16 * s, q);
        }
    }

    private static final FloatProperty<Tile> LIFT = new FloatProperty<Tile>("lift") {
        @Override public void setValue(Tile t, float v) { t.setLift(v); }
        @Override public Float get(Tile t) { return t.lift; }
    };

    final App app;
    private final Art art;
    private final RectF box, all;
    private final Paint copy = new Paint(Paint.FILTER_BITMAP_FLAG), shade = new Paint(Paint.FILTER_BITMAP_FLAG);
    private float lift;
    private ObjectAnimator running;

    Tile(Context c, App app, Art art, float s) {
        super(c);
        this.app = app;
        this.art = art;
        box = new RectF(PAD * s, PAD * s, (PAD + W) * s, (PAD + H) * s);
        all = new RectF(0, 0, (W + 2 * PAD) * s, (H + 2 * PAD) * s);
        setContentDescription(app.label);
        setFocusable(true);
        setDefaultFocusHighlightEnabled(false);
    }

    void lift(boolean up) {
        if (running != null) running.cancel();
        setTranslationZ(up ? 2 : 0);
        running = ObjectAnimator.ofFloat(this, LIFT, up ? 1f : 0f).setDuration(up ? 200 : 160);
        running.setInterpolator(EASE);
        running.start();
    }

    private void setLift(float v) {
        lift = v;
        float k = 1 + (GROW - 1) * v;
        setScaleX(k);
        setScaleY(k);
        invalidate();
    }

    @Override public boolean hasOverlappingRendering() { return false; }

    @Override protected void onDraw(Canvas c) {
        shade.setAlpha((int) (70 + 120 * lift));
        c.drawBitmap(art.shadow, null, all, shade);
        c.drawBitmap(app.picture, null, box, copy);
        if (lift > 0) {
            shade.setAlpha((int) (255 * lift));
            c.drawBitmap(art.shine, null, box, shade);
        }
    }
}
