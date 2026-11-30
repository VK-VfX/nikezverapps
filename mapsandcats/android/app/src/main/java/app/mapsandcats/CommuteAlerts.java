package app.mapsandcats;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * "Rain at 5:30, leave early" while the app is closed. The page hands over Home, Work, the two leave times and the trip length
 * (window.AndroidCommute.configure). About 45 minutes before each leave time an alarm wakes this class, it reads the same free
 * Open-Meteo forecast for both ends of the trip, and posts one notification when rain meets the trip.
 * The rules match commute.js (and Purrcast): wet = 60% chance, 0.3 mm or a rain weather code.
 */
public final class CommuteAlerts {
    private CommuteAlerts() {}

    static final String PREFS = "commute", CHANNEL = "commute", ACTION = "app.mapsandcats.COMMUTE";
    static final int LEAD_MIN = 45, BUFFER_MIN = 10;

    // ---- configuration ----

    static void configure(Context c, String json) {
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("cfg", json == null ? "" : json).apply();
        schedule(c);
    }

    private static JSONObject config(Context c) {
        try {
            String j = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("cfg", "");
            if (j.isEmpty()) return null;
            JSONObject o = new JSONObject(j);
            return o.optBoolean("on") && o.optJSONObject("home") != null && o.optJSONObject("work") != null ? o : null;
        } catch (Exception e) {
            return null;
        }
    }

    // ---- scheduling ----

    private static PendingIntent alarm(Context c) {
        return PendingIntent.getBroadcast(c, 41, new Intent(c, Receiver.class).setAction(ACTION), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    /** The next leave time (ms) for a minute of the day, skipping Saturday and Sunday when asked. 0 when none in the next 9 days. */
    static long nextLeave(int minuteOfDay, long nowMs, boolean weekdaysOnly) {
        for (int d = 0; d < 9; d++) {
            Calendar t = Calendar.getInstance();
            t.setTimeInMillis(nowMs);
            t.add(Calendar.DAY_OF_YEAR, d);
            t.set(Calendar.HOUR_OF_DAY, minuteOfDay / 60);
            t.set(Calendar.MINUTE, minuteOfDay % 60);
            t.set(Calendar.SECOND, 0);
            t.set(Calendar.MILLISECOND, 0);
            int dow = t.get(Calendar.DAY_OF_WEEK);
            if (weekdaysOnly && (dow == Calendar.SATURDAY || dow == Calendar.SUNDAY)) continue;
            if (t.getTimeInMillis() > nowMs) return t.getTimeInMillis();
        }
        return 0;
    }

    static void schedule(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        JSONObject cfg = config(c);
        if (cfg == null) {
            am.cancel(alarm(c));
            return;
        }
        long now = System.currentTimeMillis(), best = Long.MAX_VALUE;
        boolean weekdays = cfg.optBoolean("weekdays", true);
        for (String key : new String[]{"out", "back"}) {
            int min = cfg.optInt(key, -1);
            if (min < 0) continue;
            long leave = nextLeave(min, now + LEAD_MIN * 60000L + 20000L, weekdays); // the alert for a leave time that is already too close is skipped
            if (leave > 0) best = Math.min(best, leave - LEAD_MIN * 60000L);
        }
        if (best == Long.MAX_VALUE) am.cancel(alarm(c));
        else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, Math.max(best, now + 5000L), alarm(c));
    }

    public static final class Receiver extends BroadcastReceiver {
        @Override public void onReceive(final Context ctx, Intent intent) {
            final Context app = ctx.getApplicationContext();
            if (ACTION.equals(intent.getAction())) {
                final PendingResult pr = goAsync();
                new Thread(() -> {
                    try {
                        check(app);
                    } catch (Throwable ignored) {
                    } finally {
                        try { schedule(app); } catch (Throwable ignored) {}
                        pr.finish();
                    }
                }, "commute-check").start();
            } else {
                schedule(app); // boot completed or similar: put the alarm back
            }
        }
    }

    // ---- the check ----

    static void check(Context c) throws Exception {
        JSONObject cfg = config(c);
        if (cfg == null) return;
        long now = System.currentTimeMillis();
        int trip = Math.max(10, cfg.optInt("trip", 40));
        boolean weekdays = cfg.optBoolean("weekdays", true);
        SharedPreferences sp = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date(now));
        String[] keys = {"out", "back"};
        for (int slot = 0; slot < 2; slot++) {
            int min = cfg.optInt(keys[slot], -1);
            if (min < 0) continue;
            Calendar leave = Calendar.getInstance();
            leave.setTimeInMillis(now);
            leave.set(Calendar.HOUR_OF_DAY, min / 60);
            leave.set(Calendar.MINUTE, min % 60);
            leave.set(Calendar.SECOND, 0);
            leave.set(Calendar.MILLISECOND, 0);
            int dow = leave.get(Calendar.DAY_OF_WEEK);
            if (weekdays && (dow == Calendar.SATURDAY || dow == Calendar.SUNDAY)) continue;
            long until = leave.getTimeInMillis() - now;
            if (until < -5 * 60000L || until > (LEAD_MIN + 15) * 60000L) continue;
            if (today.equals(sp.getString("seen_" + slot, ""))) continue;
            JSONObject a = cfg.getJSONObject(slot == 0 ? "home" : "work"), b = cfg.getJSONObject(slot == 0 ? "work" : "home");
            double[][] fc = fetchBoth(a, b);
            String[] adv = advice(fc, leave.getTimeInMillis(), trip);
            if (adv == null) continue;
            sp.edit().putString("seen_" + slot, today).apply();
            notify(c, slot, adv[0], adv[1] + " " + (slot == 0 ? "Heading to work" : "Heading home") + " at " + fmt(leave.getTimeInMillis()) + ".");
        }
    }

    /** Hourly rows per forecast: {epochSec, pop, mm, code}. */
    private static double[][] fetchBoth(JSONObject a, JSONObject b) throws Exception {
        final double[][][] out = new double[2][][];
        final JSONObject[] pts = {a, b};
        Thread[] ts = new Thread[2];
        for (int i = 0; i < 2; i++) {
            final int k = i;
            ts[i] = new Thread(() -> { try { out[k] = fetch(pts[k].optDouble("lat"), pts[k].optDouble("lon")); } catch (Throwable ignored) {} });
            ts[i].start();
        }
        for (Thread t : ts) t.join(12000);
        List<double[]> all = new ArrayList<>();
        for (double[][] f : out) if (f != null) for (double[] r : f) all.add(r);
        return all.toArray(new double[0][]);
    }

    private static double[][] fetch(double lat, double lon) throws Exception {
        URL u = new URL(String.format(Locale.US, "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f&hourly=precipitation_probability,precipitation,weather_code&timeformat=unixtime&forecast_days=2", lat, lon));
        HttpURLConnection h = (HttpURLConnection) u.openConnection();
        h.setConnectTimeout(5000);
        h.setReadTimeout(6000);
        try (BufferedReader r = new BufferedReader(new InputStreamReader(h.getInputStream(), "UTF-8"))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = r.readLine()) != null) sb.append(line);
            JSONObject hr = new JSONObject(sb.toString()).getJSONObject("hourly");
            JSONArray t = hr.getJSONArray("time"), p = hr.optJSONArray("precipitation_probability"), m = hr.optJSONArray("precipitation"), w = hr.optJSONArray("weather_code");
            double[][] rows = new double[t.length()][];
            for (int i = 0; i < rows.length; i++) rows[i] = new double[]{t.getLong(i), p == null ? 0 : p.optDouble(i, 0), m == null ? 0 : m.optDouble(i, 0), w == null ? 0 : w.optDouble(i, 0)};
            return rows;
        } finally {
            h.disconnect();
        }
    }

    private static boolean wet(double[] r) {
        int code = (int) r[3];
        return r[1] >= 60 || r[2] >= 0.3 || (code >= 51 && code <= 67) || (code >= 80 && code <= 99);
    }

    /** {title, text} or null when the trip stays dry. Mirrors Commute.advice in commute.js. */
    static String[] advice(double[][] rows, long leaveMs, int tripMin) {
        long from = leaveMs - BUFFER_MIN * 60000L, to = leaveMs + tripMin * 60000L, s = 0, e = 0;
        for (double[] r : rows) {
            long hs = (long) r[0] * 1000L, he = hs + 3600000L;
            if (he <= from || hs >= to || !wet(r)) continue;
            long a = Math.max(hs, from), b = Math.min(he, to);
            if (s == 0 || a < s) s = a;
            if (b > e) e = b;
        }
        if (s == 0) return null;
        String start = fmt(s), end = fmt(e);
        if (s <= from + 60000L) {
            if (e < to - 5 * 60000L) return new String[]{"Wet start, clears by " + end, "Rain around " + fmt(leaveMs) + ". It eases by " + end + ", so a short wait or an umbrella both work."};
            return new String[]{"Rain when you leave", "Rain from " + start + " through your trip. Umbrella, and give yourself extra time."};
        }
        long leaveBy = Math.max(from, s - tripMin * 60000L - 5 * 60000L);
        boolean canBeat = leaveBy >= leaveMs - 45 * 60000L && leaveBy < leaveMs;
        return new String[]{"Rain at " + start + ", leave early", "Rain from " + start + (canBeat ? ". Set off by " + fmt(leaveBy) + " to beat it, or carry an umbrella." : ". Take an umbrella.")};
    }

    private static String fmt(long ms) {
        return DateFormat.getTimeInstance(DateFormat.SHORT).format(new Date(ms));
    }

    private static void notify(Context c, int slot, String title, String text) {
        if (Build.VERSION.SDK_INT >= 33 && c.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return;
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(new NotificationChannel(CHANNEL, "Commute rain check", NotificationManager.IMPORTANCE_HIGH));
            b = new Notification.Builder(c, CHANNEL);
        } else {
            b = new Notification.Builder(c).setPriority(Notification.PRIORITY_HIGH);
        }
        PendingIntent open = PendingIntent.getActivity(c, 42, new Intent(c, MainActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        b.setSmallIcon(R.drawable.ic_stat_cat).setContentTitle(title).setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(text)).setAutoCancel(true).setCategory(Notification.CATEGORY_RECOMMENDATION).setContentIntent(open);
        try {
            nm.notify(4200 + slot, b.build());
        } catch (SecurityException ignored) {
        }
    }
}
