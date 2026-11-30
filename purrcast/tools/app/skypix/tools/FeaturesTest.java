package app.skypix.tools;

import app.skypix.core.Commute;
import app.skypix.core.Moon;
import app.skypix.core.Outfit;
import app.skypix.core.Recap;
import app.skypix.core.Units;
import app.skypix.core.UvPlan;
import app.skypix.core.Weather;

/** JVM checks for the moon, UV plan, outfit, commute and recap logic. Run: scripts/preview.sh-style classpath, main class app.skypix.tools.FeaturesTest. */
public final class FeaturesTest {
    static int failed;

    static void check(boolean ok, String what) {
        if (!ok) {
            failed++;
            System.out.println("FAIL  " + what);
        } else {
            System.out.println("ok    " + what);
        }
    }

    /** A Kuala Lumpur-like day: UTC+8, hourly from midnight, UV peaking at 13:00, optional rain at a given hour. */
    static Weather day(long midnightLocal, int rainHour, double rainMm, double temp) {
        Weather w = new Weather();
        w.utcOffset = 8 * 3600;
        w.temp = temp;
        w.feels = temp + 3;
        w.curTime = midnightLocal + 8 * 3600;
        int n = 48;
        w.hTime = new long[n];
        w.hTemp = new double[n];
        w.hFeels = new double[n];
        w.hHum = new double[n];
        w.hPop = new double[n];
        w.hPrecip = new double[n];
        w.hWind = new double[n];
        w.hUv = new double[n];
        w.hVis = new double[n];
        w.hCode = new int[n];
        w.hDay = new boolean[n];
        for (int i = 0; i < n; i++) {
            int h = i % 24;
            w.hTime[i] = midnightLocal + i * 3600L;
            w.hTemp[i] = temp;
            w.hFeels[i] = temp + 3;
            w.hHum[i] = 80;
            boolean sun = h >= 7 && h <= 19;
            w.hDay[i] = sun;
            w.hUv[i] = sun ? Math.max(0, 11 * Math.sin(Math.PI * (h - 7) / 12.0)) : 0;
            boolean rain = i == rainHour;
            w.hPop[i] = rain ? 90 : 10;
            w.hPrecip[i] = rain ? rainMm : 0;
            w.hCode[i] = rain ? 63 : 1;
        }
        w.dTime = new long[]{midnightLocal, midnightLocal + 86400};
        w.dSunrise = new long[]{midnightLocal + 7 * 3600, midnightLocal + 31 * 3600};
        w.dSunset = new long[]{midnightLocal + 19 * 3600, midnightLocal + 43 * 3600};
        w.dMax = new double[]{temp + 3, temp + 3};
        w.dMin = new double[]{temp - 4, temp - 4};
        w.dUv = new double[]{11, 11};
        w.dPop = new double[]{90, 10};
        w.dPrecip = new double[]{rainMm, 0};
        w.dCode = new int[]{63, 1};
        return w;
    }

    public static void main(String[] args) throws Exception {
        // ---- moon: known phases (UTC) ----
        long fullNov2025 = 1762348740L;  // 2025-11-05 13:19
        long newNov2025 = 1763621220L;   // 2025-11-20 06:47
        Moon.Phase full = Moon.at(fullNov2025);
        Moon.Phase nw = Moon.at(newNov2025);
        check(full.illumination > 0.97, "full moon 2025-11-05 is ~100% lit (" + Moon.percent(full) + "%)");
        check(full.name.equals("Full moon"), "full moon is named (" + full.name + ")");
        check(nw.illumination < 0.03, "new moon 2025-11-20 is ~0% lit (" + Moon.percent(nw) + "%)");
        check(nw.name.equals("New moon"), "new moon is named (" + nw.name + ")");
        Moon.Phase q = Moon.at(fullNov2025 - 7 * 86400L);
        check(q.waxing && q.illumination > 0.35 && q.illumination < 0.65, "a week before full is a waxing half (" + q.name + ")");
        check(Moon.next(Moon.at(fullNov2025 - 3 * 86400L)).startsWith("Full moon in 3"), "countdown: " + Moon.next(Moon.at(fullNov2025 - 3 * 86400L)));

        // ---- UV plan ----
        long mid = 1764288000L - 8 * 3600L; // local midnight in UTC+8
        Weather w = day(mid, -1, 0, 31);
        long noon = mid + 12 * 3600;
        UvPlan.Plan plan = UvPlan.today(w, noon);
        check(!plan.empty(), "uv plan has slots (" + plan.slots.size() + ")");
        check(plan.peakAt == mid + 13 * 3600, "uv peaks at 13:00");
        check(plan.coverFrom > mid + 8 * 3600 && plan.coverFrom <= mid + 10 * 3600, "cover starts mid-morning");
        check(plan.burnMinutes > 0 && plan.burnMinutes <= 20, "burn time is short at UV 11 (" + plan.burnMinutes + " min)");
        Units u = new Units(false, false, true);
        System.out.println("      " + UvPlan.headline(plan, u, w.utcOffset, noon) + " | " + UvPlan.detail(plan));

        // ---- outfit ----
        Outfit.Pick dry = Outfit.today(w, u, mid + 8 * 3600);
        check(dry.items.contains("Sunscreen and a cap"), "hot sunny day: sunscreen and a cap (" + dry.items + ")");
        Weather wet = day(mid, 14, 4.0, 28);
        Outfit.Pick rainy = Outfit.today(wet, u, mid + 8 * 3600);
        check(rainy.items.contains("Umbrella"), "rain later: umbrella (" + rainy.items + ")");
        Weather cool = day(mid, -1, 0, 16);
        check(Outfit.today(cool, u, mid + 8 * 3600).items.contains("Scarf"), "cool highland day: scarf");

        // ---- commute ----
        long leave = mid + 17 * 3600 + 15 * 60; // 17:15, rain at 17:00-18:00 hour (hourly data only)
        Weather rainEve = day(mid, 17, 5.0, 30);
        Commute.Advice a = Commute.check(rainEve, u, leave, 30);
        check(a.worthAlert(), "evening rain on the trip triggers an alert: " + a.title);
        Commute.Advice none = Commute.check(w, u, leave, 30);
        check(!none.worthAlert(), "dry evening: no alert");
        Weather later = day(mid, 18, 5.0, 30);
        Commute.Advice lead = Commute.check(later, u, mid + 17 * 3600 + 45 * 60, 30);
        check(lead.state == Commute.RAIN_ON_TRIP && lead.title.startsWith("Rain at 18:00"), "rain starting mid-trip says when: " + lead.title);
        check(lead.leaveBy > 0 && lead.leaveBy < mid + 17 * 3600 + 45 * 60, "and gives an earlier leave time");
        System.out.println("      " + lead.title + " | " + lead.text);

        // ---- recap parser ----
        String json = "{\"utc_offset_seconds\":28800,\"daily\":{\"time\":[\"2025-11-23\",\"2025-11-24\",\"2025-11-25\",\"2025-11-26\",\"2025-11-27\",\"2025-11-28\",\"2025-11-29\",\"2025-11-30\"],"
                + "\"weather_code\":[63,1,1,63,63,3,80,1],\"temperature_2m_max\":[31,34,33,30,29,32,33,34],\"temperature_2m_min\":[24,24,25,24,24,24,25,25],"
                + "\"precipitation_sum\":[12,0,0,8,20,1,5,0],\"uv_index_max\":[9,11,10,7,6,8,9,10]}}";
        Recap r = Recap.parse(json);
        check(r.usable() && r.day.length == 7, "recap keeps the seven days before today");
        check(r.wettest() == 4 && r.dayName(4).length() == 3, "wettest day is index 4 (" + r.dayName(4) + ")");
        check(r.rainyDays() == 5, "five days with 1 mm or more (" + r.rainyDays() + ")");
        System.out.println("      " + r.headline() + " | " + r.summary(u));
        Recap empty = Recap.parse("{\"daily\":{}}");
        check(!empty.usable(), "empty recap is unusable, no crash");

        System.out.println(failed == 0 ? "ALL OK" : failed + " FAILED");
        if (failed > 0) System.exit(1);
    }
}
