package com.basketbol.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.basketbol.app.ui.components.BasketbolSelectBox
import com.basketbol.app.ui.components.BasketbolTopBar
import com.basketbol.app.ui.components.PhosphorIcons
import com.basketbol.app.ui.components.SeasonStatsSkeleton
import com.basketbol.app.ui.components.StateMessage
import java.util.Locale

const val CURRENT_NBA_SEASON_YEAR = 2027
val AVAILABLE_STANDINGS_SEASONS: List<Int> = (CURRENT_NBA_SEASON_YEAR downTo 1947).toList()

fun formatNbaSeasonLabel(seasonYear: Int): String {
    val startYear = seasonYear - 1
    val endShort = (seasonYear % 100).toString().padStart(2, '0')
    return "$startYear-$endShort"
}

@Composable
fun TeamSeasonStatsScreen(
    baseTeam: StandingsTeam,
    selectedSeason: Int,
    seasonEntry: StandingsEntry?,
    liveSeasonStats: Map<String, TeamStatItem> = emptyMap(),
    franchiseHistory: FranchiseHistory? = null,
    isLoading: Boolean,
    errorMessage: String?,
    onSelectSeason: (Int) -> Unit,
    onOpenTeamProfile: (() -> Unit)? = null,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    val cardShape = RoundedCornerShape(18.dp)
    val accentColor = remember(baseTeam.abbreviation) {
        getTeamColorPalette(baseTeam.abbreviation).primary
    }

    val availableSeasons = remember(franchiseHistory) {
        val histYears = franchiseHistory?.seasons?.map { it.season }.orEmpty()
        if (histYears.isNotEmpty()) {
            (histYears + CURRENT_NBA_SEASON_YEAR).distinct().sortedDescending()
        } else {
            (CURRENT_NBA_SEASON_YEAR downTo 2000).toList()
        }
    }

    val historicalSeason = remember(franchiseHistory, selectedSeason) {
        franchiseHistory?.seasons?.find { it.season == selectedSeason }
    }

    val currentIndex = availableSeasons.indexOf(selectedSeason)
    val olderSeason = if (currentIndex != -1 && currentIndex + 1 < availableSeasons.size) {
        availableSeasons[currentIndex + 1]
    } else null
    val newerSeason = if (currentIndex > 0) availableSeasons[currentIndex - 1] else null

    val hasAnyData = seasonEntry != null || historicalSeason != null || liveSeasonStats.isNotEmpty()
    val earliestSeasonYear = availableSeasons.lastOrNull() ?: 2000

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            BasketbolTopBar(
                title = baseTeam.displayName.ifEmpty { baseTeam.abbreviation },
                onBack = onBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .navigationBarsPadding()
        ) {
            // Season Hero Header Card
            val displayTeamName = historicalSeason?.teamName?.ifBlank { null }
                ?: seasonEntry?.team?.displayName?.ifBlank { null }
                ?: baseTeam.displayName
            val logo = (seasonEntry?.team?.logos?.firstOrNull()?.href
                ?: baseTeam.logos.firstOrNull()?.href).orEmpty()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clip(cardShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (logo.isNotEmpty()) {
                        AsyncImage(
                            model = logo,
                            contentDescription = displayTeamName,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = displayTeamName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (selectedSeason == CURRENT_NBA_SEASON_YEAR) {
                                    "${formatNbaSeasonLabel(selectedSeason)} • Current"
                                } else {
                                    "${formatNbaSeasonLabel(selectedSeason)} Season"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (historicalSeason != null && historicalSeason.league != "NBA") {
                                Text(
                                    text = historicalSeason.league,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                            if (historicalSeason?.isChampion == true) {
                                val gold = Color(0xFFD97706)
                                Text(
                                    text = historicalSeason.championshipLabel.uppercase(Locale.US),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    fontWeight = FontWeight.Bold,
                                    color = gold,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(gold.copy(alpha = 0.16f))
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            } else if (historicalSeason?.madePlayoffs == true) {
                                Text(
                                    text = "PLAYOFFS",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }

                        val arenaInfo = listOfNotNull(
                            historicalSeason?.arena?.takeIf { it.isNotBlank() },
                            historicalSeason?.avgAttendance?.let { "${formatCommaNumber(it.toString())} avg att." }
                        ).joinToString(" • ")
                        if (arenaInfo.isNotEmpty()) {
                            Text(
                                text = arenaInfo,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (onOpenTeamProfile != null) {
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.background)
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                                .clickable(onClick = onOpenTeamProfile)
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "Profile",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Icon(
                                imageVector = PhosphorIcons.CaretRight,
                                contentDescription = "Open team profile",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }

                // Season Stepper + Dropdown (Entire Franchise History!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "SEASON (${earliestSeasonYear - 1}–PRESENT)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = { olderSeason?.let(onSelectSeason) },
                            enabled = olderSeason != null,
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                imageVector = PhosphorIcons.CaretLeft,
                                contentDescription = "Previous season",
                                tint = if (olderSeason != null) {
                                    MaterialTheme.colorScheme.onBackground
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                                },
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        BasketbolSelectBox(
                            items = availableSeasons,
                            selectedItem = selectedSeason,
                            label = { seasonYear ->
                                if (seasonYear == CURRENT_NBA_SEASON_YEAR) {
                                    "${formatNbaSeasonLabel(seasonYear)} (Current)"
                                } else {
                                    formatNbaSeasonLabel(seasonYear)
                                }
                            },
                            onSelect = onSelectSeason
                        )

                        IconButton(
                            onClick = { newerSeason?.let(onSelectSeason) },
                            enabled = newerSeason != null,
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                imageVector = PhosphorIcons.CaretRight,
                                contentDescription = "Next season",
                                tint = if (newerSeason != null) {
                                    MaterialTheme.colorScheme.onBackground
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                                },
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Stats Content
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                when {
                    isLoading && !hasAnyData -> {
                        SeasonStatsSkeleton()
                    }
                    errorMessage != null && !hasAnyData -> {
                        StateMessage(
                            message = errorMessage,
                            icon = PhosphorIcons.WarningCircle,
                            actionLabel = "Retry",
                            onAction = onRetry,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    !hasAnyData -> {
                        StateMessage(
                            message = "No season stats found for ${formatNbaSeasonLabel(selectedSeason)}",
                            icon = PhosphorIcons.Ranking,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    else -> {
                        val statsByName = remember(seasonEntry) {
                            seasonEntry?.stats?.associateBy { it.name }.orEmpty()
                        }
                        fun standingStat(vararg keys: String): String {
                            for (k in keys) {
                                val v = statsByName[k]?.displayValue
                                if (!v.isNullOrBlank()) return v
                            }
                            return "-"
                        }
                        fun liveStat(vararg keys: String): TeamStatItem? {
                            for (k in keys) {
                                val item = liveSeasonStats[k]
                                if (item != null && item.displayValue.isNotBlank()) return item
                            }
                            return null
                        }
                        fun fmtDouble(value: Double?, signed: Boolean = false, suffix: String = ""): String {
                            if (value == null) return "-"
                            val sign = if (signed && value > 0) "+" else ""
                            return "$sign$value$suffix"
                        }

                        val wins = standingStat("wins").takeIf { it != "-" }
                            ?: historicalSeason?.wins?.toString()
                            ?: "-"
                        val losses = standingStat("losses").takeIf { it != "-" }
                            ?: historicalSeason?.losses?.toString()
                            ?: "-"
                        val record = if (wins != "-" && losses != "-") "$wins-$losses" else standingStat("overall")
                        val winPct = standingStat("winPercent").takeIf { it != "-" }
                            ?: historicalSeason?.winPctText
                            ?: "-"
                        val seedRaw = standingStat("playoffSeed")
                        val seedLabel = when {
                            seedRaw != "-" -> "#$seedRaw"
                            historicalSeason?.isChampion == true -> "Champ"
                            historicalSeason?.madePlayoffs == true -> "Playoffs"
                            historicalSeason != null -> "No PO"
                            else -> "-"
                        }

                        val ppg = liveStat("avgPoints")?.displayValue
                            ?: standingStat("avgPointsFor").takeIf { it != "-" }
                            ?: fmtDouble(historicalSeason?.ppg)
                        val oppPpg = standingStat("avgPointsAgainst").takeIf { it != "-" }
                            ?: fmtDouble(historicalSeason?.oppPpg)
                        val diffG = standingStat("differential").takeIf { it != "-" }
                            ?: fmtDouble(historicalSeason?.mov, signed = true)

                        val fgPctItem = liveStat("fieldGoalPct")
                        val fgPctVal = fgPctItem?.displayValue?.let { "$it%" }
                            ?: fmtDouble(historicalSeason?.fgPct, suffix = "%")
                        val tpPctItem = liveStat("threePointFieldGoalPct", "threePointPct")
                        val tpPctVal = tpPctItem?.displayValue?.let { "$it%" }
                            ?: fmtDouble(historicalSeason?.threePct, suffix = "%")
                        val ftPctItem = liveStat("freeThrowPct")
                        val ftPctVal = ftPctItem?.displayValue?.let { "$it%" }
                            ?: fmtDouble(historicalSeason?.ftPct, suffix = "%")
                        val efgItem = liveStat("effectiveFGPct")
                        val efgVal = efgItem?.displayValue?.let { "$it%" }
                            ?: fmtDouble(historicalSeason?.efgPct, suffix = "%")
                        val tsVal = fmtDouble(historicalSeason?.tsPct, suffix = "%")

                        val rpg = liveStat("avgRebounds")?.displayValue ?: fmtDouble(historicalSeason?.rpg)
                        val oreb = liveStat("avgOffensiveRebounds")?.displayValue ?: fmtDouble(historicalSeason?.orpg)
                        val dreb = liveStat("avgDefensiveRebounds")?.displayValue ?: fmtDouble(historicalSeason?.drpg)
                        val apg = liveStat("avgAssists")?.displayValue ?: fmtDouble(historicalSeason?.apg)
                        val spg = liveStat("avgSteals")?.displayValue ?: fmtDouble(historicalSeason?.spg)
                        val bpg = liveStat("avgBlocks")?.displayValue ?: fmtDouble(historicalSeason?.bpg)
                        val tov = liveStat("avgTurnovers")?.displayValue ?: fmtDouble(historicalSeason?.tov)
                        val astTo = liveStat("assistTurnoverRatio")?.displayValue ?: "-"
                        val pf = liveStat("avgFouls")?.displayValue ?: fmtDouble(historicalSeason?.pf)

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // 1. Season Overview Card
                            SeasonStatCard(title = "SEASON OVERVIEW", cardShape = cardShape) {
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    SeasonStatTile("RECORD", record, Modifier.weight(1f), highlight = true)
                                    SeasonStatTile("WIN %", winPct, Modifier.weight(1f))
                                    SeasonStatTile(
                                        label = if (seedRaw != "-") "SEED" else "FINISH",
                                        value = seedLabel,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (standingStat("gamesBehind") != "-" || standingStat("streak") != "-" || standingStat("Last Ten Games") != "-") {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        SeasonStatTile("GB", standingStat("gamesBehind"), Modifier.weight(1f))
                                        SeasonStatTile("STREAK", standingStat("streak"), Modifier.weight(1f))
                                        SeasonStatTile("LAST 10", standingStat("Last Ten Games"), Modifier.weight(1f))
                                    }
                                }
                            }

                            // 2. Scoring & Advanced Efficiency
                            SeasonStatCard(title = "SCORING & RATINGS", cardShape = cardShape) {
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    SeasonStatTile(
                                        label = "PPG",
                                        value = ppg,
                                        subLabel = liveStat("avgPoints")?.rankDisplayValue.orEmpty(),
                                        modifier = Modifier.weight(1f),
                                        highlight = true
                                    )
                                    SeasonStatTile("OPP PPG", oppPpg, Modifier.weight(1f))
                                    SeasonStatTile("DIFF / G", diffG, Modifier.weight(1f))
                                }
                                if (historicalSeason?.oRtg != null || historicalSeason?.dRtg != null || historicalSeason?.netRtg != null) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        SeasonStatTile("OFF RTG", fmtDouble(historicalSeason?.oRtg), Modifier.weight(1f))
                                        SeasonStatTile("DEF RTG", fmtDouble(historicalSeason?.dRtg), Modifier.weight(1f))
                                        SeasonStatTile("NET RTG", fmtDouble(historicalSeason?.netRtg, signed = true), Modifier.weight(1f), highlight = (historicalSeason?.netRtg ?: 0.0) > 0)
                                    }
                                }
                                if (historicalSeason?.pace != null || historicalSeason?.srs != null || historicalSeason?.avgAge != null) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        SeasonStatTile("PACE", fmtDouble(historicalSeason?.pace), Modifier.weight(1f))
                                        SeasonStatTile("SRS", fmtDouble(historicalSeason?.srs, signed = true), Modifier.weight(1f))
                                        SeasonStatTile("AVG AGE", fmtDouble(historicalSeason?.avgAge), Modifier.weight(1f))
                                    }
                                }
                            }

                            // 3. Shooting Efficiency Bars
                            val barRows = listOfNotNull(
                                fgPctVal.takeIf { it != "-" }?.let { Triple("FG%", it, fgPctItem?.rankDisplayValue.orEmpty()) },
                                tpPctVal.takeIf { it != "-" }?.let { Triple("3P%", it, tpPctItem?.rankDisplayValue.orEmpty()) },
                                ftPctVal.takeIf { it != "-" }?.let { Triple("FT%", it, ftPctItem?.rankDisplayValue.orEmpty()) },
                                efgVal.takeIf { it != "-" }?.let { Triple("eFG%", it, efgItem?.rankDisplayValue.orEmpty()) },
                                tsVal.takeIf { it != "-" }?.let { Triple("TS%", it, "") }
                            )
                            if (barRows.isNotEmpty()) {
                                SeasonStatCard(title = "SHOOTING SPLITS & EFFICIENCY", cardShape = cardShape) {
                                    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                                        barRows.forEach { (lbl, value, rank) ->
                                            val pct = value.removeSuffix("%").toFloatOrNull()?.coerceIn(0f, 100f) ?: 0f
                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = lbl,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = MaterialTheme.colorScheme.onBackground
                                                    )
                                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        Text(
                                                            text = value,
                                                            style = MaterialTheme.typography.labelLarge,
                                                            fontWeight = FontWeight.Bold,
                                                            color = MaterialTheme.colorScheme.onBackground
                                                        )
                                                        if (rank.isNotBlank()) {
                                                            Text(
                                                                text = rank,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                fontWeight = FontWeight.Bold,
                                                                color = MaterialTheme.colorScheme.primary
                                                            )
                                                        }
                                                    }
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(7.dp)
                                                        .clip(CircleShape)
                                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth((pct / 100f).coerceIn(0.03f, 1f))
                                                            .fillMaxHeight()
                                                            .clip(CircleShape)
                                                            .background(accentColor)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    if (historicalSeason?.oppFgPct != null || historicalSeason?.oppThreePct != null) {
                                        HorizontalDivider(
                                            thickness = 1.dp,
                                            color = MaterialTheme.colorScheme.outlineVariant,
                                            modifier = Modifier.padding(vertical = 4.dp)
                                        )
                                        Row(modifier = Modifier.fillMaxWidth()) {
                                            SeasonStatTile("OPP FG%", fmtDouble(historicalSeason?.oppFgPct, suffix = "%"), Modifier.weight(1f))
                                            SeasonStatTile("OPP 3P%", fmtDouble(historicalSeason?.oppThreePct, suffix = "%"), Modifier.weight(1f))
                                        }
                                    }
                                }
                            }

                            // 4. Rebounding, Playmaking & Defense
                            if (rpg != "-" || apg != "-" || spg != "-" || bpg != "-") {
                                SeasonStatCard(title = "REBOUNDING, PLAYMAKING & DEFENSE", cardShape = cardShape) {
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        SeasonStatTile("RPG", rpg, Modifier.weight(1f), highlight = true)
                                        SeasonStatTile("OREB", oreb, Modifier.weight(1f))
                                        SeasonStatTile("DREB", dreb, Modifier.weight(1f))
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        SeasonStatTile("APG", apg, Modifier.weight(1f))
                                        SeasonStatTile("SPG", spg, Modifier.weight(1f))
                                        SeasonStatTile("BPG", bpg, Modifier.weight(1f))
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        SeasonStatTile("TOV", tov, Modifier.weight(1f))
                                        SeasonStatTile("AST/TO", astTo, Modifier.weight(1f))
                                        SeasonStatTile("PF", pf, Modifier.weight(1f))
                                    }
                                }
                            }

                            // 5. Record Splits (when ESPN standings splits are available)
                            if (standingStat("Home") != "-" || standingStat("Road") != "-") {
                                SeasonStatCard(title = "RECORD SPLITS", cardShape = cardShape) {
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        SeasonStatTile("HOME", standingStat("Home"), Modifier.weight(1f))
                                        SeasonStatTile("ROAD", standingStat("Road"), Modifier.weight(1f))
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        SeasonStatTile("VS CONF", standingStat("vs. Conf."), Modifier.weight(1f))
                                        SeasonStatTile("VS DIV", standingStat("vs. Div."), Modifier.weight(1f))
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SeasonStatCard(
    title: String,
    cardShape: RoundedCornerShape,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 0.5.sp
        )
        content()
    }
}

@Composable
private fun SeasonStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    subLabel: String = "",
    highlight: Boolean = false
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        if (subLabel.isNotBlank()) {
            Text(
                text = subLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
        }
    }
}
