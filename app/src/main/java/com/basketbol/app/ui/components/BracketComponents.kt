package com.basketbol.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.basketbol.app.BracketMatchup
import com.basketbol.app.BracketTeamSlot
import com.basketbol.app.ConferenceStandings
import com.basketbol.app.NbaEvent
import com.basketbol.app.PH_TIME_ZONE
import com.basketbol.app.PlayInConferenceState
import com.basketbol.app.PlayoffConferenceState
import com.basketbol.app.R
import com.basketbol.app.StandingsEntry
import com.basketbol.app.StandingsGroup
import com.basketbol.app.StandingsStat
import com.basketbol.app.StandingsTeam
import com.basketbol.app.resolveNbaCupBracket
import com.basketbol.app.resolvePlayoffBracket
import com.basketbol.app.sortStandingsEntries
import com.basketbol.app.ui.theme.BasketbolMotion
import com.basketbol.app.ui.theme.BasketbolTheme
import java.util.TimeZone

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
    events: List<NbaEvent> = emptyList(),
    timeZone: TimeZone = PH_TIME_ZONE,
    onTeamClick: (BracketTeamSlot) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val bracket = remember(cupConferences, events, timeZone.id) {
        resolveNbaCupBracket(cupConferences, events, timeZone)
    }
    val lineColor = MaterialTheme.colorScheme.outlineVariant

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Championship centerpiece
        ChampionshipShowcaseCard(
            title = "NBA CUP CHAMPIONSHIP",
            subtitle = "Single-elimination knockout",
            accentColor = Color(0xFFC9A46B),
            matchup = bracket.championship,
            champion = bracket.champion,
            leftFallback = "WEST\nCHAMP",
            rightFallback = "EAST\nCHAMP",
            onTeamClick = onTeamClick,
            trophy = {
                NbaCupTrophyIcon(
                    modifier = Modifier.size(width = 46.dp, height = 72.dp)
                )
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // West Knockout Path
        ConferenceBracketBlock(
            title = "Western Conference",
            icon = { WestConferenceIcon(modifier = Modifier.size(18.dp)) },
            qf1 = bracket.westQf1,
            qf2 = bracket.westQf2,
            semifinal = bracket.westSemifinal,
            semiTitle = "WEST SEMIFINAL",
            lineColor = lineColor,
            onTeamClick = onTeamClick
        )

        Spacer(modifier = Modifier.height(16.dp))

        // East Knockout Path
        ConferenceBracketBlock(
            title = "Eastern Conference",
            icon = { EastConferenceIcon(modifier = Modifier.size(18.dp)) },
            qf1 = bracket.eastQf1,
            qf2 = bracket.eastQf2,
            semifinal = bracket.eastSemifinal,
            semiTitle = "EAST SEMIFINAL",
            lineColor = lineColor,
            onTeamClick = onTeamClick
        )
    }
}

@Composable
private fun ConferenceBracketBlock(
    title: String,
    icon: @Composable () -> Unit,
    qf1: BracketMatchup,
    qf2: BracketMatchup,
    semifinal: BracketMatchup,
    semiTitle: String,
    lineColor: Color,
    onTeamClick: (BracketTeamSlot) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            icon()
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BracketMatchupCard(
                matchup = qf1,
                roundLabel = "QF 1",
                onTeamClick = onTeamClick,
                modifier = Modifier.weight(1f)
            )
            BracketMatchupCard(
                matchup = qf2,
                roundLabel = "QF 2",
                onTeamClick = onTeamClick,
                modifier = Modifier.weight(1f)
            )
        }

        VerticalBracketConnector(
            pointDown = true,
            lineColor = lineColor,
            modifier = Modifier
                .fillMaxWidth()
                .height(20.dp)
        )

        BracketMatchupCard(
            matchup = semifinal,
            roundLabel = semiTitle,
            onTeamClick = onTeamClick,
            modifier = Modifier.fillMaxWidth(0.76f)
        )
    }
}

private enum class PlayoffViewMode(val label: String) {
    FINALS("Finals"),
    WEST("West"),
    EAST("East")
}

@Composable
fun PlayoffBracketSection(
    conferences: List<ConferenceStandings>,
    events: List<NbaEvent> = emptyList(),
    timeZone: TimeZone = PH_TIME_ZONE,
    onTeamClick: (BracketTeamSlot) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val bracket = remember(conferences, events, timeZone.id) {
        resolvePlayoffBracket(conferences, events, timeZone)
    }
    var selectedView by remember { mutableStateOf(PlayoffViewMode.FINALS) }
    val lineColor = MaterialTheme.colorScheme.outlineVariant

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Sub-navigation pill bar: Finals | West | East
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            PlayoffViewMode.entries.forEach { mode ->
                val isSelected = mode == selectedView
                val pillBg by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    animationSpec = tween(
                        durationMillis = BasketbolMotion.DURATION_MICRO,
                        easing = BasketbolMotion.StandardEmphasized
                    ),
                    label = "playoff_subtab_bg"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(11.dp))
                        .background(pillBg)
                        .clickable { selectedView = mode }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mode.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (selectedView) {
            PlayoffViewMode.FINALS -> {
                ChampionshipShowcaseCard(
                    title = "NBA FINALS",
                    subtitle = if (bracket.isProjected) "Projected from current standings" else "Best of 7",
                    accentColor = Color(0xFFD5A843),
                    matchup = bracket.finals,
                    champion = bracket.champion,
                    leftFallback = "WEST\nCHAMP",
                    rightFallback = "EAST\nCHAMP",
                    onTeamClick = onTeamClick,
                    trophy = {
                        NbaChampionshipTrophyIcon(
                            modifier = Modifier.size(width = 48.dp, height = 74.dp)
                        )
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                BracketRoundHeading(title = "CONFERENCE FINALS")
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BracketMatchupCard(
                        matchup = bracket.west.confFinals,
                        roundLabel = "WEST FINALS",
                        onTeamClick = onTeamClick,
                        modifier = Modifier.weight(1f)
                    )
                    BracketMatchupCard(
                        matchup = bracket.east.confFinals,
                        roundLabel = "EAST FINALS",
                        onTeamClick = onTeamClick,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                BracketRoundHeading(title = "CONFERENCE SEMIFINALS")
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BracketMatchupCard(
                            matchup = bracket.west.semi1,
                            roundLabel = "WCSF 1",
                            onTeamClick = onTeamClick,
                            modifier = Modifier.fillMaxWidth()
                        )
                        BracketMatchupCard(
                            matchup = bracket.west.semi2,
                            roundLabel = "WCSF 2",
                            onTeamClick = onTeamClick,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BracketMatchupCard(
                            matchup = bracket.east.semi1,
                            roundLabel = "ECSF 1",
                            onTeamClick = onTeamClick,
                            modifier = Modifier.fillMaxWidth()
                        )
                        BracketMatchupCard(
                            matchup = bracket.east.semi2,
                            roundLabel = "ECSF 2",
                            onTeamClick = onTeamClick,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ConferenceJumpCard(
                        label = "West Bracket",
                        icon = { WestConferenceIcon(modifier = Modifier.size(18.dp)) },
                        onClick = { selectedView = PlayoffViewMode.WEST },
                        modifier = Modifier.weight(1f)
                    )
                    ConferenceJumpCard(
                        label = "East Bracket",
                        icon = { EastConferenceIcon(modifier = Modifier.size(18.dp)) },
                        onClick = { selectedView = PlayoffViewMode.EAST },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            PlayoffViewMode.WEST -> {
                ConferencePlayoffTree(
                    conferenceTitle = "Western Conference",
                    conferenceShort = "WEST",
                    icon = { WestConferenceIcon(modifier = Modifier.size(20.dp)) },
                    state = bracket.west,
                    isProjected = bracket.isProjected,
                    lineColor = lineColor,
                    onTeamClick = onTeamClick
                )
            }

            PlayoffViewMode.EAST -> {
                ConferencePlayoffTree(
                    conferenceTitle = "Eastern Conference",
                    conferenceShort = "EAST",
                    icon = { EastConferenceIcon(modifier = Modifier.size(20.dp)) },
                    state = bracket.east,
                    isProjected = bracket.isProjected,
                    lineColor = lineColor,
                    onTeamClick = onTeamClick
                )
            }
        }
    }
}

@Composable
private fun ConferenceJumpCard(
    label: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            icon()
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = PhosphorIcons.CaretRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun ConferencePlayoffTree(
    conferenceTitle: String,
    conferenceShort: String,
    icon: @Composable () -> Unit,
    state: PlayoffConferenceState,
    isProjected: Boolean,
    lineColor: Color,
    onTeamClick: (BracketTeamSlot) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                icon()
                Text(
                    text = conferenceTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            if (isProjected) {
                Text(
                    text = "PROJECTED",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Play-In Tournament
        BracketRoundHeading(title = "PLAY-IN TOURNAMENT")
        Spacer(modifier = Modifier.height(8.dp))
        PlayInSection(playIn = state.playIn, onTeamClick = onTeamClick)

        Spacer(modifier = Modifier.height(16.dp))

        // First Round (Top-down natural progression)
        BracketRoundHeading(title = "FIRST ROUND")
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BracketMatchupCard(
                    matchup = state.r1_1v8,
                    roundLabel = "1 vs 8",
                    onTeamClick = onTeamClick,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                BracketMatchupCard(
                    matchup = state.r1_4v5,
                    roundLabel = "4 vs 5",
                    onTeamClick = onTeamClick,
                    modifier = Modifier.fillMaxWidth()
                )
                VerticalStemConnector(
                    lineColor = lineColor,
                    modifier = Modifier.height(14.dp)
                )
                BracketMatchupCard(
                    matchup = state.semi1,
                    roundLabel = "${conferenceShort.first()}CSF 1",
                    onTeamClick = onTeamClick,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BracketMatchupCard(
                    matchup = state.r1_3v6,
                    roundLabel = "3 vs 6",
                    onTeamClick = onTeamClick,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                BracketMatchupCard(
                    matchup = state.r1_2v7,
                    roundLabel = "2 vs 7",
                    onTeamClick = onTeamClick,
                    modifier = Modifier.fillMaxWidth()
                )
                VerticalStemConnector(
                    lineColor = lineColor,
                    modifier = Modifier.height(14.dp)
                )
                BracketMatchupCard(
                    matchup = state.semi2,
                    roundLabel = "${conferenceShort.first()}CSF 2",
                    onTeamClick = onTeamClick,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        VerticalBracketConnector(
            pointDown = true,
            lineColor = lineColor,
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
        )

        BracketMatchupCard(
            matchup = state.confFinals,
            roundLabel = "$conferenceShort FINALS",
            onTeamClick = onTeamClick,
            modifier = Modifier.fillMaxWidth(0.76f)
        )
    }
}

@Composable
private fun PlayInSection(
    playIn: PlayInConferenceState,
    onTeamClick: (BracketTeamSlot) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BracketMatchupCard(
                matchup = playIn.game78,
                roundLabel = "7 vs 8 · #7 Seed",
                onTeamClick = onTeamClick,
                modifier = Modifier.weight(1f)
            )
            BracketMatchupCard(
                matchup = playIn.game910,
                roundLabel = "9 vs 10 · Elimination",
                onTeamClick = onTeamClick,
                modifier = Modifier.weight(1f)
            )
        }
        if (playIn.game8thSeed.top != null || playIn.game8thSeed.bottom != null) {
            BracketMatchupCard(
                matchup = playIn.game8thSeed,
                roundLabel = "8th Seed Game",
                onTeamClick = onTeamClick,
                modifier = Modifier.fillMaxWidth(0.76f)
            )
        }
    }
}

@Composable
private fun BracketRoundHeading(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        letterSpacing = 0.6.sp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
    )
}

@Composable
private fun BracketMatchupCard(
    matchup: BracketMatchup,
    roundLabel: String = "",
    onTeamClick: (BracketTeamSlot) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(14.dp)
    val showStatus = matchup.statusText.isNotEmpty() &&
        (matchup.isLive || matchup.isCompleted || matchup.top?.scoreOrWins != null)

    Column(
        modifier = modifier
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = 1.dp,
                color = if (matchup.isLive) {
                    MaterialTheme.colorScheme.tertiary.copy(alpha = 0.6f)
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                },
                shape = cardShape
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (roundLabel.isNotEmpty() || matchup.isLive) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (roundLabel.isNotEmpty()) {
                    Text(
                        text = roundLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (matchup.isLive) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .background(MaterialTheme.colorScheme.tertiary, CircleShape)
                        )
                        Text(
                            text = "LIVE",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }
        }

        BracketTeamRow(slot = matchup.top, onClick = onTeamClick)
        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )
        BracketTeamRow(slot = matchup.bottom, onClick = onTeamClick)

        if (showStatus) {
            Text(
                text = matchup.statusText,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                fontWeight = if (matchup.isLive) FontWeight.Bold else FontWeight.Medium,
                color = if (matchup.isLive) {
                    MaterialTheme.colorScheme.tertiary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 1.dp)
            )
        }
    }
}

@Composable
private fun BracketTeamRow(
    slot: BracketTeamSlot?,
    onClick: (BracketTeamSlot) -> Unit
) {
    val contentAlpha = if (slot?.isEliminated == true) 0.45f else 1f
    val tappableSlot = slot?.takeIf { it.id.isNotBlank() || it.abbreviation != "TBD" }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .then(
                if (tappableSlot != null) Modifier.clickable { onClick(tappableSlot) } else Modifier
            )
            .alpha(contentAlpha)
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (slot?.seed != null) {
            Text(
                text = "${slot.seed}",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(14.dp)
            )
        }
        val logo = slot?.logo.orEmpty()
        if (logo.isNotEmpty()) {
            AsyncImage(
                model = logo,
                contentDescription = slot?.displayName,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = slot?.abbreviation?.ifEmpty { "TBD" } ?: "TBD",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (slot?.isWinner == true) FontWeight.Bold else FontWeight.SemiBold,
            color = if (slot == null) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.onBackground
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (slot?.scoreOrWins != null) {
            Text(
                text = slot.scoreOrWins,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (slot.isWinner) FontWeight.Bold else FontWeight.Medium,
                color = if (slot.isWinner) {
                    MaterialTheme.colorScheme.onBackground
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                textAlign = TextAlign.End
            )
        }
    }
}

@Composable
private fun ChampionshipShowcaseCard(
    title: String,
    subtitle: String,
    accentColor: Color,
    matchup: BracketMatchup,
    champion: BracketTeamSlot?,
    leftFallback: String,
    rightFallback: String,
    onTeamClick: (BracketTeamSlot) -> Unit,
    trophy: @Composable () -> Unit
) {
    val cardShape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = 1.dp,
                color = accentColor.copy(alpha = 0.55f),
                shape = cardShape
            )
            .padding(horizontal = 14.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            letterSpacing = 0.5.sp
        )
        if (subtitle.isNotEmpty()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChampionshipFinalistNode(
                slot = matchup.top,
                fallbackLabel = leftFallback,
                onTeamClick = onTeamClick
            )
            trophy()
            ChampionshipFinalistNode(
                slot = matchup.bottom,
                fallbackLabel = rightFallback,
                onTeamClick = onTeamClick
            )
        }
        if (champion != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "CHAMPION: ${champion.displayName.uppercase()}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
        } else if (matchup.statusText.isNotEmpty() &&
            (matchup.isLive || matchup.top?.scoreOrWins != null)
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = matchup.statusText,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (matchup.isLive) {
                    MaterialTheme.colorScheme.tertiary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}

@Composable
private fun ChampionshipFinalistNode(
    slot: BracketTeamSlot?,
    fallbackLabel: String,
    onTeamClick: (BracketTeamSlot) -> Unit
) {
    if (slot == null) {
        BracketEmptyNode(label = fallbackLabel)
    } else {
        val nodeShape = RoundedCornerShape(14.dp)
        val canTap = slot.id.isNotBlank() || slot.abbreviation != "TBD"
        Column(
            modifier = Modifier
                .width(78.dp)
                .alpha(if (slot.isEliminated) 0.45f else 1f)
                .clip(nodeShape)
                .background(MaterialTheme.colorScheme.background)
                .border(
                    width = 1.dp,
                    color = if (slot.isWinner) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                    },
                    shape = nodeShape
                )
                .then(
                    if (canTap) Modifier.clickable { onTeamClick(slot) } else Modifier
                )
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            if (slot.logo.isNotEmpty()) {
                AsyncImage(
                    model = slot.logo,
                    contentDescription = slot.displayName,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(26.dp)
                )
            }
            Text(
                text = slot.abbreviation,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (slot.isWinner) FontWeight.Bold else FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1
            )
            if (slot.scoreOrWins != null) {
                Text(
                    text = slot.scoreOrWins,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun VerticalBracketConnector(
    pointDown: Boolean,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val leftX = w * 0.25f
        val rightX = w * 0.75f
        val midX = w * 0.5f
        val midY = h * 0.5f
        val stroke = 1.25.dp.toPx()

        if (pointDown) {
            drawLine(lineColor, Offset(leftX, 0f), Offset(leftX, midY), strokeWidth = stroke)
            drawLine(lineColor, Offset(rightX, 0f), Offset(rightX, midY), strokeWidth = stroke)
            drawLine(lineColor, Offset(leftX, midY), Offset(rightX, midY), strokeWidth = stroke)
            drawLine(lineColor, Offset(midX, midY), Offset(midX, h), strokeWidth = stroke)
        } else {
            drawLine(lineColor, Offset(midX, 0f), Offset(midX, midY), strokeWidth = stroke)
            drawLine(lineColor, Offset(leftX, midY), Offset(rightX, midY), strokeWidth = stroke)
            drawLine(lineColor, Offset(leftX, midY), Offset(leftX, h), strokeWidth = stroke)
            drawLine(lineColor, Offset(rightX, midY), Offset(rightX, h), strokeWidth = stroke)
        }
    }
}

@Composable
private fun VerticalStemConnector(
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.width(2.dp)) {
        val midX = size.width * 0.5f
        drawLine(
            color = lineColor,
            start = Offset(midX, 0f),
            end = Offset(midX, size.height),
            strokeWidth = 1.25.dp.toPx()
        )
    }
}

@Composable
fun NbaCupTrophyIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val goldLight = Color(0xFFDFC08E)
        val goldMid = Color(0xFFC9A46B)
        val goldDark = Color(0xFFAD874E)
        val cupBlack = Color(0xFF0D0D0D)

        val bowlLeft = w * 0.14f
        val bowlRight = w * 0.86f
        val bowlTop = h * 0.03f
        val bowlHeight = h * 0.30f
        drawArc(
            color = cupBlack,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(bowlLeft, bowlTop - bowlHeight * 0.30f),
            size = Size(bowlRight - bowlLeft, bowlHeight * 1.48f)
        )

        drawArc(
            color = goldMid,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.11f, h * 0.02f),
            size = Size(w * 0.78f, h * 0.06f),
            style = Stroke(width = w * 0.045f, cap = StrokeCap.Round)
        )

        val leftWing = Path().apply {
            moveTo(w * 0.11f, h * 0.06f)
            lineTo(w * 0.23f, h * 0.04f)
            lineTo(w * 0.43f, h * 0.75f)
            lineTo(w * 0.28f, h * 0.75f)
            close()
        }
        drawPath(leftWing, color = goldMid)

        val leftWingShadow = Path().apply {
            moveTo(w * 0.23f, h * 0.04f)
            lineTo(w * 0.36f, h * 0.26f)
            lineTo(w * 0.45f, h * 0.75f)
            lineTo(w * 0.36f, h * 0.75f)
            close()
        }
        drawPath(leftWingShadow, color = goldDark)

        val rightWing = Path().apply {
            moveTo(w * 0.89f, h * 0.06f)
            lineTo(w * 0.77f, h * 0.04f)
            lineTo(w * 0.57f, h * 0.75f)
            lineTo(w * 0.72f, h * 0.75f)
            close()
        }
        drawPath(rightWing, color = goldMid)

        val rightWingHighlight = Path().apply {
            moveTo(w * 0.77f, h * 0.04f)
            lineTo(w * 0.64f, h * 0.26f)
            lineTo(w * 0.55f, h * 0.75f)
            lineTo(w * 0.64f, h * 0.75f)
            close()
        }
        drawPath(rightWingHighlight, color = goldLight)

        val centerSpineLeft = Path().apply {
            moveTo(w * 0.475f, h * 0.03f)
            lineTo(w * 0.50f, h * 0.03f)
            lineTo(w * 0.50f, h * 0.76f)
            lineTo(w * 0.465f, h * 0.76f)
            close()
        }
        drawPath(centerSpineLeft, color = goldLight)

        val centerSpineRight = Path().apply {
            moveTo(w * 0.50f, h * 0.03f)
            lineTo(w * 0.525f, h * 0.03f)
            lineTo(w * 0.535f, h * 0.76f)
            lineTo(w * 0.50f, h * 0.76f)
            close()
        }
        drawPath(centerSpineRight, color = goldDark)

        drawRoundRect(
            color = goldMid,
            topLeft = Offset(w * 0.24f, h * 0.745f),
            size = Size(w * 0.52f, h * 0.035f),
            cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
        )
        drawRoundRect(
            color = cupBlack,
            topLeft = Offset(w * 0.19f, h * 0.775f),
            size = Size(w * 0.62f, h * 0.045f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )
        drawRoundRect(
            color = goldLight,
            topLeft = Offset(w * 0.14f, h * 0.815f),
            size = Size(w * 0.72f, h * 0.024f),
            cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
        )
        drawRoundRect(
            color = cupBlack,
            topLeft = Offset(w * 0.12f, h * 0.835f),
            size = Size(w * 0.76f, h * 0.105f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
        drawRoundRect(
            color = goldMid,
            topLeft = Offset(w * 0.11f, h * 0.925f),
            size = Size(w * 0.78f, h * 0.025f),
            cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
        )
        drawRoundRect(
            color = cupBlack,
            topLeft = Offset(w * 0.11f, h * 0.945f),
            size = Size(w * 0.78f, h * 0.035f),
            cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
        )
    }
}

@Composable
fun EastConferenceIcon(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.logo_east_conference),
        contentDescription = "Eastern Conference",
        contentScale = ContentScale.Fit,
        modifier = modifier
    )
}

@Composable
fun WestConferenceIcon(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.logo_west_conference),
        contentDescription = "Western Conference",
        contentScale = ContentScale.Fit,
        modifier = modifier
    )
}

@Composable
fun PlayoffsBadgeIcon(modifier: Modifier = Modifier) {
    NbaChampionshipTrophyIcon(modifier = modifier)
}

@Composable
fun NbaChampionshipTrophyIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val goldBright = Color(0xFFF6E394)
        val goldMid = Color(0xFFD5A843)
        val goldDark = Color(0xFF8C671C)
        val goldDeep = Color(0xFF6B4D10)
        val silverLight = Color(0xFFE7EBEF)
        val silverDark = Color(0xFFB5BDC5)

        val baseBrush = Brush.horizontalGradient(
            colors = listOf(goldDark, goldBright, goldMid, goldDark),
            startX = w * 0.05f,
            endX = w * 0.95f
        )

        drawOval(
            brush = baseBrush,
            topLeft = Offset(w * 0.04f, h * 0.875f),
            size = Size(w * 0.92f, h * 0.115f)
        )
        drawOval(
            brush = Brush.horizontalGradient(
                colors = listOf(goldDeep, goldMid, goldBright, goldMid, goldDeep),
                startX = w * 0.04f,
                endX = w * 0.96f
            ),
            topLeft = Offset(w * 0.06f, h * 0.86f),
            size = Size(w * 0.88f, h * 0.095f)
        )
        drawOval(
            brush = baseBrush,
            topLeft = Offset(w * 0.12f, h * 0.83f),
            size = Size(w * 0.76f, h * 0.085f)
        )
        drawOval(
            color = goldBright.copy(alpha = 0.65f),
            topLeft = Offset(w * 0.12f, h * 0.83f),
            size = Size(w * 0.76f, h * 0.042f),
            style = Stroke(width = w * 0.015f)
        )

        val colPath = Path().apply {
            moveTo(w * 0.28f, h * 0.36f)
            lineTo(w * 0.74f, h * 0.36f)
            lineTo(w * 0.56f, h * 0.86f)
            lineTo(w * 0.28f, h * 0.86f)
            close()
        }
        drawPath(
            path = colPath,
            brush = Brush.horizontalGradient(
                colors = listOf(goldDark, goldBright, goldMid, goldDark),
                startX = w * 0.28f,
                endX = w * 0.74f
            )
        )

        clipPath(colPath) {
            val meshBrush = Brush.linearGradient(
                colors = listOf(silverDark, silverLight, silverDark)
            )
            val meshStroke = w * 0.018f
            val leftStart = w * 0.28f
            val rightEnd = w * 0.74f
            val topY = h * 0.38f
            val botY = h * 0.85f
            val cols = 4
            val rows = 4
            val stepX = (rightEnd - leftStart) / cols
            val stepY = (botY - topY) / rows
            for (r in 0 until rows) {
                val y0 = topY + r * stepY
                val y1 = y0 + stepY
                for (c in 0 until cols) {
                    val x0 = leftStart + c * stepX
                    val x1 = x0 + stepX
                    drawLine(meshBrush, Offset(x0, y0), Offset(x1, y1), strokeWidth = meshStroke)
                    drawLine(meshBrush, Offset(x1, y0), Offset(x0, y1), strokeWidth = meshStroke)
                }
            }
        }

        drawOval(
            brush = Brush.horizontalGradient(
                colors = listOf(goldDark, goldBright, goldMid, goldDark),
                startX = w * 0.26f,
                endX = w * 0.76f
            ),
            topLeft = Offset(w * 0.26f, h * 0.34f),
            size = Size(w * 0.50f, h * 0.048f)
        )
        drawOval(
            color = goldDeep,
            topLeft = Offset(w * 0.26f, h * 0.34f),
            size = Size(w * 0.50f, h * 0.048f),
            style = Stroke(width = w * 0.012f)
        )

        drawRoundRect(
            brush = baseBrush,
            topLeft = Offset(w * 0.52f, h * 0.315f),
            size = Size(w * 0.14f, h * 0.035f),
            cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
        )

        val ballRadius = w * 0.26f
        val ballCenter = Offset(w * 0.62f, h * 0.185f)
        val ballRect = Rect(
            left = ballCenter.x - ballRadius,
            top = ballCenter.y - ballRadius,
            right = ballCenter.x + ballRadius,
            bottom = ballCenter.y + ballRadius
        )
        val ballClip = Path().apply { addOval(ballRect) }

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(goldBright, goldMid, goldDark),
                center = Offset(ballCenter.x - ballRadius * 0.25f, ballCenter.y - ballRadius * 0.25f),
                radius = ballRadius * 1.35f
            ),
            radius = ballRadius,
            center = ballCenter
        )

        clipPath(ballClip) {
            val seamStroke = w * 0.024f
            drawArc(
                color = silverLight,
                startAngle = 160f,
                sweepAngle = 195f,
                useCenter = false,
                topLeft = Offset(ballCenter.x - ballRadius * 1.15f, ballCenter.y - ballRadius * 0.42f),
                size = Size(ballRadius * 2.2f, ballRadius * 0.92f),
                style = Stroke(width = seamStroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = silverLight,
                startAngle = -65f,
                sweepAngle = 155f,
                useCenter = false,
                topLeft = Offset(ballCenter.x - ballRadius * 0.20f, ballCenter.y - ballRadius * 1.05f),
                size = Size(ballRadius * 1.15f, ballRadius * 2.15f),
                style = Stroke(width = seamStroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = silverDark,
                startAngle = -55f,
                sweepAngle = 115f,
                useCenter = false,
                topLeft = Offset(ballCenter.x - ballRadius * 1.38f, ballCenter.y - ballRadius * 0.78f),
                size = Size(ballRadius * 1.15f, ballRadius * 1.56f),
                style = Stroke(width = seamStroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = silverLight,
                startAngle = 115f,
                sweepAngle = 125f,
                useCenter = false,
                topLeft = Offset(ballCenter.x + ballRadius * 0.28f, ballCenter.y - ballRadius * 0.85f),
                size = Size(ballRadius * 1.15f, ballRadius * 1.68f),
                style = Stroke(width = seamStroke, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
private fun BracketEmptyNode(label: String) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = Modifier
            .width(74.dp)
            .height(52.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.background)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape),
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
