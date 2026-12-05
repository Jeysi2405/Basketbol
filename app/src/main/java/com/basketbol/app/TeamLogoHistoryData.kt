package com.basketbol.app

data class TeamLogoEra(
    val years: String,
    val label: String,
    val logoUrl: String
)

private const val BBR_LOGO_BASE = "https://cdn.ssref.net/req/202501011/tlogo/bbr/"

private fun bbrLogo(codeYear: String): String = "$BBR_LOGO_BASE$codeYear.png"

private val TEAM_LOGO_HISTORY: Map<String, List<TeamLogoEra>> = mapOf(
    "ATL" to listOf(
        TeamLogoEra("1970–1995", "Atlanta Hawks Classic", bbrLogo("ATL-1970")),
        TeamLogoEra("1995–2007", "Soaring Hawk Era", bbrLogo("ATL-1996")),
        TeamLogoEra("2007–2015", "Navy & Red Hawk", bbrLogo("ATL-2007"))
    ),
    "BOS" to listOf(
        TeamLogoEra("1968–1995", "Lucky the Leprechaun Classic", bbrLogo("BOS-1975")),
        TeamLogoEra("1996–2014", "Modern Shamrock Crest", bbrLogo("BOS-1996"))
    ),
    "BKN" to listOf(
        TeamLogoEra("1997–2012", "New Jersey Nets Shield", bbrLogo("NJN-1998")),
        TeamLogoEra("2012–2024", "Brooklyn Black & White", bbrLogo("BRK-2013"))
    ),
    "CHA" to listOf(
        TeamLogoEra("1988–2002", "Original Charlotte Hornets", bbrLogo("CHH-1995")),
        TeamLogoEra("2004–2014", "Charlotte Bobcats", bbrLogo("CHA-2005")),
        TeamLogoEra("2014–2024", "Hornets Return", bbrLogo("CHA-2015"))
    ),
    "CHI" to listOf(
        TeamLogoEra("1966–2024", "Iconic Chicago Bull", bbrLogo("CHI-1970"))
    ),
    "CLE" to listOf(
        TeamLogoEra("1994–2003", "Orange & Black Cavaliers", bbrLogo("CLE-1995")),
        TeamLogoEra("2003–2017", "Wine & Gold Sword", bbrLogo("CLE-2004"))
    ),
    "DAL" to listOf(
        TeamLogoEra("1980–2001", "Cowboy Hat Basketball", bbrLogo("DAL-1985")),
        TeamLogoEra("2001–2024", "Mavericks Horse Crest", bbrLogo("DAL-2002"))
    ),
    "DEN" to listOf(
        TeamLogoEra("1982–1993", "Rainbow Skyline", bbrLogo("DEN-1985")),
        TeamLogoEra("1993–2018", "Mountain Gold & Navy", bbrLogo("DEN-1995"))
    ),
    "DET" to listOf(
        TeamLogoEra("1979–1996", "Bad Boys Era", bbrLogo("DET-1980")),
        TeamLogoEra("1996–2001", "Teal Flaming Horse", bbrLogo("DET-2000"))
    ),
    "GSW" to listOf(
        TeamLogoEra("1997–2010", "Thunderbolt Warrior", bbrLogo("GSW-1998")),
        TeamLogoEra("2010–2019", "Bay Bridge Classic", bbrLogo("GSW-2011"))
    ),
    "HOU" to listOf(
        TeamLogoEra("1972–1995", "Ketchup & Mustard", bbrLogo("HOU-1975")),
        TeamLogoEra("1995–2003", "Pinstripe Rocket", bbrLogo("HOU-1996"))
    ),
    "IND" to listOf(
        TeamLogoEra("1976–1990", "Classic Pacers Hand", bbrLogo("IND-1980")),
        TeamLogoEra("1990–2005", "Reggie Era Pacer", bbrLogo("IND-1990"))
    ),
    "LAC" to listOf(
        TeamLogoEra("1984–2015", "Classic Clippers Script", bbrLogo("LAC-1985")),
        TeamLogoEra("2015–2024", "LAC Monogram", bbrLogo("LAC-2016"))
    ),
    "LAL" to listOf(
        TeamLogoEra("1948–1960", "Minneapolis Lakers", bbrLogo("MNL-1955")),
        TeamLogoEra("1976–2001", "Showtime Era Lakers", bbrLogo("LAL-1999"))
    ),
    "MEM" to listOf(
        TeamLogoEra("1995–2001", "Vancouver Grizzlies", bbrLogo("VAN-1996")),
        TeamLogoEra("2004–2018", "Grit & Grind Grizzly", bbrLogo("MEM-2005"))
    ),
    "MIA" to listOf(
        TeamLogoEra("1988–1999", "Original Flaming Ball", bbrLogo("MIA-1989"))
    ),
    "MIL" to listOf(
        TeamLogoEra("1968–1993", "Spinning Buck", bbrLogo("MIL-1970")),
        TeamLogoEra("1993–2006", "Purple & Green Buck", bbrLogo("MIL-1994"))
    ),
    "MIN" to listOf(
        TeamLogoEra("1989–1996", "Original Timberwolves", bbrLogo("MIN-1990")),
        TeamLogoEra("1996–2008", "Garnett Era Wolf", bbrLogo("MIN-1997"))
    ),
    "NOP" to listOf(
        TeamLogoEra("2002–2008", "New Orleans Hornets", bbrLogo("NOH-2003")),
        TeamLogoEra("2013–2023", "Pelicans Crest", bbrLogo("NOP-2014"))
    ),
    "NYK" to listOf(
        TeamLogoEra("1964–1992", "Classic Orange Triangle", bbrLogo("NYK-1980")),
        TeamLogoEra("1995–2011", "90s Subway Series", bbrLogo("NYK-1996"))
    ),
    "OKC" to listOf(
        TeamLogoEra("1995–2001", "Seattle SuperSonics", bbrLogo("SEA-1996")),
        TeamLogoEra("2001–2008", "Sonics Gold & Green", bbrLogo("SEA-2005")),
        TeamLogoEra("2008–2024", "Thunder Shield", bbrLogo("OKC-2009"))
    ),
    "ORL" to listOf(
        TeamLogoEra("1989–2000", "Pinstripe Comet Ball", bbrLogo("ORL-1990")),
        TeamLogoEra("2000–2010", "Star Trail Ball", bbrLogo("ORL-2001"))
    ),
    "PHI" to listOf(
        TeamLogoEra("1977–1997", "Dr. J Era 76ers", bbrLogo("PHI-1978")),
        TeamLogoEra("1997–2009", "Iverson Era Black & Gold", bbrLogo("PHI-1998"))
    ),
    "PHX" to listOf(
        TeamLogoEra("1992–2000", "90s Sunburst", bbrLogo("PHO-1993")),
        TeamLogoEra("2000–2013", "Purple & Orange Sun", bbrLogo("PHO-2001"))
    ),
    "POR" to listOf(
        TeamLogoEra("1990–2002", "Classic Pinwheel", bbrLogo("POR-1991")),
        TeamLogoEra("2002–2017", "Silver Trail Blazers", bbrLogo("POR-2004"))
    ),
    "SAC" to listOf(
        TeamLogoEra("1975–1985", "Kansas City Kings", bbrLogo("KCK-1980")),
        TeamLogoEra("1994–2016", "Purple Crown & Lances", bbrLogo("SAC-1995"))
    ),
    "SAS" to listOf(
        TeamLogoEra("1989–2002", "Fiesta Colors Spurs", bbrLogo("SAS-1990"))
    ),
    "TOR" to listOf(
        TeamLogoEra("1995–2008", "Original Purple Raptor", bbrLogo("TOR-1996")),
        TeamLogoEra("2015–2020", "We The North Claw", bbrLogo("TOR-2016"))
    ),
    "UTA" to listOf(
        TeamLogoEra("1979–1996", "Mardi Gras Jazz Note", bbrLogo("UTA-1980")),
        TeamLogoEra("1996–2004", "Snowy Mountains", bbrLogo("UTA-1997"))
    ),
    "WAS" to listOf(
        TeamLogoEra("1974–1987", "Washington Bullets", bbrLogo("WSB-1975")),
        TeamLogoEra("1997–2011", "Blue & Bronze Wizard", bbrLogo("WAS-1998"))
    )
)

private fun normalizeLogoAbbr(abbr: String): String = when (abbr.uppercase()) {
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

fun getTeamLogoHistory(abbreviation: String, currentLogoUrl: String): List<TeamLogoEra> {
    val historical = TEAM_LOGO_HISTORY[normalizeLogoAbbr(abbreviation)].orEmpty()
    return if (currentLogoUrl.isNotBlank()) {
        historical + TeamLogoEra(
            years = "Current",
            label = "Current Franchise Logo",
            logoUrl = currentLogoUrl
        )
    } else {
        historical
    }
}
