package app.ridgelinehome.tv;

import java.time.LocalDate;

/**
 * India's special days. Plain Java, so it can be tested without a TV. Days that move from year to year
 * follow the central government's holiday list and have to be added for each new year. Those marked
 * "moon" can shift by a day when the moon is sighted.
 */
final class Days {
    static final int NEW_YEAR = 0, REPUBLIC = 1, EID = 2, HOLI = 3, GOOD_FRIDAY = 4, RAM_NAVAMI = 5, MAHAVIR = 6, BAKRID = 7,
            BUDDHA = 8, MUHARRAM = 9, INDEPENDENCE = 10, JANMASHTAMI = 11, GANDHI = 12, DUSSEHRA = 13, DIWALI = 14, NANAK = 15, CHRISTMAS = 16;

    static final class Day {
        final int year, month, day, look; // year 0: every year
        final String text, note;

        Day(int year, int month, int day, int look, String text, String note) {
            this.year = year;
            this.month = month;
            this.day = day;
            this.look = look;
            this.text = text;
            this.note = note;
        }
    }

    static final Day[] ALL = {
            new Day(0, 1, 1, NEW_YEAR, "Happy New Year", ""),
            new Day(0, 1, 26, REPUBLIC, "Happy Republic Day", ""),
            new Day(2027, 3, 10, EID, "Eid Mubarak", ""), // moon
            new Day(2027, 3, 23, HOLI, "Happy Holi", ""),
            new Day(2027, 3, 26, GOOD_FRIDAY, "Good Friday", ""),
            new Day(2027, 4, 15, RAM_NAVAMI, "Happy Ram Navami", ""),
            new Day(2027, 4, 19, MAHAVIR, "Happy Mahavir Jayanti", ""),
            new Day(2027, 5, 17, BAKRID, "Eid-ul-Adha Mubarak", ""), // moon
            new Day(2027, 5, 20, BUDDHA, "Happy Buddha Purnima", ""),
            new Day(2027, 6, 16, MUHARRAM, "Muharram", ""), // moon
            new Day(2027, 8, 15, INDEPENDENCE, "Happy Independence Day", "Milad-un-Nabi Mubarak"), // the second one: moon
            new Day(0, 8, 15, INDEPENDENCE, "Happy Independence Day", ""),
            new Day(2027, 8, 25, JANMASHTAMI, "Happy Janmashtami", ""),
            new Day(0, 10, 2, GANDHI, "Gandhi Jayanti", ""),
            new Day(2027, 10, 9, DUSSEHRA, "Happy Dussehra", ""),
            new Day(2027, 10, 29, DIWALI, "Happy Diwali", ""),
            new Day(2027, 11, 14, NANAK, "Happy Gurpurab", ""),
            new Day(0, 12, 25, CHRISTMAS, "Merry Christmas", "")};

    private Days() {}

    /** The special day on this date, or null. */
    static Day on(LocalDate d) {
        for (Day x : ALL)
            if (x.month == d.getMonthValue() && x.day == d.getDayOfMonth() && (x.year == 0 || x.year == d.getYear())) return x;
        return null;
    }

    /** The first date with a special day after the given one. */
    static LocalDate next(LocalDate after) {
        LocalDate d = after.plusDays(1);
        while (on(d) == null) d = d.plusDays(1); // ends, as some days come every year
        return d;
    }
}
