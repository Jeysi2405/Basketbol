package com.basketbol.app

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import coil.request.ImageRequest
import com.basketbol.app.ui.components.BasketbolTopBar
import com.basketbol.app.ui.components.PhosphorIcons
import com.basketbol.app.ui.components.PlayerProfileSkeleton
import com.basketbol.app.ui.components.StateMessage
import com.basketbol.app.ui.theme.BasketbolMotion
import com.basketbol.app.ui.theme.BasketbolLayout
import com.basketbol.app.ui.theme.BasketbolNumericStyles
import com.basketbol.app.ui.theme.BasketbolRadii
import com.basketbol.app.ui.theme.BasketbolSpacing
import com.basketbol.app.ui.theme.statusNegativeColor
import com.basketbol.app.ui.theme.statusPositiveColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerProfileScreen(
    target: PlayerProfileTarget,
    details: PlayerProfileDetails?,
    timeZone: TimeZone = PH_TIME_ZONE,
    isLoading: Boolean,
    errorMessage: String? = null,
    onRefresh: () -> Unit,
    onTeamClick: (teamId: String, teamName: String, teamAbbr: String, teamLogo: String) -> Unit,
    onGameClick: (eventId: String) -> Unit,
    onBack: () -> Unit
) {
    val active = details ?: PlayerProfileDetails(
        id = target.id,
        displayName = target.displayName,
        jersey = target.jersey,
        positionDisplay = target.position,
        positionAbbr = target.position,
        headshotUrl = resolvePlayerAvatarUrl(target.id, target.headshotUrl),
        teamId = target.teamId,
        teamName = target.teamName,
        teamAbbr = target.teamAbbr,
        teamLogo = target.teamLogo,
        salaryDisplay = target.salaryDisplay,
        contractYears = target.contractYears,
        careerEarningsDisplay = target.careerEarningsDisplay
    )
    var selectedTab by remember(target.id) { mutableIntStateOf(0) } // 0=Overview, 1=Career, 2=Game Log, 3=Bio & Awards
    var careerSeasonType by remember(target.id) { mutableIntStateOf(0) } // 0=Regular, 1=Playoffs
    var careerStatMode by remember(target.id) { mutableIntStateOf(0) } // 0=Per Game, 1=Totals, 2=Misc

    val teamColor = remember(active.teamAbbr) {
        if (active.teamAbbr.isNotBlank()) getTeamColorPalette(active.teamAbbr).primary else null
    }
    val isRefreshing = isLoading && details != null
    val context = LocalContext.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            BasketbolTopBar(
                title = active.displayName.ifBlank { "Player Profile" },
                onBack = onBack,
                actions = {
                    if (details != null) {
                        IconButton(
                            onClick = { ShareCardExporter.sharePlayerStatCard(context, details) }
                        ) {
                            Icon(
                                imageVector = PhosphorIcons.ShareNetwork,
                                contentDescription = "Share player stat card",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .navigationBarsPadding()
        ) {
            when {
                isLoading && details == null -> {
                    PlayerProfileSkeleton()
                }
                errorMessage != null && details == null -> {
                    Box(modifier = Modifier.fillMaxSize()) {
                        StateMessage(
                            message = errorMessage,
                            icon = PhosphorIcons.WarningCircle,
                            actionLabel = "Retry",
                            onAction = onRefresh,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item(key = "player_hero") {
                            PlayerHeroCard(
                                details = active,
                                accentColor = teamColor ?: MaterialTheme.colorScheme.primary,
                                onTeamClick = {
                                    if (active.teamId.isNotBlank() || active.teamAbbr.isNotBlank()) {
                                        onTeamClick(
                                            active.teamId,
                                            active.teamName,
                                            active.teamAbbr,
                                            active.teamLogo
                                        )
                                    }
                                }
                            )
                        }

                        if (active.injuryStatus.isNotBlank()) {
                            item(key = "player_injury") {
                                PlayerInjuryBanner(
                                    status = active.injuryStatus,
                                    comment = active.injuryComment
                                )
                            }
                        }

                        item(key = "player_tabs") {
                            PlayerSegmentedBar(
                                tabs = listOf("Overview", "Career", "Game Log", "Bio & Awards"),
                                selectedIndex = selectedTab,
                                onSelect = { selectedTab = it }
                            )
                        }

                        when (selectedTab) {
                            0 -> {
                                // Shooting Splits Visual Bars (Season vs Career)
                                val shootingSplits = active.seasonVsCareer.filter { it.isPercent }
                                if (shootingSplits.isNotEmpty()) {
                                    item(key = "shooting_bars") {
                                        PlayerShootingSplitsCard(
                                            splits = shootingSplits,
                                            accentColor = teamColor ?: MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }

                                // Season vs Career Comparison Table
                                if (active.seasonVsCareer.isNotEmpty()) {
                                    item(key = "season_vs_career") {
                                        PlayerSeasonVsCareerCard(
                                            rows = active.seasonVsCareer,
                                            seasonLabel = active.seasonLabel.ifBlank { "Season" }
                                        )
                                    }
                                }

                                // Career Milestones
                                if (active.careerMilestones.isNotEmpty()) {
                                    item(key = "career_milestones") {
                                        PlayerMilestonesCard(milestones = active.careerMilestones)
                                    }
                                }

                                // Recent 5 Games Preview
                                if (active.gameLogs.isNotEmpty()) {
                                    item(key = "recent_games_preview") {
                                        PlayerRecentGamesCard(
                                            title = "RECENT FORM (LAST ${minOf(5, active.gameLogs.size)} GAMES)",
                                            logs = active.gameLogs.take(5),
                                            timeZone = timeZone,
                                            showSeeAll = active.gameLogs.size > 5,
                                            onSeeAll = { selectedTab = 2 },
                                            onGameClick = onGameClick
                                        )
                                    }
                                }

                                if (active.seasonVsCareer.isEmpty() && active.careerMilestones.isEmpty() && active.gameLogs.isEmpty()) {
                                    item(key = "overview_empty") {
                                        StateMessage(
                                            message = "No season stats available yet for this player",
                                            icon = PhosphorIcons.Basketball,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 32.dp)
                                        )
                                    }
                                }
                            }

                            1 -> {
                                item(key = "career_controls") {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        PlayerSegmentedBar(
                                            tabs = listOf("Regular Season", "Playoffs"),
                                            selectedIndex = careerSeasonType,
                                            onSelect = { careerSeasonType = it }
                                        )
                                        PlayerSegmentedBar(
                                            tabs = listOf("Per Game", "Totals", "Misc"),
                                            selectedIndex = careerStatMode,
                                            onSelect = { careerStatMode = it }
                                        )
                                    }
                                }

                                val activeTable = when (careerSeasonType) {
                                    0 -> when (careerStatMode) {
                                        0 -> active.regularAverages
                                        1 -> active.regularTotals
                                        else -> active.regularMisc
                                    }
                                    else -> when (careerStatMode) {
                                        0 -> active.playoffAverages
                                        1 -> active.playoffTotals
                                        else -> active.playoffMisc
                                    }
                                }

                                if (activeTable.isEmpty) {
                                    item(key = "career_empty") {
                                        StateMessage(
                                            message = if (careerSeasonType == 1) {
                                                "No playoff career stats recorded"
                                            } else {
                                                "No career stats available"
                                            },
                                            icon = PhosphorIcons.Ranking,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 36.dp)
                                        )
                                    }
                                } else {
                                    item(key = "career_table_${careerSeasonType}_${careerStatMode}") {
                                        PlayerCareerTableCard(
                                            table = activeTable,
                                            accentColor = teamColor ?: MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }

                            2 -> {
                                if (active.gameLogs.isEmpty()) {
                                    item(key = "gamelog_empty") {
                                        StateMessage(
                                            message = "No game logs available for this season",
                                            icon = PhosphorIcons.Basketball,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 36.dp)
                                        )
                                    }
                                } else {
                                    item(key = "gamelog_full") {
                                        PlayerRecentGamesCard(
                                            title = "SEASON GAME LOG (${active.gameLogs.size} GAMES)",
                                            logs = active.gameLogs,
                                            timeZone = timeZone,
                                            showSeeAll = false,
                                            onSeeAll = {},
                                            onGameClick = onGameClick
                                        )
                                    }
                                }
                            }

                            3 -> {
                                item(key = "bio_card") {
                                    PlayerBioCard(details = active)
                                }
                                item(key = "awards_card") {
                                    PlayerAwardsCard(awards = active.awards)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerHeroCard(
    details: PlayerProfileDetails,
    accentColor: Color,
    onTeamClick: () -> Unit
) {
    val cardShape = BasketbolRadii.largeShape
    val isInjured = details.injuryStatus.isNotBlank()
    val statusBadgeColor = if (isInjured) statusNegativeColor() else statusPositiveColor()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BasketbolSpacing.lg, vertical = BasketbolSpacing.xs)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
            .padding(BasketbolSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.md)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val avatarContext = LocalContext.current
            Box(modifier = Modifier.size(78.dp)) {
                if (details.headshotUrl.isNotBlank()) {
                    AsyncImage(
                        model = ImageRequest.Builder(avatarContext)
                            .data(details.headshotUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = details.displayName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(2.dp, accentColor.copy(alpha = 0.7f), CircleShape)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(2.dp, accentColor.copy(alpha = 0.7f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = PhosphorIcons.User,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                if (details.jersey.isNotBlank()) {
                    Text(
                        text = "#${details.jersey}",
                        style = BasketbolNumericStyles.tableHeader,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .clip(BasketbolRadii.smallShape)
                            .background(accentColor)
                            .padding(horizontal = BasketbolSpacing.xs, vertical = 2.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs)
            ) {
                Text(
                    text = details.displayName,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.sm)
                ) {
                    val posText = details.positionDisplay.ifBlank { details.positionAbbr }
                    if (posText.isNotBlank()) {
                        Text(
                            text = posText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = details.injuryStatus.ifBlank { details.status.ifBlank { "Active" } },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = statusBadgeColor,
                        modifier = Modifier
                            .clip(BasketbolRadii.smallShape)
                            .background(statusBadgeColor.copy(alpha = 0.14f))
                            .padding(horizontal = BasketbolSpacing.sm, vertical = 2.dp)
                    )
                }

                val quickBio = listOfNotNull(
                    details.height.takeIf { it.isNotBlank() },
                    details.weight.takeIf { it.isNotBlank() },
                    details.age?.let { "Age $it" },
                    details.experience.takeIf { it.isNotBlank() },
                    details.salaryDisplay.takeIf { it.isNotBlank() }
                ).joinToString(" × ")
                if (quickBio.isNotEmpty()) {
                    Text(
                        text = quickBio,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Team chip + Draft line
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (details.teamName.isNotBlank() || details.teamAbbr.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .clip(BasketbolRadii.smallShape)
                        .background(MaterialTheme.colorScheme.background)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, BasketbolRadii.smallShape)
                        .clickable(onClick = onTeamClick)
                        .padding(horizontal = BasketbolSpacing.sm, vertical = BasketbolSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs)
                ) {
                    if (details.teamLogo.isNotBlank()) {
                        AsyncImage(
                            model = details.teamLogo,
                            contentDescription = details.teamName,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = details.teamName.ifBlank { details.teamAbbr },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1
                    )
                    Icon(
                        imageVector = PhosphorIcons.CaretRight,
                        contentDescription = "Open team",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            if (details.draft.isNotBlank()) {
                Text(
                    text = details.draft,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }

        // Headline Season Stats Grid with Live League Ranks
        if (details.headlineStats.isNotEmpty()) {
            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.sm)
            ) {
                details.headlineStats.take(4).forEach { stat ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(BasketbolRadii.mediumShape)
                            .background(MaterialTheme.colorScheme.background)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, BasketbolRadii.mediumShape)
                            .padding(vertical = BasketbolSpacing.sm, horizontal = BasketbolSpacing.xs),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = stat.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = stat.value,
                            style = BasketbolNumericStyles.statValue,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (stat.rank.isNotBlank()) {
                            Text(
                                text = stat.rank,
                                style = BasketbolNumericStyles.tableHeader,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerInjuryBanner(
    status: String,
    comment: String
) {
    val bannerColor = statusNegativeColor()
    val shape = BasketbolRadii.largeShape
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BasketbolSpacing.lg)
            .clip(shape)
            .background(bannerColor.copy(alpha = 0.10f))
            .border(1.dp, bannerColor.copy(alpha = 0.30f), shape)
            .padding(horizontal = BasketbolSpacing.md, vertical = BasketbolSpacing.sm),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.sm)
    ) {
        Icon(
            imageVector = PhosphorIcons.WarningCircleFill,
            contentDescription = null,
            tint = bannerColor,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(16.dp)
        )
        Column(
            modifier = Modifier.widthIn(max = BasketbolLayout.maxReadingWidth),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "INJURY REPORT × ${status.uppercase(Locale.US)}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = bannerColor
            )
            if (comment.isNotBlank()) {
                Text(
                    text = comment,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
}

@Composable
private fun PlayerSegmentedBar(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    val trackShape = BasketbolRadii.mediumShape
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BasketbolSpacing.lg)
            .clip(trackShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, trackShape)
            .padding(BasketbolSpacing.xs),
        horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs)
    ) {
        tabs.forEachIndexed { idx, title ->
            val isSelected = idx == selectedIndex
            val pillShape = BasketbolRadii.smallShape
            val pillBg by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                animationSpec = tween(
                    durationMillis = BasketbolMotion.DURATION_MICRO,
                    easing = BasketbolMotion.StandardEmphasized
                ),
                label = "player_tab_bg"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(pillShape)
                    .background(pillBg)
                    .clickable { onSelect(idx) }
                    .padding(vertical = BasketbolSpacing.sm, horizontal = BasketbolSpacing.xs),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun PlayerShootingSplitsCard(
    splits: List<PlayerSplitComparisonRow>,
    accentColor: Color
) {
    val cardShape = BasketbolRadii.largeShape
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BasketbolSpacing.lg)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
            .padding(BasketbolSpacing.md),
        verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.md)
    ) {
        Text(
            text = "SHOOTING SPLITS (SEASON VS CAREER)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        splits.forEach { row ->
            val seasonPct = row.seasonValue.removeSuffix("%").toFloatOrNull()?.coerceIn(0f, 100f) ?: 0f
            val careerPct = row.careerValue.removeSuffix("%").toFloatOrNull()?.coerceIn(0f, 100f) ?: 0f
            Column(verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = row.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${row.seasonValue}% × Career ${row.careerValue}%",
                        style = BasketbolNumericStyles.tableCell,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(BasketbolRadii.smallShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth((careerPct / 100f).coerceIn(0.02f, 1f))
                            .fillMaxHeight()
                            .clip(BasketbolRadii.smallShape)
                            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth((seasonPct / 100f).coerceIn(0.02f, 1f))
                            .fillMaxHeight()
                            .clip(BasketbolRadii.smallShape)
                            .background(accentColor)
                    )
                }
            }
        }
    }
}

@Composable
private fun PlayerSeasonVsCareerCard(
    rows: List<PlayerSplitComparisonRow>,
    seasonLabel: String
) {
    val cardShape = BasketbolRadii.largeShape
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BasketbolSpacing.lg)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
            .padding(vertical = BasketbolSpacing.md)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = BasketbolSpacing.md, vertical = BasketbolSpacing.xs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "STAT",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = if (seasonLabel.length <= 10) seasonLabel.uppercase(Locale.US) else "SEASON",
                style = BasketbolNumericStyles.tableHeader,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.End,
                modifier = Modifier.width(72.dp)
            )
            Text(
                text = "CAREER",
                style = BasketbolNumericStyles.tableHeader,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                modifier = Modifier.width(72.dp)
            )
        }
        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.padding(top = BasketbolSpacing.xs)
        )
        rows.forEachIndexed { idx, row ->
            val suffix = if (row.isPercent && row.seasonValue != "-") "%" else ""
            val cSuffix = if (row.isPercent && row.careerValue != "-") "%" else ""
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = BasketbolSpacing.md, vertical = BasketbolSpacing.sm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = row.label,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${row.seasonValue}$suffix",
                    style = BasketbolNumericStyles.tableCellEmphasis,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(72.dp)
                )
                Text(
                    text = "${row.careerValue}$cSuffix",
                    style = BasketbolNumericStyles.tableCell,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(72.dp)
                )
            }
            if (idx < rows.lastIndex) {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.padding(horizontal = BasketbolSpacing.md)
                )
            }
        }
    }
}

@Composable
private fun PlayerMilestonesCard(
    milestones: List<Pair<String, String>>
) {
    val cardShape = BasketbolRadii.largeShape
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BasketbolSpacing.lg)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
            .padding(BasketbolSpacing.md),
        verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.sm)
    ) {
        Text(
            text = "CAREER TOTALS & MILESTONES",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        milestones.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.sm)
            ) {
                pair.forEach { (label, value) ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(BasketbolRadii.mediumShape)
                            .background(MaterialTheme.colorScheme.background)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, BasketbolRadii.mediumShape)
                            .padding(horizontal = BasketbolSpacing.md, vertical = BasketbolSpacing.sm),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = value,
                            style = BasketbolNumericStyles.statValue,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun PlayerCareerTableCard(
    table: PlayerCareerTable,
    accentColor: Color
) {
    val cardShape = BasketbolRadii.largeShape
    val hScroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BasketbolSpacing.lg)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
            .padding(vertical = BasketbolSpacing.sm)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(hScroll)
                .padding(horizontal = BasketbolSpacing.md)
        ) {
            Column {
                // Header
                Row(
                    modifier = Modifier.padding(vertical = BasketbolSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SEASON",
                        style = BasketbolNumericStyles.tableHeader,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(68.dp)
                    )
                    Text(
                        text = "TM",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(42.dp)
                    )
                    table.labels.forEach { lbl ->
                        Text(
                            text = lbl,
                            style = BasketbolNumericStyles.tableHeader,
                            color = if (lbl == "PTS") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                            modifier = Modifier.width(if (lbl in setOf("FG", "3PT", "FT")) 68.dp else 48.dp)
                        )
                    }
                }
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

                // Career Totals Row pinned at top for instant scan
                if (table.totals.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .background(accentColor.copy(alpha = 0.09f))
                            .padding(vertical = BasketbolSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "CAREER",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.width(68.dp)
                        )
                        Text(
                            text = "${table.rows.size} yr",
                            style = BasketbolNumericStyles.tableHeader,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(42.dp)
                        )
                        table.labels.forEachIndexed { colIdx, lbl ->
                            Text(
                                text = table.totals.getOrNull(colIdx) ?: "-",
                                style = BasketbolNumericStyles.tableCellEmphasis,
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.End,
                                modifier = Modifier.width(if (lbl in setOf("FG", "3PT", "FT")) 68.dp else 48.dp)
                            )
                        }
                    }
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                }

                // Individual Seasons (newest first)
                table.rows.forEachIndexed { idx, row ->
                    Row(
                        modifier = Modifier.padding(vertical = BasketbolSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = row.seasonLabel,
                            style = BasketbolNumericStyles.tableCellEmphasis,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.width(68.dp)
                        )
                        Text(
                            text = row.teamAbbr.ifBlank { "-" },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(42.dp)
                        )
                        table.labels.forEachIndexed { colIdx, lbl ->
                            Text(
                                text = row.stats.getOrNull(colIdx) ?: "-",
                                style = if (lbl == "PTS") BasketbolNumericStyles.tableCellEmphasis else BasketbolNumericStyles.tableCell,
                                color = if (lbl == "PTS") MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.End,
                                modifier = Modifier.width(if (lbl in setOf("FG", "3PT", "FT")) 68.dp else 48.dp)
                            )
                        }
                    }
                    if (idx < table.rows.lastIndex) {
                        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerRecentGamesCard(
    title: String,
    logs: List<PlayerGameLogEntry>,
    timeZone: TimeZone,
    showSeeAll: Boolean,
    onSeeAll: () -> Unit,
    onGameClick: (String) -> Unit
) {
    val cardShape = BasketbolRadii.largeShape
    val dateFmt = remember(timeZone.id) {
        SimpleDateFormat("MMM d", Locale.US).apply { this.timeZone = timeZone }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (showSeeAll) {
                Text(
                    text = "See all →",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable(onClick = onSeeAll)
                )
            }
        }
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

        logs.forEachIndexed { idx, log ->
            val dateText = remember(log.gameDate, dateFmt) {
                parseEspnIsoDateMillis(log.gameDate)?.let { dateFmt.format(Date(it)) }.orEmpty()
            }
            val won = log.result.equals("W", ignoreCase = true)
            val badgeColor = if (won) statusPositiveColor() else MaterialTheme.colorScheme.onSurfaceVariant

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = log.eventId.isNotBlank()) { onGameClick(log.eventId) }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (log.opponentLogo.isNotBlank()) {
                        AsyncImage(
                            model = log.opponentLogo,
                            contentDescription = log.opponentAbbr,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${log.atVs} ${log.opponentAbbr.ifBlank { log.opponentName }}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1
                        )
                        val sub = listOf(dateText, log.score).filter { it.isNotBlank() }.joinToString(" × ")
                        if (sub.isNotEmpty()) {
                            Text(
                                text = sub,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (log.result.isNotBlank()) {
                        Text(
                            text = log.result,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = badgeColor,
                            modifier = Modifier
                                .clip(BasketbolRadii.smallShape)
                                .background(badgeColor.copy(alpha = 0.14f))
                                .padding(horizontal = BasketbolSpacing.sm, vertical = 2.dp)
                        )
                        Spacer(modifier = Modifier.width(BasketbolSpacing.sm))
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.sm)) {
                        MiniStatColumn("PTS", log.pts, highlight = true)
                        MiniStatColumn("REB", log.reb)
                        MiniStatColumn("AST", log.ast)
                        MiniStatColumn("MIN", log.min)
                    }
                }

                Text(
                    text = "FG ${log.fg} (${log.fgPct}%) × 3PT ${log.threePt} × FT ${log.ft} × ${log.stl} STL × ${log.blk} BLK × ${log.tov} TO",
                    style = BasketbolNumericStyles.tableHeader,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (idx < logs.lastIndex) {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
            }
        }
    }
}

@Composable
private fun MiniStatColumn(
    label: String,
    value: String,
    highlight: Boolean = false
) {
    Column(
        horizontalAlignment = Alignment.End,
        modifier = Modifier.width(32.dp)
    ) {
        Text(
            text = value,
            style = if (highlight) BasketbolNumericStyles.tableCellEmphasis else BasketbolNumericStyles.tableCell,
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.End
        )
        Text(
            text = label,
            style = BasketbolNumericStyles.tableHeader,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun PlayerBioCard(details: PlayerProfileDetails) {
    val cardShape = BasketbolRadii.largeShape
    val salaryLine = when {
        details.salaryDisplay.isNotBlank() && (details.contractYears ?: 0) > 1 ->
            "${details.salaryDisplay} (${details.contractYears} yrs left)"
        details.salaryDisplay.isNotBlank() && details.contractYears == 1 ->
            "${details.salaryDisplay} (1 yr left)"
        else -> details.salaryDisplay
    }
    val bioRows = buildList {
        add("Height" to details.height.ifBlank { "-" })
        add("Weight" to details.weight.ifBlank { "-" })
        add("Age" to (details.age?.toString() ?: "-"))
        add("Date of Birth" to details.dob.ifBlank { "-" })
        add("Birthplace" to details.birthPlace.ifBlank { "-" })
        add("College" to details.college.ifBlank { "-" })
        add("Draft" to details.draft.ifBlank { "Undrafted / N/A" })
        add("NBA Debut" to (details.debutYear?.toString() ?: "-"))
        add("Experience" to details.experience.ifBlank { "-" })
        if (salaryLine.isNotBlank()) {
            add("2026–27 Salary" to salaryLine)
        }
        if (details.careerEarningsDisplay.isNotBlank()) {
            add("Career Earnings" to details.careerEarningsDisplay)
        }
        add("Status" to details.status.ifBlank { "Active" })
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
            .padding(vertical = 12.dp)
    ) {
        Text(
            text = "PLAYER BIO & INFO",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = BasketbolSpacing.md, vertical = BasketbolSpacing.xs)
        )
        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.padding(top = 6.dp)
        )
        bioRows.forEachIndexed { idx, (label, value) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.End,
                    modifier = Modifier.padding(start = 16.dp)
                )
            }
            if (idx < bioRows.lastIndex) {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
            }
        }
    }
}

@Composable
private fun PlayerAwardsCard(awards: List<PlayerAwardItem>) {
    val cardShape = BasketbolRadii.largeShape
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BasketbolSpacing.lg)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
            .padding(BasketbolSpacing.md),
        verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.sm)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs)
        ) {
            Icon(
                imageVector = PhosphorIcons.TrophyFill,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = "CAREER AWARDS & HONORS",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (awards.isEmpty()) {
            Text(
                text = "No major career awards listed yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            awards.forEachIndexed { idx, aw ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = aw.name,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (aw.seasonsText.isNotBlank()) {
                            Text(
                                text = aw.seasonsText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = aw.displayCount,
                        style = BasketbolNumericStyles.tableCellEmphasis,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(start = BasketbolSpacing.sm)
                            .clip(BasketbolRadii.smallShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                            .padding(horizontal = BasketbolSpacing.sm, vertical = BasketbolSpacing.xs / 2)
                    )
                }
                if (idx < awards.lastIndex) {
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }
}
