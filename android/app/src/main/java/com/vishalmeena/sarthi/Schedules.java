package com.vishalmeena.sarthi;

import android.app.AlarmManager;
import android.app.KeyguardManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.PowerManager;

import com.vishalmeena.sarthi.core.Json;
import com.vishalmeena.sarthi.core.Schedule;

import java.time.ZoneId;
import java.util.Map;

/**
 * Starts what the person scheduled. Android wakes Zoya near the time, and the run starts once the phone is unlocked
 * and Zoya is free. Until then a notification says that it is ready.
 */
final class Schedules {
    private static final String CHANNEL = "schedules";
    private static final int NOTE = 41, QUESTION = 42;
    /** While a run waits for the phone, look again this often, so that it is marked as missed in the end. */
    private static final long AGAIN = 10 * 60000L;

    private Schedules() {}

    /** Android calls this near the time the next schedule is due. */
    public static final class Wake extends BroadcastReceiver {
        @Override public void onReceive(Context c, Intent i) {
            PendingResult r = goAsync();
            App.WORK.execute(() -> {
                try { check(); } finally { r.finish(); }
            });
        }
    }

    /** Looks at every schedule: marks the runs that were missed, starts one that is due, and sets the next wake-up. */
    static synchronized void check() {
        App app = App.the;
        if (app == null) return;
        // next is for Android's alarms, soon for Zoya's own clock, which is exact while the phone is in use.
        long now = System.currentTimeMillis(), next = Long.MAX_VALUE, soon = Long.MAX_VALUE;
        ZoneId zone = ZoneId.systemDefault();
        boolean paused = app.flag("schedules_paused", false), started = false;
        String waiting = "";
        for (Map<String, Object> first : app.store.schedules()) {
            if (Json.num(first, "enabled", 0) != 1) continue;
            long id = Json.num(first, "id", 0);
            Map<String, Object> row = first;
            long at = Schedule.at(row, zone);
            for (int i = 0; i < 400 && row != null && Schedule.due(row, at, now) == Schedule.Due.SKIP; i++) {
                app.store.scheduleRan(id, at, "skipped");
                row = app.store.schedule(id);
                at = row == null ? -1 : Schedule.at(row, zone);
            }
            if (row == null || at < 0 || Json.num(row, "enabled", 0) != 1) continue;
            // A run every few minutes needs no alarm: it cannot start on a resting phone, and unlocking looks here again.
            boolean often = Schedule.every(row) > 0;
            if (Schedule.due(row, at, now) != Schedule.Due.RUN) { soon = Math.min(soon, at); if (!often) next = Math.min(next, at); continue; }
            String request = Json.str(row, "request");
            if (!paused && !started && ready(app) && app.runner.startScheduled(id, at, request, Json.num(row, "acts", 0) == 1)) started = true;
            else if (!often && waiting.isEmpty()) waiting = request;
            if (!often) next = Math.min(next, now + AGAIN);
            else if (!paused) soon = Math.min(soon, now + 60000L);
        }
        tell(app, paused || started ? "" : waiting);
        wake(app, next);
        App.MAIN.removeCallbacks(LOOK);
        if (soon != Long.MAX_VALUE) App.MAIN.postDelayed(LOOK, Math.max(500, Math.min(soon - now, 60 * 60000L)));
    }

    private static final Runnable LOOK = () -> App.WORK.execute(Schedules::check);

    /** The phone is on and unlocked, Zoya can use it, and nothing else is going on. */
    private static boolean ready(App app) {
        return Hands.on != null && app.getSystemService(PowerManager.class).isInteractive()
                && !app.getSystemService(KeyguardManager.class).isKeyguardLocked() && !Calls.busy() && !app.runner.busy();
    }

    /**
     * Two wake-ups for the same moment. The first comes within ten minutes of it, which is as close as Android allows
     * without the permission meant for clocks. The second also comes through while the phone is resting, when the
     * first would be held back, but Android may then bring it up to an hour late.
     */
    private static void wake(App app, long at) {
        AlarmManager alarms = app.getSystemService(AlarmManager.class);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        PendingIntent near = PendingIntent.getBroadcast(app, 1, new Intent(app, Wake.class), flags);
        PendingIntent resting = PendingIntent.getBroadcast(app, 3, new Intent(app, Wake.class).setAction("resting"), flags);
        if (at == Long.MAX_VALUE) { alarms.cancel(near); alarms.cancel(resting); return; }
        alarms.setWindow(AlarmManager.RTC_WAKEUP, at, 10 * 60000L, near);
        alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, resting);
    }

    /** A scheduled run asks the person something, or with empty text no longer does. */
    static void asks(String question) {
        App app = App.the;
        if (app != null) post(app, QUESTION, "Zoya asks", question);
    }

    /** Says that a run waits for the phone, or takes that back. */
    private static void tell(App app, String request) { post(app, NOTE, "Zoya is ready", request); }

    /** Empty text takes the notification back. Without the permission nothing is shown. */
    private static void post(App app, int id, String title, String request) {
        NotificationManager notes = app.getSystemService(NotificationManager.class);
        if (request.isEmpty()) { notes.cancel(id); return; }
        if (app.checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) return;
        notes.createNotificationChannel(new NotificationChannel(CHANNEL, "Scheduled tasks", NotificationManager.IMPORTANCE_DEFAULT));
        PendingIntent open = PendingIntent.getActivity(app, 2, new Intent(app, MainActivity.class), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        notes.notify(id, new Notification.Builder(app, CHANNEL).setSmallIcon(R.drawable.ic_notification).setContentTitle(title)
                .setContentText(request).setContentIntent(open).setAutoCancel(true).setOnlyAlertOnce(true).build());
    }
}
