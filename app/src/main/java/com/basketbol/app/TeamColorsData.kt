package com.basketbol.app

import androidx.compose.ui.graphics.Color
import kotlin.math.sqrt

data class TeamColorPalette(
    val primary: Color,
    val secondary: Color
)

private val TEAM_COLORS: Map<String, TeamColorPalette> = mapOf(
    "ATL" to TeamColorPalette(Color(0xFFE03A3E), Color(0xFFC1D32F)),
    "BOS" to TeamColorPalette(Color(0xFF007A33), Color(0xFFBA9653)),
    "BKN" to TeamColorPalette(Color(0xFF333333), Color(0xFF8C929A)),
    "CHA" to TeamColorPalette(Color(0xFF00788C), Color(0xFF1D1160)),
    "CHI" to TeamColorPalette(Color(0xFFCE1141), Color(0xFF222222)),
    "CLE" to TeamColorPalette(Color(0xFF860038), Color(0xFFFDBB30)),
    "DAL" to TeamColorPalette(Color(0xFF00538C), Color(0xFFB8C4CA)),
    "DEN" to TeamColorPalette(Color(0xFF0E2240), Color(0xFFFEC524)),
    "DET" to TeamColorPalette(Color(0xFFC8102E), Color(0xFF1D42BA)),
    "GSW" to TeamColorPalette(Color(0xFF1D428A), Color(0xFFFFC72C)),
    "HOU" to TeamColorPalette(Color(0xFFCE1141), Color(0xFF9EA2A2)),
    "IND" to TeamColorPalette(Color(0xFF002D62), Color(0xFFFDBB30)),
    "LAC" to TeamColorPalette(Color(0xFFC8102E), Color(0xFF1D428A)),
    "LAL" to TeamColorPalette(Color(0xFF552583), Color(0xFFFDB927)),
    "MEM" to TeamColorPalette(Color(0xFF5D76A9), Color(0xFF12173F)),
    "MIA" to TeamColorPalette(Color(0xFF98002E), Color(0xFFF9A01B)),
    "MIL" to TeamColorPalette(Color(0xFF00471B), Color(0xFFEEE1C6)),
    "MIN" to TeamColorPalette(Color(0xFF0C2340), Color(0xFF78BE20)),
    "NOP" to TeamColorPalette(Color(0xFF0C2340), Color(0xFFB4975A)),
    "NYK" to TeamColorPalette(Color(0xFF006BB6), Color(0xFFF58426)),
    "OKC" to TeamColorPalette(Color(0xFF007AC1), Color(0xFFEF3B24)),
    "ORL" to TeamColorPalette(Color(0xFF0077C0), Color(0xFFC4CED4)),
    "PHI" to TeamColorPalette(Color(0xFF006BB6), Color(0xFFED174C)),
    "PHX" to TeamColorPalette(Color(0xFF1D1160), Color(0xFFE56020)),
    "POR" to TeamColorPalette(Color(0xFFE03A3E), Color(0xFF333333)),
    "SAC" to TeamColorPalette(Color(0xFF5A2D81), Color(0xFF63727A)),
    "SAS" to TeamColorPalette(Color(0xFF555B61), Color(0xFF00B2A9)),
    "TOR" to TeamColorPalette(Color(0xFFCE1141), Color(0xFF753BBD)),
    "UTA" to TeamColorPalette(Color(0xFF3E2680), Color(0xFF00471B)),
    "WAS" to TeamColorPalette(Color(0xFF002B5C), Color(0xFFE31837))
)

private val FALLBACK_AWAY_COLOR = Color(0xFF1D428A)
private val FALLBACK_HOME_COLOR = Color(0xFFE56020)

private fun normalizeColorAbbr(abbr: String): String = when (abbr.uppercase()) {
    "GS" -> "GSW"
    "NY" -> "NYK"
    "SA" -> "SAS"
    "NO" -> "NOP"
    "UTAH" -> "UTA"
    "WSH" -> "WAS"
    "PHO" -> "PHX"
    "BRK" -> "BKN"
    else -> abbr.uppercase()
}

fun getTeamColorPalette(abbreviation: String): TeamColorPalette {
    return TEAM_COLORS[normalizeColorAbbr(abbreviation)]
        ?: TeamColorPalette(FALLBACK_AWAY_COLOR, FALLBACK_HOME_COLOR)
}

internal fun colorDistance(a: Color, b: Color): Float {
    val dr = a.red - b.red
    val dg = a.green - b.green
    val db = a.blue - b.blue
    return sqrt(dr * dr + dg * dg + db * db)
}

/**
 * Returns (awayColor, homeColor) using each team's main color while guaranteeing
 * the two halves of the Win Probability bar are never the same or visually clashing.
 */
fun resolveMatchupColors(awayAbbr: String, homeAbbr: String): Pair<Color, Color> {
    val awayPalette = getTeamColorPalette(awayAbbr)
    val homePalette = getTeamColorPalette(homeAbbr)
    val minDistance = 0.34f

    val awayPrimary = awayPalette.primary
    val homePrimary = homePalette.primary

    if (colorDistance(awayPrimary, homePrimary) >= minDistance) {
        return awayPrimary to homePrimary
    }
    if (colorDistance(awayPrimary, homePalette.secondary) >= minDistance) {
        return awayPrimary to homePalette.secondary
    }
    if (colorDistance(awayPalette.secondary, homePrimary) >= minDistance) {
        return awayPalette.secondary to homePrimary
    }
    if (colorDistance(awayPalette.secondary, homePalette.secondary) >= minDistance) {
        return awayPalette.secondary to homePalette.secondary
    }
    val distinctFallback = if (colorDistance(awayPrimary, FALLBACK_HOME_COLOR) >= minDistance) {
        FALLBACK_HOME_COLOR
    } else {
        FALLBACK_AWAY_COLOR
    }
    return awayPrimary to distinctFallback
}
