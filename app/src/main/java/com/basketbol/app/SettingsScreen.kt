package com.basketbol.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.basketbol.app.ui.components.BasketbolTopBar
import com.basketbol.app.ui.components.LocalFloatingNavBarBottomPadding
import com.basketbol.app.ui.components.PhosphorIcons
import com.basketbol.app.ui.theme.BasketbolLayout
import com.basketbol.app.ui.theme.BasketbolMotion
import com.basketbol.app.ui.theme.BasketbolRadii
import com.basketbol.app.ui.theme.BasketbolSpacing
import java.io.File
import java.util.Locale

@Composable
fun SettingsScreen(
    settings: AppSettings,
    updateState: UpdateState,
    promptedUpdateVersion: String? = null,
    userProfile: UserProfile? = null,
    onOpenProfile: (() -> Unit)? = null,
    onSelectTheme: (ThemePreference) -> Unit,
    onSelectRefreshInterval: (RefreshInterval) -> Unit,
    onSelectDefaultStartTab: (StartTabOption) -> Unit,
    onSelectTimezone: (TimezonePreference) -> Unit = {},
    onToggleNotifyOnUpdate: (Boolean) -> Unit = {},
    onCheckForUpdates: () -> Unit,
    onDownloadUpdate: (ReleaseInfo) -> Unit,
    onMarkUpdatePromptShown: (String) -> Unit = {},
    onInstallApk: (File) -> Boolean
) {
    val context = LocalContext.current
    var showChangelogDialog by remember { mutableStateOf(false) }
    var showCreditsDialog by remember { mutableStateOf(false) }
    var showLegalDialog by remember { mutableStateOf(false) }
    var isDataSourceExpanded by remember { mutableStateOf(false) }
    var notificationPermissionHint by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            notificationPermissionHint = false
            onToggleNotifyOnUpdate(true)
        } else {
            notificationPermissionHint = true
            onToggleNotifyOnUpdate(false)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            BasketbolTopBar(title = "Settings")
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(top = 4.dp)
        ) {
            // PROFILE QUICK-ACCESS CARD
            if (onOpenProfile != null) {
                ProfileSummaryCard(
                    userProfile = userProfile,
                    onClick = onOpenProfile
                )
            }

            // PREFERENCES GROUP
            SettingsSectionHeader("PREFERENCES")
            SettingsCardGroup {
                SettingsSegmentRow(
                    title = "Theme",
                    subtitle = "Choose light, dark, or match device",
                    items = ThemePreference.entries,
                    selected = settings.theme,
                    label = { it.label },
                    onSelect = onSelectTheme
                )
                SettingsCardDivider()
                SettingsSegmentRow(
                    title = "Auto-refresh scores",
                    subtitle = "Live game update frequency",
                    items = RefreshInterval.entries,
                    selected = settings.refreshInterval,
                    label = { it.label },
                    onSelect = onSelectRefreshInterval
                )
                SettingsCardDivider()
                SettingsSegmentRow(
                    title = "Default start tab",
                    subtitle = "Screen shown when HoopLive opens",
                    items = StartTabOption.entries,
                    selected = settings.defaultStartTab,
                    label = { it.label },
                    onSelect = onSelectDefaultStartTab
                )
                SettingsCardDivider()
                SettingsSegmentRow(
                    title = "Time zone",
                    subtitle = "Display game times and calendar dates",
                    items = TimezonePreference.entries,
                    selected = settings.timezone,
                    label = { it.label },
                    onSelect = onSelectTimezone
                )
            }

            // UPDATES GROUP
            SettingsSectionHeader("UPDATES")
            SettingsCardGroup {
                UpdateSection(
                    updateState = updateState,
                    promptedUpdateVersion = promptedUpdateVersion,
                    onCheckForUpdates = onCheckForUpdates,
                    onDownloadUpdate = onDownloadUpdate,
                    onMarkUpdatePromptShown = onMarkUpdatePromptShown,
                    onInstallApk = onInstallApk
                )
                SettingsCardDivider()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp)
                        ) {
                            Text(
                                text = "Update reminders",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Notify when a new version is ready",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.notifyOnUpdate,
                            onCheckedChange = { enabled ->
                                if (!enabled) {
                                    notificationPermissionHint = false
                                    onToggleNotifyOnUpdate(false)
                                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        notificationPermissionHint = false
                                        onToggleNotifyOnUpdate(true)
                                    } else {
                                        notificationPermissionLauncher.launch(
                                            Manifest.permission.POST_NOTIFICATIONS
                                        )
                                    }
                                } else {
                                    notificationPermissionHint = false
                                    onToggleNotifyOnUpdate(true)
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                    if (notificationPermissionHint) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Enable notification permission in Android settings for update reminders.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
                SettingsCardDivider()
                SettingsNavRow(
                    title = "Changelog & Releases",
                    subtitle = "See what's new across updates",
                    trailingValue = "v${BuildConfig.VERSION_NAME}",
                    onClick = { showChangelogDialog = true }
                )
            }

            // ABOUT GROUP
            SettingsSectionHeader("ABOUT")
            SettingsCardGroup {
                AboutRow(label = "Version", value = "v${BuildConfig.VERSION_NAME}")
                SettingsCardDivider()

                val chevronRotation by animateFloatAsState(
                    targetValue = if (isDataSourceExpanded) 180f else 0f,
                    animationSpec = tween(
                        durationMillis = BasketbolMotion.DURATION_MICRO,
                        easing = BasketbolMotion.StandardEmphasized
                    ),
                    label = "data_source_chevron"
                )
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isDataSourceExpanded = !isDataSourceExpanded }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Data sources",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Open-Source NBA Datasets, ESPN & NBA Uniform CDN",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = PhosphorIcons.CaretDown,
                            contentDescription = if (isDataSourceExpanded) "Collapse" else "Expand",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(20.dp)
                                .rotate(chevronRotation)
                        )
                    }
                    AnimatedVisibility(
                        visible = isDataSourceExpanded,
                        enter = BasketbolMotion.expandEnter(),
                        exit = BasketbolMotion.collapseExit()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = BasketbolSpacing.lg, end = BasketbolSpacing.lg, bottom = BasketbolSpacing.md)
                                .clip(BasketbolRadii.mediumShape)
                                .background(MaterialTheme.colorScheme.background)
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant,
                                    BasketbolRadii.mediumShape
                                )
                                .padding(horizontal = BasketbolSpacing.md, vertical = BasketbolSpacing.md),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            DataSourceDetailItem(
                                name = "Open-Source NBA Datasets (GitHub)",
                                role = "Community Basketball-Reference CSV data (sumitrodatta/bball-reference-datasets) for open-source rosters & 1946–present franchise history"
                            )
                            DataSourceDetailItem(
                                name = "Basketball Jersey Database & NBA CDN",
                                role = "Complete NBA uniform history including 2026–27 Association, Icon, Statement, City, Classic & Specter jerseys plus every historical era"
                            )
                            DataSourceDetailItem(
                                name = "ESPN & Core Sports APIs",
                                role = "Live scores, play-by-play, standings, injuries, contracts & 2026–27 player portraits"
                            )
                            DataSourceDetailItem(
                                name = "TheSportsDB & Wikipedia",
                                role = "Open backup schedule failover & franchise archive references"
                            )
                        }
                    }
                }
                SettingsCardDivider()
                SettingsNavRow(
                    title = "App Credits",
                    subtitle = "Developer & open-source acknowledgments",
                    onClick = { showCreditsDialog = true }
                )
                SettingsCardDivider()
                SettingsNavRow(
                    title = "Terms & Legal",
                    subtitle = "Disclaimer, trademarks & privacy notice",
                    onClick = { showLegalDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(LocalFloatingNavBarBottomPadding.current + 20.dp))
        }
    }

    if (showChangelogDialog) {
        ChangelogDialog(onDismiss = { showChangelogDialog = false })
    }
    if (showCreditsDialog) {
        AppCreditsDialog(onDismiss = { showCreditsDialog = false })
    }
    if (showLegalDialog) {
        LegalTermsDialog(onDismiss = { showLegalDialog = false })
    }
}

@Composable
private fun ProfileSummaryCard(
    userProfile: UserProfile?,
    onClick: () -> Unit
) {
    val cardShape = BasketbolRadii.largeShape
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BasketbolSpacing.lg, vertical = BasketbolSpacing.sm)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
            .clickable(onClick = onClick)
            .padding(horizontal = BasketbolSpacing.lg, vertical = BasketbolSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.md)
    ) {
        if (!userProfile?.favoriteTeamLogo.isNullOrEmpty()) {
            AsyncImage(
                model = userProfile?.favoriteTeamLogo,
                contentDescription = userProfile?.favoriteTeamName,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(38.dp)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.background)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = PhosphorIcons.User,
                    contentDescription = "Profile",
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = userProfile?.displayName?.ifBlank { "My Profile" } ?: "Set up Profile",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val subtitle = when {
                userProfile == null -> "Pick favorite team, player & game alerts"
                userProfile.favoriteTeamName.isNotEmpty() -> userProfile.favoriteTeamName
                else -> "Manage favorite team & game alerts"
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Icon(
            imageVector = PhosphorIcons.CaretRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SettingsCardGroup(
    content: @Composable ColumnScope.() -> Unit
) {
    val cardShape = BasketbolRadii.largeShape
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BasketbolSpacing.lg)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape),
        content = content
    )
}

@Composable
private fun SettingsCardDivider() {
    HorizontalDivider(
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant,
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}

@Composable
private fun <T> SettingsSegmentRow(
    title: String,
    subtitle: String,
    items: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(10.dp))
        SegmentedSelector(
            items = items,
            selected = selected,
            label = label,
            onSelect = onSelect
        )
    }
}

@Composable
private fun <T> SegmentedSelector(
    items: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit
) {
    val trackShape = BasketbolRadii.mediumShape
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(trackShape)
            .background(MaterialTheme.colorScheme.background)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, trackShape)
            .padding(BasketbolSpacing.xs),
        horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs)
    ) {
        items.forEach { item ->
            val isSelected = item == selected
            val itemShape = BasketbolRadii.smallShape
            val pillBg by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                animationSpec = tween(
                    durationMillis = BasketbolMotion.DURATION_MICRO,
                    easing = BasketbolMotion.StandardEmphasized
                ),
                label = "settings_segment_bg"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(itemShape)
                    .background(pillBg)
                    .clickable { onSelect(item) }
                    .padding(vertical = BasketbolSpacing.sm),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label(item),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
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
}

@Composable
private fun UpdateSection(
    updateState: UpdateState,
    promptedUpdateVersion: String?,
    onCheckForUpdates: () -> Unit,
    onDownloadUpdate: (ReleaseInfo) -> Unit,
    onMarkUpdatePromptShown: (String) -> Unit,
    onInstallApk: (File) -> Boolean
) {
    var needsInstallPermissionHint by remember(updateState) { mutableStateOf(false) }
    var showReleaseNotesDialog by remember { mutableStateOf(false) }

    LaunchedEffect(updateState, promptedUpdateVersion) {
        if (updateState is UpdateState.Available &&
            promptedUpdateVersion != updateState.release.versionName
        ) {
            showReleaseNotesDialog = true
            onMarkUpdatePromptShown(updateState.release.versionName)
        } else if (updateState !is UpdateState.Available) {
            showReleaseNotesDialog = false
        }
    }

    val subtitle = when (updateState) {
        is UpdateState.Idle -> "Current v${BuildConfig.VERSION_NAME} × Check GitHub releases"
        is UpdateState.Checking -> "Checking GitHub releases…"
        is UpdateState.UpToDate -> "Up to date (v${updateState.currentVersion})"
        is UpdateState.Available -> "v${updateState.release.versionName} is ready to download"
        is UpdateState.Downloading -> {
            val mbDone = updateState.downloadedBytes / (1024f * 1024f)
            val mbTotal = updateState.totalBytes.coerceAtLeast(1L) / (1024f * 1024f)
            val mbPerSec = updateState.speedBytesPerSec / (1024f * 1024f)
            String.format(
                Locale.US,
                "Downloading %.1f / %.1f MB (%.1f MB/s)",
                mbDone,
                mbTotal,
                mbPerSec
            )
        }
        is UpdateState.ReadyToInstall -> "v${updateState.versionName} ready to install"
        is UpdateState.Error -> updateState.message
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            ) {
                Text(
                    text = when (updateState) {
                        is UpdateState.Available -> "New update available"
                        is UpdateState.ReadyToInstall -> "Update ready"
                        else -> "App update"
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = when (updateState) {
                        is UpdateState.Error -> MaterialTheme.colorScheme.error
                        is UpdateState.Available,
                        is UpdateState.ReadyToInstall -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }

            when (updateState) {
                is UpdateState.Idle,
                is UpdateState.UpToDate,
                is UpdateState.Error -> {
                    Box(
                        modifier = Modifier
                            .clip(BasketbolRadii.smallShape)
                            .background(MaterialTheme.colorScheme.background)
                            .border(1.dp, MaterialTheme.colorScheme.outline, BasketbolRadii.smallShape)
                            .clickable(onClick = onCheckForUpdates)
                            .padding(horizontal = BasketbolSpacing.md, vertical = BasketbolSpacing.sm)
                    ) {
                        Text(
                            text = if (updateState is UpdateState.Error) "Retry" else "Check",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
                is UpdateState.Checking -> {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                else -> Unit
            }
        }

        when (updateState) {
            is UpdateState.Available -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            showReleaseNotesDialog = false
                            onDownloadUpdate(updateState.release)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp),
                        shape = BasketbolRadii.mediumShape,
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            imageVector = PhosphorIcons.DownloadSimpleFill,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Update to v${updateState.release.versionName}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    TextButton(onClick = { showReleaseNotesDialog = true }) {
                        Text(
                            text = "Notes",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (showReleaseNotesDialog) {
                    AlertDialog(
                        onDismissRequest = { showReleaseNotesDialog = false },
                        containerColor = MaterialTheme.colorScheme.background,
                        shape = BasketbolRadii.largeShape,
                        title = {
                            Text(
                                text = "Update v${updateState.release.versionName}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        },
                        text = {
                            Column(
                                modifier = Modifier
                                    .widthIn(max = BasketbolLayout.maxReadingWidth)
                                    .heightIn(max = 280.dp)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.sm)
                            ) {
                                Text(
                                    text = updateState.release.releaseNotes
                                        .ifBlank { "Bug fixes and improvements." },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    showReleaseNotesDialog = false
                                    onDownloadUpdate(updateState.release)
                                }
                            ) {
                                Text("Update", color = MaterialTheme.colorScheme.primary)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showReleaseNotesDialog = false }) {
                                Text("Later", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    )
                }
            }
            is UpdateState.Downloading -> {
                val progress = if (updateState.totalBytes > 0L) {
                    (updateState.downloadedBytes.toFloat() / updateState.totalBytes.toFloat())
                        .coerceIn(0f, 1f)
                } else {
                    0f
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(BasketbolRadii.smallShape),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
            is UpdateState.ReadyToInstall -> {
                Button(
                    onClick = {
                        val started = onInstallApk(updateState.apkFile)
                        needsInstallPermissionHint = !started
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp),
                    shape = BasketbolRadii.mediumShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        text = "Install Update (v${updateState.versionName})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (needsInstallPermissionHint) {
                    Text(
                        text = "Allow unknown app installs in Android settings, then tap Install again.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            else -> Unit
        }
    }
}

@Composable
private fun AboutRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SettingsSectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(
            start = BasketbolSpacing.lg,
            end = BasketbolSpacing.lg,
            top = BasketbolSpacing.lg,
            bottom = BasketbolSpacing.sm
        )
    )
}

@Composable
private fun DataSourceDetailItem(name: String, role: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = name,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = role,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SettingsNavRow(
    title: String,
    subtitle: String,
    trailingValue: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (!trailingValue.isNullOrEmpty()) {
                Text(
                    text = trailingValue,
                    style = MaterialTheme.typography.labelMedium,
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
    }
}

@Composable
private fun ChangelogDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.background,
        shape = BasketbolRadii.largeShape,
        title = {
            Text(
                text = "Changelog & Releases",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .widthIn(max = BasketbolLayout.maxReadingWidth)
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.md)
            ) {
                APP_CHANGELOGS.forEachIndexed { index, release ->
                    Column(verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.sm)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(BasketbolSpacing.sm),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "v${release.version}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                if (release.version == BuildConfig.VERSION_NAME) {
                                    Text(
                                        text = "Current",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Text(
                                text = release.date,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (release.added.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs)) {
                                Text(
                                    text = "ADDED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                release.added.forEach { item ->
                                    Text(
                                        text = "+ $item",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }
                        }

                        if (release.changed.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs)) {
                                Text(
                                    text = "CHANGED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                release.changed.forEach { item ->
                                    Text(
                                        text = "× $item",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    if (index < APP_CHANGELOGS.lastIndex) {
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = MaterialTheme.colorScheme.primary)
            }
        }
    )
}

@Composable
private fun AppCreditsDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.background,
        shape = BasketbolRadii.largeShape,
        title = {
            Text(
                text = "App Credits",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .widthIn(max = BasketbolLayout.maxReadingWidth)
                    .heightIn(max = 380.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.md)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "HoopLive v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Created & maintained by Jeysi2405",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Column(verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs)) {
                    Text(
                        text = "BUILT WITH",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Kotlin, Jetpack Compose, Material Design 3, Retrofit, OkHttp, Coil, Phosphor Icons, and the Google Sans typeface.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs)) {
                    Text(
                        text = "SPORTS DATA & MEDIA",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Public NBA schedules, standings, rosters, jerseys, and franchise history sourced from open-source GitHub Basketball-Reference datasets, Basketball Jersey Database, ESPN, NBA Uniform CDN, and TheSportsDB.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = MaterialTheme.colorScheme.primary)
            }
        }
    )
}

@Composable
private fun LegalTermsDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.background,
        shape = BasketbolRadii.largeShape,
        title = {
            Text(
                text = "Terms & Legal",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .widthIn(max = BasketbolLayout.maxReadingWidth)
                    .heightIn(max = 400.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.md)
            ) {
                LegalSection(
                    heading = "UNOFFICIAL FAN APP DISCLAIMER",
                    body = "HoopLive is an independent, unofficial fan-made application. It is not affiliated with, endorsed by, sponsored by, or officially connected to the National Basketball Association (NBA), ESPN, Basketball-Reference, or any NBA franchise."
                )
                LegalSection(
                    heading = "TRADEMARKS & LOGOS",
                    body = "All NBA team names, conference and tournament logos, player likenesses, and related marks belong exclusively to their respective owners and are displayed strictly for informational and editorial reference."
                )
                LegalSection(
                    heading = "INFORMATIONAL USE ONLY",
                    body = "Scores, schedules, player statistics, win probabilities, and game odds are provided \"as is\" for general informational and entertainment purposes only. Accuracy or real-time availability is not guaranteed, and odds are not intended as betting or financial advice."
                )
                LegalSection(
                    heading = "PRIVACY & LOCAL DATA",
                    body = "Your profile, favorite team, favorite player, and app preferences are stored locally on your device. HoopLive does not collect, sell, or transmit your personal information to external servers."
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = MaterialTheme.colorScheme.primary)
            }
        }
    )
}

@Composable
private fun LegalSection(heading: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(BasketbolSpacing.xs)) {
        Text(
            text = heading,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
