package app.ridgelinehome.tv;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.LauncherApps;
import android.graphics.Bitmap;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.UserHandle;
import android.provider.Settings;
import android.text.TextUtils;
import android.text.format.DateFormat;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * The home screen. Resting: scenery and the first five apps. Down: the scenery dims and every app
 * shows. All sizes are for a 1920-wide screen and scaled by {@link #s}.
 */
public final class HomeActivity extends Activity {
    private static final int COLUMNS = 5, LEFT = 80, STEP_X = 360, STEP_Y = 244, REST_Y = 772, OPEN_Y = 200, ROWS_SHOWN = 3;
    private static final DecelerateInterpolator EASE = new DecelerateInterpolator(1.8f);
    /** Order on first run, for those that are installed. Afterwards the person's own order counts. */
    private static final List<String> FIRST_CHOICES = Arrays.asList(
            "com.google.android.youtube.tv", "com.netflix.ninja", "in.startv.hotstar",
            "com.amazon.amazonvideo.livingroom", "tv.airtel.xstream.tvapp", "com.graymatrix.did", "com.suntv.sunnxt");

    private final ExecutorService work = Executors.newSingleThreadExecutor();
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final Runnable reload = this::load;
    private float s;
    private SharedPreferences saved;
    private Tile.Art art;
    private FrameLayout grid;
    private ImageView bright, dim;
    private TextView clock, name, hint;
    private Panel panel;

    private Map<String, App> apps = new LinkedHashMap<>();
    private List<String> order = new ArrayList<>();
    private final Map<String, Tile> tiles = new LinkedHashMap<>();
    private int index;
    private boolean open, moving, okDown;

    private final BroadcastReceiver ticks = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) { showTime(); }
    };
    private final LauncherApps.Callback changes = new LauncherApps.Callback() {
        @Override public void onPackageRemoved(String p, UserHandle u) { later(); }
        @Override public void onPackageAdded(String p, UserHandle u) { later(); }
        @Override public void onPackageChanged(String p, UserHandle u) { later(); }
        @Override public void onPackagesAvailable(String[] p, UserHandle u, boolean r) { later(); }
        @Override public void onPackagesUnavailable(String[] p, UserHandle u, boolean r) { later(); }
        private void later() { ui.removeCallbacks(reload); ui.postDelayed(reload, 800); }
    };

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        saved = getSharedPreferences("home", MODE_PRIVATE);
        s = getResources().getDisplayMetrics().widthPixels / 1920f;
        art = new Tile.Art(s);

        FrameLayout root = new FrameLayout(this);
        root.setClipChildren(false);
        bright = picture(root);
        dim = picture(root);
        dim.setColorFilter(0xC2080C1C, PorterDuff.Mode.SRC_ATOP);
        dim.setVisibility(View.INVISIBLE);
        grid = new FrameLayout(this);
        grid.setClipChildren(false);
        grid.setTranslationY(REST_Y * s);
        root.addView(grid, new FrameLayout.LayoutParams(-1, px(4000)));
        name = text(26, Gravity.CENTER_HORIZONTAL);
        name.setTranslationZ(3);
        grid.addView(name, new FrameLayout.LayoutParams(px(400), -2));
        clock = text(34, Gravity.END);
        FrameLayout.LayoutParams at = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.END);
        at.setMargins(0, px(52), px(80), 0);
        root.addView(clock, at);
        hint = text(28, Gravity.CENTER_HORIZONTAL);
        hint.setVisibility(View.INVISIBLE);
        FrameLayout.LayoutParams top = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        top.topMargin = px(56);
        root.addView(hint, top);
        panel = new Panel(this, s);
        root.addView(panel, new FrameLayout.LayoutParams(px(620), -1, Gravity.END));
        setContentView(root);

        showScenery();
        load();
        getSystemService(LauncherApps.class).registerCallback(changes, ui);
    }

    @Override protected void onDestroy() {
        getSystemService(LauncherApps.class).unregisterCallback(changes);
        work.shutdown();
        super.onDestroy();
    }

    @Override protected void onStart() {
        super.onStart();
        IntentFilter f = new IntentFilter(Intent.ACTION_TIME_TICK);
        f.addAction(Intent.ACTION_TIME_CHANGED);
        f.addAction(Intent.ACTION_TIMEZONE_CHANGED);
        registerReceiver(ticks, f); // these can only be sent by the system
        showTime();
    }

    @Override protected void onStop() {
        unregisterReceiver(ticks);
        okDown = false;
        super.onStop();
    }

    /** Home pressed while already home: back to the resting view. */
    @Override protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        panel.close();
        stopMoving();
        select(0, false);
    }

    // ---- content ----

    private void load() {
        work.execute(() -> {
            Map<String, App> found = App.load(this, s);
            ui.post(() -> { if (!isDestroyed()) show(found); });
        });
    }

    private void show(Map<String, App> found) {
        String current = selected();
        if (moving) stopMoving();
        apps = found;
        for (Tile t : tiles.values()) grid.removeView(t);
        tiles.clear();
        for (App a : apps.values()) {
            Tile t = new Tile(this, a, art, s);
            tiles.put(a.pkg, t);
            grid.addView(t, new FrameLayout.LayoutParams(px(Tile.W + 2 * Tile.PAD), px(Tile.H + 2 * Tile.PAD)));
        }
        arrange(current);
    }

    private void arrange(String keep) {
        order = Order.arrange(new ArrayList<>(apps.keySet()), list("order"), FIRST_CHOICES, hidden());
        for (Map.Entry<String, Tile> e : tiles.entrySet())
            e.getValue().setVisibility(order.contains(e.getKey()) ? View.VISIBLE : View.GONE);
        for (int i = 0; i < order.size(); i++) place(i, false);
        int at = order.indexOf(keep);
        index = Math.max(0, Math.min(at >= 0 ? at : index, order.size() - 1));
        if (index >= COLUMNS) open = true;
        settle(false);
    }

    private void place(int i, boolean glide) {
        Tile t = tiles.get(order.get(i));
        float x = (LEFT + i % COLUMNS * STEP_X - Tile.PAD) * s, y = (i / COLUMNS * STEP_Y - Tile.PAD) * s;
        if (glide) t.animate().x(x).y(y).setDuration(180).setInterpolator(EASE);
        else { t.setX(x); t.setY(y); }
    }

    private String selected() { return index < order.size() ? order.get(index) : null; }

    private void select(int to, boolean opened) {
        index = to;
        open = opened;
        settle(true);
    }

    /** Brings everything on screen in line with {@link #index} and {@link #open}. */
    private void settle(boolean glide) {
        int time = glide ? 260 : 0, first = Math.max(0, index / COLUMNS - (ROWS_SHOWN - 1));
        grid.animate().translationY((open ? OPEN_Y - first * STEP_Y : REST_Y) * s).setDuration(time).setInterpolator(EASE);
        for (int i = 0; i < order.size(); i++) {
            Tile t = tiles.get(order.get(i));
            int row = i / COLUMNS;
            float alpha = row == 0 && !open || open && row >= first ? 1 : 0;
            if (t.getAlpha() != alpha) t.animate().alpha(alpha).setDuration(time).setInterpolator(EASE);
            boolean on = i == index;
            if (on != t.isSelected()) { t.setSelected(on); t.lift(on); }
            if (on) t.requestFocus();
        }
        showDim(open, time);
        App a = apps.get(selected());
        name.setText(a == null ? "" : a.label);
        name.setX((LEFT + index % COLUMNS * STEP_X + (Tile.W - 400) / 2f) * s);
        name.setY((index / COLUMNS * STEP_Y + 206) * s);
    }

    /** Only one full-screen picture is drawn once the change is over. */
    private void showDim(boolean on, int time) {
        if (on == dim.isSelected()) return;
        dim.setSelected(on);
        bright.setVisibility(View.VISIBLE);
        if (dim.getVisibility() != View.VISIBLE) { dim.setAlpha(0f); dim.setVisibility(View.VISIBLE); }
        dim.animate().alpha(on ? 1 : 0).setDuration(time).withEndAction(() ->
                (on ? bright : dim).setVisibility(View.INVISIBLE));
    }

    private void showScenery() {
        int which = saved.getInt("scenery", 0) % Scenery.NAMES.length;
        int w = getResources().getDisplayMetrics().widthPixels, h = getResources().getDisplayMetrics().heightPixels;
        work.execute(() -> {
            Bitmap b = Scenery.draw(which, w, h);
            ui.post(() -> { bright.setImageBitmap(b); dim.setImageBitmap(b); });
        });
    }

    private void showTime() { clock.setText(DateFormat.getTimeFormat(this).format(new Date())); }

    // ---- remote ----

    @Override public boolean dispatchKeyEvent(KeyEvent e) {
        int k = e.getKeyCode();
        boolean down = e.getAction() == KeyEvent.ACTION_DOWN;
        boolean ok = k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER || k == KeyEvent.KEYCODE_NUMPAD_ENTER || k == KeyEvent.KEYCODE_BUTTON_A;
        int dx = k == KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : k == KeyEvent.KEYCODE_DPAD_LEFT ? -1 : 0;
        int dy = k == KeyEvent.KEYCODE_DPAD_DOWN ? 1 : k == KeyEvent.KEYCODE_DPAD_UP ? -1 : 0;
        boolean back = k == KeyEvent.KEYCODE_BACK, menu = k == KeyEvent.KEYCODE_MENU;
        if (!ok && dx == 0 && dy == 0 && !back && !menu) return super.dispatchKeyEvent(e);

        if (ok) {
            // OK acts when let go, so that holding it can mean something else.
            if (down && e.getRepeatCount() == 0) okDown = true;
            else if (down && okDown && !panel.isOpen() && !moving) { okDown = false; appMenu(); }
            else if (!down && okDown) {
                okDown = false;
                if (panel.isOpen()) panel.choose();
                else if (moving) stopMoving();
                else launch();
            }
            return true;
        }
        if (!down) return true;
        if (panel.isOpen()) {
            if (back || menu) panel.close(); else if (dy != 0) panel.step(dy);
            return true;
        }
        if (moving) {
            if (back) stopMoving(); else if (dx != 0 || dy != 0) carry(dx, dy);
            return true;
        }
        if (menu) homeMenu();
        else if (back) { if (open) select(index % COLUMNS, false); }
        else if (dy > 0 && !open) { if (order.size() > COLUMNS) select(Order.step(index, order.size(), COLUMNS, 0, 1), true); }
        else if (dy < 0 && open && index < COLUMNS) select(index, false);
        else {
            int to = Order.step(index, order.size(), COLUMNS, dx, dy);
            if (to != index) select(to, open);
        }
        return true;
    }

    private void launch() {
        App a = apps.get(selected());
        if (a == null) return;
        try {
            startActivity(App.opener(this, a.pkg));
        } catch (RuntimeException x) { // removed, switched off or not openable
            Toast.makeText(this, getString(R.string.cannot_open, a.label), Toast.LENGTH_SHORT).show();
            load();
        }
    }

    private void carry(int dx, int dy) {
        int to = Order.step(index, order.size(), COLUMNS, dx, dy);
        if (to == index) return;
        Order.move(order, index, to);
        for (int i = Math.min(index, to); i <= Math.max(index, to); i++) place(i, true);
        select(to, open || to >= COLUMNS);
    }

    private void stopMoving() {
        if (!moving) return;
        moving = false;
        hint.setVisibility(View.INVISIBLE);
        saved.edit().putString("order", TextUtils.join("\n", order)).apply();
    }

    // ---- menus ----

    private void appMenu() {
        App a = apps.get(selected());
        if (a == null) { homeMenu(); return; }
        panel.open(a.label, Arrays.asList(
                new Panel.Item(getString(R.string.move), () -> {
                    panel.close();
                    moving = true;
                    hint.setText(getString(R.string.move_hint, a.label));
                    hint.setVisibility(View.VISIBLE);
                    if (!open) select(index, true);
                }),
                new Panel.Item(getString(R.string.hide), () -> {
                    Set<String> h = hidden();
                    h.add(a.pkg);
                    saved.edit().putStringSet("hidden", h).putString("order", TextUtils.join("\n", order)).apply();
                    panel.close();
                    arrange(null);
                }),
                new Panel.Item(getString(R.string.app_info), () -> {
                    panel.close();
                    start(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", a.pkg, null)));
                }),
                new Panel.Item(getString(R.string.home_settings), this::homeMenu),
                new Panel.Item(getString(R.string.close), panel::close)));
    }

    private void homeMenu() {
        int now = saved.getInt("scenery", 0) % Scenery.NAMES.length;
        List<String> gone = new ArrayList<>();
        for (String p : hidden()) if (apps.containsKey(p)) gone.add(p);
        List<Panel.Item> items = new ArrayList<>();
        items.add(new Panel.Item(getString(R.string.scenery, Scenery.NAMES[now]), () -> {
            saved.edit().putInt("scenery", (now + 1) % Scenery.NAMES.length).apply();
            showScenery();
            homeMenu();
        }));
        if (!gone.isEmpty()) items.add(new Panel.Item(getString(R.string.hidden_apps, gone.size()), () -> hiddenMenu(gone)));
        items.add(new Panel.Item(getString(R.string.tv_settings), () -> { panel.close(); start(new Intent(Settings.ACTION_SETTINGS)); }));
        items.add(new Panel.Item(getString(R.string.close), panel::close));
        panel.open(getString(R.string.home_settings), items);
    }

    private void hiddenMenu(List<String> gone) {
        List<Panel.Item> items = new ArrayList<>();
        for (String p : gone) items.add(new Panel.Item(apps.get(p).label, () -> {
            Set<String> h = hidden();
            h.remove(p);
            saved.edit().putStringSet("hidden", h).apply();
            arrange(selected());
            homeMenu();
        }));
        items.add(new Panel.Item(getString(R.string.close), panel::close));
        panel.open(getString(R.string.show_again), items);
    }

    private void start(Intent i) {
        try { startActivity(i); } catch (RuntimeException x) {
            Toast.makeText(this, getString(R.string.cannot_open, getString(R.string.tv_settings)), Toast.LENGTH_SHORT).show();
        }
    }

    // ---- small helpers ----

    private Set<String> hidden() { return new HashSet<>(saved.getStringSet("hidden", new HashSet<>())); }

    private List<String> list(String key) {
        String v = saved.getString(key, "");
        return v.isEmpty() ? new ArrayList<>() : Arrays.asList(v.split("\n"));
    }

    private int px(float v) { return Math.round(v * s); }

    private ImageView picture(FrameLayout root) {
        ImageView v = new ImageView(this);
        v.setScaleType(ImageView.ScaleType.FIT_XY);
        root.addView(v, new FrameLayout.LayoutParams(-1, -1));
        return v;
    }

    private TextView text(float size, int gravity) {
        TextView t = new TextView(this);
        t.setTextColor(0xFFFFFFFF);
        t.setTextSize(TypedValue.COMPLEX_UNIT_PX, size * s);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        t.setShadowLayer(8 * s, 0, 2 * s, 0x99000000);
        t.setSingleLine();
        t.setEllipsize(TextUtils.TruncateAt.END);
        t.setGravity(gravity);
        return t;
    }
}
