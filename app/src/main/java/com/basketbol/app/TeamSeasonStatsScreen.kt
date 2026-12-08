package com.basketbol.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.basketbol.app.ui.components.BasketbolIcons
import com.basketbol.app.ui.components.BasketbolSelectBox
import com.basketbol.app.ui.components.BasketbolTopBar
import com.basketbol.app.ui.components.StateMessage

const val CURRENT_NBA_SEASON_YEAR = 2027
val AVAILABLE_STANDINGS_SEASONS: List<Int> = (CURRENT_NBA_SEASON_YEAR downTo 2000).toList()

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
    isLoading: Boolean,
    errorMessage: String?,
    onSelectSeason: (Int) -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    val cardShape = RoundedCornerShape(18.dp)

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
        ) {
            // Team Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                val logo = (seasonEntry?.team?.logos?.firstOrNull()?.href
                    ?: baseTeam.logos.firstOrNull()?.href).orEmpty()
                if (logo.isNotEmpty()) {
                    AsyncImage(
                        model = logo,
                        contentDescription = baseTeam.displayName,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(54.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = seasonEntry?.team?.displayName?.ifBlank { baseTeam.displayName }
                            ?: baseTeam.displayName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (selectedSeason == CURRENT_NBA_SEASON_YEAR) {
                            "${formatNbaSeasonLabel(selectedSeason)} Season (Current)"
                        } else {
                            "${formatNbaSeasonLabel(selectedSeason)} Season"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Season Selector Dropdown (Current down to 2000)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "SEASON (2000–PRESENT)",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                BasketbolSelectBox(
                    items = AVAILABLE_STANDINGS_SEASONS,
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
            }

            // Stats Content
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                when {
                    isLoading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.dp
                        )
                    }
                    errorMessage != null -> {
                        StateMessage(
                            message = errorMessage,
                            icon = Icons.Outlined.ErrorOutline,
                            actionLabel = "Retry",
                            onAction = onRetry,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    seasonEntry == null -> {
                        StateMessage(
                            message = "No standings stats found for ${formatNbaSeasonLabel(selectedSeason)}",
                            icon = BasketbolIcons.SocialLeaderboard,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    else -> {
                        val statsByName = remember(seasonEntry) {
                            seasonEntry.stats.associateBy { it.name }
                        }
                        fun stat(vararg keys: String): String {
                            for (k in keys) {
                                val v = statsByName[k]?.displayValue
                                if (!v.isNullOrBlank()) return v
                            }
                            return "-"
                        }

                        val wins = stat("wins")
                        val losses = stat("losses")
                        val record = if (wins != "-" && losses != "-") "$wins-$losses" else stat("overall")

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Season Overview Card
                            SeasonStatCard(title = "SEASON OVERVIEW", cardShape = cardShape) {
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    SeasonStatTile("RECORD", record, Modifier.weight(1f), highlight = true)
                                    SeasonStatTile("WIN %", stat("winPercent"), Modifier.weight(1f))
                                    SeasonStatTile("SEED", "#${stat("playoffSeed")}", Modifier.weight(1f))
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    SeasonStatTile("GB", stat("gamesBehind"), Modifier.weight(1f))
                                    SeasonStatTile("STREAK", stat("streak"), Modifier.weight(1f))
                                    SeasonStatTile("LAST 10", stat("Last Ten Games"), Modifier.weight(1f))
                                }
                            }

                            // Scoring Card
                            SeasonStatCard(title = "SCORING & DIFFERENTIAL", cardShape = cardShape) {
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    SeasonStatTile("PPG", stat("avgPointsFor"), Modifier.weight(1f), highlight = true)
                                    SeasonStatTile("OPP PPG", stat("avgPointsAgainst"), Modifier.weight(1f))
                                    SeasonStatTile("DIFF / G", stat("differential"), Modifier.weight(1f))
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    SeasonStatTile("PTS FOR", stat("pointsFor"), Modifier.weight(1f))
                                    SeasonStatTile("PTS AGNST", stat("pointsAgainst"), Modifier.weight(1f))
                                    SeasonStatTile("TOTAL DIFF", stat("pointDifferential"), Modifier.weight(1f))
                                }
                            }

                            // Splits Card
                            SeasonStatCard(title = "RECORD SPLITS", cardShape = cardShape) {
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    SeasonStatTile("HOME", stat("Home"), Modifier.weight(1f))
                                    SeasonStatTile("ROAD", stat("Road"), Modifier.weight(1f))
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    SeasonStatTile("VS CONF", stat("vs. Conf."), Modifier.weight(1f))
                                    SeasonStatTile("VS DIV", stat("vs. Div."), Modifier.weight(1f))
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
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        content()
    }
}

@Composable
private fun SeasonStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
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
    }
}
