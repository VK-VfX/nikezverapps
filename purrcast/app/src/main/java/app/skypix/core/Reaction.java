package app.skypix.core;

/**
 * Which reaction cat shows for the weather right now, and which picture draws it (docs/HERO-CAT-RULES.md, "Reaction cats").
 * Pure rules, no Android and no network, checked against docs/reaction-vectors.json (like the streak and festive vectors).
 *
 * Every icon has one picture per look: {@code cat_rx_<state>_<look>.png}, drawn by trio-art/reactions. The look follows the
 * festive window (n normal, s season and afterglow, d Doomsday Week, x Christmas Week), so the same cat wears the hood and mask,
 * or the Santa hat, without any other code knowing about the festive weeks.
 */
public final class Reaction {
    private Reaction() {}

    /** Comfortable for a cat: feels-like between these (inclusive), no rain and a light wind. Warm evenings and rainy days in Shah Alam count. */
    public static final double PERFECT_MIN = 22, PERFECT_MAX = 29;
    /** Light rain at or under this (mm in the hour) on a comfortable day is a cozy day indoors, not an umbrella day. */
    public static final double COZY_RAIN_MM = 2.5;

    /** The picture name part for an icon, or null when the icon has no reaction cat (the map pin). */
    public static String art(Icon ic) {
        if (ic == null) return null;
        switch (ic) {
            case SUN: case SUNRISE: return "fair";
            case MOON: return "night";
            case PARTLY_DAY: return "partly";
            case PARTLY_NIGHT: case SLEEPY: return "sleepy";
            case CLOUD: return "overcast";
            case FOG: return "foggy";
            case DRIZZLE: return "sad";
            case RAIN: case UMBRELLA: return "rainy";
            case STORM: return "storm";
            case SNOW: return "snowy";
            case WIND: return "windy";
            case ALERT: return "angry";
            case SWEAT: return "hot";
            case SHADES: return "sunny";
            case SHIVER: return "chilly";
            case MASK: return "haze";
            case SUNSET: return "sunset";
            case PERFECT: return "perfect";
            case SUN_PATCH: return "sunpatch";
            case COZY: return "cozy";
            case BREEZY: return "breezy";
            case RAINBOW: return "rainbow";
            case DISASTER: return "disaster";
            default: return null;
        }
    }

    /** The look letter for the festive hero look in force (Glyphs.festiveLook): 5 season, 6 Doomsday Week, 7 Christmas Week, anything else normal. */
    public static String look(int festiveLook) {
        if (festiveLook == Festive.LOOK_CLAUS) return "s";
        if (festiveLook == Festive.LOOK_DOOM) return "d";
        if (festiveLook == Festive.LOOK_SANTA) return "x";
        return "n";
    }

    /** The full bitmap name (without the cat_ prefix) for an icon and a festive look, or null. */
    public static String name(Icon ic, int festiveLook) {
        String a = art(ic);
        return a == null ? null : "rx_" + a + "_" + look(festiveLook);
    }

    private static double or0(double v) { return Double.isNaN(v) ? 0 : v; }

    /**
     * The reaction icon for the weather right now. {@code base} is {@link Wmo#icon}; the first rule that fits wins:
     * extreme weather, then severe base weather as it is, hazy air, heat, rain (cozy or not), wind, night, cold, sun after rain,
     * strong sun, perfect cat weather, a sunny patch, and finally the base icon.
     */
    public static Icon pick(int code, boolean day, double feels, double wind, double gust, double precip, int aqi, double uv, boolean rainedRecently) {
        Icon base = Wmo.icon(code, day);
        wind = or0(wind); gust = or0(gust); precip = or0(precip); uv = or0(uv);
        if (code == 99 || gust >= 90) return Icon.DISASTER;
        if (base == Icon.STORM || base == Icon.SNOW || base == Icon.FOG) return base;
        boolean wet = base == Icon.RAIN || base == Icon.DRIZZLE;
        boolean comfy = !Double.isNaN(feels) && feels >= PERFECT_MIN && feels <= PERFECT_MAX;
        if (wet) {
            if (comfy && precip <= COZY_RAIN_MM && wind < 35) return Icon.COZY;
            return base;
        }
        if (aqi >= 101) return Icon.MASK;
        if (day && !Double.isNaN(feels) && feels >= 36) return Icon.SWEAT;
        if (wind >= 35 || gust >= 55) return Icon.WIND;
        if (wind >= 20) return day ? Icon.BREEZY : base;
        if (!day) return base;
        if (!Double.isNaN(feels) && feels <= 20) return Icon.SHIVER;
        if (rainedRecently && code <= 2) return Icon.RAINBOW;
        if (uv >= 8 && code <= 1) return Icon.SHADES;
        if (comfy && code <= 3) return Icon.PERFECT;
        if (code <= 1 && !Double.isNaN(feels) && feels > PERFECT_MAX && feels < 36) return Icon.SUN_PATCH;
        return base;
    }

    /** The reaction icon for the current conditions of a forecast. */
    public static Icon now(Weather wx, Weather.Now n, long nowSec) {
        boolean recent = false;
        if (wx != null && wx.hCode != null && wx.hCode.length > 0) {
            int hi = wx.hourIndex(nowSec);
            for (int j = Math.max(0, hi - 2); j < hi && j < wx.hCode.length; j++) if (Wmo.isWet(wx.hCode[j])) recent = true;
        }
        double feels = Double.isNaN(n.feels) ? n.temp : n.feels;
        return pick(n.code, n.isDay, feels, n.wind, n.gust, n.precip, wx == null ? -1 : wx.aqi, n.uv, recent);
    }
}
