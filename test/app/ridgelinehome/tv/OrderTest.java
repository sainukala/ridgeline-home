package app.ridgelinehome.tv;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Run by build.sh. No test library, so there is nothing to download. */
public final class OrderTest {
    static List<String> l(String... s) { return Arrays.asList(s); }

    static void eq(Object want, Object got, String what) {
        if (!want.equals(got)) throw new AssertionError(what + ": want " + want + ", got " + got);
    }

    public static void main(String[] a) {
        eq(l("b", "a", "c"), Order.arrange(l("a", "b", "c"), l(), l("b", "x"), l()), "first run");
        eq(l("c", "b", "a"), Order.arrange(l("a", "b", "c"), l("c", "gone"), l("b"), l()), "saved first");
        eq(l("a", "new"), Order.arrange(l("a", "new"), l("a"), l(), l()), "new app goes last");
        eq(l("a"), Order.arrange(l("a", "b"), l("b", "a"), l(), l("b")), "hidden");
        eq(1, Order.step(0, 14, 5, 1, 0), "right");
        eq(4, Order.step(4, 14, 5, 1, 0), "right at edge");
        eq(5, Order.step(5, 14, 5, -1, 0), "left at edge");
        eq(13, Order.step(13, 14, 5, 1, 0), "right at end");
        eq(13, Order.step(9, 14, 5, 0, 1), "down into short row");
        eq(13, Order.step(13, 14, 5, 0, 1), "down at bottom");
        eq(3, Order.step(3, 14, 5, 0, -1), "up at top");
        eq(0, Order.step(0, 0, 5, 1, 0), "empty");
        List<String> m = new ArrayList<>(l("a", "b", "c"));
        Order.move(m, 0, 2);
        eq(l("b", "c", "a"), m, "move");
        int[][] levels = {{-33, 4}, {-55, 4}, {-56, 3}, {-65, 3}, {-66, 2}, {-72, 2}, {-73, 1}, {-80, 1}, {-81, 0}, {Integer.MIN_VALUE, Signal.UNKNOWN}};
        for (int[] x : levels) eq(x[1], Signal.level(x[0]), "Wi-Fi at " + x[0]);
        int[][] hours = {{0, Order.NIGHT}, {4, Order.NIGHT}, {5, Order.DAWN}, {12, Order.DAWN}, {15, Order.DAWN}, {16, Order.DUSK}, {18, Order.DUSK}, {19, Order.NIGHT}, {23, Order.NIGHT}};
        for (int[] x : hours) eq(x[1], Order.sceneryAt(x[0]), "scenery at " + x[0]);
        eq(Signal.NONE, Signal.best(Arrays.<Integer>asList()), "no connection");
        eq(3, Signal.best(Arrays.asList(3)), "Wi-Fi only");
        eq(Signal.WIRED, Signal.best(Arrays.asList(4, Signal.WIRED)), "cable and Wi-Fi");
        eq(0, Signal.best(Arrays.asList(Signal.WIRED_NO_INTERNET, 0)), "dead cable, Wi-Fi works");
        eq(Signal.WIRED_NO_INTERNET, Signal.best(Arrays.asList(Signal.WIRED_NO_INTERNET)), "dead cable only");
        String[] list = {"2027-01-01", "2027-01-26", "2027-03-10", "2027-03-23", "2027-03-26", "2027-04-15", "2027-04-19", "2027-05-17", "2027-05-20",
                "2027-06-16", "2027-08-15", "2027-08-25", "2027-10-02", "2027-10-09", "2027-10-29", "2027-11-14", "2027-12-25", "2028-01-01"};
        LocalDate d = LocalDate.of(2026, 12, 27);
        eq(null == Days.on(d), true, "an ordinary day");
        for (String x : list) { d = Days.next(d); eq(x, d.toString(), "special days in order"); }
        eq("Milad-un-Nabi Mubarak", Days.on(LocalDate.of(2027, 8, 15)).note, "two on one day");
        eq("", Days.on(LocalDate.of(2028, 8, 15)).note, "only that year");
        eq("1.7.0", Version.fromAddress(Version.PAGE + "/releases/tag/v1.7.0"), "release address");
        for (String bad : new String[]{null, "", Version.PAGE + "/releases", "https://example.com/releases/tag/v9.0.0", Version.PAGE + "/releases/tag/v1.7.0/../x"})
            eq(true, Version.fromAddress(bad) == null, "not a release address: " + bad);
        eq(true, Version.newer("1.10.0", "1.9.9"), "1.10 after 1.9");
        eq(true, Version.newer("2.0", "1.9.9"), "2.0 after 1.9.9");
        eq(false, Version.newer("1.6.0", "1.6.0"), "same");
        eq(false, Version.newer("1.5.9", "1.6.0"), "older");
        eq(false, Version.newer("", "1.6.0"), "unknown");
        System.out.println("OrderTest: ok");
    }
}
