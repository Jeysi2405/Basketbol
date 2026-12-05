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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.basketbol.app.ui.components.BasketbolTopBar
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
    onToggleNotifyOnGame: (Boolean) -> Unit,
    onLoadTeamRoster: (String) -> Unit = {},
    onRetryTeams: () -> Unit = {},
    onProfileMessage: (String?) -> Unit,
    onDeleteProfile: () -> Unit,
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
                    onToggleNotifyOnGame = { enabled ->
                        if (enabled) {
                            ensureNotificationPermission { onToggleNotifyOnGame(true) }
                        } else {
                            onToggleNotifyOnGame(false)
                        }
                    },
                    onLoadTeamRoster = onLoadTeamRoster,
                    onRetryTeams = onRetryTeams,
                    onDeleteProfile = onDeleteProfile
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
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Customize your profile with your favorite NBA team, favorite player, and game alerts.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        MinimalTextField(
            value = displayName,
            onValueChange = { displayName = it },
            placeholder = "Display name"
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.surface)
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
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            Text(
                text = selectedTeam?.displayName ?: "Favorite team (optional)",
                style = MaterialTheme.typography.bodyMedium,
                color = if (selectedTeam != null) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.weight(1f)
            )
            Text(
                text = if (selectedTeam != null) "Change" else "Choose",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.surface)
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
                        .size(24.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            Text(
                text = selectedPlayer?.displayName ?: "Favorite player (optional)",
                style = MaterialTheme.typography.bodyMedium,
                color = if (selectedPlayer != null) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.weight(1f)
            )
            Text(
                text = if (selectedPlayer != null) "Change" else "Choose",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.surface)
                .clickable { notifyOnGame = !notifyOnGame }
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = "Game notifications",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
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

        if (!profileMessage.isNullOrBlank()) {
            Text(
                text = profileMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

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
                .height(48.dp),
            shape = MaterialTheme.shapes.medium,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text(
                text = "Create profile",
                style = MaterialTheme.typography.labelLarge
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
    onToggleNotifyOnGame: (Boolean) -> Unit,
    onLoadTeamRoster: (String) -> Unit,
    onRetryTeams: () -> Unit,
    onDeleteProfile: () -> Unit
) {
    var showEditNameDialog by remember { mutableStateOf(false) }
    var showTeamPicker by remember { mutableStateOf(false) }
    var showPlayerPicker by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val initial = profile.displayName.firstOrNull()?.uppercaseChar()?.toString() ?: "B"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Account header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initial,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = profile.displayName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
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
            TextButton(onClick = { showEditNameDialog = true }) {
                Text(
                    text = "Edit",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (!profileMessage.isNullOrBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .clickable(onClick = onDismissMessage)
                    .padding(horizontal = 20.dp, vertical = 10.dp),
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

        // Favorite Team
        SectionLabel("FAVORITE TEAM")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showTeamPicker = true }
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (profile.favoriteTeamLogo.isNotEmpty()) {
                AsyncImage(
                    model = profile.favoriteTeamLogo,
                    contentDescription = profile.favoriteTeamName,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = profile.favoriteTeamName.ifEmpty { "Select a team" },
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (profile.favoriteTeamName.isNotEmpty()) {
                        MaterialTheme.colorScheme.onBackground
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
                Text(
                    text = "Pins games to top and highlights standings",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = if (profile.favoriteTeamId.isNotEmpty()) "Change" else "Choose",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Favorite Player
        SectionLabel("FAVORITE PLAYER")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showPlayerPicker = true }
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (profile.favoritePlayerAvatar.isNotEmpty()) {
                AsyncImage(
                    model = profile.favoritePlayerAvatar,
                    contentDescription = profile.favoritePlayerName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
                Spacer(modifier = Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                val playerTitle = if (profile.favoritePlayerName.isNotEmpty()) {
                    if (profile.favoritePlayerTeamAbbr.isNotEmpty()) {
                        "${profile.favoritePlayerName} (${profile.favoritePlayerTeamAbbr})"
                    } else {
                        profile.favoritePlayerName
                    }
                } else {
                    "Select a player"
                }
                Text(
                    text = playerTitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (profile.favoritePlayerName.isNotEmpty()) {
                        MaterialTheme.colorScheme.onBackground
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
                Text(
                    text = "Track your favorite player's games",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = if (profile.favoritePlayerId.isNotEmpty()) "Change" else "Choose",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Notifications
        SectionLabel("GAME ALERTS")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggleNotifyOnGame(!profile.notifyOnGame) }
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = "Notify on game day & live",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Alerts when your favorite team or player has a game",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = profile.notifyOnGame,
                onCheckedChange = onToggleNotifyOnGame,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                    checkedTrackColor = MaterialTheme.colorScheme.primary
                )
            )
        }

        // Data
        SectionLabel("DATA")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showDeleteConfirm = true }
                .padding(horizontal = 20.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Delete local profile",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error
            )
        }
    }

    if (showEditNameDialog) {
        var nameInput by remember { mutableStateOf(profile.displayName) }
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            containerColor = MaterialTheme.colorScheme.background,
            title = {
                Text(
                    text = "Display name",
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                MinimalTextField(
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
            title = {
                Text(
                    text = "Delete local profile?",
                    style = MaterialTheme.typography.titleMedium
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
                onSelectFavoriteTeam(team)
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
                onSelectFavoritePlayer(player, team)
                showPlayerPicker = false
            },
            onDismiss = { showPlayerPicker = false }
        )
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
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Favorite Player",
                    style = MaterialTheme.typography.titleMedium,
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
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(teams, key = { it.id }) { team ->
                        val isSelected = team.id == activeTeamId
                        val chipShape = RoundedCornerShape(14.dp)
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

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                placeholder = {
                    Text(
                        text = "Search players",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Clear",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                textStyle = MaterialTheme.typography.bodyMedium,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.outline,
                    unfocusedBorderColor = Color.Transparent
                )
            )

            when {
                isTeamsLoading && teams.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.dp
                        )
                    }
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
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.dp
                        )
                    }
                }
                else -> {
                    LazyColumn(modifier = Modifier.fillMaxWidth()) {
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
                                    .padding(horizontal = 20.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (avatar.isNotEmpty()) {
                                    AsyncImage(
                                        model = avatar,
                                        contentDescription = player.displayName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.surfaceVariant)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.surfaceVariant),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Person,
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
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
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
                                        imageVector = Icons.Outlined.Check,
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
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Favorite Team",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (selectedTeamId.isNotEmpty()) {
                    TextButton(onClick = { onSelect(null) }) {
                        Text("Clear", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                placeholder = {
                    Text(
                        text = "Search teams",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Clear",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                textStyle = MaterialTheme.typography.bodyMedium,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.outline,
                    unfocusedBorderColor = Color.Transparent
                )
            )

            when {
                isTeamsLoading && teams.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.dp
                        )
                    }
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
                    LazyColumn(modifier = Modifier.fillMaxWidth()) {
                        items(filteredTeams, key = { it.id }) { team ->
                            val isSelected = team.id == selectedTeamId
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelect(team) }
                                    .padding(horizontal = 20.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    model = team.logos.firstOrNull()?.href,
                                    contentDescription = team.displayName,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = team.displayName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Outlined.Check,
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

@Composable
private fun MinimalTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        singleLine = true,
        shape = MaterialTheme.shapes.medium,
        textStyle = MaterialTheme.typography.bodyMedium,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedBorderColor = MaterialTheme.colorScheme.outline,
            unfocusedBorderColor = Color.Transparent,
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            cursorColor = MaterialTheme.colorScheme.primary
        )
    )
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 6.dp)
    )
}
