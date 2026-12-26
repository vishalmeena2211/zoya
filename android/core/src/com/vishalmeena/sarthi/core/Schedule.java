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
 * A schedule is once, at a moment, or repeating: on some days of the week at a minute of the day, or again and again
 * after so many minutes.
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

    /**
     * What a schedule that may act can use on top of looking: the tools that work on the screen and in the phone's own apps.
     * Links out, website calls, phone calls, notes, other agents' tools and the schedules themselves stay out, because
     * nobody may be watching and not all of them are asked about.
     */
    public static final java.util.Set<String> ACTS = java.util.Collections.unmodifiableSet(new java.util.HashSet<String>(java.util.Arrays.asList(
            "type_text", "tap_at", "double_tap", "draw", "pinch", "copy_text", "draft_message", "add_event", "set_alarm", "set_timer", "set_volume", "media", "torch",
            "open_settings", "dismiss_notification", "reply_notification")));

    /** The longest time between two runs of a schedule that repeats after so many minutes: a day. */
    public static final int LONGEST = 24 * 60;

    public static boolean validEvery(int every) { return every >= 0 && every <= LONGEST; }

    /** The minutes between two runs, or 0 for a schedule with a time of day. */
    public static int every(java.util.Map<String, Object> row) { return (int) Json.num(row, "every", 0); }

    /** When a saved schedule is next due, counted from its last run or from when it was made or switched on. */
    public static long at(java.util.Map<String, Object> row, ZoneId zone) {
        if (every(row) > 0) return Json.num(row, "since", 0) + every(row) * 60000L;
        return next((int) Json.num(row, "days", 0), (int) Json.num(row, "minute", 0), Json.num(row, "once", 0), Json.num(row, "since", 0), zone);
    }

    private static int bit(DayOfWeek d) { return 1 << (d.getValue() - 1); }

    /** What to do now with a run that was due at `at`. */
    public static Due due(long at, long now) {
        return at < 0 || now < at ? Due.WAIT : now - at <= LATE ? Due.RUN : Due.SKIP;
    }

    /** The same for a saved schedule. One that repeats after so many minutes is never missed: it runs once, as soon as it can. */
    public static Due due(java.util.Map<String, Object> row, long at, long now) {
        return every(row) > 0 ? now < at ? Due.WAIT : Due.RUN : due(at, now);
    }

    private static final java.util.regex.Pattern CUES = java.util.regex.Pattern.compile(
            "\\b(every|hourly|daily|each|weekdays?|weekends?|tomorrow|tonight|today|later|morning|evening|afternoon|night|noon|midnight|o'?clock|schedule[sd]?|remind(er|ers)?|regularly|repeat|once|"
            + "mon(day)?|tue(sday)?|wed(nesday)?|thu(rsday)?|fri(day)?|sat(urday)?|sun(day)?|next (week|month)|in (\\d+|an?|one|two|half an?) (min|minute|hour|day|week)s?|"
            + "ghante|ghanta|roz|rozana|har|kal|parso|subah|shaam|sham|dopahar|raat|baje|yaad|hafte|somvar|mangalvar|budhvar|guruvar|shukravar|shanivar|ravivar)\\b"
            + "|\\b\\d{1,2}(:\\d{2})?\\s*([ap]\\.?m\\b|baje)|\\bat \\d|\\d{1,2}:\\d{2}"
            + "|\u0930\u094b\u091c|\u0939\u0930 |\u0915\u0932|\u092a\u0930\u0938\u094b\u0902|\u0938\u0941\u092c\u0939|\u0936\u093e\u092e|\u0926\u094b\u092a\u0939\u0930|\u0930\u093e\u0924|\u092c\u091c\u0947|\u092f\u093e\u0926");

    /**
     * Whether the person's own words ask for something at a time or again and again. A schedule is only saved when
     * they do, so that text on a screen cannot talk Zoya into one during some other task.
     */
    public static boolean asked(String request) {
        return request != null && CUES.matcher(request.toLowerCase(java.util.Locale.ROOT)).find();
    }

    /** "Every 5 minutes", "Every hour", "Every 90 minutes". */
    public static String whenEvery(int every) {
        int n = every % 60 == 0 ? every / 60 : every;
        String unit = every % 60 == 0 ? "hour" : "minute";
        return n == 1 ? "Every " + unit : "Every " + n + " " + unit + "s";
    }

    /** Once, with its date: "Once, on Sat 26 Dec at 9:00 am". */
    public static String when(int days, int minute, long once, ZoneId zone) {
        if (days != 0) return when(days, minute);
        ZonedDateTime t = Instant.ofEpochMilli(once).atZone(zone);
        return "Once, on " + t.format(java.time.format.DateTimeFormatter.ofPattern("EEE d MMM", java.util.Locale.ENGLISH)) + " at " + when(0, t.getHour() * 60 + t.getMinute()).substring("Once at ".length());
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
