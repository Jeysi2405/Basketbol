package com.basketbol.app

enum class JerseyCategory(val label: String) {
    CURRENT("Current & Alternate"),
    CLASSIC_ALTERNATE("Classic Alternates"),
    ERA("Era Jerseys")
}

data class TeamJersey(
    val name: String,
    val edition: String,
    val years: String,
    val category: JerseyCategory,
    val imageUrl: String
)

private fun nbaUniformUrl(year: Int, teamFolder: String, code: String, editionCode: String): String =
    "https://appimages.nba.com/p/tr:n-nf/$year/uniform/$teamFolder/${code}_${editionCode}_2D.png"

private fun eraJerseyUrl(wixId: String): String =
    "https://static.wixstatic.com/media/$wixId/v1/fit/w_600,h_600,q_90/$wixId"

private data class TeamNbaUniformConfig(
    val folder: String,
    val classicYear: Int? = null
)

private val TEAM_NBA_UNIFORMS: Map<String, TeamNbaUniformConfig> = mapOf(
    "ATL" to TeamNbaUniformConfig("Atlanta%20Hawks"),
    "BOS" to TeamNbaUniformConfig("Boston%20Celtics"),
    "BKN" to TeamNbaUniformConfig("Brooklyn%20Nets", classicYear = 2026),
    "CHA" to TeamNbaUniformConfig("Charlotte%20Hornets"),
    "CHI" to TeamNbaUniformConfig("Chicago%20Bulls"),
    "CLE" to TeamNbaUniformConfig("Cleveland%20Cavaliers", classicYear = 2025),
    "DAL" to TeamNbaUniformConfig("Dallas%20Mavericks", classicYear = 2025),
    "DEN" to TeamNbaUniformConfig("Denver%20Nuggets", classicYear = 2026),
    "DET" to TeamNbaUniformConfig("Detroit%20Pistons"),
    "GSW" to TeamNbaUniformConfig("Golden%20State%20Warriors"),
    "HOU" to TeamNbaUniformConfig("Houston%20Rockets"),
    "IND" to TeamNbaUniformConfig("Indiana%20Pacers", classicYear = 2026),
    "LAC" to TeamNbaUniformConfig("Los%20Angeles%20Clippers"),
    "LAL" to TeamNbaUniformConfig("Los%20Angeles%20Lakers"),
    "MEM" to TeamNbaUniformConfig("Memphis%20Grizzlies", classicYear = 2025),
    "MIA" to TeamNbaUniformConfig("Miami%20Heat"),
    "MIL" to TeamNbaUniformConfig("Milwaukee%20Bucks"),
    "MIN" to TeamNbaUniformConfig("Minnesota%20Timberwolves", classicYear = 2025),
    "NOP" to TeamNbaUniformConfig("New%20Orleans%20Pelicans"),
    "NYK" to TeamNbaUniformConfig("New%20York%20Knicks"),
    "OKC" to TeamNbaUniformConfig("Oklahoma%20City%20Thunder"),
    "ORL" to TeamNbaUniformConfig("Orlando%20Magic"),
    "PHI" to TeamNbaUniformConfig("Philadelphia%2076ers", classicYear = 2026),
    "PHX" to TeamNbaUniformConfig("Phoenix%20Suns"),
    "POR" to TeamNbaUniformConfig("Portland%20Trail%20Blazers"),
    "SAC" to TeamNbaUniformConfig("Sacramento%20Kings"),
    "SAS" to TeamNbaUniformConfig("San%20Antonio%20Spurs", classicYear = 2026),
    "TOR" to TeamNbaUniformConfig("Toronto%20Raptors"),
    "UTA" to TeamNbaUniformConfig("Utah%20Jazz"),
    "WAS" to TeamNbaUniformConfig("Washington%20Wizards")
)

private val TEAM_HISTORICAL_JERSEYS: Map<String, List<TeamJersey>> = mapOf(
    "ATL" to listOf(
        TeamJersey("Atlanta Hawks Alternate", "Alternate", "1970–1972", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_014a35a1434347b58a005e1b05583908~mv2.png")),
        TeamJersey("Atlanta Hawks Alternate", "Alternate", "1994–1995", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_f8545b8b83224dd7a36f170cc8162eb2~mv2.png")),
        TeamJersey("Atlanta Hawks Classic", "Alternate", "2003–2004", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_6f30a137adba4ae19b22a89d03e46645~mv2.png")),
        TeamJersey("Tri-Cities Blackhawks", "1940s Era", "1949–1951", JerseyCategory.ERA, eraJerseyUrl("31d308_9c0d6bfe59654c26869affe16467e723~mv2.png")),
        TeamJersey("St Louis Hawks", "1950s Era", "1959–1964", JerseyCategory.ERA, eraJerseyUrl("31d308_c6e8965515854a9d9122f357742d7d72~mv2.png")),
        TeamJersey("Atlanta Hawks", "1960s Era", "1968–1970", JerseyCategory.ERA, eraJerseyUrl("31d308_c38131399e014a6ca106c29dc707026d~mv2.png")),
        TeamJersey("Atlanta Hawks", "1970s Era", "1977–1978", JerseyCategory.ERA, eraJerseyUrl("31d308_380a14629c4546109b151ce673bbb3a3~mv2.png")),
        TeamJersey("Atlanta Hawks", "1980s Era", "1986–1992", JerseyCategory.ERA, eraJerseyUrl("31d308_1c457f3ef51441be8501c2bb6713851d~mv2.png"))
    ),
    "BOS" to listOf(
        TeamJersey("Boston Celtics Alternate", "Alternate", "2014–2015", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_3dd2097e728e4583ac799ecb41095669~mv2.png")),
        TeamJersey("Boston Celtics City Edition", "Alternate", "2019–2020", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_6b568340999f46cd86383d97166271e5~mv2.png")),
        TeamJersey("Bill Russell Dynasty Celtics", "1950s–60s Era", "1956–1969", JerseyCategory.ERA, eraJerseyUrl("31d308_c656e04403ea49de8c4ded5428eef9a4~mv2.png")),
        TeamJersey("Larry Bird Dynasty Celtics", "1980s Era", "1972–1989", JerseyCategory.ERA, eraJerseyUrl("31d308_05ae7d94d58c4dfc81933d1b67c6c63e~mv2.png")),
        TeamJersey("Boston Celtics Classic", "1990s Era", "1989–1999", JerseyCategory.ERA, eraJerseyUrl("31d308_d2ff2b489f884158a79badeb2d7c1640~mv2.png")),
        TeamJersey("Big Three Era Celtics", "2000s Era", "1999–2014", JerseyCategory.ERA, eraJerseyUrl("31d308_4bbe3110103c469f8b832831708931fd~mv2.png")),
        TeamJersey("Boston Celtics Modern", "2010s Era", "2014–2017", JerseyCategory.ERA, eraJerseyUrl("31d308_6f76bfe7b54c434b9e69ebfa2cb867cc~mv2.png"))
    ),
    "BKN" to listOf(
        TeamJersey("New Jersey Nets Alternate", "Alternate", "1998–2000", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_8ee6600ffdb2471f8cbdf61c61ef3839~mv2.png")),
        TeamJersey("New Jersey Nets Classic", "Alternate", "2003", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_d44584dda01542649794c03076ada7e6~mv2.png")),
        TeamJersey("Brooklyn Nets Christmas Day Alternate", "Alternate", "2012", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_38e924d06eb446abb91680350f1b0a72~mv2.png")),
        TeamJersey("New York Americans", "1960s Era", "1967–1968", JerseyCategory.ERA, eraJerseyUrl("31d308_f759f1201bef43379eced2dbc90fb649~mv2.png")),
        TeamJersey("New York Nets", "1970s Era", "1976–1977", JerseyCategory.ERA, eraJerseyUrl("31d308_d0c1d071ac314e61a5d4482351e519a4~mv2.png")),
        TeamJersey("New Jersey Nets", "1980s Era", "1986–1990", JerseyCategory.ERA, eraJerseyUrl("31d308_034ec93c8ebb4d0fa8bfb81aab37beea~mv2.png")),
        TeamJersey("New Jersey Nets", "1990s Era", "1996–1997", JerseyCategory.ERA, eraJerseyUrl("31d308_c2a80334304c48f189db6cc2b1414ee7~mv2.png")),
        TeamJersey("New Jersey Nets", "2000s Era", "2006–2009", JerseyCategory.ERA, eraJerseyUrl("31d308_7b8ceb91919c4f17ba987f70bffc2557~mv2.png"))
    ),
    "CHA" to listOf(
        TeamJersey("Charlotte Hornets Alternate", "Alternate", "1994–1997", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_d174cf232a8747b18bf86dfeef5dbaec~mv2.png")),
        TeamJersey("Charlotte Bobcats Alternate", "Alternate", "2006–2008", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_46e19993d2cb4a2da01f1b13b66614fb~mv2.png")),
        TeamJersey("Charlotte Bobcats Classic", "Alternate", "2012", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_0acc049231a9446797b0cd22cddc17ed~mv2.png")),
        TeamJersey("Charlotte Hornets", "1980s Era", "1988–1990", JerseyCategory.ERA, eraJerseyUrl("31d308_0b29edbe381b49e9b7e02a0a325482cd~mv2.png")),
        TeamJersey("Charlotte Hornets", "1990s Era", "1996–1997", JerseyCategory.ERA, eraJerseyUrl("31d308_5950311e27e4425ab89296276fde4917~mv2.png")),
        TeamJersey("Charlotte Bobcats", "2000s Era", "2004–2008", JerseyCategory.ERA, eraJerseyUrl("31d308_4174860d8b26436b8450e7dd3644c9ab~mv2.png")),
        TeamJersey("Charlotte Bobcats", "2010s Era", "2010–2012", JerseyCategory.ERA, eraJerseyUrl("31d308_09340986c1fa464c9a2d6394959a38ec~mv2.png")),
        TeamJersey("Charlotte Hornets", "2010s Era", "2017–2020", JerseyCategory.ERA, eraJerseyUrl("31d308_f948b535f8624123a8f3d77d6d2d1fe9~mv2.png"))
    ),
    "CHI" to listOf(
        TeamJersey("Chicago Bulls Alternate", "Alternate", "1995–1997", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_add9df92808941e4af61ccefc688c04f~mv2.png")),
        TeamJersey("Chicago Bulls Alternate", "Alternate", "2001–2003", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_2e1b4673a4574ad7aafb964394ff496f~mv2.png")),
        TeamJersey("Chicago Bulls St. Patrick's Day Alternate", "Alternate", "2006–2013", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_0832d0b51f5c4bdbb4247ddfda084a5e~mv2.png")),
        TeamJersey("Chicago Bulls", "1960s Era", "1966–1969", JerseyCategory.ERA, eraJerseyUrl("31d308_66a6fd70685840c4a3b8e22d5a96cf3c~mv2.png")),
        TeamJersey("Chicago Bulls", "1970s Era", "1975–1976", JerseyCategory.ERA, eraJerseyUrl("31d308_f1e9170d65f340dcab98c1de8bc60798~mv2.png")),
        TeamJersey("Chicago Bulls", "1980s Era", "1985–1986", JerseyCategory.ERA, eraJerseyUrl("31d308_608b62263e564a0aa2208b192e2044cd~mv2.png")),
        TeamJersey("Chicago Bulls", "1990s Era", "1996–1997", JerseyCategory.ERA, eraJerseyUrl("31d308_8a5751fe50b449bbbcc24d13e127177b~mv2.png")),
        TeamJersey("Chicago Bulls", "2000s Era", "2006–2014", JerseyCategory.ERA, eraJerseyUrl("31d308_6747bf9243f842c9807777091e0b8c1d~mv2.png"))
    ),
    "CLE" to listOf(
        TeamJersey("Cleveland Cavaliers Classic", "Alternate", "1980", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_1e07493c2dc0438b9c1c3d4fb1bb309a~mv2.png")),
        TeamJersey("Cleveland Cavaliers Classic", "Alternate", "1994", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_94506c91037240f6b05bfbf0f0c094b5~mv2.png")),
        TeamJersey("Cleveland Cavaliers Classic", "Alternate", "2004–2005", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_7ae2fb5dfe0c427298e20450092e7fc9~mv2.png")),
        TeamJersey("Cleveland Cavaliers", "1970s Era", "1970–1974", JerseyCategory.ERA, eraJerseyUrl("31d308_4cf3187366a24851a3cdd667126b5e97~mv2.png")),
        TeamJersey("Cleveland Cavaliers", "1980s Era", "1980–1983", JerseyCategory.ERA, eraJerseyUrl("31d308_96f22c261a4144ab97bc0c3d45a6088a~mv2.png")),
        TeamJersey("Cleveland Cavaliers", "1980s Era", "1989–1994", JerseyCategory.ERA, eraJerseyUrl("31d308_9b6df95c5cd64578bb5789a7ee715870~mv2.png")),
        TeamJersey("Cleveland Cavaliers", "1990s Era", "1999–2003", JerseyCategory.ERA, eraJerseyUrl("31d308_981a99087e2f49de81d6aa7a90657b89~mv2.png")),
        TeamJersey("Cleveland Cavaliers", "2010s Era", "2010–2014", JerseyCategory.ERA, eraJerseyUrl("31d308_c660bb25ed0a42e7a0688403f02ed5be~mv2.png"))
    ),
    "DAL" to listOf(
        TeamJersey("Dallas Mavericks Alternate", "Alternate", "2003–2004", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_4be4f5ef1f0f4a029624fd073704cb97~mv2.png")),
        TeamJersey("Dallas Mavericks Noche Latina", "Alternate", "2009", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_4553f468091c4650bb39e8d665ad3499~mv2.png")),
        TeamJersey("Dallas Mavericks Alternate", "Alternate", "2014–2015", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_4dc7c0147a4f4ac1b26ea16ada730380~mv2.png")),
        TeamJersey("Dallas Mavericks", "1980s Era", "1980–1981", JerseyCategory.ERA, eraJerseyUrl("31d308_46de5a994d2b459883b21bf9e82cac0c~mv2.png")),
        TeamJersey("Dallas Mavericks", "1990s Era", "1991–1992", JerseyCategory.ERA, eraJerseyUrl("31d308_092e7478a1c14871a8bcd7ceba55d43f~mv2.png")),
        TeamJersey("Dallas Mavericks", "2000s Era", "2001–2004", JerseyCategory.ERA, eraJerseyUrl("31d308_3885a83bc1d54c4bae167caeb7007c26~mv2.png")),
        TeamJersey("Dallas Mavericks", "2010s Era", "2010–2014", JerseyCategory.ERA, eraJerseyUrl("31d308_7897a3a5c1384e70b44425b2d68cae78~mv2.png")),
        TeamJersey("Dallas Mavericks", "2020s Era", "2021–2022", JerseyCategory.ERA, eraJerseyUrl("31d308_555c22c8fc3f45c1be91bf3e60607d29~mv2.png"))
    ),
    "DEN" to listOf(
        TeamJersey("Denver Nuggets Classic", "Alternate", "1994", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_19b28b13d7f9425085cc30c0fe69d7ce~mv2.png")),
        TeamJersey("Denver Nuggets Classic", "Alternate", "2003", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_74507ddd9e9841d298db74406913d19f~mv2.png")),
        TeamJersey("Denver Nuggets Green Week Alternate", "Alternate", "2009", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_7df431495d904a2bb7532022ffccc737~mv2.png")),
        TeamJersey("Denver Rockets", "1960s Era", "1967–1971", JerseyCategory.ERA, eraJerseyUrl("31d308_6e44c91f5af24b319cd87770c71984b8~mv2.png")),
        TeamJersey("Denver Nuggets", "1970s Era", "1976–1977", JerseyCategory.ERA, eraJerseyUrl("31d308_63435cc07d8d4862bf7de506594c28e3~mv2.png")),
        TeamJersey("Denver Nuggets", "1980s Era", "1985–1986", JerseyCategory.ERA, eraJerseyUrl("31d308_76aedfcf04984186ab9c30b93adc15d7~mv2.png")),
        TeamJersey("Denver Nuggets", "1990s Era", "1996–1997", JerseyCategory.ERA, eraJerseyUrl("31d308_949c8781fe904828bc04a9f460bb4e67~mv2.png")),
        TeamJersey("Denver Nuggets", "2000s Era", "2008–2010", JerseyCategory.ERA, eraJerseyUrl("31d308_e4781e9579a24a2e85931ae362593791~mv2.png"))
    ),
    "DET" to listOf(
        TeamJersey("Detroit Pistons Alternate", "Alternate", "1994–1996", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_9e492ef5dbdb4c5db2cf7b59e02c2b60~mv2.png")),
        TeamJersey("Detroit Pistons Alternate", "Alternate", "1999–2001", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_0032fba94bee4fea85868787e073b417~mv2.png")),
        TeamJersey("Detroit Pistons Alternate", "Alternate", "2005–2009", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_3e2b69a1b1d9410b8959e5439f7d4444~mv2.png")),
        TeamJersey("Zollner Pistons", "1940s Era", "1948–1949", JerseyCategory.ERA, eraJerseyUrl("31d308_1358262e119c4c56b548fce44fd52032~mv2.png")),
        TeamJersey("Detroit Pistons", "1950s Era", "1957–1960", JerseyCategory.ERA, eraJerseyUrl("31d308_37e7bf6c771b40f0a041b7486a5c6b1c~mv2.png")),
        TeamJersey("Detroit Pistons", "1960s Era", "1966–1968", JerseyCategory.ERA, eraJerseyUrl("31d308_e3a761677fbf4842b79e05351f6378c9~mv2.png")),
        TeamJersey("Detroit Pistons", "1970s Era", "1976–1978", JerseyCategory.ERA, eraJerseyUrl("31d308_2b9815df49564ee5abbc2ec0a7415ddd~mv2.png")),
        TeamJersey("Detroit Pistons", "1980s Era", "1986–1996", JerseyCategory.ERA, eraJerseyUrl("31d308_e3589dd20cdd4cd3860233f6387c4129~mv2.png"))
    ),
    "GSW" to listOf(
        TeamJersey("Golden State Warriors Alternate", "Alternate", "1979–1982", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_d0b73f97e60d4ff28338d5fc913eff56~mv2.png")),
        TeamJersey("Golden State Warriors Classic", "Alternate", "1993", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_d3fb689e3ecd49feb37ced6e6d668b86~mv2.png")),
        TeamJersey("Golden State Warriors Classic", "Alternate", "2003–2004", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_b6a65a6875d2479caf4c0be42b0c7861~mv2.png")),
        TeamJersey("Philadelphia Warriors", "1940s Era", "1946–1947", JerseyCategory.ERA, eraJerseyUrl("31d308_1ecfc1413cb44a6fa29072d665b83b32~mv2.png")),
        TeamJersey("Philadelphia Warriors", "1950s Era", "1957–1958", JerseyCategory.ERA, eraJerseyUrl("31d308_bfcdbe4545ec4e3a98a3e6846921dbd9~mv2.png")),
        TeamJersey("San Francisco Warriors", "1960s Era", "1966–1970", JerseyCategory.ERA, eraJerseyUrl("31d308_24a8235b2fe64480b9df6aad3a828bc3~mv2.png")),
        TeamJersey("Golden State Warriors", "1970s Era", "1975–1979", JerseyCategory.ERA, eraJerseyUrl("31d308_8c3cdf9cd11544759e93160d4d07d26e~mv2.png")),
        TeamJersey("Golden State Warriors", "1980s Era", "1984–1986", JerseyCategory.ERA, eraJerseyUrl("31d308_b4986beafc3c4cfb81befb2dae7f6f4a~mv2.png"))
    ),
    "HOU" to listOf(
        TeamJersey("Houston Rockets Classic", "Alternate", "2003", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_716d5310a7774bc2a6cd0e597f4d55f0~mv2.png")),
        TeamJersey("Houston Rockets Noche Latina Alternate", "Alternate", "2008", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_3fd94a6d7aee4c28a0b29939b1a4149c~mv2.png")),
        TeamJersey("Houston Rockets Christmas Day Alternate", "Alternate", "2013", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_c9e2ef0d857b4707a342bf0a5970f1e5~mv2.png")),
        TeamJersey("San Diego Rockets", "1960s Era", "1967–1968", JerseyCategory.ERA, eraJerseyUrl("31d308_9414401fe60b4ef0a0cf9ab9f0fd8214~mv2.png")),
        TeamJersey("Houston Rockets", "1970s Era", "1978–1982", JerseyCategory.ERA, eraJerseyUrl("31d308_cbc214b80ffb415fb85ab21f7783f372~mv2.png")),
        TeamJersey("Houston Rockets", "1990s Era", "1995", JerseyCategory.ERA, eraJerseyUrl("31d308_3cff19547f794dfb80f0e1ab06691a5a~mv2.png")),
        TeamJersey("Houston Rockets", "2010s Era", "2010–2014", JerseyCategory.ERA, eraJerseyUrl("31d308_d55e3e3341294f0295ec11be90033494~mv2.png"))
    ),
    "IND" to listOf(
        TeamJersey("Indiana Pacers Classic", "Alternate", "1995", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_7d5f81438b86410f9b82f78e531ec184~mv2.png")),
        TeamJersey("Indiana Pacers Alternate", "Alternate", "2001–2002", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_13241aa804d44bf7a6beea681882e092~mv2.png")),
        TeamJersey("Indiana Pacers Classic", "Alternate", "2006–2007", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_88fb69d232644355903c8f759031a01c~mv2.png")),
        TeamJersey("Indiana Pacers", "1960s Era", "1967–1969", JerseyCategory.ERA, eraJerseyUrl("31d308_d31c26ce6fec4dc79e284071ca8ab10f~mv2.png")),
        TeamJersey("Indiana Pacers", "1970s Era", "1976–1977", JerseyCategory.ERA, eraJerseyUrl("31d308_35fb793e850a4d88b1fa6c2ec297992f~mv2.png")),
        TeamJersey("Indiana Pacers", "1980s Era", "1985–1986", JerseyCategory.ERA, eraJerseyUrl("31d308_22db7b3ea9074422814731d81c06bcc8~mv2.png")),
        TeamJersey("Indiana Pacers", "1990s Era", "1996–1997", JerseyCategory.ERA, eraJerseyUrl("31d308_d1e55dda96da4c41a2edf12cb61ec4e4~mv2.png")),
        TeamJersey("Indiana Pacers", "2000s Era", "2005–2007", JerseyCategory.ERA, eraJerseyUrl("31d308_0039d2fb681941d9b6da9c12ba21e417~mv2.png"))
    ),
    "LAC" to listOf(
        TeamJersey("Los Angeles Clippers Alternate", "Alternate", "1983–1984", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_e72b8a676a634b95999372494d547330~mv2.png")),
        TeamJersey("Los Angeles Clippers Alternate", "Alternate", "2002–2010", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_1bf6d46515de47a39fd50e367095e8b8~mv2.png")),
        TeamJersey("Los Angeles Clippers Alternate", "Alternate", "2010–2014", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_a326ada0c6f041b5b2f40825c09df98b~mv2.png")),
        TeamJersey("Buffalo Braves", "1970s Era", "1970", JerseyCategory.ERA, eraJerseyUrl("31d308_ad21284cb7cb48fe9b05430beaf09fbd~mv2.png")),
        TeamJersey("San Diego Clippers", "1980s Era", "1980–1983", JerseyCategory.ERA, eraJerseyUrl("31d308_a928d52359d642db89f49c28afce3ff3~mv2.png")),
        TeamJersey("Los Angeles Clippers", "1980s Era", "1989–1990", JerseyCategory.ERA, eraJerseyUrl("31d308_dd44d5f069ba4f69b588a0516e9524db~mv2.png")),
        TeamJersey("Los Angeles Clippers", "2000s Era", "2000–2010", JerseyCategory.ERA, eraJerseyUrl("31d308_c19cc3aa6ee44c1dafc2cc4e162d4646~mv2.png")),
        TeamJersey("Los Angeles Clippers", "2010s Era", "2010–2014", JerseyCategory.ERA, eraJerseyUrl("31d308_0a03688275554a5f92a3311317fac755~mv2.png"))
    ),
    "LAL" to listOf(
        TeamJersey("Los Angeles Lakers Classic", "Alternate", "1996–1997", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_daad94d453684be98d6ab8ad70b18ae2~mv2.png")),
        TeamJersey("Los Angeles Lakers Classic", "Alternate", "2002", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_d82fb5dd2d8443a6bdc2ceea963cb595~mv2.png")),
        TeamJersey("Los Angeles Lakers Classic", "Alternate", "2007–2008", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_833d595f764b4bbb9bea7f851189b868~mv2.png")),
        TeamJersey("Minneapolis Lakers", "1940s Era", "1948–1951", JerseyCategory.ERA, eraJerseyUrl("31d308_193f0ed2ddfd4590b6d310f5fb4dfd7f~mv2.png")),
        TeamJersey("Minneapolis Lakers", "1950s Era", "1958–1960", JerseyCategory.ERA, eraJerseyUrl("31d308_46bfb75c8b9b4f8899b889222e612ebc~mv2.png")),
        TeamJersey("Los Angeles Lakers", "1960s Era", "1967–1972", JerseyCategory.ERA, eraJerseyUrl("31d308_22ca0b3a4d0549cbb383db237e82460e~mv2.png")),
        TeamJersey("Los Angeles Lakers", "1970s Era", "1978–1987", JerseyCategory.ERA, eraJerseyUrl("31d308_aa2bad471d5f4d969cb6ac9be90f89a7~mv2.png")),
        TeamJersey("Los Angeles Lakers", "1980s Era", "1987–1999", JerseyCategory.ERA, eraJerseyUrl("31d308_fab963e2565042f288fe2b161d044c76~mv2.png"))
    ),
    "MEM" to listOf(
        TeamJersey("Vancouver Grizzlies Alternate", "Alternate", "1997–2000", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_57e5d896749d4baa9ff78750f86d1885~mv2.png")),
        TeamJersey("Memphis Grizzlies Classic", "Alternate", "2005", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_10e929d21d054bf08698c7ab30f59012~mv2.png")),
        TeamJersey("Memphis Grizzlies Alternate", "Alternate", "2010–2014", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_739d34723bcb41a6ac80452aa8040179~mv2.png")),
        TeamJersey("Vancouver Grizzlies", "1990s Era", "1995", JerseyCategory.ERA, eraJerseyUrl("31d308_2beb5b0c7c8e4b29988639eeffe8c2b0~mv2.png")),
        TeamJersey("Memphis Grizzlies", "2000s Era", "2001–2002", JerseyCategory.ERA, eraJerseyUrl("31d308_c508cd93248f40a6bb7794247ee1808d~mv2.png")),
        TeamJersey("Memphis Grizzlies", "2010s Era", "2010–2014", JerseyCategory.ERA, eraJerseyUrl("31d308_b990b0d4a7c048b9bb90808be4bbda46~mv2.png")),
        TeamJersey("Memphis Grizzlies", "2010s Era", "2017–2018", JerseyCategory.ERA, eraJerseyUrl("31d308_e82d43cc7f5a462c859bbf9cdc31db92~mv2.png"))
    ),
    "MIA" to listOf(
        TeamJersey("Miami Heat Alternate", "Alternate", "1995–1999", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_1c0166cd56bb4ff2a39d3b5f217b7b4a~mv2.png")),
        TeamJersey("Miami Heat Alternate", "Alternate", "2001–2004", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_69f01829867940969cb5b5bd6f740058~mv2.png")),
        TeamJersey("Miami Heat Puerto Rico Alternate", "Alternate", "2006", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_a1dbefc944a64e5b95b037c608538853~mv2.png")),
        TeamJersey("Miami Heat", "1980s Era", "1988–1994", JerseyCategory.ERA, eraJerseyUrl("31d308_142381754aef42508255ef95817e3135~mv2.png")),
        TeamJersey("Miami Heat", "1990s Era", "1994–1999", JerseyCategory.ERA, eraJerseyUrl("31d308_a879e2158e3946aca33797441ddb4e2a~mv2.png")),
        TeamJersey("Miami Heat", "2000s Era", "2001–2002", JerseyCategory.ERA, eraJerseyUrl("31d308_f9dafd742c1b44e29e88c6b7db1dfdef~mv2.png")),
        TeamJersey("Miami Heat", "2010s Era", "2010–2012", JerseyCategory.ERA, eraJerseyUrl("31d308_8967337f3c794bc28f487cab0a2bc499~mv2.png")),
        TeamJersey("Miami Heat", "2010s Era", "2017", JerseyCategory.ERA, eraJerseyUrl("31d308_61452c692ef742f3a01f2939fcc4791c~mv2.png"))
    ),
    "MIL" to listOf(
        TeamJersey("Milwaukee Bucks Alternate", "Alternate", "1995–1999", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_e3ca3ceefae5476395c5985010a01797~mv2.png")),
        TeamJersey("Milwaukee Bucks Classic", "Alternate", "2003", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_b150151ecbf5470bbea8e74d17857f58~mv2.png")),
        TeamJersey("Milwaukee Bucks Alternate", "Alternate", "2008–2014", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_aedff8c532584dc8af96c9e6c0da9cad~mv2.png")),
        TeamJersey("Milwaukee Bucks", "1960s Era", "1968–1971", JerseyCategory.ERA, eraJerseyUrl("31d308_fadcda95fd7b4980a78ba7fbfabafd5e~mv2.png")),
        TeamJersey("Milwaukee Bucks", "1970s Era", "1977–1981", JerseyCategory.ERA, eraJerseyUrl("31d308_8def97886c53453d80a29684eb9e75c9~mv2.png")),
        TeamJersey("Milwaukee Bucks", "1980s Era", "1986–1993", JerseyCategory.ERA, eraJerseyUrl("31d308_9da66b9cf71d4f6886f489aedfbbbe09~mv2.png")),
        TeamJersey("Milwaukee Bucks", "1990s Era", "1999–2000", JerseyCategory.ERA, eraJerseyUrl("31d308_3632fbfa024648bf90f25125efe6ed72~mv2.png")),
        TeamJersey("Milwaukee Bucks", "2010s Era", "2010–2014", JerseyCategory.ERA, eraJerseyUrl("31d308_f95b27fe80534c34a1c8d1e97f39d9c7~mv2.png"))
    ),
    "MIN" to listOf(
        TeamJersey("Minnesota Timberwolves Alternate", "Alternate", "1997–2008", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_9ca49513bc764680982b7a6a1ea75978~mv2.png")),
        TeamJersey("Minnesota Timberwolves Europe Alternate", "Alternate", "2007", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_1a998237161a4f8fb34b2fbe64111384~mv2.png")),
        TeamJersey("Minnesota Timberwolves Classic", "Alternate", "2012", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_971dd337ed534d598cdcff6827b2adaf~mv2.png")),
        TeamJersey("Minnesota Timberwolves", "1980s Era", "1989–1996", JerseyCategory.ERA, eraJerseyUrl("31d308_62d5e04263804e739ebea1e0bd764bcc~mv2.png")),
        TeamJersey("Minnesota Timberwolves", "1990s Era", "1996", JerseyCategory.ERA, eraJerseyUrl("31d308_325812d8f285442fbeb5865ac93fc2d6~mv2.png")),
        TeamJersey("Minnesota Timberwolves", "2000s Era", "2008–2010", JerseyCategory.ERA, eraJerseyUrl("31d308_56af7e5ce5f84371b5b2f75f00e31f8d~mv2.png")),
        TeamJersey("Minnesota Timberwolves", "2010s Era", "2014–2017", JerseyCategory.ERA, eraJerseyUrl("31d308_166203d1e5d74c1e91458e1192bf5834~mv2.png")),
        TeamJersey("Minnesota Timberwolves", "2020s Era", "2021–2022", JerseyCategory.ERA, eraJerseyUrl("31d308_a8f35a53d8e54398afcc14214d350edc~mv2.png"))
    ),
    "NOP" to listOf(
        TeamJersey("New Orleans Hornets Alternate", "Alternate", "2004–2005", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_322107a6263443fd8a2b74f67e0fa690~mv2.png")),
        TeamJersey("New Orleans Hornets Mardi Gras Alternate", "Alternate", "2010–2013", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_db1867a65d764541a1ee7be2496feec2~mv2.png")),
        TeamJersey("New Orleans Pelicans Christmas Day Alternate", "Alternate", "2015", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_58a9308375f34204b57dc63a823c90fd~mv2.png")),
        TeamJersey("New Orleans Hornets", "2000s Era", "2002–2003", JerseyCategory.ERA, eraJerseyUrl("31d308_0aa66ccc1945452f941986a3bc6e48e3~mv2.png")),
        TeamJersey("NOLA OKC Hornets", "2000s Era", "2005–2007", JerseyCategory.ERA, eraJerseyUrl("31d308_8f20c273d6f842798770785632659808~mv2.png")),
        TeamJersey("New Orleans Hornets", "2000s Era", "2008–2010", JerseyCategory.ERA, eraJerseyUrl("31d308_0ae8da35a4344371bb3cbd62157c0671~mv2.png")),
        TeamJersey("New Orleans Hornets", "2010s Era", "2011–2013", JerseyCategory.ERA, eraJerseyUrl("31d308_1c980b0dbbe2415293ebee666d824556~mv2.png")),
        TeamJersey("New Orleans Pelicans", "2010s Era", "2014–2017", JerseyCategory.ERA, eraJerseyUrl("31d308_7647f3fe9f6f42f6966c1a717d65de7b~mv2.png"))
    ),
    "NYK" to listOf(
        TeamJersey("New York Knicks Alternate", "Alternate", "1995–1997", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_fe2cf65acbf74fe797d3ca6c8812dd6d~mv2.png")),
        TeamJersey("New York Knicks Hardwood Classic", "Alternate", "2004–2005", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_907043a9d4c840f2881c29d6096463d6~mv2.png")),
        TeamJersey("New York Knicks Hardwood Classic", "Alternate", "2011", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_df6a7d4848ba4789b08964cc9dbaf052~mv2.png")),
        TeamJersey("New York Knicks Home and Road", "1940s Era", "1946–1953", JerseyCategory.ERA, eraJerseyUrl("31d308_50220249ce7740c1aadd9f792a2bd9e1~mv2.png")),
        TeamJersey("New York Knicks Home and Road", "1960s Era", "1962–1965", JerseyCategory.ERA, eraJerseyUrl("31d308_97775f250b1e40edb53205f6e5907300~mv2.png")),
        TeamJersey("New York Knicks Home and Road", "1970s Era", "1978–1979", JerseyCategory.ERA, eraJerseyUrl("31d308_7a5414cad4074cd18960ec2528c3b316~mv2.png")),
        TeamJersey("New York Knicks Home and Road", "1990s Era", "1991–1992", JerseyCategory.ERA, eraJerseyUrl("31d308_7efa328f119e4dd1b925b4252a720200~mv2.png")),
        TeamJersey("New York Knicks Home and Road", "2000s Era", "2001–2006", JerseyCategory.ERA, eraJerseyUrl("31d308_5276c9ba674946c5aa94a7bacf0ab0f7~mv2.png"))
    ),
    "OKC" to listOf(
        TeamJersey("Oklahoma City Thunder Sunset Alternate", "Alternate", "2015–2017", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_95f5adc78c4f4e04a9a7933157593d82~mv2.png")),
        TeamJersey("Oklahoma City Thunder Pride Alternate", "Alternate", "2015–2017", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_807dd638dbaa4007b15b0706ee31384e~mv2.png")),
        TeamJersey("Oklahoma City Thunder Earned Alternate", "Alternate", "2018–2019", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_ae8351de3dc74fc3abdfefde336879d8~mv2.png")),
        TeamJersey("Oklahoma City Thunder Original", "2000s Era", "2008–2014", JerseyCategory.ERA, eraJerseyUrl("31d308_94edde1b24d64456b199e01248b2cdff~mv2.png")),
        TeamJersey("Oklahoma City Thunder Home", "2010s Era", "2014–2017", JerseyCategory.ERA, eraJerseyUrl("31d308_d8519edbb72843e7b3e999d04d542e85~mv2.png")),
        TeamJersey("Oklahoma City Thunder Road", "2010s Era", "2014–2017", JerseyCategory.ERA, eraJerseyUrl("31d308_b9cef2f61df04277853dbf402d17dee3~mv2.png")),
        TeamJersey("Oklahoma City Thunder Association", "2010s Era", "2017–2019", JerseyCategory.ERA, eraJerseyUrl("31d308_0adc52b7163549ceb126b31f8049f8ee~mv2.png"))
    ),
    "ORL" to listOf(
        TeamJersey("Orlando Magic Alternate", "Alternate", "1994–1998", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_fffca3e14ad54c93abc7d00808b243cb~mv2.png")),
        TeamJersey("Orlando Magic Classic", "Alternate", "2003–2004", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_c494f098672b4b3ab0ab341d564d0384~mv2.png")),
        TeamJersey("Orlando Magic Classic", "Alternate", "2009–2010", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_8afefcb97c7a49719614f4fd48a9a5d3~mv2.png")),
        TeamJersey("Orlando Magic", "1980s Era", "1989–1991", JerseyCategory.ERA, eraJerseyUrl("31d308_bacbe749726244f996639a5f3fcbe121~mv2.png")),
        TeamJersey("Orlando Magic", "1990s Era", "1996–1997", JerseyCategory.ERA, eraJerseyUrl("31d308_595bf94e8c504854b7fc1094dc3067d6~mv2.png")),
        TeamJersey("Orlando Magic", "2000s Era", "2003–2008", JerseyCategory.ERA, eraJerseyUrl("31d308_c0bd4138431c4e4fb0ecc7e417fa7155~mv2.png")),
        TeamJersey("Orlando Magic", "2010s Era", "2014–2017", JerseyCategory.ERA, eraJerseyUrl("31d308_8cd2b82bc1ac44bfaf9cc70361728d73~mv2.png")),
        TeamJersey("Orlando Magic", "2020s Era", "2021–2022", JerseyCategory.ERA, eraJerseyUrl("31d308_5a1ce9bdc0b04113b4c81f44c040439a~mv2.png"))
    ),
    "PHI" to listOf(
        TeamJersey("Philadelphia 76ers Alternate", "Alternate", "1993", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_d877c8d2de9e4da48eedef2eeaedca57~mv2.png")),
        TeamJersey("Philadelphia 76ers Alternate", "Alternate", "1999–2000", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_5d8da913528f4b389903f0e24aafb3c2~mv2.png")),
        TeamJersey("Philadelphia 76ers Classic", "Alternate", "2004", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_43bdca05967547e58ed4015274d34557~mv2.png")),
        TeamJersey("Syracuse Nationals", "1940s Era", "1949–1953", JerseyCategory.ERA, eraJerseyUrl("31d308_72137ea0e1d245e6bf2f2691353be42c~mv2.png")),
        TeamJersey("Syracuse Nationals", "1960s Era", "1961–1963", JerseyCategory.ERA, eraJerseyUrl("31d308_ff53a55d5e6a40ffa5ba3ed13f05da7f~mv2.png")),
        TeamJersey("Philadelphia 76ers", "1970s Era", "1970–1971", JerseyCategory.ERA, eraJerseyUrl("31d308_6632974d4d254fe584b3e315648499f8~mv2.png")),
        TeamJersey("Philadelphia 76ers", "1980s Era", "1980–1981", JerseyCategory.ERA, eraJerseyUrl("31d308_2749af5a54f04d8c910722b8b1c317af~mv2.png")),
        TeamJersey("Philadelphia 76ers", "1990s Era", "1991–1994", JerseyCategory.ERA, eraJerseyUrl("31d308_b5d1a5dcdc134e72a3e46bac03220fd1~mv2.png"))
    ),
    "PHX" to listOf(
        TeamJersey("Phoenix Suns", "Alternate", "1994", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_5e580243208a4d0cbd5e61fe2680355c~mv2.png")),
        TeamJersey("Phoenix Suns Classic", "Alternate", "2002–2003", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_0c55d32075304224a9029a818af83a6c~mv2.png")),
        TeamJersey("Phoenix Suns Noche Latina Alternate", "Alternate", "2007", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_b0b3f9ef694243ef9523f80fd2380f0a~mv2.png")),
        TeamJersey("Phoenix Suns", "1960s Era", "1968–1970", JerseyCategory.ERA, eraJerseyUrl("31d308_5e8ba9fde2de4d83b22411dc20ddff0a~mv2.png")),
        TeamJersey("Phoenix Suns", "1980s Era", "1980–1981", JerseyCategory.ERA, eraJerseyUrl("31d308_c4dec468152b4148840ced5e48e14721~mv2.png")),
        TeamJersey("Phoenix Suns-D2000", "1990s Era", "1992", JerseyCategory.ERA, eraJerseyUrl("31d308_747ed89d73d24129a6e05f7302990db3~mv2.png")),
        TeamJersey("Phoenix Suns", "2000s Era", "2001–2002", JerseyCategory.ERA, eraJerseyUrl("31d308_93211fd61a8a45808bd8fbbcc409a534~mv2.png")),
        TeamJersey("Phoenix Suns", "2010s Era", "2010–2013", JerseyCategory.ERA, eraJerseyUrl("31d308_2293067773fb4a1a936231d89a474fb2~mv2.png"))
    ),
    "POR" to listOf(
        TeamJersey("Portland Trail Blazers Classic", "Alternate", "1994", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_a34858592db8466bac1ee6b7acaeb922~mv2.png")),
        TeamJersey("Portland Trail Blazers Alternate", "Alternate", "2002–2010", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_977d818568ac41ea934e192b3c78561a~mv2.png")),
        TeamJersey("Portland Trail Blazers Classic", "Alternate", "2009–2010", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_8aa478114b6044389e95f8e1b975c2f6~mv2.png")),
        TeamJersey("Portland Trail Blazers B Jerseys", "1970s Era", "1970–1971", JerseyCategory.ERA, eraJerseyUrl("31d308_1ae05d2adc5f482a811bc6ab011a2c0b~mv2.png")),
        TeamJersey("Portland Trail Blazers Jerseys", "1970s Era", "1979–1985", JerseyCategory.ERA, eraJerseyUrl("31d308_854e8bdf59ed43479c56b7aa23144e11~mv2.png")),
        TeamJersey("Portland Trail Blazers Jerseys", "1990s Era", "1991–1992", JerseyCategory.ERA, eraJerseyUrl("31d308_0b2b5820d6d3427ab718828022ed9fb4~mv2.png")),
        TeamJersey("Portland Trail Blazers Jerseys", "2000s Era", "2001–2002", JerseyCategory.ERA, eraJerseyUrl("31d308_36549dee65ba4b898f3aae4846d0c854~mv2.png")),
        TeamJersey("Portland Trail Blazers Jerseys", "2010s Era", "2014–2017", JerseyCategory.ERA, eraJerseyUrl("31d308_4cf5517353f84ff1b9ef4bf0ca85d8e2~mv2.png"))
    ),
    "SAC" to listOf(
        TeamJersey("Kansas City-Omaha Kings", "Alternate", "1972–1974", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_7d9319ac2f25424ea6d1a6b5dc56e2eb~mv2.png")),
        TeamJersey("Kansas City Kings", "Alternate", "1978–1981", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_586eed5da52340969b23fe98f574825c~mv2.png")),
        TeamJersey("Sacramento Kings Alternate", "Alternate", "1994–1997", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_98d252be091847a0ac91253cb2e3e1b1~mv2.png")),
        TeamJersey("Rochester Royals", "1940s Era", "1948–1949", JerseyCategory.ERA, eraJerseyUrl("31d308_49d129542743417183fe84a0403579e1~mv2.png")),
        TeamJersey("Cincinnati Royals", "1950s Era", "1957–1960", JerseyCategory.ERA, eraJerseyUrl("31d308_8cf49ba308564fdaa62034e4b099ee2d~mv2.png")),
        TeamJersey("Cincinnati Royals", "1960s Era", "1967–1968", JerseyCategory.ERA, eraJerseyUrl("31d308_fb1b05fa359a4275a48a4728e5b90949~mv2.png")),
        TeamJersey("Sacramento Kings", "1980s Era", "1985–1986", JerseyCategory.ERA, eraJerseyUrl("31d308_f0644a19764b49f39835ac490488a04a~mv2.png")),
        TeamJersey("Sacramento Kings", "1990s Era", "1994–1999", JerseyCategory.ERA, eraJerseyUrl("31d308_aab982ebc1ff47b5bf663dc8746d9899~mv2.png"))
    ),
    "SAS" to listOf(
        TeamJersey("San Antonio Spurs Classic", "Alternate", "1996–1997", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_52690f861f384cec85f187397975af52~mv2.png")),
        TeamJersey("San Antonio Spurs Classic", "Alternate", "2003–2004", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_dbc754be39cb461bbd58d52b33b5431a~mv2.png")),
        TeamJersey("San Antonio Spurs Noche Latina Alternate", "Alternate", "2008–2009", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_ad5da07ba99d40f8aae5a865a8ada9cc~mv2.png")),
        TeamJersey("Dallas Capparals", "1960s Era", "1967–1969", JerseyCategory.ERA, eraJerseyUrl("31d308_3cf2faba38f540cebbae9919377fb359~mv2.png")),
        TeamJersey("San Antonio Spurs", "1970s Era", "1976–1977", JerseyCategory.ERA, eraJerseyUrl("31d308_1693cf4714254934ab59293a64bf7676~mv2.png")),
        TeamJersey("San Antonio Spurs", "1980s Era", "1986–1989", JerseyCategory.ERA, eraJerseyUrl("31d308_2d8d2a2fc74c42058a5a1edd034ffbf9~mv2.png")),
        TeamJersey("San Antonio Spurs", "1990s Era", "1996–1997", JerseyCategory.ERA, eraJerseyUrl("31d308_07fe5e340248429e937d490c41ca5848~mv2.png")),
        TeamJersey("San Antonio Spurs", "2010s Era", "2010–2014", JerseyCategory.ERA, eraJerseyUrl("31d308_2aebb1e2eded4056aa01369b3ed60b46~mv2.png"))
    ),
    "TOR" to listOf(
        TeamJersey("Toronto Raptors Classic", "Alternate", "1996–1997", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_13709842bcf545c38e2010e92a6812b2~mv2.png")),
        TeamJersey("Toronto Raptors Alternate", "Alternate", "2003–2004", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_33b6acb46da4405594941e816a6fddb0~mv2.png")),
        TeamJersey("Toronto Raptors Alternate", "Alternate", "2008–2010", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_0af4a8d100174e9b9f3712fa8e07b08b~mv2.png")),
        TeamJersey("Toronto Raptors-", "1990s Era", "1995–1996", JerseyCategory.ERA, eraJerseyUrl("31d308_56fc2e3ee93c4d839c42803e23a45f7e~mv2.png")),
        TeamJersey("Toronto Raptors", "2000s Era", "2001–2002", JerseyCategory.ERA, eraJerseyUrl("31d308_387145bf0b034c67b66340a4810b9fd9~mv2.png")),
        TeamJersey("Toronto Raptors", "2010s Era", "2010–2014", JerseyCategory.ERA, eraJerseyUrl("31d308_70e4e30710ad4804b104d1ffe67dca97~mv2.png")),
        TeamJersey("Toronto Raptors", "2010s Era", "2017–2020", JerseyCategory.ERA, eraJerseyUrl("31d308_d54b612f4e79466ebadc36ad2e9d3ef2~mv2.png"))
    ),
    "UTA" to listOf(
        TeamJersey("Utah Jazz SPD Alternate", "Alternate", "1985–1986", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_cc7889f736d34dc1b1a7511426cfaa74~mv2.png")),
        TeamJersey("Utah Jazz Alternate", "Alternate", "1998–2004", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_1b87fe1d76794a7992d547042b4aa6ec~mv2.png")),
        TeamJersey("Utah Jazz Classic", "Alternate", "2004", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_85d18d164b9b4679b8c215112c3388cd~mv2.png")),
        TeamJersey("New Orleans Jazz", "1970s Era", "1974–1975", JerseyCategory.ERA, eraJerseyUrl("31d308_4fa6bc679fba4f899bcccd86a92e6a2f~mv2.png")),
        TeamJersey("Utah Jazz", "1980s Era", "1984–1986", JerseyCategory.ERA, eraJerseyUrl("31d308_4b1273ea6f57479fa6ec60f9fa4a5ec3~mv2.png")),
        TeamJersey("Utah Jazz", "1990s Era", "1996–2004", JerseyCategory.ERA, eraJerseyUrl("31d308_80c25a4685b84f0393cd971eb7f5d35d~mv2.png")),
        TeamJersey("Utah Jazz", "2010s Era", "2010–2014", JerseyCategory.ERA, eraJerseyUrl("31d308_236e40f0fb3145beb521443d905b89f8~mv2.png")),
        TeamJersey("Utah Jazz", "2020s Era", "2021–2022", JerseyCategory.ERA, eraJerseyUrl("31d308_3afe5fa26fe543f081be90fa0c58ff05~mv2.png"))
    ),
    "WAS" to listOf(
        TeamJersey("Washington Bullets Classic", "Alternate", "1992", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_e75b740354ce4ef4aebf25927589c563~mv2.png")),
        TeamJersey("Washington Wizards Classic", "Alternate", "2003", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_3ebbd9fd705947319022c075c4c8c091~mv2.png")),
        TeamJersey("Washington Wizards Classic", "Alternate", "2008–2009", JerseyCategory.CLASSIC_ALTERNATE, eraJerseyUrl("31d308_8574a06a6ab5403bb735707379b88a20~mv2.png")),
        TeamJersey("Chicago Packers", "1960s Era", "1961–1962", JerseyCategory.ERA, eraJerseyUrl("31d308_2e8b8c870e0d4a35a5502bbabfc820a0~mv2.png")),
        TeamJersey("Baltimore Bullets", "1970s Era", "1970–1971", JerseyCategory.ERA, eraJerseyUrl("31d308_eec66f9f7a2f4cd5827e88517705c27d~mv2.png")),
        TeamJersey("Washington Bullets", "1980s Era", "1980–1981", JerseyCategory.ERA, eraJerseyUrl("31d308_0777e0f582a049088e5d1a0e3ba36cff~mv2.png")),
        TeamJersey("Washington Bullets", "1990s Era", "1990–1997", JerseyCategory.ERA, eraJerseyUrl("31d308_bd92650e2ab84aefaf5e17c4a1eca480~mv2.png")),
        TeamJersey("Washington Wizards", "2000s Era", "2001–2002", JerseyCategory.ERA, eraJerseyUrl("31d308_3a67329df3304a66a404a718043794f8~mv2.png"))
    )
)

fun getTeamJerseys(abbreviation: String): List<TeamJersey> {
    val key = normalizeTeamAbbrForJerseys(abbreviation)
    val current = TEAM_NBA_UNIFORMS[key]?.let { cfg ->
        buildList {
            add(TeamJersey("Association Edition", "Home", "Current", JerseyCategory.CURRENT, nbaUniformUrl(2026, cfg.folder, key, "AE")))
            add(TeamJersey("Icon Edition", "Away", "Current", JerseyCategory.CURRENT, nbaUniformUrl(2026, cfg.folder, key, "IE")))
            add(TeamJersey("Statement Edition", "Alternate", "Current", JerseyCategory.CURRENT, nbaUniformUrl(2026, cfg.folder, key, "SE")))
            add(TeamJersey("City Edition", "Alternate", "Current", JerseyCategory.CURRENT, nbaUniformUrl(2026, cfg.folder, key, "CE")))
            cfg.classicYear?.let { year ->
                add(TeamJersey("Classic Edition", "Throwback", "${year - 1}–$year", JerseyCategory.CURRENT, nbaUniformUrl(year, cfg.folder, key, "CLE")))
            }
        }
    }.orEmpty()
    val historical = TEAM_HISTORICAL_JERSEYS[key].orEmpty()
    return current + historical
}

private fun normalizeTeamAbbrForJerseys(raw: String): String {
    return when (raw.uppercase()) {
        "GS" -> "GSW"
        "NO" -> "NOP"
        "NY" -> "NYK"
        "SA" -> "SAS"
        "UTAH" -> "UTA"
        "WSH" -> "WAS"
        "PHO" -> "PHX"
        "BRK" -> "BKN"
        "CHO" -> "CHA"
        else -> raw.uppercase()
    }
}
