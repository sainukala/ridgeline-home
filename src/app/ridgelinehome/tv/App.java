package app.ridgelinehome.tv;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.text.TextPaint;
import android.text.TextUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** An installed app and its ready-to-draw picture. */
final class App {
    final String pkg, label;
    final Bitmap picture;

    private App(String pkg, String label, Bitmap picture) {
        this.pkg = pkg;
        this.label = label;
        this.picture = picture;
    }

    /** TV apps, plus phone apps the person installed. Built-in phone-only tools are left out. */
    static Map<String, App> load(Context c, float s) {
        PackageManager pm = c.getPackageManager();
        Map<String, ResolveInfo> found = new LinkedHashMap<>();
        for (ResolveInfo r : find(pm, Intent.CATEGORY_LEANBACK_LAUNCHER)) found.putIfAbsent(r.activityInfo.packageName, r);
        for (ResolveInfo r : find(pm, Intent.CATEGORY_LAUNCHER))
            if ((r.activityInfo.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) == 0)
                found.putIfAbsent(r.activityInfo.packageName, r);
        found.remove(c.getPackageName());
        List<App> apps = new ArrayList<>();
        for (Map.Entry<String, ResolveInfo> e : found.entrySet()) {
            String label = e.getValue().loadLabel(pm).toString().trim();
            apps.add(new App(e.getKey(), label, paint(pm, e.getValue().activityInfo, label, s)));
        }
        apps.sort((a, b) -> a.label.compareToIgnoreCase(b.label));
        Map<String, App> out = new LinkedHashMap<>();
        for (App a : apps) out.put(a.pkg, a);
        return out;
    }

    private static List<ResolveInfo> find(PackageManager pm, String category) {
        return pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(category), 0);
    }

    static Intent opener(Context c, String pkg) {
        PackageManager pm = c.getPackageManager();
        Intent i = pm.getLeanbackLaunchIntentForPackage(pkg);
        return i != null ? i : pm.getLaunchIntentForPackage(pkg);
    }

    private static Bitmap paint(PackageManager pm, ActivityInfo info, String label, float s) {
        int w = Math.round(Tile.W * Tile.GROW * s), h = Math.round(Tile.H * Tile.GROW * s);
        Bitmap flat = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(flat);
        Drawable banner = null;
        try {
            banner = info.loadBanner(pm);
            if (banner == null) banner = info.applicationInfo.loadBanner(pm);
        } catch (RuntimeException ignored) { /* a broken picture must not take the home screen down */ }
        // Some apps give a square icon as their banner. Cropping that to a wide tile looks broken.
        if (banner != null && banner.getIntrinsicWidth() < banner.getIntrinsicHeight() * 1.3f) banner = null;
        c.drawColor(0xFF2A2F3E);
        if (banner != null) {
            float bw = Math.max(1, banner.getIntrinsicWidth()), bh = Math.max(1, banner.getIntrinsicHeight());
            float k = Math.max(w / bw, h / bh);
            int x = Math.round((w - bw * k) / 2), y = Math.round((h - bh * k) / 2);
            banner.setBounds(x, y, w - x, h - y);
            banner.draw(c);
        } else {
            int side = Math.round(h * 0.44f), x = (w - side) / 2, y = Math.round(h * 0.16f);
            Drawable icon = info.loadIcon(pm);
            icon.setBounds(x, y, x + side, y + side);
            icon.draw(c);
            TextPaint t = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            t.setColor(0xFFFFFFFF);
            t.setTextSize(h * 0.125f);
            t.setTextAlign(Paint.Align.CENTER);
            c.drawText(TextUtils.ellipsize(label, t, w * 0.86f, TextUtils.TruncateAt.END).toString(), w / 2f, h * 0.82f, t);
        }
        Bitmap round = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        p.setShader(new BitmapShader(flat, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
        float corner = 16 * Tile.GROW * s;
        new Canvas(round).drawRoundRect(new RectF(0, 0, w, h), corner, corner, p);
        flat.recycle();
        Bitmap fast = round.copy(Bitmap.Config.HARDWARE, false);
        return fast != null ? fast : round;
    }
}
