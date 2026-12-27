package app.ridgelinehome.tv;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

/** A plain list at the right edge of the screen. The activity passes it the remote's keys. */
final class Panel extends LinearLayout {
    static final class Item {
        final String text;
        final Runnable action;

        Item(String text, Runnable action) {
            this.text = text;
            this.action = action;
        }
    }

    private final float s;
    private List<Item> items;
    private int at;

    Panel(Context c, float s) {
        super(c);
        this.s = s;
        setOrientation(VERTICAL);
        setBackgroundColor(0xFF161A26);
        setPadding(px(48), px(96), px(48), px(48));
        setVisibility(GONE);
        setTranslationZ(px(10));
    }

    boolean isOpen() { return getVisibility() == VISIBLE; }

    void open(String title, List<Item> list) {
        items = list;
        at = 0;
        removeAllViews();
        addView(row(title, 38, 0xFFFFFFFF));
        for (Item i : list) addView(row(i.text, 30, 0xFFFFFFFF));
        setVisibility(VISIBLE);
        mark();
    }

    void close() { setVisibility(GONE); }

    /** False at either end of the list. */
    boolean step(int by) {
        int to = Math.max(0, Math.min(items.size() - 1, at + by));
        if (to == at) return false;
        at = to;
        mark();
        return true;
    }

    void choose() { items.get(at).action.run(); }

    private void mark() {
        for (int i = 0; i < items.size(); i++) {
            TextView t = (TextView) getChildAt(i + 1);
            GradientDrawable g = new GradientDrawable();
            g.setCornerRadius(12 * s);
            g.setColor(i == at ? 0xFFFFFFFF : 0);
            t.setBackground(g);
            t.setTextColor(i == at ? 0xFF10131C : 0xFFE4E7EF);
            if (i == at) t.requestFocus();
        }
        // Long lists: keep the marked row in view.
        int over = Math.max(0, at - 9);
        for (int i = 0; i < items.size(); i++) getChildAt(i + 1).setVisibility(i < over ? GONE : VISIBLE);
    }

    private View row(String text, float size, int color) {
        TextView t = new TextView(getContext());
        t.setText(text);
        t.setTextColor(color);
        t.setTextSize(TypedValue.COMPLEX_UNIT_PX, size * s);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        t.setSingleLine();
        t.setEllipsize(TextUtils.TruncateAt.END);
        t.setPadding(px(28), px(20), px(28), px(20));
        t.setFocusable(size < 38);
        t.setDefaultFocusHighlightEnabled(false);
        LayoutParams p = new LayoutParams(-1, -2);
        p.bottomMargin = px(size < 38 ? 6 : 24);
        t.setLayoutParams(p);
        return t;
    }

    private int px(float v) { return Math.round(v * s); }
}
