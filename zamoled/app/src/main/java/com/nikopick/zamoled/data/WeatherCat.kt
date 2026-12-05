package com.nikopick.zamoled.data

import java.time.LocalDate

/**
 * Purrcast's weather cats (reaction set) as shown on the Cat Club card. Purrcast says which state the weather is in; the festive
 * look comes from the date alone, the same windows as Purrcast: 4 to 13 Dec season, 14 to 20 Dec Doomsday Week (hood and mask),
 * 21 to 27 Dec Christmas Week (Santa hat), 28 Dec to 3 Jan afterglow (the season look).
 */
object WeatherCat {
    val TEXT = mapOf(
        "perfect" to "Purr-fect weather", "sunpatch" to "A sunny spot to lie in", "cozy" to "Cosy rain, stay in", "night" to "A quiet night",
        "fair" to "Fair weather", "partly" to "Sun and cloud", "sunny" to "Bright, shades on", "sunset" to "Golden hour",
        "rainbow" to "A rainbow after rain", "overcast" to "Grey and cloudy", "foggy" to "Foggy out", "breezy" to "A breezy day",
        "chilly" to "Chilly, wrap up", "angry" to "Weather alert", "sad" to "Drizzle", "rainy" to "Rain, no walkies",
        "storm" to "Stormy", "hot" to "Hot, drink water", "haze" to "Hazy air, mask up", "snowy" to "Snowing",
        "windy" to "Very windy", "disaster" to "Severe weather", "sleepy" to "Sleepy skies",
    )

    /** n normal, s season, d Doomsday Week, x Christmas Week. */
    fun look(day: LocalDate): String {
        val y = day.year
        return when {
            y == 2026 && day.monthValue == 12 && day.dayOfMonth in 4..13 -> "s"
            y == 2026 && day.monthValue == 12 && day.dayOfMonth in 14..20 -> "d"
            y == 2026 && day.monthValue == 12 && day.dayOfMonth in 21..27 -> "x"
            y == 2026 && day.monthValue == 12 && day.dayOfMonth in 28..31 -> "s"
            y == 2027 && day.monthValue == 1 && day.dayOfMonth in 1..3 -> "s"
            else -> "n"
        }
    }

    fun file(state: String, day: LocalDate = LocalDate.now()) = "reactions/rx_${state}_${look(day)}.png"
}
