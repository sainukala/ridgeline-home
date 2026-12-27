package app.ridgelinehome.tv;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;

import java.net.URL;
import java.util.function.Consumer;

import javax.net.ssl.HttpsURLConnection;

/**
 * The only code that uses the internet. At most once a day it asks GitHub which release is the latest.
 * Nothing about the person, the TV or its apps is sent, and nothing is downloaded or installed.
 */
final class Updates {
    private static final long DAY = 24 * 60 * 60 * 1000L;
    private final SharedPreferences saved;
    final String mine;
    private volatile boolean busy;

    Updates(Context c, SharedPreferences saved) {
        this.saved = saved;
        String v;
        try { v = c.getPackageManager().getPackageInfo(c.getPackageName(), 0).versionName; } catch (PackageManager.NameNotFoundException x) { v = "0"; }
        mine = v;
    }

    boolean on() { return saved.getBoolean("updates", true); }

    void turn(boolean on) { saved.edit().putBoolean("updates", on).apply(); }

    /** The newer version, if one is known of. */
    String waiting() {
        String latest = saved.getString("latest", "");
        return Version.newer(latest, mine) ? latest : null;
    }

    boolean due() {
        long ago = System.currentTimeMillis() - saved.getLong("checked", 0);
        return on() && (ago < 0 || ago > DAY);
    }

    /** Calls back on another thread: true if GitHub answered. */
    void check(Consumer<Boolean> done) {
        if (busy) return;
        busy = true;
        new Thread(() -> {
            String latest = null;
            HttpsURLConnection c = null;
            try {
                c = (HttpsURLConnection) new URL(Version.PAGE + "/releases/latest").openConnection();
                c.setRequestMethod("HEAD");
                c.setInstanceFollowRedirects(false); // the address it points to holds the version
                c.setRequestProperty("User-Agent", "RidgelineHome"); // Android's own would name the TV model
                c.setUseCaches(false);
                c.setConnectTimeout(8000);
                c.setReadTimeout(8000);
                c.getResponseCode();
                latest = Version.fromAddress(c.getHeaderField("Location"));
            } catch (Exception x) { // offline or blocked: try again another time
            } finally { if (c != null) c.disconnect(); }
            if (latest != null) saved.edit().putString("latest", latest).putLong("checked", System.currentTimeMillis()).apply();
            busy = false;
            done.accept(latest != null);
        }, "updates").start();
    }
}
