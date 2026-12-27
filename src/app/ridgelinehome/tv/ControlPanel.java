package app.ridgelinehome.tv;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** The settings that drop down from the clock. The activity passes it the remote's keys. */
final class ControlPanel extends FrameLayout {
    static final int WIDTH = 720;
    private static final int GAP = 20, INNER = WIDTH - 2 * GAP, HALF = (INNER - GAP) / 2, THUMB_W = 116, THUMB_H = 72;
    private static final int CARD = 0xFF2A3044, WHITE = 0xFFFFFFFF, DARK = 0xFF10131C, SOFT = 0xFFB4BACB, BLUE = 0xFF2F7DF6;

    /** One thing that can be selected. Its place is kept so arrows can find the nearest neighbour. */
    private final class Card extends FrameLayout {
        final int row, middle;
        final boolean thumb;
        final Runnable action;
        final TextView title, note;
        View icon;

        Card(int row, int x, int y, int w, int h, boolean thumb, String name, Runnable action) {
            super(ControlPanel.this.getContext());
            this.row = row;
            this.middle = x + w / 2;
            this.thumb = thumb;
            this.action = action;
            setFocusable(true);
            setDefaultFocusHighlightEnabled(false);
            title = text(name, thumb ? 22 : 28, WHITE);
            note = text("", 22, SOFT);
            place(ControlPanel.this, this, x, y, w, h);
        }

        void mark(boolean on) {
            if (thumb) {
                title.setTextColor(on ? DARK : WHITE);
                setBackground(round(on ? WHITE : 0, 16));
            } else {
                setBackground(round(on ? WHITE : CARD, 24));
                title.setTextColor(on ? DARK : WHITE);
                note.setTextColor(on ? 0xFF4A5063 : SOFT);
            }
            if (on) requestFocus();
        }
    }

    private final float s;
    private final List<Card> cards = new ArrayList<>();
    private final List<ImageView> pictures = new ArrayList<>();
    private Card wifi, bluetooth, sounds, days, preview, updates, home, hidden;
    private WifiView signal;
    private Glyph rune, toggle, daysToggle;
    private int at, scenery;
    private boolean open;
    private final Runnable closed;

    ControlPanel(Context c, float s, Runnable closed, Runnable openWifi, Runnable openBluetooth, java.util.function.IntConsumer pickScenery,
                 Runnable switchSounds, Runnable openTv, Runnable switchDays, Runnable tryDay, Runnable openUpdates,
                 Runnable makeHome, Runnable openHidden) {
        super(c);
        this.closed = closed;
        this.s = s;
        setBackground(round(0xF5161A28, 36));
        setClipChildren(false);
        setVisibility(INVISIBLE);
        setElevation(px(24));

        wifi = new Card(0, GAP, GAP, HALF, 116, false, "", openWifi);
        signal = new WifiView(c);
        signal.setFocusable(false);
        signal.setBackground(round(DARK, 38)); // stays dark on a white card
        lay(wifi, signal);
        bluetooth = new Card(0, GAP + HALF + GAP, GAP, HALF, 116, false, c.getString(R.string.bluetooth), openBluetooth);
        lay(bluetooth, rune = new Glyph(c, false));

        View back = new View(c);
        back.setBackground(round(CARD, 24));
        place(this, back, GAP, 156, INNER, 184);
        place(this, text(c.getString(R.string.scenery), 28, WHITE), GAP + 24, 170, 300, 40);
        int step = (INNER - 24) / Order.SCENERY.length;
        for (int i = 0; i < Order.SCENERY.length; i++) {
            int which = Order.SCENERY[i];
            Card t = new Card(1, GAP + 12 + i * step + 2, 216, step - 4, 118, true,
                    which == Order.AUTO ? c.getString(R.string.auto) : Scenery.NAMES[which], () -> pickScenery.accept(which));
            ImageView p = new ImageView(c);
            p.setScaleType(ImageView.ScaleType.FIT_XY);
            p.setClipToOutline(true);
            p.setOutlineProvider(new ViewOutlineProvider() {
                @Override public void getOutline(View v, Outline o) { o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), 12 * s); }
            });
            pictures.add(p);
            place(t, p, (step - 4 - THUMB_W) / 2, 6, THUMB_W, THUMB_H);
            t.title.setGravity(Gravity.CENTER);
            place(t, t.title, 0, 82, step - 4, 32);
            t.setTag(which);
            t.icon = p;
        }

        sounds = new Card(2, GAP, 360, HALF, 100, false, c.getString(R.string.sounds), switchSounds);
        lay(sounds, toggle = new Glyph(c, true));
        Card tv = new Card(2, GAP + HALF + GAP, 360, HALF, 100, false, c.getString(R.string.tv_settings), openTv);
        lay(tv, null);
        days = new Card(3, GAP, 480, HALF, 100, false, c.getString(R.string.special_days), switchDays);
        lay(days, daysToggle = new Glyph(c, true));
        preview = new Card(3, GAP + HALF + GAP, 480, HALF, 100, false, c.getString(R.string.preview), tryDay);
        lay(preview, null);
        updates = new Card(4, GAP, 600, INNER, 84, false, c.getString(R.string.updates), openUpdates);
        lay(updates, null);
        home = new Card(5, GAP, 704, INNER, 84, false, c.getString(R.string.make_home), makeHome);
        lay(home, null);
        hidden = new Card(6, GAP, 808, INNER, 84, false, "", openHidden);
        lay(hidden, null);
    }

    private void lay(Card c, View icon) {
        c.icon = icon;
        boolean full = c.row > 3;
        int h = full ? 84 : c.row == 0 ? 116 : 100, left = 24, right = 16;
        if (icon instanceof Glyph && ((Glyph) icon).toggle) { place(c, icon, HALF - 24 - 76, (h - 44) / 2, 76, 44); right = 110; }
        else if (icon != null) { place(c, icon, 18, (h - 76) / 2, 76, 76); left = 112; }
        int w = (full ? INNER : HALF) - left - right;
        boolean two = c.row == 0 || c == preview;
        int top = c.row == 0 ? 20 : 13;
        c.title.setGravity(Gravity.CENTER_VERTICAL);
        place(c, c.title, left, two ? top : 0, w, two ? 40 : h);
        if (two) place(c, c.note, left, top + 40, w, 34);
        if (c == updates) { c.note.setGravity(Gravity.CENTER_VERTICAL | Gravity.END); place(c, c.note, 220, 0, INNER - 244, h); }
    }

    boolean isOpen() { return open; }

    void open() {
        open = true;
        at = 0;
        mark();
        setPivotX(getWidth() * 0.8f);
        setPivotY(0);
        if (getVisibility() != VISIBLE) { setAlpha(0); setScaleX(0.94f); setScaleY(0.7f); setTranslationY(-px(24)); }
        setVisibility(VISIBLE);
        animate().alpha(1).scaleX(1).scaleY(1).translationY(0).setDuration(220).setInterpolator(new DecelerateInterpolator(2f)).withEndAction(null);
    }

    void close() {
        if (!open) return;
        open = false;
        closed.run();
        animate().alpha(0).scaleY(0.8f).translationY(-px(24)).setDuration(140).withEndAction(() -> setVisibility(INVISIBLE));
    }

    /** False if there is nothing that way. */
    boolean step(int dx, int dy) {
        Card now = cards.get(at);
        int best = -1, bestFar = Integer.MAX_VALUE, row = now.row;
        for (boolean found = dy == 0; !found; ) { // some rows are not always there
            row += dy;
            if (row < 0 || row > hidden.row) return false;
            for (Card c : cards) found |= c.row == row && c.getVisibility() == VISIBLE;
        }
        for (int i = 0; i < cards.size(); i++) {
            Card c = cards.get(i);
            if (c.getVisibility() != VISIBLE || c.row != row) continue;
            if (dx != 0 && Integer.signum(c.middle - now.middle) != dx) continue;
            int far = Math.abs(c.middle - now.middle);
            // Coming to the scenery from another row lands on the one in use.
            if (dy != 0 && c.thumb) far = (int) c.getTag() == scenery ? 0 : 1 + far;
            if (far < bestFar) { best = i; bestFar = far; }
        }
        if (best < 0 || best == at) return false;
        at = best;
        mark();
        return true;
    }

    void choose() { cards.get(at).action.run(); }

    private void mark() {
        for (int i = 0; i < cards.size(); i++) cards.get(i).mark(i == at);
    }

    // ---- what it shows ----

    void showConnection(int level, String name, String state) {
        signal.show(level);
        wifi.title.setText(name);
        wifi.note.setText(state.substring(0, 1).toUpperCase() + state.substring(1));
    }

    void showBluetooth(boolean on) {
        rune.set(on);
        bluetooth.note.setText(on ? R.string.on : R.string.off);
    }

    void showDay(java.time.LocalDate d, boolean on) {
        daysToggle.set(on);
        days.setContentDescription(getContext().getString(R.string.special_days) + ": " + getContext().getString(on ? R.string.on : R.string.off));
        String when = d.getDayOfMonth() + " " + d.getMonth().getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.getDefault());
        preview.note.setText(getContext().getString(R.string.day_shown, when, Days.on(d).text));
    }

    void showSounds(boolean on) {
        toggle.set(on);
        sounds.setContentDescription(getContext().getString(R.string.sounds) + ": " + getContext().getString(on ? R.string.on : R.string.off));
    }

    /** A blue frame goes round the scenery in use. */
    void showScenery(int picked) {
        scenery = picked;
        for (Card c : cards) if (c.thumb) {
            boolean on = (int) c.getTag() == picked;
            GradientDrawable g = round(0, 12);
            g.setStroke(px(5), on ? BLUE : 0);
            c.icon.setForeground(g);
            c.setContentDescription(c.title.getText() + (on ? ", " + getContext().getString(R.string.on) : ""));
        }
    }

    void showPictures(List<Bitmap> list) {
        for (int i = 0; i < pictures.size(); i++) pictures.get(i).setImageBitmap(list.get(i));
    }

    void showHidden(int count) {
        hidden.setVisibility(count > 0 ? VISIBLE : GONE);
        hidden.title.setText(getContext().getString(R.string.hidden_apps, count));
        stack();
    }

    void showHome(boolean already) {
        home.setVisibility(already ? GONE : VISIBLE);
        stack();
    }

    void showUpdates(String mine, String waiting) {
        updates.title.setText(waiting == null ? R.string.updates : R.string.update_ready);
        updates.note.setText(getContext().getString(R.string.version, waiting == null ? mine : waiting));
        GradientDrawable g = round(0, 24);
        g.setStroke(px(4), waiting == null ? 0 : BLUE);
        updates.setForeground(g);
    }

    /** Closes the gaps left by rows that are not needed. */
    private void stack() {
        int y = 600;
        for (Card c : new Card[]{updates, home, hidden}) {
            if (c.getVisibility() != VISIBLE) continue;
            ((LayoutParams) c.getLayoutParams()).topMargin = px(y);
            y += 84 + GAP;
        }
        getLayoutParams().height = px(y);
        requestLayout();
    }

    static int thumbW(float s) { return Math.round(THUMB_W * s); }

    static int thumbH(float s) { return Math.round(THUMB_H * s); }

    // ---- small helpers ----

    /** The Bluetooth sign in a circle, or an on/off switch. */
    private static final class Glyph extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final boolean toggle;
        private boolean on;

        Glyph(Context c, boolean toggle) { super(c); this.toggle = toggle; }

        void set(boolean on) { this.on = on; invalidate(); }

        @Override protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight(), u = h / 100f;
            p.setStyle(Paint.Style.FILL);
            p.setColor(on ? toggle ? 0xFF34C759 : BLUE : 0xFF7F8596);
            c.drawRoundRect(0, 0, w, h, h / 2, h / 2, p);
            p.setColor(WHITE);
            if (toggle) { c.drawCircle(on ? w - h / 2 : h / 2, h / 2, h * 0.41f, p); return; }
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(6 * u);
            p.setStrokeCap(Paint.Cap.ROUND);
            float[] line = {33, 35, 67, 64, 50, 79, 50, 21, 67, 36, 33, 65};
            for (int i = 0; i < line.length - 2; i += 2) c.drawLine(line[i] * u, line[i + 1] * u, line[i + 2] * u, line[i + 3] * u, p);
        }
    }

    private void place(FrameLayout in, View v, int x, int y, int w, int h) {
        LayoutParams p = new LayoutParams(px(w), px(h));
        p.setMargins(px(x), px(y), 0, 0);
        in.addView(v, p);
        if (v instanceof Card) cards.add((Card) v);
    }

    private TextView text(String value, float size, int color) {
        TextView t = new TextView(getContext());
        t.setText(value);
        t.setTextColor(color);
        t.setTextSize(TypedValue.COMPLEX_UNIT_PX, size * s);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        t.setSingleLine();
        t.setEllipsize(TextUtils.TruncateAt.END);
        return t;
    }

    private GradientDrawable round(int color, float radius) {
        GradientDrawable g = new GradientDrawable();
        g.setCornerRadius(radius * s);
        g.setColor(color);
        return g;
    }

    private int px(float v) { return Math.round(v * s); }
}
