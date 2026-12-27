package app.ridgelinehome.tv;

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
        System.out.println("OrderTest: ok");
    }
}
