package com.nikopick.zamoled.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** What one of the three apps reports about itself for the shared Cat Club, e.g. "12" and "cats caught". */
data class CatStat(val value: Int, val label: String)

/**
 * How Zamoled, Purrcast and Maps and Cats know about each other. Every call is safe when the other app is missing:
 * it just returns null, and the screen hides that line.
 */
/** The "Show hero cat" switch and the unlock rule: all three apps installed and the switch on. */
object HeroSwitch {
    fun on(context: Context): Boolean = context.getSharedPreferences("zamoled", Context.MODE_PRIVATE).getBoolean("hero_on", true)

    fun set(context: Context, value: Boolean) {
        context.getSharedPreferences("zamoled", Context.MODE_PRIVATE).edit().putBoolean("hero_on", value).apply()
        refresh(context)
    }

    fun active(context: Context): Boolean {
        val st = StreakStore.read(context)
        return on(context) && Trio.allInstalled(context) && com.nikopick.zamoled.gen.heroPhase(st.count, st.ready, st.charge) == com.nikopick.zamoled.gen.HeroPhase.HERO
    }

    /** Updates the Hero Club style from the switch, the installed apps and Purrcast's mood. */
    fun refresh(context: Context) {
        com.nikopick.zamoled.gen.HeroPack.unlocked = active(context)
        com.nikopick.zamoled.gen.HeroPack.lead = Trio.mood(context)?.takeIf { it in com.nikopick.zamoled.gen.HeroPack.ALL } ?: "smile"
    }
}

object Trio {
    const val PURRCAST = "app.skypix.weather"
    const val MAPS = "app.mapsandcats"

    private const val RELEASES = "https://api.github.com/repos/VK-VfX/nikezverapps/releases?per_page=30"
    private const val PURRCAST_UPDATE = "https://raw.githubusercontent.com/VK-VfX/nikezverapps/main/purrcast/dist/update.json"

    /** True when Purrcast and Maps and Cats are both installed next to Zamoled. */
    fun allInstalled(context: Context): Boolean = installedVersion(context, PURRCAST) != null && installedVersion(context, MAPS) != null

    fun installedVersion(context: Context, pkg: String): String? =
        runCatching { context.packageManager.getPackageInfo(pkg, 0).versionName }.getOrNull()

    /** Reads another app's public Cat Club numbers. Null when it is not installed or has no provider yet. */
    fun stat(context: Context, authority: String): CatStat? = runCatching {
        context.contentResolver.query(Uri.parse("content://$authority/stats"), null, null, null, null)?.use { c ->
            if (c.moveToFirst()) CatStat(c.getInt(c.getColumnIndexOrThrow("value")), c.getString(c.getColumnIndexOrThrow("label"))) else null
        }
    }.getOrNull()

    /** The hero-cat mood Purrcast chose for the current weather, or null when it is not installed (or is an older version). */
    fun mood(context: Context, authority: String = "app.skypix.weather.catclub"): String? = runCatching {
        context.contentResolver.query(Uri.parse("content://$authority/stats"), null, null, null, null)?.use { c ->
            val i = c.getColumnIndex("mood")
            if (i >= 0 && c.moveToFirst()) c.getString(i) else null
        }
    }.getOrNull()

    /** Purrcast's weather-cat state for the latest weather (e.g. "rainy"), or null when it is not installed or is older than 2.8.0. */
    fun react(context: Context, authority: String = "app.skypix.weather.catclub"): String? = runCatching {
        context.contentResolver.query(Uri.parse("content://$authority/stats"), null, null, null, null)?.use { c ->
            val i = c.getColumnIndex("react")
            if (i >= 0 && c.moveToFirst()) c.getString(i)?.takeIf { it in WeatherCat.TEXT } else null
        }
    }.getOrNull()

    /** Another app's day streak (count, best, last visit day), or null when it is not installed or is an older version without these numbers. */
    fun streakOf(context: Context, authority: String): Triple<Int, Int, Long>? = runCatching {
        context.contentResolver.query(Uri.parse("content://$authority/stats"), null, null, null, null)?.use { c ->
            val b = c.getColumnIndex("best")
            val l = c.getColumnIndex("last")
            if (b >= 0 && l >= 0 && c.moveToFirst()) Triple(c.getInt(c.getColumnIndexOrThrow("value")), c.getInt(b), c.getLong(l)) else null
        }
    }.getOrNull()

    /** Newest published version of each app, keyed "purrcast", "zamoled", "mapsandcats". Empty when offline. */
    suspend fun latestVersions(): Map<String, String> = withContext(Dispatchers.IO) {
        val out = HashMap<String, String>()
        runCatching {
            val all = JSONArray(get(RELEASES))
            for (i in 0 until all.length()) {
                val r = all.getJSONObject(i)
                if (r.optBoolean("draft") || r.optBoolean("prerelease")) continue
                val tag = r.optString("tag_name")
                for (app in listOf("zamoled", "mapsandcats")) {
                    if (tag.startsWith("$app-v") && app !in out) out[app] = tag.removePrefix("$app-v")
                }
            }
        }
        runCatching { out["purrcast"] = JSONObject(get(PURRCAST_UPDATE)).getString("versionName") }
        out
    }

    private fun get(url: String): String {
        val conn = URL(url).openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = 8000
            conn.readTimeout = 8000
            conn.setRequestProperty("Accept", "application/vnd.github+json")
            check(conn.responseCode == 200) { "HTTP ${conn.responseCode}" }
            return conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    fun isNewer(candidate: String, current: String): Boolean = Updates.isNewer(candidate, current)
}
