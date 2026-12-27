package app.ridgelinehome.tv;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Version numbers such as 1.6.0. Plain Java, so it can be tested without a TV. */
final class Version {
    static final String PAGE = "https://github.com/sainukala/ridgeline-home";
    private static final Pattern TAG = Pattern.compile(Pattern.quote(PAGE) + "/releases/tag/v(\\d{1,4}(?:\\.\\d{1,4}){1,3})");

    private Version() {}

    /** The version in the address GitHub sends us on to for the latest release, or null for anything else. */
    static String fromAddress(String address) {
        Matcher m = address == null ? null : TAG.matcher(address);
        return m != null && m.matches() ? m.group(1) : null;
    }

    static boolean newer(String a, String than) {
        if (a == null || a.isEmpty()) return false;
        String[] x = a.split("\\."), y = than.split("\\.");
        for (int i = 0; i < Math.max(x.length, y.length); i++) {
            int p = i < x.length ? Integer.parseInt(x[i]) : 0, q = i < y.length ? Integer.parseInt(y[i]) : 0;
            if (p != q) return p > q;
        }
        return false;
    }
}
