package app.skypix.core;

/**
 * Moon phase from pure maths (no network, no location). Accurate to well within a day, which is plenty for a widget.
 * The synodic month is 29.530588853 days; the reference new moon is 2000-01-06 18:14 UTC.
 */
public final class Moon {
    private Moon() {}

    public static final double SYNODIC = 29.530588853;
    /** Unix seconds of the reference new moon (2000-01-06 18:14 UTC). */
    private static final long REF_NEW = 947182440L;

    public static final String[] NAMES = {
            "New moon", "Waxing crescent", "First quarter", "Waxing gibbous",
            "Full moon", "Waning gibbous", "Last quarter", "Waning crescent"};

    public static final class Phase {
        /** Days since the last new moon, 0 .. 29.53. */
        public double age;
        /** 0 = new, 0.5 = full, back to 1 = new. */
        public double fraction;
        /** Lit share of the disc, 0 .. 1. */
        public double illumination;
        /** 0..7 index into {@link #NAMES}. */
        public int index;
        public String name;
        public boolean waxing;
        /** Whole days until the next full and new moon (0 when it is today). */
        public int daysToFull, daysToNew;
    }

    public static Phase at(long epochSec) {
        Phase p = new Phase();
        double days = (epochSec - REF_NEW) / 86400.0;
        double age = days % SYNODIC;
        if (age < 0) age += SYNODIC;
        p.age = age;
        p.fraction = age / SYNODIC;
        p.illumination = (1 - Math.cos(2 * Math.PI * p.fraction)) / 2;
        p.waxing = p.fraction < 0.5;
        // eight equal slices centred on the named phases
        p.index = (int) Math.floor(p.fraction * 8 + 0.5) % 8;
        p.name = NAMES[p.index];
        double half = SYNODIC / 2;
        double toFull = half - age;
        if (toFull < 0) toFull += SYNODIC;
        double toNew = SYNODIC - age;
        p.daysToFull = (int) Math.round(toFull) % 30;
        p.daysToNew = (int) Math.round(toNew) % 30;
        return p;
    }

    /** "Full moon in 4 days", "Full moon tonight", "New moon in 2 days". The nearer of the two. */
    public static String next(Phase p) {
        boolean full = p.daysToFull <= p.daysToNew;
        int d = full ? p.daysToFull : p.daysToNew;
        String what = full ? "Full moon" : "New moon";
        if (d == 0) return what + (full ? " tonight" : " today");
        if (d == 1) return what + " tomorrow";
        return what + " in " + d + " days";
    }

    /** One line for stargazers: dark skies around the new moon, bright around the full. */
    public static String skyNote(Phase p) {
        if (p.illumination < 0.08) return "Dark sky, great for stars";
        if (p.illumination < 0.35) return "Faint moon, stars shine";
        if (p.illumination < 0.75) return "Moonlit evening";
        return "Bright moon, fewer stars";
    }

    /** Percent lit, rounded to the nearest whole number. */
    public static int percent(Phase p) {
        return (int) Math.round(p.illumination * 100);
    }
}
