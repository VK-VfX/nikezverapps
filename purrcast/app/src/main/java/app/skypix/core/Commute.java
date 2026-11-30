package app.skypix.core;

/**
 * Commute rain check: "Rain at 5:30, leave early". Given when you leave and how long the trip takes,
 * it reads the 15-minute rain series (hourly chances when that is missing) and says what to do.
 */
public final class Commute {
    private Commute() {}

    public static final int DRY = 0, RAIN_ON_TRIP = 1, RAIN_AT_START = 2, RAINING_NOW_CLEARS = 3;

    /** mm per 15 min that counts as rain on the road. */
    private static final double WET = 0.1;
    /** Minutes of cushion for getting out of the door. */
    private static final int BUFFER_MIN = 10;

    public static final class Advice {
        public int state = DRY;
        public long rainStart, rainEnd;
        /** Latest time to leave to arrive before the rain starts (RAIN_ON_TRIP only), else 0. */
        public long leaveBy;
        public double peakMmPerHour;
        public String title = "", text = "";
        public boolean worthAlert() { return state != DRY; }
    }

    /**
     * @param leaveAt  epoch seconds you set off
     * @param tripMin  minutes the trip takes (the window checked runs from a little before leaving until you arrive)
     */
    public static Advice check(Weather w, Units u, long leaveAt, int tripMin) {
        Advice a = new Advice();
        if (w == null || !w.valid()) return a;
        long from = leaveAt - BUFFER_MIN * 60L, to = leaveAt + Math.max(10, tripMin) * 60L;
        long[] span = wetSpan(w, from, to);
        if (span == null) return a;
        a.rainStart = span[0];
        a.rainEnd = span[1];
        a.peakMmPerHour = peak(w, span[0], span[1]);
        String start = u.time(a.rainStart, w.utcOffset, true), end = u.time(a.rainEnd, w.utcOffset, true);
        String how = Nowcast.intensity(a.peakMmPerHour).toLowerCase(java.util.Locale.US);
        if (a.rainStart <= from + 60) {
            // already wet when you would set off
            if (a.rainEnd < to - 5 * 60L) {
                a.state = RAINING_NOW_CLEARS;
                a.title = "Wet start, clears by " + end;
                a.text = capitalise(how) + " around " + u.time(leaveAt, w.utcOffset, true) + ". It eases by " + end + ", so a short wait or an umbrella both work.";
            } else {
                a.state = RAIN_AT_START;
                a.title = "Rain when you leave";
                a.text = capitalise(how) + " from " + start + " through your trip. Umbrella, and give yourself extra time.";
            }
        } else {
            a.state = RAIN_ON_TRIP;
            a.leaveBy = Math.max(from, a.rainStart - Math.max(10, tripMin) * 60L - 5 * 60L);
            boolean canBeat = a.leaveBy >= leaveAt - 45 * 60L && a.leaveBy < leaveAt;
            a.title = "Rain at " + start + ", leave early";
            a.text = capitalise(how) + " from " + start + (canBeat ? ". Set off by " + u.time(a.leaveBy, w.utcOffset, true) + " to beat it, or carry an umbrella." : ". Take an umbrella.");
        }
        return a;
    }

    /** First and last wet moment inside [from, to], or null when it stays dry. */
    private static long[] wetSpan(Weather w, long from, long to) {
        // 15-minute data first: each value covers the quarter hour ending at its time
        if (w.mTime.length >= 3 && w.mTime[0] - 900 <= from + 900 && w.mTime[w.mTime.length - 1] >= to - 900) {
            long s = 0, e = 0;
            for (int i = 0; i < w.mTime.length; i++) {
                long qs = w.mTime[i] - 900, qe = w.mTime[i];
                if (qe <= from || qs >= to) continue;
                if (w.mPrecip[i] >= WET) {
                    if (s == 0) s = Math.max(qs, from);
                    e = Math.min(qe, to);
                }
            }
            return s == 0 ? null : new long[]{s, e};
        }
        long s = 0, e = 0;
        for (int i = 0; i < w.hTime.length; i++) {
            long hs = w.hTime[i], he = hs + 3600;
            if (he <= from || hs >= to) continue;
            boolean wet = (!Double.isNaN(w.hPop[i]) && w.hPop[i] >= 60) || (!Double.isNaN(w.hPrecip[i]) && w.hPrecip[i] >= 0.3);
            if (wet) {
                if (s == 0) s = Math.max(hs, from);
                e = Math.min(he, to);
            }
        }
        return s == 0 ? null : new long[]{s, e};
    }

    private static double peak(Weather w, long from, long to) {
        double best = 0;
        for (int i = 0; i < w.mTime.length; i++) {
            if (w.mTime[i] > from && w.mTime[i] - 900 < to && !Double.isNaN(w.mPrecip[i])) best = Math.max(best, w.mPrecip[i] * 4);
        }
        if (best > 0) return best;
        for (int i = 0; i < w.hTime.length; i++) {
            if (w.hTime[i] + 3600 > from && w.hTime[i] < to && !Double.isNaN(w.hPrecip[i])) best = Math.max(best, w.hPrecip[i]);
        }
        return best;
    }

    private static String capitalise(String s) {
        return s.length() == 0 ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    /** Epoch seconds of the next occurrence of {@code minuteOfDay} (phone clock), at least {@code afterSec} from now. */
    public static long nextLeave(int minuteOfDay, long nowMs, java.util.TimeZone tz) {
        java.util.Calendar c = java.util.Calendar.getInstance(tz);
        c.setTimeInMillis(nowMs);
        c.set(java.util.Calendar.HOUR_OF_DAY, minuteOfDay / 60);
        c.set(java.util.Calendar.MINUTE, minuteOfDay % 60);
        c.set(java.util.Calendar.SECOND, 0);
        c.set(java.util.Calendar.MILLISECOND, 0);
        if (c.getTimeInMillis() <= nowMs) c.add(java.util.Calendar.DAY_OF_YEAR, 1);
        return c.getTimeInMillis() / 1000L;
    }
}
