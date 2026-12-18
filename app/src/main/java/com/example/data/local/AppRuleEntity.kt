package com.example.data.local

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.AppModeOverride
import com.example.data.model.BlockScope

@Immutable
@Entity(tableName = "app_rules")
data class AppRuleEntity(
    @PrimaryKey val packageName: String,
    val appName: String,
    val isSocialPreset: Boolean,
    val isEnabled: Boolean,
    val blockScopeName: String = BlockScope.REELS_ONLY.name,
    val modeOverrideName: String = AppModeOverride.FOLLOW_GLOBAL.name
) {
    val blockScope: BlockScope
        get() = runCatching { BlockScope.valueOf(blockScopeName) }.getOrDefault(BlockScope.REELS_ONLY)

    val modeOverride: AppModeOverride
        get() = runCatching { AppModeOverride.valueOf(modeOverrideName) }
            .getOrDefault(AppModeOverride.FOLLOW_GLOBAL)
}
