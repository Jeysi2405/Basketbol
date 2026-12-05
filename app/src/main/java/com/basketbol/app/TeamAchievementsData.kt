package com.basketbol.app

data class TeamAchievement(
    val championships: Int,
    val championshipYears: String,
    val conferenceTitles: Int,
    val nbaCupTitles: Int,
    val foundedYear: Int,
    val highlightBadge: String
)

private val TEAM_ACHIEVEMENTS: Map<String, TeamAchievement> = mapOf(
    "ATL" to TeamAchievement(1, "1958", 4, 0, 1946, "1958 NBA Champions"),
    "BOS" to TeamAchievement(18, "1957–69, 1974, 1976, 1981, 1984, 1986, 2008, 2024", 23, 0, 1946, "18x NBA Champions (Record)"),
    "BKN" to TeamAchievement(0, "None (2 ABA Titles)", 2, 0, 1967, "2x Eastern Conference Champs"),
    "CHA" to TeamAchievement(0, "None", 0, 0, 1988, "Buzz City, Est. 1988"),
    "CHI" to TeamAchievement(6, "1991–1993, 1996–1998", 6, 0, 1966, "2x Three-Peat Dynasty"),
    "CLE" to TeamAchievement(1, "2016", 5, 0, 1970, "2016 3–1 Finals Comeback"),
    "DAL" to TeamAchievement(1, "2011", 3, 0, 1980, "2011 NBA Champions"),
    "DEN" to TeamAchievement(1, "2023", 1, 0, 1967, "2023 NBA Champions"),
    "DET" to TeamAchievement(3, "1989, 1990, 2004", 7, 0, 1941, "Bad Boys & 2004 Champs"),
    "GSW" to TeamAchievement(7, "1947, 1956, 1975, 2015, 2017, 2018, 2022", 12, 0, 1946, "73–9 Single-Season Record"),
    "HOU" to TeamAchievement(2, "1994, 1995", 4, 0, 1967, "Back-to-Back 94–95 Champs"),
    "IND" to TeamAchievement(0, "None (3 ABA Titles)", 2, 0, 1967, "3x ABA Champions"),
    "LAC" to TeamAchievement(0, "None", 0, 0, 1970, "Lob City & Intuit Dome"),
    "LAL" to TeamAchievement(17, "1949–54, 1972, 1980, 1982, 1985, 1987–88, 2000–02, 2009–10, 2020", 32, 1, 1947, "17x Champs & 2023 NBA Cup"),
    "MEM" to TeamAchievement(0, "None", 0, 0, 1995, "Grit & Grind Era"),
    "MIA" to TeamAchievement(3, "2006, 2012, 2013", 7, 0, 1988, "3x NBA Champions"),
    "MIL" to TeamAchievement(2, "1971, 2021", 3, 1, 1968, "2021 Champs & 2024 NBA Cup"),
    "MIN" to TeamAchievement(0, "None", 0, 0, 1989, "Back-to-Back WCF Runs"),
    "NOP" to TeamAchievement(0, "None", 0, 0, 2002, "Crescent City Hoops"),
    "NYK" to TeamAchievement(3, "1970, 1973, 2026", 9, 1, 1946, "2026 Champs & 2025 NBA Cup"),
    "OKC" to TeamAchievement(2, "1979 (SEA), 2025", 5, 0, 1967, "2025 NBA Champions"),
    "ORL" to TeamAchievement(0, "None", 2, 0, 1989, "2x Eastern Conference Champs"),
    "PHI" to TeamAchievement(3, "1955, 1967, 1983", 9, 0, 1946, "3x NBA Champions"),
    "PHX" to TeamAchievement(0, "None", 3, 0, 1968, "3x Western Conference Champs"),
    "POR" to TeamAchievement(1, "1977", 3, 0, 1970, "1977 NBA Champions"),
    "SAC" to TeamAchievement(1, "1951 (ROC)", 1, 0, 1923, "Oldest Franchise, Est. 1923"),
    "SAS" to TeamAchievement(5, "1999, 2003, 2005, 2007, 2014", 7, 0, 1967, "5x NBA Champions Dynasty"),
    "TOR" to TeamAchievement(1, "2019", 1, 0, 1995, "2019 NBA Champions"),
    "UTA" to TeamAchievement(0, "None", 2, 0, 1974, "2x Western Conference Champs"),
    "WAS" to TeamAchievement(1, "1978", 4, 0, 1961, "1978 NBA Champions")
)

private fun normalizeTeamAbbr(abbr: String): String = when (abbr.uppercase()) {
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

fun getTeamAchievement(abbreviation: String): TeamAchievement {
    return TEAM_ACHIEVEMENTS[normalizeTeamAbbr(abbreviation)]
        ?: TeamAchievement(
            championships = 0,
            championshipYears = "None",
            conferenceTitles = 0,
            nbaCupTitles = 0,
            foundedYear = 1946,
            highlightBadge = "NBA Franchise"
        )
}
