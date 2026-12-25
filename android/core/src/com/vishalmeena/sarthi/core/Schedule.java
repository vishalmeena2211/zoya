package com.vishalmeena.sarthi.core;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * When a request that the person scheduled is due. Only time arithmetic, so it can be tested without a phone.
 *
 * A schedule is either once, at a moment, or repeating: on some days of the week at a minute of the day.
 */
public final class Schedule {
    /** A run that could not start on time, because the phone was locked or busy, may still start this much later. */
    public static final long LATE = 2 * 60 * 60 * 1000L;
    /** More schedules than this are refused, so a mistake cannot fill the day with runs. */
    public static final int MOST = 20;
    /** Every day: Monday is bit 0 and Sunday is bit 6. */
    public static final int EVERY_DAY = 127, WEEKDAYS = 31;

    public enum Due { WAIT, RUN, SKIP }

    /** The tools that are not read-only and that a scheduled run may still use, to get to what it reads. Each press still passes the safety gate. */
    public static final java.util.Set<String> MOVES = java.util.Collections.unmodifiableSet(new java.util.HashSet<String>(java.util.Arrays.asList("open_app", "tap", "scroll", "swipe", "press_key")));

    private Schedule() {}

    /** days 0 means once. minute counts from midnight. */
    public static boolean valid(int days, int minute, long once) {
        return days >= 0 && days <= EVERY_DAY && minute >= 0 && minute < 1440 && (days != 0 || once > 0);
    }

    /**
     * The first moment after `after` when the schedule is due, in milliseconds, or -1 when it will never be due
     * again. A time that a clock change skips, such as 2:30 on the night clocks go forward, moves to the next valid
     * time that day.
     */
    public static long next(int days, int minute, long once, long after, ZoneId zone) {
        if (days == 0) return once > after ? once : -1;
        if (!valid(days, minute, once)) return -1;
        LocalDate day = Instant.ofEpochMilli(after).atZone(zone).toLocalDate();
        LocalTime time = LocalTime.of(minute / 60, minute % 60);
        for (int i = 0; i <= 7; i++) {
            LocalDate d = day.plusDays(i);
            if ((days & bit(d.getDayOfWeek())) == 0) continue;
            long at = ZonedDateTime.of(d, time, zone).toInstant().toEpochMilli();
            if (at > after) return at;
        }
        return -1;
    }

    /** When a saved schedule is next due, counted from its last run or from when it was made or switched on. */
    public static long at(java.util.Map<String, Object> row, ZoneId zone) {
        return next((int) Json.num(row, "days", 0), (int) Json.num(row, "minute", 0), Json.num(row, "once", 0), Json.num(row, "since", 0), zone);
    }

    private static int bit(DayOfWeek d) { return 1 << (d.getValue() - 1); }

    /** What to do now with a run that was due at `at`. */
    public static Due due(long at, long now) {
        return at < 0 || now < at ? Due.WAIT : now - at <= LATE ? Due.RUN : Due.SKIP;
    }

    /** In plain words, for the list: "Every day at 8:00 am", "Weekdays at 6:30 pm", "Mon, Wed at 9:00 am". Once has its date from the app. */
    public static String when(int days, int minute) {
        int h = minute / 60, m = minute % 60;
        String time = (h % 12 == 0 ? 12 : h % 12) + ":" + (m < 10 ? "0" : "") + m + (h < 12 ? " am" : " pm");
        if (days == 0) return "Once at " + time;
        if (days == EVERY_DAY) return "Every day at " + time;
        if (days == WEEKDAYS) return "Weekdays at " + time;
        String[] names = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < 7; i++) if ((days & 1 << i) != 0) s.append(s.length() == 0 ? "" : ", ").append(names[i]);
        return s + " at " + time;
    }
}
