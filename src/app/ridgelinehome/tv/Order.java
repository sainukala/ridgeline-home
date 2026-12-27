package app.ridgelinehome.tv;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Which app goes where. Plain Java, so it can be tested without a TV. */
final class Order {
    /** Scenery numbers follow Scenery.NAMES. Auto picks one by the time of day. */
    static final int AUTO = -1, DUSK = 0, NIGHT = 1, DAWN = 2, FOREST = 3;
    /** As listed in the control panel. */
    static final int[] SCENERY = {AUTO, DAWN, DUSK, NIGHT, FOREST};

    private Order() {}

    /** Dawn from 5 AM, dusk from 4 PM, night from 7 PM. */
    static int sceneryAt(int hour) {
        return hour < 5 || hour >= 19 ? NIGHT : hour < 16 ? DAWN : DUSK;
    }

    /**
     * Saved apps keep their place, then well-known ones, then the rest as given.
     * Hidden apps and apps no longer installed are left out.
     */
    static List<String> arrange(List<String> installed, List<String> saved,
                                List<String> firstChoices, Collection<String> hidden) {
        Set<String> out = new LinkedHashSet<>();
        for (String p : saved) if (installed.contains(p)) out.add(p);
        for (String p : firstChoices) if (installed.contains(p)) out.add(p);
        out.addAll(installed);
        out.removeAll(hidden);
        return new ArrayList<>(out);
    }

    /**
     * Where a remote arrow leads in a grid, or the same index if it leads nowhere.
     * Down into a shorter last row lands on that row's last app.
     */
    static int step(int index, int count, int columns, int dx, int dy) {
        if (count == 0) return 0;
        int col = index % columns, row = index / columns;
        if (dx != 0) {
            int c = col + dx, i = index + dx;
            return c < 0 || c >= columns || i >= count ? index : i;
        }
        int r = row + dy, lastRow = (count - 1) / columns;
        if (r < 0 || r > lastRow) return index;
        return Math.min(r * columns + col, count - 1);
    }

    static void move(List<String> list, int from, int to) {
        list.add(to, list.remove(from));
    }
}
