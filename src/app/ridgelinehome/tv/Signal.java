package app.ridgelinehome.tv;

import java.util.Collection;

/** What the connection icon beside the clock shows. Plain Java, so it can be tested without a TV. */
final class Signal {
    /** 0 (weakest) to 4 are strengths; the TV may also be off Wi-Fi, or on it without saying how strong it is. */
    static final int NONE = -1, UNKNOWN = 5, WIRED = 6, WIRED_NO_INTERNET = 7;

    private Signal() {}

    /** @param dbm strength as Android gives it: about -30 beside the router, -90 at the edge of its reach */
    static int level(int dbm) {
        if (dbm == Integer.MIN_VALUE) return UNKNOWN;
        return dbm >= -55 ? 4 : dbm >= -65 ? 3 : dbm >= -72 ? 2 : dbm >= -80 ? 1 : 0;
    }

    /** Of all current connections, the one to show: Android prefers a cable to Wi-Fi, so this does too. */
    static int best(Collection<Integer> levels) {
        if (levels.contains(WIRED)) return WIRED;
        int best = NONE;
        for (int l : levels) if (l != WIRED_NO_INTERNET && l > best) best = l;
        return best == NONE && levels.contains(WIRED_NO_INTERNET) ? WIRED_NO_INTERNET : best;
    }
}
