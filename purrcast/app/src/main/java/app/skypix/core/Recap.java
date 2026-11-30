package app.skypix.core;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** The week that just passed: highs, lows and rain per day, with a few plain-language highlights. */
public final class Recap {
    public int utcOffset;
    public long[] day = new long[0];
    public double[] max = new double[0], min = new double[0], rain = new double[0], uv = new double[0];
    public int[] code = new int[0];

    public static String url(double lat, double lon) {
        return String.format(java.util.Locale.US,
                "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f"
                        + "&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_sum,uv_index_max"
                        + "&past_days=7&forecast_days=1&timezone=auto&temperature_unit=celsius&precipitation_unit=mm", lat, lon);
    }

    /** Keeps only the days that have fully passed (everything before today). */
    public static Recap parse(String json) throws JSONException {
        JSONObject f = new JSONObject(json);
        Recap r = new Recap();
        r.utcOffset = f.optInt("utc_offset_seconds", 0);
        JSONObject d = f.optJSONObject("daily");
        if (d == null || d.optJSONArray("time") == null) return r;
        JSONArray t = d.getJSONArray("time");
        int n = t.length();
        // the last entry is today (forecast_days=1): leave it out
        int keep = Math.max(0, n - 1);
        r.day = new long[keep];
        for (int i = 0; i < keep; i++) r.day[i] = Fmt.parseLocal(t.getString(i), r.utcOffset);
        r.max = take(d, "temperature_2m_max", keep);
        r.min = take(d, "temperature_2m_min", keep);
        r.rain = take(d, "precipitation_sum", keep);
        r.uv = take(d, "uv_index_max", keep);
        r.code = new int[keep];
        JSONArray c = d.optJSONArray("weather_code");
        for (int i = 0; i < keep; i++) r.code[i] = c == null ? 0 : c.optInt(i, 0);
        return r;
    }

    private static double[] take(JSONObject o, String key, int n) {
        double[] out = new double[n];
        JSONArray a = o.optJSONArray(key);
        for (int i = 0; i < n; i++) out[i] = a == null ? Double.NaN : a.optDouble(i, Double.NaN);
        return out;
    }

    public boolean usable() {
        return day.length >= 3;
    }

    private static boolean ok(double v) {
        return !Double.isNaN(v);
    }

    public double avgMax() {
        double s = 0;
        int n = 0;
        for (double v : max) if (ok(v)) { s += v; n++; }
        return n == 0 ? Double.NaN : s / n;
    }

    public double totalRain() {
        double s = 0;
        for (double v : rain) if (ok(v)) s += v;
        return s;
    }

    public int rainyDays() {
        int n = 0;
        for (double v : rain) if (ok(v) && v >= 1.0) n++;
        return n;
    }

    public int indexOfMax(double[] a) {
        int best = -1;
        for (int i = 0; i < a.length; i++) if (ok(a[i]) && (best < 0 || a[i] > a[best])) best = i;
        return best;
    }

    public int hottest() { return indexOfMax(max); }

    public int wettest() {
        int i = indexOfMax(rain);
        return i >= 0 && rain[i] >= 1.0 ? i : -1;
    }

    public int sunniestUv() { return indexOfMax(uv); }

    public String dayName(int i) {
        return Fmt.DAYS[Fmt.dow(day[i], utcOffset)];
    }

    /** Short headline for the card: "A wet week" / "A hot, dry week" / "A steady week". */
    public String headline() {
        if (!usable()) return "Not enough days yet";
        int wet = rainyDays();
        double a = avgMax();
        boolean hot = ok(a) && a >= 33;
        if (wet >= 5) return "A wet week";
        if (wet <= 1 && hot) return "A hot, dry week";
        if (wet <= 1) return "A dry week";
        if (hot) return "A hot week with showers";
        return "A steady week";
    }

    public String summary(Units u) {
        if (!usable()) return "";
        StringBuilder sb = new StringBuilder();
        int h = hottest();
        if (h >= 0) sb.append("Hottest ").append(dayName(h)).append(" at ").append(u.t(max[h]));
        int w = wettest();
        if (w >= 0) sb.append(sb.length() > 0 ? ". " : "").append("Wettest ").append(dayName(w)).append(" with ").append(u.precip(rain[w]));
        sb.append(sb.length() > 0 ? ". " : "").append(rainyDays()).append(rainyDays() == 1 ? " rainy day" : " rainy days");
        return sb.toString();
    }
}
