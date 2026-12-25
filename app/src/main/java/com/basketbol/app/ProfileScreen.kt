package com.basketbol.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.basketbol.app.ui.components.BasketbolTopBar
import com.basketbol.app.ui.components.PhosphorIcons
import com.basketbol.app.ui.components.RosterListSkeleton
import com.basketbol.app.ui.components.StateMessage

@Composable
fun ProfileScreen(
    userProfile: UserProfile?,
    teams: List<NbaTeamInfo>,
    isTeamsLoading: Boolean = false,
    rosterPlayers: List<RosterAthlete> = emptyList(),
    isRosterLoading: Boolean = false,
    profileMessage: String?,
    onCreateProfile: (String, NbaTeamInfo?, RosterAthlete?, NbaTeamInfo?, Boolean) -> Unit,
    onUpdateDisplayName: (String) -> Unit,
    onSelectFavoriteTeam: (NbaTeamInfo?) -> Unit,
    onSelectFavoritePlayer: (RosterAthlete?, NbaTeamInfo?) -> Unit,
    onAddFavoriteTeam: (NbaTeamInfo) -> Unit = {},
    onRemoveFavoriteTeam: (String) -> Unit = {},
    onAddFavoritePlayer: (RosterAthlete, NbaTeamInfo?) -> Unit = { _, _ -> },
    onRemoveFavoritePlayer: (String) -> Unit = {},
    onToggleNotifyOnGame: (Boolean) -> Unit,
    onUpdateAlertPreferences: (tipoff: Boolean, liveStart: Boolean, closeFourth: Boolean, finalScore: Boolean) -> Unit = { _, _, _, _ -> },
    onLoadTeamRoster: (String) -> Unit = {},
    onRetryTeams: () -> Unit = {},
    onProfileMessage: (String?) -> Unit,
    onDeleteProfile: () -> Unit,
    onOpenTeamItem: (FavoriteTeamItem) -> Unit = {},
    onOpenPlayerItem: (FavoritePlayerItem) -> Unit = {},
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var pendingNotificationCallback by remember { mutableStateOf<(() -> Unit)?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            pendingNotificationCallback?.invoke()
        } else {
            onProfileMessage("Enable notification permission in Android settings for game alerts")
        }
        pendingNotificationCallback = null
    }

    fun ensureNotificationPermission(onGranted: () -> Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                onGranted()
            } else {
                pendingNotificationCallback = onGranted
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            onGranted()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            BasketbolTopBar(title = "Profile", onBack = onBack)
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .navigationBarsPadding()
        ) {
            if (userProfile == null) {
                CreateProfileForm(
                    teams = teams,
                    isTeamsLoading = isTeamsLoading,
                    rosterPlayers = rosterPlayers,
                    isRosterLoading = isRosterLoading,
                    profileMessage = profileMessage,
                    onCreateProfile = { name, team, player, playerTeam, notify ->
                        if (notify) {
                            ensureNotificationPermission {
                                onCreateProfile(name, team, player, playerTeam, true)
                            }
                        } else {
                            onCreateProfile(name, team, player, playerTeam, false)
                        }
                    },
                    onLoadTeamRoster = onLoadTeamRoster,
                    onRetryTeams = onRetryTeams
                )
            } else {
                ActiveProfileContent(
                    profile = userProfile,
                    teams = teams,
                    isTeamsLoading = isTeamsLoading,
                    rosterPlayers = rosterPlayers,
                    isRosterLoading = isRosterLoading,
                    profileMessage = profileMessage,
                    onDismissMessage = { onProfileMessage(null) },
                    onUpdateDisplayName = onUpdateDisplayName,
                    onSelectFavoriteTeam = onSelectFavoriteTeam,
                    onSelectFavoritePlayer = onSelectFavoritePlayer,
                    onAddFavoriteTeam = onAddFavoriteTeam,
                    onRemoveFavoriteTeam = onRemoveFavoriteTeam,
                    onAddFavoritePlayer = onAddFavoritePlayer,
                    onRemoveFavoritePlayer = onRemoveFavoritePlayer,
                    onToggleNotifyOnGame = { enabled ->
                        if (enabled) {
                            ensureNotificationPermission { onToggleNotifyOnGame(true) }
                        } else {
                            onToggleNotifyOnGame(false)
                        }
                    },
                    onUpdateAlertPreferences = onUpdateAlertPreferences,
                    onLoadTeamRoster = onLoadTeamRoster,
                    onRetryTeams = onRetryTeams,
                    onDeleteProfile = onDeleteProfile,
                    onOpenTeamItem = onOpenTeamItem,
                    onOpenPlayerItem = onOpenPlayerItem
                )
            }
        }
    }
}

@Composable
private fun CreateProfileForm(
    teams: List<NbaTeamInfo>,
    isTeamsLoading: Boolean,
    rosterPlayers: List<RosterAthlete>,
    isRosterLoading: Boolean,
    profileMessage: String?,
    onCreateProfile: (String, NbaTeamInfo?, RosterAthlete?, NbaTeamInfo?, Boolean) -> Unit,
    onLoadTeamRoster: (String) -> Unit,
    onRetryTeams: () -> Unit
) {
    var displayName by remember { mutableStateOf("") }
    var selectedTeam by remember { mutableStateOf<NbaTeamInfo?>(null) }
    var selectedPlayer by remember { mutableStateOf<RosterAthlete?>(null) }
    var selectedPlayerTeam by remember { mutableStateOf<NbaTeamInfo?>(null) }
    var notifyOnGame by remember { mutableStateOf(true) }
    var showTeamPicker by remember { mutableStateOf(false) }
    var showPlayerPicker by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Customize HoopLive with your favorite NBA team, favorite player, and game alerts.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 18.dp)
        )

        ProfileCardGroup {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "DISPLAY NAME",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 0.5.sp
                )
                CompactProfileInput(
                    value = displayName,
                    onValueChange = { displayName = it },
                    placeholder = "Enter your name"
                )
            }

            ProfileCardDivider()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showTeamPicker = true }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val teamLogo = selectedTeam?.logos?.firstOrNull()?.href.orEmpty()
                if (teamLogo.isNotEmpty()) {
                    AsyncImage(
                        model = teamLogo,
                        contentDescription = selectedTeam?.displayName,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = selectedTeam?.displayName ?: "Favorite team",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = if (selectedTeam != null) {
                            MaterialTheme.colorScheme.onBackground
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                    Text(
                        text = if (selectedTeam != null) "Tap to change" else "Optional • Pins games to top",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = PhosphorIcons.CaretRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier.size(18.dp)
                )
            }

            ProfileCardDivider()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showPlayerPicker = true }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val playerAvatar = selectedPlayer?.headshot?.href?.ifBlank { null }
                    ?: selectedPlayer?.id?.takeIf { it.isNotBlank() }
                        ?.let { "https://a.espncdn.com/i/headshots/nba/players/full/$it.png" }
                        .orEmpty()
                if (playerAvatar.isNotEmpty()) {
                    AsyncImage(
                        model = playerAvatar,
                        contentDescription = selectedPlayer?.displayName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = selectedPlayer?.displayName ?: "Favorite player",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = if (selectedPlayer != null) {
                            MaterialTheme.colorScheme.onBackground
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                    Text(
                        text = if (selectedPlayer != null) "Tap to change" else "Optional • Follow game alerts",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = PhosphorIcons.CaretRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier.size(18.dp)
                )
            }

            ProfileCardDivider()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { notifyOnGame = !notifyOnGame }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp)
                ) {
                    Text(
                        text = "Game alerts",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Notify when favorite team or player plays",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = notifyOnGame,
                    onCheckedChange = { notifyOnGame = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                        checkedTrackColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        }

        if (!profileMessage.isNullOrBlank()) {
            Text(
                text = profileMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 18.dp)
            )
        }

        Button(
            onClick = {
                onCreateProfile(
                    displayName,
                    selectedTeam,
                    selectedPlayer,
                    selectedPlayerTeam,
                    notifyOnGame
                )
            },
            enabled = displayName.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(48.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text(
                text = "Create profile",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }

    if (showTeamPicker) {
        TeamPickerBottomSheet(
            teams = teams,
            isTeamsLoading = isTeamsLoading,
            selectedTeamId = selectedTeam?.id.orEmpty(),
            onSelect = { team ->
                selectedTeam = team
                showTeamPicker = false
            },
            onRetryTeams = onRetryTeams,
            onDismiss = { showTeamPicker = false }
        )
    }

    if (showPlayerPicker) {
        PlayerPickerBottomSheet(
            teams = teams,
            isTeamsLoading = isTeamsLoading,
            initialTeamId = selectedPlayerTeam?.id ?: selectedTeam?.id.orEmpty(),
            selectedPlayerId = selectedPlayer?.id.orEmpty(),
            rosterPlayers = rosterPlayers,
            isRosterLoading = isRosterLoading,
            onLoadTeamRoster = onLoadTeamRoster,
            onRetryTeams = onRetryTeams,
            onSelect = { player, team ->
                selectedPlayer = player
                selectedPlayerTeam = team
                showPlayerPicker = false
            },
            onDismiss = { showPlayerPicker = false }
        )
    }
}

@Composable
private fun ActiveProfileContent(
    profile: UserProfile,
    teams: List<NbaTeamInfo>,
    isTeamsLoading: Boolean,
    rosterPlayers: List<RosterAthlete>,
    isRosterLoading: Boolean,
    profileMessage: String?,
    onDismissMessage: () -> Unit,
    onUpdateDisplayName: (String) -> Unit,
    onSelectFavoriteTeam: (NbaTeamInfo?) -> Unit,
    onSelectFavoritePlayer: (RosterAthlete?, NbaTeamInfo?) -> Unit,
    onAddFavoriteTeam: (NbaTeamInfo) -> Unit,
    onRemoveFavoriteTeam: (String) -> Unit,
    onAddFavoritePlayer: (RosterAthlete, NbaTeamInfo?) -> Unit,
    onRemoveFavoritePlayer: (String) -> Unit,
    onToggleNotifyOnGame: (Boolean) -> Unit,
    onUpdateAlertPreferences: (Boolean, Boolean, Boolean, Boolean) -> Unit,
    onLoadTeamRoster: (String) -> Unit,
    onRetryTeams: () -> Unit,
    onDeleteProfile: () -> Unit,
    onOpenTeamItem: (FavoriteTeamItem) -> Unit,
    onOpenPlayerItem: (FavoritePlayerItem) -> Unit
) {
    var showEditNameDialog by remember { mutableStateOf(false) }
    var showTeamPicker by remember { mutableStateOf(false) }
    var showPlayerPicker by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val followedTeams = remember(profile) { profile.resolvedFavoriteTeams() }
    val followedPlayers = remember(profile) { profile.resolvedFavoritePlayers() }

    val initial = profile.displayName.firstOrNull()?.uppercaseChar()?.toString() ?: "H"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 6.dp, bottom = 24.dp)
    ) {
        // Profile Header Card
        ProfileCardGroup {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.background)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (profile.favoriteTeamLogo.isNotEmpty()) {
                        AsyncImage(
                            model = profile.favoriteTeamLogo,
                            contentDescription = profile.favoriteTeamName,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(30.dp)
                        )
                    } else {
                        Text(
                            text = initial,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profile.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Local profile",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.background)
                        .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                        .clickable { showEditNameDialog = true }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Edit",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        if (!profileMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                    .clickable(onClick = onDismissMessage)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = profileMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Dismiss",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Followed Teams Group (Multi-Favorite)
        ProfileSectionHeader("FOLLOWED TEAMS (${followedTeams.size})")
        ProfileCardGroup {
            followedTeams.forEachIndexed { idx, favTeam ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenTeamItem(favTeam) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (favTeam.logo.isNotEmpty()) {
                        AsyncImage(
                            model = favTeam.logo,
                            contentDescription = favTeam.name,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = favTeam.name.ifBlank { favTeam.abbr },
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (idx == 0) "Primary • Pinned on Games & Widget" else "Followed • Pinned & Alerts",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = PhosphorIcons.X,
                        contentDescription = "Remove team",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier
                            .size(20.dp)
                            .clickable { onRemoveFavoriteTeam(favTeam.id) }
                    )
                }
                ProfileCardDivider()
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showTeamPicker = true }
                    .padding(horizontal = 16.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = PhosphorIcons.Plus,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (followedTeams.isEmpty()) "Add favorite team" else "Follow another team",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Followed Players Group (Multi-Favorite)
        ProfileSectionHeader("FOLLOWED PLAYERS (${followedPlayers.size})")
        ProfileCardGroup {
            followedPlayers.forEachIndexed { idx, favPlayer ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenPlayerItem(favPlayer) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (favPlayer.avatar.isNotEmpty()) {
                        AsyncImage(
                            model = favPlayer.avatar,
                            contentDescription = favPlayer.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = favPlayer.name,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = favPlayer.teamAbbr.takeIf { it.isNotBlank() }?.let { "$it • Tap for stats" }
                                ?: "Tap for player stats",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = PhosphorIcons.X,
                        contentDescription = "Remove player",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier
                            .size(20.dp)
                            .clickable { onRemoveFavoritePlayer(favPlayer.id) }
                    )
                }
                ProfileCardDivider()
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showPlayerPicker = true }
                    .padding(horizontal = 16.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = PhosphorIcons.Plus,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (followedPlayers.isEmpty()) "Add favorite player" else "Follow another player",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Custom Alert Controls Group
        ProfileSectionHeader("CUSTOM GAME ALERTS")
        ProfileCardGroup {
            ProfileAlertToggleRow(
                title = "Game alerts",
                subtitle = "Master switch for all followed teams & players",
                checked = profile.notifyOnGame,
                onCheckedChange = onToggleNotifyOnGame
            )
            if (profile.notifyOnGame) {
                ProfileCardDivider()
                ProfileAlertToggleRow(
                    title = "Game-day tipoff reminder",
                    subtitle = "Heads-up on game day before tipoff",
                    checked = profile.notifyTipoff,
                    onCheckedChange = {
                        onUpdateAlertPreferences(it, profile.notifyLiveStart, profile.notifyCloseFourth, profile.notifyFinalScore)
                    }
                )
                ProfileCardDivider()
                ProfileAlertToggleRow(
                    title = "Live game start",
                    subtitle = "Notify when a followed game tips off live",
                    checked = profile.notifyLiveStart,
                    onCheckedChange = {
                        onUpdateAlertPreferences(profile.notifyTipoff, it, profile.notifyCloseFourth, profile.notifyFinalScore)
                    }
                )
                ProfileCardDivider()
                ProfileAlertToggleRow(
                    title = "Close 4th quarter & OT",
                    subtitle = "Crunch-time alert when within 6 points in Q4/OT",
                    checked = profile.notifyCloseFourth,
                    onCheckedChange = {
                        onUpdateAlertPreferences(profile.notifyTipoff, profile.notifyLiveStart, it, profile.notifyFinalScore)
                    }
                )
                ProfileCardDivider()
                ProfileAlertToggleRow(
                    title = "Final score",
                    subtitle = "Send final score once the buzzer sounds",
                    checked = profile.notifyFinalScore,
                    onCheckedChange = {
                        onUpdateAlertPreferences(profile.notifyTipoff, profile.notifyLiveStart, profile.notifyCloseFourth, it)
                    }
                )
            }
        }

        // Account Data Group
        ProfileSectionHeader("ACCOUNT")
        ProfileCardGroup {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDeleteConfirm = true }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Delete local profile",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.error
                )
                Icon(
                    imageVector = PhosphorIcons.CaretRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }

    if (showEditNameDialog) {
        var nameInput by remember { mutableStateOf(profile.displayName) }
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            containerColor = MaterialTheme.colorScheme.background,
            shape = RoundedCornerShape(22.dp),
            title = {
                Text(
                    text = "Display name",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                CompactProfileInput(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    placeholder = "Display name"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateDisplayName(nameInput)
                        showEditNameDialog = false
                    },
                    enabled = nameInput.isNotBlank()
                ) {
                    Text("Save", color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = MaterialTheme.colorScheme.background,
            shape = RoundedCornerShape(22.dp),
            title = {
                Text(
                    text = "Delete local profile?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "This removes your profile from this device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteProfile()
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    if (showTeamPicker) {
        TeamPickerBottomSheet(
            teams = teams,
            isTeamsLoading = isTeamsLoading,
            selectedTeamId = profile.favoriteTeamId,
            onSelect = { team ->
                if (team != null) {
                    onAddFavoriteTeam(team)
                } else {
                    onSelectFavoriteTeam(null)
                }
                showTeamPicker = false
            },
            onRetryTeams = onRetryTeams,
            onDismiss = { showTeamPicker = false }
        )
    }

    if (showPlayerPicker) {
        PlayerPickerBottomSheet(
            teams = teams,
            isTeamsLoading = isTeamsLoading,
            initialTeamId = profile.favoritePlayerTeamId.ifEmpty { profile.favoriteTeamId },
            selectedPlayerId = profile.favoritePlayerId,
            rosterPlayers = rosterPlayers,
            isRosterLoading = isRosterLoading,
            onLoadTeamRoster = onLoadTeamRoster,
            onRetryTeams = onRetryTeams,
            onSelect = { player, team ->
                if (player != null) {
                    onAddFavoritePlayer(player, team)
                } else {
                    onSelectFavoritePlayer(null, null)
                }
                showPlayerPicker = false
            },
            onDismiss = { showPlayerPicker = false }
        )
    }
}

@Composable
private fun ProfileAlertToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}

@Composable
private fun ProfileCardGroup(
    content: @Composable ColumnScope.() -> Unit
) {
    val cardShape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape),
        content = content
    )
}

@Composable
private fun ProfileCardDivider() {
    HorizontalDivider(
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant,
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}

@Composable
private fun ProfileSectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        letterSpacing = 0.6.sp,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 7.dp)
    )
}

@Composable
private fun CompactProfileInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    val fieldShape = RoundedCornerShape(14.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(fieldShape)
            .background(MaterialTheme.colorScheme.background)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, fieldShape)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        if (value.isEmpty()) {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onBackground
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun SheetSearchBar(
    query: String,
    placeholder: String,
    onQueryChange: (String) -> Unit
) {
    val fieldShape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .height(44.dp)
            .clip(fieldShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, fieldShape)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = PhosphorIcons.MagnifyingGlass,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (query.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onBackground
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (query.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { onQueryChange("") },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = PhosphorIcons.X,
                    contentDescription = "Clear",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlayerPickerBottomSheet(
    teams: List<NbaTeamInfo>,
    isTeamsLoading: Boolean,
    initialTeamId: String,
    selectedPlayerId: String,
    rosterPlayers: List<RosterAthlete>,
    isRosterLoading: Boolean,
    onLoadTeamRoster: (String) -> Unit,
    onRetryTeams: () -> Unit,
    onSelect: (RosterAthlete?, NbaTeamInfo?) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var activeTeamId by remember(teams, initialTeamId) {
        mutableStateOf(
            initialTeamId.ifBlank { teams.firstOrNull()?.id.orEmpty() }
        )
    }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(activeTeamId) {
        if (activeTeamId.isNotBlank()) {
            onLoadTeamRoster(activeTeamId)
        }
    }

    val activeTeam = remember(teams, activeTeamId) {
        teams.find { it.id == activeTeamId }
    }
    val filteredPlayers = remember(rosterPlayers, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) rosterPlayers
        else rosterPlayers.filter {
            it.displayName.contains(q, ignoreCase = true) ||
                it.jersey.contains(q, ignoreCase = true)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Favorite Player",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (selectedPlayerId.isNotEmpty()) {
                    TextButton(onClick = { onSelect(null, null) }) {
                        Text("Clear", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            if (teams.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(teams, key = { it.id }) { team ->
                        val isSelected = team.id == activeTeamId
                        val chipShape = CircleShape
                        Row(
                            modifier = Modifier
                                .clip(chipShape)
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surface
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outlineVariant,
                                    chipShape
                                )
                                .clickable { activeTeamId = team.id }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            val logo = team.logos.firstOrNull()?.href.orEmpty()
                            if (logo.isNotEmpty()) {
                                AsyncImage(
                                    model = logo,
                                    contentDescription = team.abbreviation,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = team.abbreviation,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onBackground
                                }
                            )
                        }
                    }
                }
            }

            SheetSearchBar(
                query = searchQuery,
                placeholder = "Search players",
                onQueryChange = { searchQuery = it }
            )

            when {
                isTeamsLoading && teams.isEmpty() -> {
                    RosterListSkeleton(count = 5)
                }
                teams.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        StateMessage(
                            message = "Unable to load teams",
                            actionLabel = "Retry",
                            onAction = onRetryTeams
                        )
                    }
                }
                isRosterLoading && rosterPlayers.isEmpty() -> {
                    RosterListSkeleton(count = 5)
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(bottom = 20.dp)
                    ) {
                        items(filteredPlayers, key = { it.id.ifEmpty { it.displayName } }) { player ->
                            val isSelected = player.id == selectedPlayerId
                            val avatar = player.headshot?.href?.ifBlank { null }
                                ?: player.id.takeIf { it.isNotBlank() }
                                    ?.let { "https://a.espncdn.com/i/headshots/nba/players/full/$it.png" }
                                    .orEmpty()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelect(player, activeTeam) }
                                    .padding(horizontal = 18.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (avatar.isNotEmpty()) {
                                    AsyncImage(
                                        model = avatar,
                                        contentDescription = player.displayName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.surfaceVariant)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.surfaceVariant),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = PhosphorIcons.User,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = player.displayName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    val pos = player.position?.abbreviation.orEmpty()
                                    val jersey = player.jersey
                                    if (pos.isNotEmpty() || jersey.isNotEmpty()) {
                                        Text(
                                            text = "#${jersey.ifEmpty { "-" }} $pos",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = PhosphorIcons.CheckCircleFill,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TeamPickerBottomSheet(
    teams: List<NbaTeamInfo>,
    isTeamsLoading: Boolean,
    selectedTeamId: String,
    onSelect: (NbaTeamInfo?) -> Unit,
    onRetryTeams: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }
    val filteredTeams = remember(teams, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) teams
        else teams.filter {
            it.displayName.contains(q, ignoreCase = true) ||
                it.abbreviation.contains(q, ignoreCase = true)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Favorite Team",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (selectedTeamId.isNotEmpty()) {
                    TextButton(onClick = { onSelect(null) }) {
                        Text("Clear", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            SheetSearchBar(
                query = searchQuery,
                placeholder = "Search teams",
                onQueryChange = { searchQuery = it }
            )

            when {
                isTeamsLoading && teams.isEmpty() -> {
                    RosterListSkeleton(count = 5)
                }
                teams.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        StateMessage(
                            message = "Unable to load teams",
                            actionLabel = "Retry",
                            onAction = onRetryTeams
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(bottom = 20.dp)
                    ) {
                        items(filteredTeams, key = { it.id }) { team ->
                            val isSelected = team.id == selectedTeamId
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelect(team) }
                                    .padding(horizontal = 18.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    model = team.logos.firstOrNull()?.href,
                                    contentDescription = team.displayName,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = team.displayName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = PhosphorIcons.CheckCircleFill,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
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
