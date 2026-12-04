package com.basketbol.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FormatListNumbered
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.basketbol.app.ui.components.BasketbolTopBar
import com.basketbol.app.ui.components.FilterTabRow
import com.basketbol.app.ui.components.StateMessage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StandingsScreen(
    conferences: List<ConferenceStandings>,
    isLoading: Boolean,
    errorMessage: String? = null,
    favoriteTeamId: String = "",
    onRefresh: () -> Unit
) {
    var selectedConferenceIndex by remember { mutableIntStateOf(0) }
    val safeConferenceIndex = if (conferences.isNotEmpty()) {
        selectedConferenceIndex.coerceIn(0, conferences.lastIndex)
    } else {
        0
    }
    val entries = remember(conferences, safeConferenceIndex) {
        sortStandingsEntries(
            conferences.getOrNull(safeConferenceIndex)?.standings?.entries.orEmpty()
        )
    }
    val isRefreshing = isLoading && entries.isNotEmpty()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            BasketbolTopBar(title = "Standings")
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (conferences.isNotEmpty()) {
                val conferenceIndices = remember(conferences.size) { conferences.indices.toList() }
                FilterTabRow(
                    items = conferenceIndices,
                    selectedItem = safeConferenceIndex,
                    label = { idx ->
                        conferences.getOrNull(idx)?.name?.ifEmpty { "Conference ${idx + 1}" }
                            ?: "Conference ${idx + 1}"
                    },
                    onSelect = { selectedConferenceIndex = it }
                )
            }

            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                when {
                    isLoading && entries.isEmpty() -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.dp
                        )
                    }
                    entries.isEmpty() -> {
                        StateMessage(
                            message = errorMessage ?: "No standings available",
                            icon = Icons.Outlined.FormatListNumbered,
                            actionLabel = "Retry",
                            onAction = onRefresh,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    else -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "#",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.width(24.dp)
                                )
                                Text(
                                    text = "TEAM",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "W-L",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.width(52.dp)
                                )
                                Text(
                                    text = "PCT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.width(46.dp)
                                )
                                Text(
                                    text = "GB",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.width(38.dp)
                                )
                            }

                            LazyColumn(modifier = Modifier.fillMaxSize()) {
                                itemsIndexed(
                                    entries,
                                    key = { idx, item -> item.team.id.ifEmpty { idx.toString() } }
                                ) { index, entry ->
                                    when (index) {
                                        0 -> TierLabel("PLAYOFFS")
                                        6 -> {
                                            HorizontalDivider(
                                                thickness = 1.dp,
                                                color = MaterialTheme.colorScheme.outline,
                                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                                            )
                                            TierLabel("PLAY-IN")
                                        }
                                        10 -> {
                                            HorizontalDivider(
                                                thickness = 1.dp,
                                                color = MaterialTheme.colorScheme.outline,
                                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                                            )
                                            TierLabel("NON-PLAYOFFS")
                                        }
                                    }

                                    val wins = entry.stats.find { it.name == "wins" }?.displayValue ?: "-"
                                    val losses = entry.stats.find { it.name == "losses" }?.displayValue ?: "-"
                                    val pct = entry.stats.find { it.name == "winPercent" }?.displayValue ?: "-"
                                    val gb = entry.stats.find { it.name == "gamesBehind" }?.displayValue ?: "-"
                                    val isFavorite = favoriteTeamId.isNotEmpty() && entry.team.id == favoriteTeamId

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .then(
                                                if (isFavorite) {
                                                    Modifier.background(MaterialTheme.colorScheme.surface)
                                                } else {
                                                    Modifier
                                                }
                                            )
                                            .padding(horizontal = 20.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${index + 1}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.width(24.dp)
                                        )
                                        AsyncImage(
                                            model = entry.team.logos.firstOrNull()?.href,
                                            contentDescription = entry.team.displayName,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = entry.team.displayName.ifEmpty { entry.team.abbreviation },
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (isFavorite) FontWeight.SemiBold else FontWeight.Normal,
                                            color = MaterialTheme.colorScheme.onBackground,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "$wins-$losses",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onBackground,
                                            textAlign = TextAlign.End,
                                            modifier = Modifier.width(52.dp)
                                        )
                                        Text(
                                            text = pct,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.End,
                                            modifier = Modifier.width(46.dp)
                                        )
                                        Text(
                                            text = gb,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.End,
                                            modifier = Modifier.width(38.dp)
                                        )
                                    }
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
private fun TierLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 4.dp)
    )
}
