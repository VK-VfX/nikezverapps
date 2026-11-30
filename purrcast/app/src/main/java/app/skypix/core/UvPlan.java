package app.skypix.core;

import java.util.ArrayList;
import java.util.List;

/** A day's UV as a "safe sun" timeline: when skin is fine, when to cover up, and how long until it burns. */
public final class UvPlan {
    private UvPlan() {}

    public static final int SAFE = 0, COVER = 1, HIGH = 2;

    public static final class Slot {
        public long at;
        public double uv;
        public int level;
    }

    public static final class Plan {
        public final List<Slot> slots = new ArrayList<Slot>();
        public double peakUv;
        public long peakAt;
        /** First and last daylight hour (epoch sec) where UV is 3 or more; 0 when the day never gets there. */
        public long coverFrom, coverUntil;
        /** Rough minutes to a first burn for fair skin at the peak (a guide, not medical advice). */
        public int burnMinutes;
        public boolean empty() { return slots.isEmpty(); }
    }

    public static int level(double uv) {
        if (Double.isNaN(uv) || uv < 3) return SAFE;
        if (uv < 8) return COVER;
        return HIGH;
    }

    /** Hours of the local day that holds {@code nowSec}, daylight only. */
    public static Plan today(Weather w, long nowSec) {
        Plan p = new Plan();
        if (w == null || w.hTime.length == 0 || w.dTime.length == 0) return p;
        int di = w.dayIndex(nowSec);
        long start = w.dTime[di];
        long end = di + 1 < w.dTime.length ? w.dTime[di + 1] : start + 86400;
        long sr = w.dSunrise.length > di ? w.dSunrise[di] : 0, ss = w.dSunset.length > di ? w.dSunset[di] : 0;
        for (int i = 0; i < w.hTime.length; i++) {
            long t = w.hTime[i];
            if (t < start || t >= end) continue;
            if (sr > 0 && ss > 0 && (t + 3600 < sr || t > ss)) continue;
            double uv = w.hUv[i];
            if (Double.isNaN(uv)) continue;
            Slot s = new Slot();
            s.at = t;
            s.uv = uv;
            s.level = level(uv);
            p.slots.add(s);
            if (uv > p.peakUv) {
                p.peakUv = uv;
                p.peakAt = t;
            }
            if (s.level != SAFE) {
                if (p.coverFrom == 0) p.coverFrom = t;
                p.coverUntil = t + 3600;
            }
        }
        // the API sometimes returns a daily maximum that is above any single hour
        if (di < w.dUv.length && !Double.isNaN(w.dUv[di]) && w.dUv[di] > p.peakUv && p.peakUv > 0) {
            p.peakUv = Math.max(p.peakUv, w.dUv[di]);
        }
        p.burnMinutes = p.peakUv >= 1 ? (int) Math.round(200.0 / (3.0 * p.peakUv) / 5.0) * 5 : 0;
        if (p.burnMinutes > 0 && p.burnMinutes < 5) p.burnMinutes = 5;
        return p;
    }

    public static String headline(Plan p, Units u, int utcOffset, long nowSec) {
        if (p.empty()) return "No UV data yet";
        if (p.coverFrom == 0) return "Easy on the skin all day";
        String a = u.time(p.coverFrom, utcOffset, false), b = u.time(p.coverUntil, utcOffset, false);
        if (nowSec >= p.coverUntil) return "Sun is easy again";
        if (nowSec >= p.coverFrom) return "Cover up until " + b;
        return "Cover up " + a + " to " + b;
    }

    /** Compact wording for 2-cell widgets: "Cover 9a to 5p". */
    public static String shortHeadline(Plan p, Units u, int utcOffset, long nowSec) {
        if (p.empty()) return "No UV data";
        if (p.coverFrom == 0) return "Easy all day";
        if (nowSec >= p.coverUntil) return "Sun is easy now";
        return "Cover " + tiny(u.time(p.coverFrom, utcOffset, false)) + "-" + tiny(u.time(p.coverUntil, utcOffset, false));
    }

    private static String tiny(String t) {
        return t.replace(" AM", "a").replace(" PM", "p");
    }

    public static String detail(Plan p) {
        if (p.empty() || p.peakUv < 1) return "";
        String label = Weather.uvLabel(p.peakUv);
        String burn = p.burnMinutes > 0 && p.peakUv >= 3 ? ". Fair skin can burn in about " + p.burnMinutes + " min at the peak" : "";
        return "Peak UV " + Math.round(p.peakUv) + " (" + label + ")" + burn;
    }
}
