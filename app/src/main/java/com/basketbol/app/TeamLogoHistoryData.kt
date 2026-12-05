package com.basketbol.app

data class TeamLogoEra(
    val years: String,
    val label: String,
    val logoUrl: String
)

private const val LW_BASE = "https://logos-world.net/wp-content/uploads/"

private fun lwLogo(path: String): String = "$LW_BASE$path"

private val TEAM_LOGO_HISTORY: Map<String, List<TeamLogoEra>> = mapOf(
    "ATL" to listOf(
        TeamLogoEra("1946–1951", "Tri-City Blackhawks", lwLogo("2020/05/Tri-City-Blackhawks-Logo-1946-1951-700x394.png")),
        TeamLogoEra("1957–1968", "St. Louis Hawks", lwLogo("2020/05/St.-Louis-Hawks-Logo-1957-1968-700x394.png")),
        TeamLogoEra("1972–1995", "Pac-Man Classic Hawk", lwLogo("2020/05/Atlanta-Hawks-Logo-1972-1995-700x394.png")),
        TeamLogoEra("1995–2007", "Soaring Hawk Era", lwLogo("2020/05/Atlanta-Hawks-Logo-1995-2007-700x394.png")),
        TeamLogoEra("2007–2015", "Navy & Red Hawk", lwLogo("2020/05/Atlanta-Hawks-Logo-2007-2015-700x394.png"))
    ),
    "BOS" to listOf(
        TeamLogoEra("1946–1950", "Original Celtics Crest", lwLogo("2020/05/Boston-Celtics-Logo-1946-1950-700x394.png")),
        TeamLogoEra("1950–1960", "Classic Leprechaun", lwLogo("2020/05/Boston-Celtics-Logo-1950-1960-700x394.png")),
        TeamLogoEra("1968–1976", "Green & White Lucky", lwLogo("2020/05/Boston-Celtics-Logo-1968-1976-700x394.png")),
        TeamLogoEra("1976–1996", "80s Dynasty Celtics", lwLogo("2020/05/Boston-Celtics-Logo-1976-1996-700x394.png"))
    ),
    "BKN" to listOf(
        TeamLogoEra("1968–1972", "New York Nets", lwLogo("2020/05/New-York-Nets-Logo-1968-1972-700x394.png")),
        TeamLogoEra("1972–1977", "ABA Championship Nets", lwLogo("2020/05/New-York-Nets-Logo-1972-1977-700x394.png")),
        TeamLogoEra("1990–1997", "New Jersey Nets 90s", lwLogo("2020/05/New-Jersey-Nets-Logo-1990-1997-700x394.png")),
        TeamLogoEra("1997–2012", "New Jersey Nets Shield", lwLogo("2020/05/New-Jersey-Nets-Logo-1997-2012-700x394.png"))
    ),
    "CHA" to listOf(
        TeamLogoEra("1989–2002", "Original Charlotte Hornets", lwLogo("2020/05/Charlotte-Hornets-Logo-1989-2002-700x394.png")),
        TeamLogoEra("2005–2007", "Charlotte Bobcats", lwLogo("2020/05/Charlotte-Bobcats-Logo-2005-2007-700x394.png")),
        TeamLogoEra("2013–2014", "Bobcats Final Era", lwLogo("2020/05/Charlotte-Bobcats-Logo-2013-2014-700x394.png"))
    ),
    "CHI" to listOf(
        TeamLogoEra("1966–Present", "Iconic Chicago Bull", lwLogo("2020/05/Chicago-Bulls-Logo-1966-present-700x394.png"))
    ),
    "CLE" to listOf(
        TeamLogoEra("1971–1983", "Original Cavalier", lwLogo("2020/05/Cleveland-Cavaliers-Logo-1971-1983-700x394.png")),
        TeamLogoEra("1984–1994", "Orange Basket Hoop", lwLogo("2020/05/Cleveland-Cavaliers-Logo-1984-1994-700x394.png")),
        TeamLogoEra("1995–2003", "Black & Blue Era", lwLogo("2020/05/Cleveland-Cavaliers-Logo-1995-2003-700x394.png")),
        TeamLogoEra("2004–2010", "Wine & Gold Sword", lwLogo("2020/05/Cleveland-Cavaliers-Logo-2004-2010-700x394.png")),
        TeamLogoEra("2011–2017", "2016 Championship Crest", lwLogo("2020/05/Cleveland-Cavaliers-Logo-2011-2017-700x394.png"))
    ),
    "DAL" to listOf(
        TeamLogoEra("1980–1993", "Green Cowboy Hat", lwLogo("2020/05/Dallas-Mavericks-Logo-1980-1993-700x394.png")),
        TeamLogoEra("1993–2001", "Blue Cowboy Hat", lwLogo("2020/05/Dallas-Mavericks-Logo-1993-2001-700x394.png")),
        TeamLogoEra("2001–2017", "2011 Championship Crest", lwLogo("2020/05/Dallas-Mavericks-Logo-2001-2017-700x394.png"))
    ),
    "DEN" to listOf(
        TeamLogoEra("1968–1971", "Denver Rockets (ABA)", lwLogo("2020/05/Denver-Rockets-Logo-1968-1971-700x394.png")),
        TeamLogoEra("1974–1981", "Maxie the Miner", lwLogo("2020/05/Denver-Nuggets-Logo-1976-1981-700x394.png")),
        TeamLogoEra("1982–1993", "Rainbow Skyline", lwLogo("2020/05/Denver-Nuggets-Logo-1982-1993-700x394.png")),
        TeamLogoEra("1994–2003", "Mountain Gold & Navy", lwLogo("2020/05/Denver-Nuggets-Logo-1994-2003-700x394.png")),
        TeamLogoEra("2009–2018", "Powder Blue Mountain", lwLogo("2020/05/Denver-Nuggets-Logo-2009-2018-700x394.png"))
    ),
    "DET" to listOf(
        TeamLogoEra("1948–1957", "Fort Wayne Pistons", lwLogo("2020/05/Ft.-Wayne-Pistons-Logo-1948-1957-700x394.png")),
        TeamLogoEra("1979–1996", "Bad Boys Era", lwLogo("2020/05/Detroit-Pistons-Logo-1979-1996-700x394.png")),
        TeamLogoEra("1996–2001", "Teal Flaming Horse", lwLogo("2020/05/Detroit-Pistons-Logo-1996-2001-700x394.png")),
        TeamLogoEra("2005–2017", "Modern Pistons Crest", lwLogo("2020/05/Detroit-Pistons-Logo-2005-2017-700x394.png"))
    ),
    "GSW" to listOf(
        TeamLogoEra("1947–1962", "Philadelphia Warriors", lwLogo("2020/05/Philadelphia-Warriors-Logo-1952-1962-700x394.png")),
        TeamLogoEra("1963–1969", "San Francisco Warriors", lwLogo("2020/05/San-Francisco-Warriors-Logo-1963-1969-700x394.png")),
        TeamLogoEra("1976–1988", "The City Classic", lwLogo("2020/05/Golden-State-Warriors-Logo-1976-1988-700x394.png")),
        TeamLogoEra("1998–2010", "Thunderbolt Warrior", lwLogo("2020/05/Golden-State-Warriors-Logo-1998-2010-700x394.png")),
        TeamLogoEra("2011–2019", "Bay Bridge Dynasty", lwLogo("2020/05/Golden-State-Warriors-Logo-2011-2019-700x394.png"))
    ),
    "HOU" to listOf(
        TeamLogoEra("1967–1971", "San Diego Rockets", lwLogo("2020/05/SanDiego-Rockets-Logo-1967-1971-700x394.png")),
        TeamLogoEra("1972–1995", "Ketchup & Mustard", lwLogo("2020/05/Houston-Rockets-Logo-1972-1995-700x394.png")),
        TeamLogoEra("1995–2003", "Pinstripe Rocket", lwLogo("2020/05/Houston-Rockets-Logo-1995-2003-700x394.png")),
        TeamLogoEra("2003–2019", "Red R Crest", lwLogo("2020/05/Houston-Rockets-Logo-2003-2019-700x394.png"))
    ),
    "IND" to listOf(
        TeamLogoEra("1967–1976", "ABA Pacers Hand", lwLogo("2020/05/Indiana-Pacers-Logo-1967-1976-700x394.png")),
        TeamLogoEra("1976–1990", "Classic Pacers P", lwLogo("2020/05/Indiana-Pacers-Logo-1976-1990-700x394.png")),
        TeamLogoEra("1990–2005", "Reggie Era Pacer", lwLogo("2020/05/Indiana-Pacers-Logo-1990-2005-700x394.png")),
        TeamLogoEra("2005–2017", "Navy & Gold P", lwLogo("2020/05/Indiana-Pacers-Logo-2005-2017-700x394.png"))
    ),
    "LAC" to listOf(
        TeamLogoEra("1972–1978", "Buffalo Braves", lwLogo("2020/05/Buffalo-Braves-Logo-1972-1978-700x394.png")),
        TeamLogoEra("1979–1982", "San Diego Clippers", lwLogo("2020/05/San-Diego-Clippers-Logo-1979-1982-700x394.png")),
        TeamLogoEra("1985–2010", "Classic Clippers Script", lwLogo("2020/05/Los-Angeles-Clippers-Logo-1985-2010-700x394.png")),
        TeamLogoEra("2011–2015", "Lob City Script", lwLogo("2020/05/Los-Angeles-Clippers-Logo-2011-2015-700x394.png"))
    ),
    "LAL" to listOf(
        TeamLogoEra("1947–1960", "Minneapolis Lakers", lwLogo("2020/06/Minneapolis-Lakers-Logo-1947.png")),
        TeamLogoEra("1960–1967", "Early Los Angeles Lakers", lwLogo("2020/06/Los-Angeles-Lakers-Logo-1960.png")),
        TeamLogoEra("1967–1976", "Purple & Gold Classic", lwLogo("2020/06/Los-Angeles-Lakers-Logo-1967.png")),
        TeamLogoEra("1976–2001", "Showtime Era Lakers", lwLogo("2020/06/Los-Angeles-Lakers-Logo-1976.png"))
    ),
    "MEM" to listOf(
        TeamLogoEra("1996–2001", "Vancouver Grizzlies", lwLogo("2020/05/Vancouver-Grizzlies-Logo-1996-2001-700x394.png")),
        TeamLogoEra("2002–2004", "Memphis Teal Grizzly", lwLogo("2020/05/Memphis-Grizzlies-Logo-2002-2004-700x394.png")),
        TeamLogoEra("2005–2018", "Grit & Grind Grizzly", lwLogo("2020/05/Memphis-Grizzlies-Logo-2005-2018-700x394.png"))
    ),
    "MIA" to listOf(
        TeamLogoEra("1988–1999", "Original Flaming Ball", lwLogo("2020/05/Miami-Heat-logo-Logo-1988-1999-700x394.png"))
    ),
    "MIL" to listOf(
        TeamLogoEra("1968–1993", "Spinning Buck Classic", lwLogo("2020/05/Milwaukee-Bucks-Logo-1968-1993-700x394.png")),
        TeamLogoEra("1994–2006", "Purple & Green Buck", lwLogo("2020/05/Milwaukee-Bucks-Logo-1994-2006-700x394.png")),
        TeamLogoEra("2007–2014", "Red & Green Buck", lwLogo("2020/05/Milwaukee-Bucks-Logo-2007-2014-700x394.png"))
    ),
    "MIN" to listOf(
        TeamLogoEra("1990–1996", "Original Timberwolves", lwLogo("2020/05/Minnesota-Timberwolves-Logo-1990-1996-700x394.png")),
        TeamLogoEra("1997–2008", "Garnett Era Wolf", lwLogo("2020/05/Minnesota-Timberwolves-Logo-1997-2008-700x394.png")),
        TeamLogoEra("2009–2017", "Modern Howling Wolf", lwLogo("2020/05/Minnesota-Timberwolves-Logo-2009-2017-700x394.png"))
    ),
    "NOP" to listOf(
        TeamLogoEra("2003–2008", "New Orleans Hornets", lwLogo("2020/05/New-Orleans-Hornets-Logo-2003-2008-700x394.png")),
        TeamLogoEra("2009–2013", "Fleur-de-Bee Hornets", lwLogo("2020/05/New-Orleans-Hornets-Logo-2009-2013-700x394.png"))
    ),
    "NYK" to listOf(
        TeamLogoEra("1946–1964", "Father Knickerbocker", lwLogo("2020/05/New-York-Knicks-Logo-1946-1964-700x394.png")),
        TeamLogoEra("1965–1979", "Championship Era Knicks", lwLogo("2020/05/New-York-Knicks-Logo-1965-1979-700x394.png")),
        TeamLogoEra("1980–1989", "Classic Round Ball", lwLogo("2020/05/New-York-Knicks-Logo-1984-1989-700x394.png")),
        TeamLogoEra("1996–2011", "90s Subway Series", lwLogo("2020/05/New-York-Knicks-Logo-1996-2011-700x394.png"))
    ),
    "OKC" to listOf(
        TeamLogoEra("1968–1975", "Original SuperSonics", lwLogo("2020/05/Seattle-SuperSonics-Logo-1968-1970-700x394.png")),
        TeamLogoEra("1976–1995", "Seattle Skyline Sonics", lwLogo("2020/05/Seattle-SuperSonics-Logo-1976-1995-700x394.png")),
        TeamLogoEra("1996–2001", "Space Needle Sonics", lwLogo("2020/05/Seattle-Sonics-Logo-1996-2001-700x394.png")),
        TeamLogoEra("2002–2008", "Sonics Gold & Green", lwLogo("2020/05/Seattle-Sonics-Logo-2002-2008-700x394.png"))
    ),
    "ORL" to listOf(
        TeamLogoEra("1989–2000", "Pinstripe Comet Ball", lwLogo("2020/05/Orlando-Magic-Logo-1989-2000-700x394.png"))
    ),
    "PHI" to listOf(
        TeamLogoEra("1950–1963", "Syracuse Nationals", lwLogo("2020/05/Syracuse-Nationals-Logo-1950-1963-700x394.png")),
        TeamLogoEra("1964–1977", "Original 76ers", lwLogo("2020/05/Philadelphia-76ers-Logo-1964-1977-700x394.png")),
        TeamLogoEra("1978–1997", "Dr. J Era 76ers", lwLogo("2020/05/Philadelphia-76ers-Logo-1978-1997-700x394.png")),
        TeamLogoEra("1998–2009", "Iverson Black & Gold", lwLogo("2020/05/Philadelphia-76ers-Logo-1998-2009-700x394.png"))
    ),
    "PHX" to listOf(
        TeamLogoEra("1968–1992", "Original Sunburst", lwLogo("2020/05/Phoenix-Suns-Logo-1968-1992-700x394.png")),
        TeamLogoEra("1993–2000", "90s Flying Sunburst", lwLogo("2020/05/Phoenix-Suns-Logo-1993-2000-700x394.png")),
        TeamLogoEra("2001–2013", "Purple & Orange Sun", lwLogo("2020/05/Phoenix-Suns-Logo-2001-2013-700x394.png"))
    ),
    "POR" to listOf(
        TeamLogoEra("1970–1990", "Original Vertical Pinwheel", lwLogo("2020/05/Portland-Trail-Blazers-Logo-1970-1990-700x394.png")),
        TeamLogoEra("1990–2002", "Classic Red Pinwheel", lwLogo("2020/05/Portland-Trail-Blazers-Logo-1990-2002-700x394.png")),
        TeamLogoEra("2004–2017", "Silver Trail Blazers", lwLogo("2020/05/Portland-Trail-Blazers-Logo-2004-2017-700x394.png"))
    ),
    "SAC" to listOf(
        TeamLogoEra("1946–1957", "Rochester Royals", lwLogo("2020/05/Rochester-Royals-Logo-1946-1957-700x394.png")),
        TeamLogoEra("1958–1971", "Cincinnati Royals", lwLogo("2020/05/Cincinnati-Royals-Logo-1958-1971-700x394.png")),
        TeamLogoEra("1976–1985", "Kansas City Kings", lwLogo("2020/05/Kansas-City-Kings-Logo-1976-1985-700x394.png")),
        TeamLogoEra("1986–1994", "Original Sacramento Kings", lwLogo("2020/05/Sacramento-Kings-Logo-1986-1994-700x394.png")),
        TeamLogoEra("1995–2016", "Purple Crown & Lances", lwLogo("2020/05/Sacramento-Kings-Logo-1995-2016-700x394.png"))
    ),
    "SAS" to listOf(
        TeamLogoEra("1989–2002", "Fiesta Colors Spurs", lwLogo("2020/05/San-Antonio-Spurs-Logo-1989-2002-700x394.png"))
    ),
    "TOR" to listOf(
        TeamLogoEra("1996–2008", "Original Purple Raptor", lwLogo("2020/05/Toronto-Raptors-Logo-1996-2008-700x394.png")),
        TeamLogoEra("2009–2014", "Red & Black Raptor", lwLogo("2020/05/Toronto-Raptors-Logo-2009-2014-700x394.png"))
    ),
    "UTA" to listOf(
        TeamLogoEra("1975–1979", "New Orleans Jazz", lwLogo("2020/05/New-Orleans-Jazz-Logo-1975-1979-700x394.png")),
        TeamLogoEra("1980–1996", "Mardi Gras Jazz Note", lwLogo("2020/05/Utah-Jazz-Logo-1980-1996-700x394.png")),
        TeamLogoEra("1997–2004", "Snowy Mountains", lwLogo("2020/05/Utah-Jazz-Logo-1997-2004-700x394.png")),
        TeamLogoEra("2005–2010", "Powder Blue Mountains", lwLogo("2020/05/Utah-Jazz-Logo-2005-2010-700x394.png"))
    ),
    "WAS" to listOf(
        TeamLogoEra("1963–1968", "Baltimore Bullets", lwLogo("2020/05/Baltimore-Bullets-Logo-1963-1968-700x394.png")),
        TeamLogoEra("1974–1987", "Washington Bullets Classic", lwLogo("2020/05/Washington-Bullets-Logo-1974-1987-700x394.png")),
        TeamLogoEra("1987–1997", "Washington Bullets 90s", lwLogo("2020/05/Washington-Bullets-Logo-1987-1997-700x394.png")),
        TeamLogoEra("1997–2007", "Blue & Bronze Wizard", lwLogo("2020/05/Washington-Wizards-Logo-1997-2007-700x394.png")),
        TeamLogoEra("2011–2015", "Monument Basketball", lwLogo("2020/05/Washington-Wizards-Logo-2011-2015-700x394.png"))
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
