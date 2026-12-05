package app.skypix.tools;

import app.skypix.core.Icon;
import app.skypix.core.Reaction;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.json.JSONArray;
import org.json.JSONObject;

/** Runs every case in docs/reaction-vectors.json through Reaction.pick, and checks every icon has all four pictures. Usage (from purrcast/): ReactionTest ../docs/reaction-vectors.json */
public final class ReactionTest {
    private static int fail, checks;

    private static void check(String name, String what, Object got, Object want) {
        checks++;
        if (!String.valueOf(got).equals(String.valueOf(want))) {
            System.out.println("FAIL " + name + ": " + what + " got " + got + " want " + want);
            fail++;
        }
    }

    private static double num(JSONObject c, String k) { return c.isNull(k) ? Double.NaN : c.getDouble(k); }

    public static void main(String[] args) throws Exception {
        JSONArray cases = new JSONObject(new String(Files.readAllBytes(new File(args[0]).toPath()), StandardCharsets.UTF_8)).getJSONArray("cases");
        for (int i = 0; i < cases.length(); i++) {
            JSONObject c = cases.getJSONObject(i);
            Icon got = Reaction.pick(c.getInt("code"), c.getBoolean("day"), num(c, "feels"), num(c, "wind"), num(c, "gust"),
                    num(c, "precip"), c.getInt("aqi"), num(c, "uv"), c.getBoolean("rainedRecently"));
            check(c.getString("name"), "icon", got.name(), c.getString("icon"));
        }
        check("vectors", "case count", cases.length(), 41);

        // names and looks
        check("name", "sun, normal", Reaction.name(Icon.SUN, -1), "rx_fair_n");
        check("name", "storm, doomsday", Reaction.name(Icon.STORM, 6), "rx_storm_d");
        check("name", "perfect, season", Reaction.name(Icon.PERFECT, 5), "rx_perfect_s");
        check("name", "moon, christmas", Reaction.name(Icon.MOON, 7), "rx_night_x");
        check("name", "pin has none", Reaction.name(Icon.PIN, -1), null);
        check("look", "a normal hero look is normal", Reaction.look(3), "n");

        // every icon (but the pin) has a picture in every look, and nothing is left without one
        for (Icon ic : Icon.values()) {
            if (ic == Icon.PIN) continue;
            for (int look : new int[] {-1, 5, 6, 7}) {
                String n = Reaction.name(ic, look);
                check(ic.name(), "has a name for look " + look, n != null, true);
                if (n != null) check(ic.name(), "picture cat_" + n + ".png exists", new File("app/src/main/res/drawable-nodpi/cat_" + n + ".png").exists(), true);
            }
        }
        System.out.println(fail == 0 ? "OK reaction (" + checks + " checks)" : fail + " FAILED of " + checks);
        if (fail > 0) System.exit(1);
    }
}
