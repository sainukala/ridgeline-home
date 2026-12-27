package app.ridgelinehome.tv;

/** Turns Wi-Fi strength into the steps shown beside the clock. Plain Java, so it can be tested without a TV. */
final class Signal {
    /** 0 (weakest) to 4 are strengths; the TV may also be off Wi-Fi, or on it without saying how strong it is. */
    static final int NONE = -1, UNKNOWN = 5;

    private Signal() {}

    /** @param dbm strength as Android gives it: about -30 beside the router, -90 at the edge of its reach */
    static int level(int dbm) {
        if (dbm == Integer.MIN_VALUE) return UNKNOWN;
        return dbm >= -55 ? 4 : dbm >= -65 ? 3 : dbm >= -72 ? 2 : dbm >= -80 ? 1 : 0;
    }
}
