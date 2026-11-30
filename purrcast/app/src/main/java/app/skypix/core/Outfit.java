package app.skypix.core;

import java.util.ArrayList;
import java.util.List;

/** "What should I wear?" Tropical first: light clothes, sunscreen, umbrella. Scarf only when it is really cool. */
public final class Outfit {
    private Outfit() {}

    public static final class Pick {
        /** The cat that models the look (a Glyph icon). */
        public Icon cat = Icon.SUN;
        public String title = "";
        public String detail = "";
        /** Short things to carry or wear, in order of importance. */
        public final List<String> items = new ArrayList<String>();
    }

    /** Looks at the rest of today (from {@code nowSec}) and the current feels-like. */
    public static Pick today(Weather w, Units u, long nowSec) {
        Pick p = new Pick();
        if (w == null || !w.valid()) {
            p.title = "No forecast yet";
            return p;
        }
        Weather.Now n = w.now(nowSec);
        int hi = w.hourIndex(nowSec);
        double feelsMax = n.feels, feelsMin = n.feels, pop = 0, rainMm = 0, uvMax = Double.isNaN(n.uv) ? 0 : n.uv, gust = Math.max(0, n.gust);
        boolean storm = Wmo.isStorm(n.code);
        int hours = 0;
        for (int i = hi; i < w.hTime.length && w.hTime[i] < nowSec + 10 * 3600L; i++) {
            hours++;
            if (!Double.isNaN(w.hFeels[i])) {
                feelsMax = Double.isNaN(feelsMax) ? w.hFeels[i] : Math.max(feelsMax, w.hFeels[i]);
                feelsMin = Double.isNaN(feelsMin) ? w.hFeels[i] : Math.min(feelsMin, w.hFeels[i]);
            }
            if (!Double.isNaN(w.hPop[i])) pop = Math.max(pop, w.hPop[i]);
            if (!Double.isNaN(w.hPrecip[i])) rainMm += w.hPrecip[i];
            if (!Double.isNaN(w.hUv[i]) && w.hDay[i]) uvMax = Math.max(uvMax, w.hUv[i]);
            if (Wmo.isStorm(w.hCode[i])) storm = true;
        }
        boolean wet = pop >= 50 || rainMm >= 1.0 || Wmo.isWet(n.code);
        boolean heavy = rainMm >= 8 || storm;
        boolean hot = feelsMax >= 36;
        boolean cool = feelsMin <= 20;
        boolean cold = feelsMin <= 14;

        // the base layer
        if (cold) {
            p.cat = Icon.SHIVER;
            p.title = "Wrap up warm";
            p.items.add("Warm jacket");
            p.items.add("Scarf");
        } else if (cool) {
            p.cat = Icon.SHIVER;
            p.title = "Cool out there";
            p.items.add("Light jacket");
            p.items.add("Scarf");
        } else if (hot) {
            p.cat = Icon.SWEAT;
            p.title = "Dress light, drink water";
            p.items.add("Thin cotton or linen");
            p.items.add("Water bottle");
        } else {
            p.cat = Icon.SUN;
            p.title = "T-shirt weather";
            p.items.add("Light, breathable top");
        }
        // sun
        if (uvMax >= 6) {
            p.items.add("Sunscreen and a cap");
            if (!wet && !cool) p.cat = Icon.SHADES;
        } else if (uvMax >= 3) {
            p.items.add("Sunscreen");
        }
        // rain
        if (heavy) {
            p.cat = Icon.UMBRELLA;
            p.title = storm ? "Storm risk: stay dry" : "Heavy rain: stay dry";
            p.items.add("Umbrella or raincoat");
            p.items.add("Dry bag for your phone");
        } else if (wet) {
            p.cat = Icon.UMBRELLA;
            p.title = "Bring the umbrella";
            p.items.add("Umbrella");
            if (!cool) p.items.add("Quick-dry shoes");
        }
        if (gust >= 45) p.items.add("Something wind-proof");
        if (w.aqi >= 101) {
            p.cat = Icon.MASK;
            p.items.add("Mask (hazy air)");
        }
        // one calm line
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < p.items.size() && i < 3; i++) {
            if (i > 0) sb.append(", ");
            sb.append(p.items.get(i).toLowerCase(java.util.Locale.US).equals(p.items.get(i)) ? p.items.get(i) : lowerFirst(p.items.get(i)));
        }
        p.detail = hours == 0 ? "" : capFirst(sb.toString());
        return p;
    }

    private static String lowerFirst(String s) {
        return s.length() < 2 || Character.isUpperCase(s.charAt(1)) ? s : Character.toLowerCase(s.charAt(0)) + s.substring(1);
    }

    private static String capFirst(String s) {
        return s.length() == 0 ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
