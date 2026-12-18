package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.AppRuleEntity
import com.example.data.model.AppModeOverride
import com.example.data.model.BlockScope
import com.example.data.model.InstallableAppInfo
import com.example.ui.components.ColorfulIconBadge
import com.example.ui.components.StaggeredRevealItem
import com.example.ui.components.Tactile3DButton
import com.example.ui.components.TactileTileChip
import com.example.ui.components.TactileTone
import com.example.ui.components.VibrantSectionCard
import com.example.ui.components.toneTextColor
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalBotanicalAccents
import com.example.ui.theme.LocalFloatingBarInset
import com.example.ui.util.AppIconCache
import com.example.ui.viewmodel.AppListFilter
import com.example.ui.viewmodel.DashboardUiState

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AppsScreen(
    uiState: DashboardUiState,
    onSearchChange: (String) -> Unit,
    onSelectFilter: (AppListFilter) -> Unit,
    onRefreshInstalledApps: (force: Boolean) -> Unit,
    onAddApp: (InstallableAppInfo) -> Unit,
    onRemoveApp: (AppRuleEntity) -> Unit,
    onToggleApp: (AppRuleEntity, Boolean) -> Unit,
    onUpdateScope: (AppRuleEntity, BlockScope) -> Unit,
    onUpdateModeOverride: (AppRuleEntity, AppModeOverride) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddAppSheet by remember { mutableStateOf(false) }
    var pickerQuery by remember { mutableStateOf("") }
    val s = LocalAppStrings.current
    val bottomClearance = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() +
        LocalFloatingBarInset.current

    val openPickerSheet: () -> Unit = {
        pickerQuery = ""
        onRefreshInstalledApps(false)
        showAddAppSheet = true
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        ColorfulIconBadge(
                            icon = Icons.Default.Apps,
                            tone = TactileTone.VIOLET,
                            size = 44.dp,
                            iconSize = 22.dp
                        )
                        Column {
                            Text(
                                text = s.appsScreenTitle,
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (uiState.rules.isEmpty()) {
                                    s.appsScreenEmptySub
                                } else {
                                    s.fmt(s.appsScreenActiveSub, uiState.activeAppsCount)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Tactile3DButton(
                        text = s.addBtn,
                        onClick = openPickerSheet,
                        tone = TactileTone.VIOLET,
                        icon = Icons.Default.Add,
                        minHeight = 44.dp,
                        cornerRadius = 14.dp,
                        modifier = Modifier.testTag("add_app_button")
                    )
                }

                if (uiState.rules.isNotEmpty()) {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = { Text(s.appsSearchHint) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(Icons.Default.Close, contentDescription = s.clearSearchDesc)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("apps_search_input")
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TactileTileChip(
                            label = s.filterAll,
                            selected = uiState.selectedFilter == AppListFilter.ALL,
                            onClick = { onSelectFilter(AppListFilter.ALL) },
                            tone = TactileTone.EMERALD,
                            modifier = Modifier.testTag("filter_all_chip")
                        )
                        TactileTileChip(
                            label = s.filterSocial,
                            selected = uiState.selectedFilter == AppListFilter.SOCIAL,
                            onClick = { onSelectFilter(AppListFilter.SOCIAL) },
                            tone = TactileTone.VIOLET,
                            modifier = Modifier.testTag("filter_social_chip")
                        )
                        TactileTileChip(
                            label = s.filterActive,
                            selected = uiState.selectedFilter == AppListFilter.ACTIVE,
                            onClick = { onSelectFilter(AppListFilter.ACTIVE) },
                            tone = TactileTone.COBALT,
                            modifier = Modifier.testTag("filter_active_chip")
                        )
                    }
                }
            }

            if (uiState.rules.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 24.dp, end = 24.dp, bottom = 16.dp + bottomClearance),
                    contentAlignment = Alignment.Center
                ) {
                    StaggeredRevealItem(index = 0) {
                        VibrantSectionCard(accentTone = TactileTone.VIOLET) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ColorfulIconBadge(
                                icon = Icons.Default.Apps,
                                tone = TactileTone.VIOLET,
                                size = 56.dp,
                                iconSize = 28.dp
                            )
                            Text(
                                text = s.appsEmptyTitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = s.appsEmptyDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Tactile3DButton(
                                text = s.addAppBtn,
                                onClick = openPickerSheet,
                                tone = TactileTone.VIOLET,
                                icon = Icons.Default.Add,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("empty_add_app_button")
                            )
                        }
                    }
                    }
                }
            } else if (uiState.filteredRules.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 24.dp, end = 24.dp, bottom = 16.dp + bottomClearance),
                    contentAlignment = Alignment.Center
                ) {
                    StaggeredRevealItem(index = 0) {
                        VibrantSectionCard(accentTone = TactileTone.VIOLET) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ColorfulIconBadge(
                                icon = Icons.Default.Search,
                                tone = TactileTone.VIOLET,
                                size = 54.dp,
                                iconSize = 26.dp
                            )
                            Text(
                                text = s.appsNotFoundTitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = s.appsNotFoundDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp + bottomClearance),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = uiState.filteredRules,
                        key = { it.packageName },
                        contentType = { "app_rule" }
                    ) { rule ->
                        AppRuleCard(
                            rule = rule,
                            onToggle = { enabled -> onToggleApp(rule, enabled) },
                            onRemove = { onRemoveApp(rule) },
                            onScopeSelected = { scope -> onUpdateScope(rule, scope) },
                            onModeSelected = { override -> onUpdateModeOverride(rule, override) },
                            modifier = Modifier.animateItem(
                                fadeInSpec = tween(150),
                                placementSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                ),
                                fadeOutSpec = tween(120)
                            )
                        )
                    }
                }
            }
        }
    }

    if (showAddAppSheet) {
        val addedPackageNames = remember(uiState.rules) {
            uiState.rules.mapTo(HashSet(uiState.rules.size)) { it.packageName }
        }
        AddAppBottomSheet(
            installedApps = uiState.installedApps,
            addedPackageNames = addedPackageNames,
            isSyncing = uiState.isSyncingApps,
            query = pickerQuery,
            onQueryChange = { pickerQuery = it },
            onRefresh = { onRefreshInstalledApps(true) },
            onAddApp = onAddApp,
            onDismiss = { showAddAppSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddAppBottomSheet(
    installedApps: List<InstallableAppInfo>,
    addedPackageNames: Set<String>,
    isSyncing: Boolean,
    query: String,
    onQueryChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onAddApp: (InstallableAppInfo) -> Unit,
    onDismiss: () -> Unit
) {
    val accents = LocalBotanicalAccents.current
    val s = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val filteredApps = remember(installedApps, query) {
        val trimmed = query.trim().lowercase()
        if (trimmed.isEmpty()) {
            installedApps
        } else {
            installedApps.filter {
                it.appName.lowercase().contains(trimmed) ||
                    it.packageName.lowercase().contains(trimmed)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    ColorfulIconBadge(
                        icon = Icons.Default.Add,
                        tone = TactileTone.VIOLET,
                        size = 40.dp,
                        iconSize = 20.dp
                    )
                    Column {
                        Text(
                            text = s.pickerTitle,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = s.pickerSub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("refresh_apps_button")
                ) {
                    if (isSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = s.refreshListDesc,
                            tint = toneTextColor(TactileTone.VIOLET)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text(s.pickerSearchHint) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = s.clearSearchDesc)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("picker_search_input")
            )

            if (filteredApps.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isSyncing) s.pickerLoading else s.appsNotFoundTitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 220.dp, max = 440.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = filteredApps,
                        key = { it.packageName },
                        contentType = { "picker_app" }
                    ) { app ->
                        val isAdded = addedPackageNames.contains(app.packageName)
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            border = BorderStroke(
                                1.dp,
                                if (isAdded) accents.emeraldStart.copy(alpha = 0.45f) else accents.neutralCardBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                InstalledAppIcon(
                                    packageName = app.packageName,
                                    fallbackLetter = app.appName.firstOrNull()?.uppercaseChar()?.toString() ?: "A"
                                )

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = app.appName,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (app.isSocialPreset) {
                                        Text(
                                            text = s.pickerSocialTag,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = toneTextColor(TactileTone.VIOLET)
                                        )
                                    }
                                }

                                if (isAdded) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = accents.emeraldStart.copy(alpha = 0.16f),
                                        border = BorderStroke(1.dp, accents.emeraldStart.copy(alpha = 0.35f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = null,
                                                tint = toneTextColor(TactileTone.EMERALD),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = s.pickerAddedTag,
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = toneTextColor(TactileTone.EMERALD)
                                            )
                                        }
                                    }
                                } else {
                                    Tactile3DButton(
                                        text = s.addBtn,
                                        onClick = { onAddApp(app) },
                                        tone = TactileTone.VIOLET,
                                        minHeight = 40.dp,
                                        cornerRadius = 12.dp,
                                        modifier = Modifier.testTag("add_picker_app_${app.packageName}")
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
private fun AppRuleCard(
    rule: AppRuleEntity,
    onToggle: (Boolean) -> Unit,
    onRemove: () -> Unit,
    onScopeSelected: (BlockScope) -> Unit,
    onModeSelected: (AppModeOverride) -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalBotanicalAccents.current
    val s = LocalAppStrings.current
    VibrantSectionCard(
        accentTone = if (rule.isEnabled) TactileTone.VIOLET else null,
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(15.dp),
        modifier = modifier
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    InstalledAppIcon(
                        packageName = rule.packageName,
                        fallbackLetter = rule.appName.firstOrNull()?.uppercaseChar()?.toString() ?: "A"
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = rule.appName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (rule.isSocialPreset) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = accents.violetStart.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, accents.violetStart.copy(alpha = 0.35f))
                                ) {
                                    Text(
                                        text = s.socialBadge,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = toneTextColor(TactileTone.VIOLET),
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = if (rule.isEnabled) {
                                val scopeText = if (rule.blockScope == BlockScope.REELS_ONLY) {
                                    s.scopeReelsOnly
                                } else {
                                    s.scopeFullApp
                                }
                                s.fmt(s.ruleActiveScope, scopeText)
                            } else {
                                s.rulePaused
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (rule.isEnabled) toneTextColor(TactileTone.EMERALD) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("remove_app_${rule.packageName}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = s.removeAppDesc,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Switch(
                        checked = rule.isEnabled,
                        onCheckedChange = onToggle,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = accents.violetStart
                        ),
                        modifier = Modifier.testTag("app_toggle_${rule.packageName}")
                    )
                }
            }

            AnimatedVisibility(visible = rule.isEnabled) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = s.howToBlockLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            SegmentedButton(
                                selected = rule.blockScope == BlockScope.REELS_ONLY,
                                onClick = { onScopeSelected(BlockScope.REELS_ONLY) },
                                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                                colors = SegmentedButtonDefaults.colors(
                                    activeContainerColor = accents.violetStart.copy(alpha = 0.18f),
                                    activeContentColor = toneTextColor(TactileTone.VIOLET),
                                    inactiveContentColor = MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier.testTag("scope_reels_${rule.packageName}")
                            ) {
                                Text(
                                    text = s.scopeReelsOnly,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1
                                )
                            }
                            SegmentedButton(
                                selected = rule.blockScope == BlockScope.FULL_APP,
                                onClick = { onScopeSelected(BlockScope.FULL_APP) },
                                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                                colors = SegmentedButtonDefaults.colors(
                                    activeContainerColor = accents.coralStart.copy(alpha = 0.18f),
                                    activeContentColor = toneTextColor(TactileTone.CORAL),
                                    inactiveContentColor = MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier.testTag("scope_full_${rule.packageName}")
                            ) {
                                Text(
                                    text = s.scopeFullApp,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = s.appModeLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            val options = remember(s) {
                                listOf(
                                    AppModeOverride.FOLLOW_GLOBAL to s.modeFollowGlobal,
                                    AppModeOverride.FULL_BLOCK to s.modeFullBlock,
                                    AppModeOverride.CURIOUS to s.modeCurious
                                )
                            }
                            options.forEachIndexed { index, (override, label) ->
                                SegmentedButton(
                                    selected = rule.modeOverride == override,
                                    onClick = { onModeSelected(override) },
                                    shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                                    colors = SegmentedButtonDefaults.colors(
                                        activeContainerColor = accents.emeraldStart.copy(alpha = 0.18f),
                                        activeContentColor = toneTextColor(TactileTone.EMERALD),
                                        inactiveContentColor = MaterialTheme.colorScheme.onSurface
                                    )
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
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
private fun InstalledAppIcon(
    packageName: String,
    fallbackLetter: String
) {
    val accents = LocalBotanicalAccents.current
    val context = LocalContext.current
    val cachedIcon = remember(packageName) { AppIconCache.get(packageName) }
    val bitmap by produceState<ImageBitmap?>(initialValue = cachedIcon, packageName) {
        if (cachedIcon == null) {
            value = AppIconCache.getOrLoad(context, packageName)
        }
    }

    val shape = remember { RoundedCornerShape(14.dp) }
    val fallbackBrush = remember(accents.violetStart, accents.cobaltEnd) {
        Brush.linearGradient(listOf(accents.violetStart, accents.cobaltEnd))
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap!!,
            contentDescription = null,
            modifier = Modifier
                .size(46.dp)
                .clip(shape)
                .border(1.dp, accents.neutralCardBorder, shape)
        )
    } else {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(shape)
                .background(fallbackBrush),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = fallbackLetter,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
        }
    }
}
