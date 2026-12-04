package com.basketbol.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.basketbol.app.ConferenceStandings
import com.basketbol.app.StandingsEntry
import com.basketbol.app.StandingsGroup
import com.basketbol.app.StandingsStat
import com.basketbol.app.StandingsTeam
import com.basketbol.app.sortStandingsEntries
import com.basketbol.app.ui.theme.BasketbolTheme

internal fun computeNbaCupSeeds(conference: ConferenceStandings?): List<StandingsEntry> {
    if (conference == null || conference.children.isEmpty()) return emptyList()

    fun StandingsEntry.statVal(name: String): Double {
        val s = stats.find { it.name == name } ?: return 0.0
        return s.value ?: s.displayValue.toDoubleOrNull() ?: 0.0
    }

    val sortedGroups = conference.children.map { sortStandingsEntries(it.standings?.entries.orEmpty()) }
    val groupWinners = sortedGroups.mapNotNull { it.firstOrNull() }
        .sortedWith(
            compareBy<StandingsEntry>(
                { -it.statVal("winPercent") },
                { -it.statVal("pointDifferential") },
                { -it.statVal("wins") }
            )
        )

    val wildCard = sortedGroups.mapNotNull { it.getOrNull(1) }
        .maxWithOrNull(
            compareBy<StandingsEntry>(
                { it.statVal("winPercent") },
                { it.statVal("pointDifferential") },
                { it.statVal("wins") }
            )
        )

    return (groupWinners + listOfNotNull(wildCard)).take(4)
}

@Composable
fun NbaCupBracketSection(
    cupConferences: List<ConferenceStandings>,
    modifier: Modifier = Modifier
) {
    val westConf = cupConferences.find { it.name.contains("West", ignoreCase = true) }
        ?: cupConferences.getOrNull(1)
    val eastConf = cupConferences.find { it.name.contains("East", ignoreCase = true) }
        ?: cupConferences.getOrNull(0)

    val westSeeds = computeNbaCupSeeds(westConf)
    val eastSeeds = computeNbaCupSeeds(eastConf)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = "NBA CUP BRACKET",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: WEST Quarterfinals -> Semifinals
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "WEST",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                        QuarterfinalPair(
                            topTeam = westSeeds.getOrNull(0),
                            topSeed = 1,
                            bottomTeam = westSeeds.getOrNull(3),
                            bottomSeed = 4
                        )
                        QuarterfinalPair(
                            topTeam = westSeeds.getOrNull(1),
                            topSeed = 2,
                            bottomTeam = westSeeds.getOrNull(2),
                            bottomSeed = 3
                        )
                    }
                    BracketConnector(
                        width = 18.dp,
                        height = 176.dp,
                        leftToRight = true,
                        lineColor = MaterialTheme.colorScheme.outline
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(86.dp)) {
                        BracketEmptyNode(label = "SF 1")
                        BracketEmptyNode(label = "SF 2")
                    }
                }
            }

            BracketConnector(
                width = 18.dp,
                height = 130.dp,
                leftToRight = true,
                lineColor = MaterialTheme.colorScheme.outline
            )

            // Center: Championship Trophy + Finalists
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 6.dp)
            ) {
                Text(
                    text = "CHAMPIONSHIP",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BracketEmptyNode(label = "WEST")
                    BracketEmptyNode(label = "EAST")
                }
                Spacer(modifier = Modifier.height(12.dp))
                Icon(
                    imageVector = Icons.Outlined.EmojiEvents,
                    contentDescription = "NBA Cup Trophy",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp)
                )
            }

            BracketConnector(
                width = 18.dp,
                height = 130.dp,
                leftToRight = false,
                lineColor = MaterialTheme.colorScheme.outline
            )

            // Right: EAST Semifinals <- Quarterfinals
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "EAST",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(verticalArrangement = Arrangement.spacedBy(86.dp)) {
                        BracketEmptyNode(label = "SF 1")
                        BracketEmptyNode(label = "SF 2")
                    }
                    BracketConnector(
                        width = 18.dp,
                        height = 176.dp,
                        leftToRight = false,
                        lineColor = MaterialTheme.colorScheme.outline
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                        QuarterfinalPair(
                            topTeam = eastSeeds.getOrNull(0),
                            topSeed = 1,
                            bottomTeam = eastSeeds.getOrNull(3),
                            bottomSeed = 4
                        )
                        QuarterfinalPair(
                            topTeam = eastSeeds.getOrNull(1),
                            topSeed = 2,
                            bottomTeam = eastSeeds.getOrNull(2),
                            bottomSeed = 3
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PlayoffBracketSection(
    conferences: List<ConferenceStandings>,
    modifier: Modifier = Modifier
) {
    val eastConf = conferences.find { it.name.contains("East", ignoreCase = true) }
        ?: conferences.getOrNull(0)
    val westConf = conferences.find { it.name.contains("West", ignoreCase = true) }
        ?: conferences.getOrNull(1)

    val westSeeds = sortStandingsEntries(westConf?.standings?.entries.orEmpty()).take(8)
    val eastSeeds = sortStandingsEntries(eastConf?.standings?.entries.orEmpty()).take(8)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = "PROJECTED FROM CURRENT STANDINGS",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: WEST 1st Round -> Conf Semis -> Conf Finals
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "WEST",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        PlayoffMatchupCard(westSeeds.getOrNull(0), 1, westSeeds.getOrNull(7), 8)
                        PlayoffMatchupCard(westSeeds.getOrNull(3), 4, westSeeds.getOrNull(4), 5)
                        PlayoffMatchupCard(westSeeds.getOrNull(2), 3, westSeeds.getOrNull(5), 6)
                        PlayoffMatchupCard(westSeeds.getOrNull(1), 2, westSeeds.getOrNull(6), 7)
                    }
                    BracketConnector(
                        width = 16.dp,
                        height = 292.dp,
                        leftToRight = true,
                        lineColor = MaterialTheme.colorScheme.outline
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(86.dp)) {
                        BracketEmptyNode(label = "WCSF 1")
                        BracketEmptyNode(label = "WCSF 2")
                    }
                    BracketConnector(
                        width = 16.dp,
                        height = 146.dp,
                        leftToRight = true,
                        lineColor = MaterialTheme.colorScheme.outline
                    )
                    BracketEmptyNode(label = "WCF")
                }
            }

            BracketConnector(
                width = 16.dp,
                height = 60.dp,
                leftToRight = true,
                lineColor = MaterialTheme.colorScheme.outline
            )

            // Center: NBA Finals
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 6.dp)
            ) {
                Text(
                    text = "NBA FINALS",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(10.dp))
                Icon(
                    imageVector = Icons.Outlined.EmojiEvents,
                    contentDescription = "NBA Finals Trophy",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BracketEmptyNode(label = "WEST")
                    BracketEmptyNode(label = "EAST")
                }
            }

            BracketConnector(
                width = 16.dp,
                height = 60.dp,
                leftToRight = false,
                lineColor = MaterialTheme.colorScheme.outline
            )

            // Right: EAST Conf Finals <- Conf Semis <- 1st Round
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "EAST",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BracketEmptyNode(label = "ECF")
                    BracketConnector(
                        width = 16.dp,
                        height = 146.dp,
                        leftToRight = false,
                        lineColor = MaterialTheme.colorScheme.outline
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(86.dp)) {
                        BracketEmptyNode(label = "ECSF 1")
                        BracketEmptyNode(label = "ECSF 2")
                    }
                    BracketConnector(
                        width = 16.dp,
                        height = 292.dp,
                        leftToRight = false,
                        lineColor = MaterialTheme.colorScheme.outline
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        PlayoffMatchupCard(eastSeeds.getOrNull(0), 1, eastSeeds.getOrNull(7), 8)
                        PlayoffMatchupCard(eastSeeds.getOrNull(3), 4, eastSeeds.getOrNull(4), 5)
                        PlayoffMatchupCard(eastSeeds.getOrNull(2), 3, eastSeeds.getOrNull(5), 6)
                        PlayoffMatchupCard(eastSeeds.getOrNull(1), 2, eastSeeds.getOrNull(6), 7)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuarterfinalPair(
    topTeam: StandingsEntry?,
    topSeed: Int,
    bottomTeam: StandingsEntry?,
    bottomSeed: Int
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        BracketTeamNode(entry = topTeam, seed = topSeed)
        BracketTeamNode(entry = bottomTeam, seed = bottomSeed)
    }
}

@Composable
private fun BracketTeamNode(
    entry: StandingsEntry?,
    seed: Int
) {
    Column(
        modifier = Modifier
            .width(68.dp)
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = MaterialTheme.shapes.small
            )
            .padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val logo = entry?.team?.logos?.firstOrNull()?.href.orEmpty()
        if (logo.isNotEmpty()) {
            AsyncImage(
                model = logo,
                contentDescription = entry?.team?.displayName,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(3.dp))
        }
        Text(
            text = entry?.team?.abbreviation?.ifEmpty { "TBD" } ?: "TBD",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            text = "#$seed",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PlayoffMatchupCard(
    topTeam: StandingsEntry?,
    topSeed: Int,
    bottomTeam: StandingsEntry?,
    bottomSeed: Int
) {
    Column(
        modifier = Modifier
            .width(96.dp)
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = MaterialTheme.shapes.small
            )
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        PlayoffMiniTeamRow(entry = topTeam, seed = topSeed)
        PlayoffMiniTeamRow(entry = bottomTeam, seed = bottomSeed)
    }
}

@Composable
private fun PlayoffMiniTeamRow(
    entry: StandingsEntry?,
    seed: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = "$seed",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(12.dp)
        )
        val logo = entry?.team?.logos?.firstOrNull()?.href.orEmpty()
        if (logo.isNotEmpty()) {
            AsyncImage(
                model = logo,
                contentDescription = entry?.team?.displayName,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(16.dp)
            )
        }
        Text(
            text = entry?.team?.abbreviation?.ifEmpty { "TBD" } ?: "TBD",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun BracketEmptyNode(label: String) {
    Box(
        modifier = Modifier
            .width(60.dp)
            .height(48.dp)
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = MaterialTheme.shapes.small
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun BracketConnector(
    width: Dp,
    height: Dp,
    leftToRight: Boolean,
    lineColor: Color
) {
    Canvas(
        modifier = Modifier
            .width(width)
            .height(height)
    ) {
        val w = size.width
        val h = size.height
        val topY = h * 0.25f
        val bottomY = h * 0.75f
        val midY = h * 0.5f
        val midX = w * 0.5f
        val stroke = 1.dp.toPx()

        if (leftToRight) {
            drawLine(lineColor, Offset(0f, topY), Offset(midX, topY), strokeWidth = stroke)
            drawLine(lineColor, Offset(0f, bottomY), Offset(midX, bottomY), strokeWidth = stroke)
            drawLine(lineColor, Offset(midX, topY), Offset(midX, bottomY), strokeWidth = stroke)
            drawLine(lineColor, Offset(midX, midY), Offset(w, midY), strokeWidth = stroke)
        } else {
            drawLine(lineColor, Offset(w, topY), Offset(midX, topY), strokeWidth = stroke)
            drawLine(lineColor, Offset(w, bottomY), Offset(midX, bottomY), strokeWidth = stroke)
            drawLine(lineColor, Offset(midX, topY), Offset(midX, bottomY), strokeWidth = stroke)
            drawLine(lineColor, Offset(midX, midY), Offset(0f, midY), strokeWidth = stroke)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BracketsPreview() {
    fun entry(abbr: String, seed: Int, winPct: Double) = StandingsEntry(
        team = StandingsTeam(id = "$abbr$seed", displayName = abbr, abbreviation = abbr),
        stats = listOf(
            StandingsStat("playoffSeed", "$seed", seed.toDouble()),
            StandingsStat("winPercent", "$winPct", winPct),
            StandingsStat("pointDifferential", "+12", 12.0),
            StandingsStat("wins", "3", 3.0)
        )
    )

    val east = ConferenceStandings(
        name = "Eastern Conference",
        standings = StandingsGroup(
            entries = listOf(
                entry("DET", 1, 0.75), entry("ATL", 2, 0.70), entry("PHI", 3, 0.68), entry("BOS", 4, 0.65),
                entry("NYK", 5, 0.60), entry("CLE", 6, 0.58), entry("ORL", 7, 0.55), entry("MIA", 8, 0.52)
            )
        ),
        children = listOf(
            ConferenceStandings("Group A", StandingsGroup(listOf(entry("DET", 1, 0.75), entry("BOS", 2, 0.75)))),
            ConferenceStandings("Group B", StandingsGroup(listOf(entry("ATL", 1, 0.75)))),
            ConferenceStandings("Group C", StandingsGroup(listOf(entry("PHI", 1, 0.75))))
        )
    )
    val west = ConferenceStandings(
        name = "Western Conference",
        standings = StandingsGroup(
            entries = listOf(
                entry("DAL", 1, 0.78), entry("POR", 2, 0.72), entry("MEM", 3, 0.69), entry("SAS", 4, 0.66),
                entry("OKC", 5, 0.62), entry("DEN", 6, 0.59), entry("LAL", 7, 0.56), entry("GSW", 8, 0.53)
            )
        ),
        children = listOf(
            ConferenceStandings("Group A", StandingsGroup(listOf(entry("DAL", 1, 0.75), entry("SAS", 2, 0.75)))),
            ConferenceStandings("Group B", StandingsGroup(listOf(entry("POR", 1, 0.75)))),
            ConferenceStandings("Group C", StandingsGroup(listOf(entry("MEM", 1, 0.75))))
        )
    )

    BasketbolTheme {
        Column(modifier = Modifier.background(MaterialTheme.colorScheme.background)) {
            NbaCupBracketSection(cupConferences = listOf(east, west))
            PlayoffBracketSection(conferences = listOf(east, west))
        }
    }
}
