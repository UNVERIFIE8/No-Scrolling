package com.example.domain

import com.example.data.model.BlockScope

data class SocialPreset(
    val packageName: String,
    val defaultName: String,
    val defaultEnabled: Boolean,
    val defaultScope: BlockScope,
    val reelsViewIdHints: List<String> = emptyList(),
    val reelsContentHints: List<String> = emptyList()
)

object SocialAppCatalog {

    val presets: List<SocialPreset> = listOf(
        SocialPreset(
            packageName = "com.zhiliaoapp.musically",
            defaultName = "TikTok",
            defaultEnabled = true,
            defaultScope = BlockScope.FULL_APP,
            reelsViewIdHints = listOf("com.zhiliaoapp.musically:id/"),
            reelsContentHints = listOf("For You", "Following")
        ),
        SocialPreset(
            packageName = "com.ss.android.ugc.trill",
            defaultName = "TikTok Lite / Global",
            defaultEnabled = true,
            defaultScope = BlockScope.FULL_APP
        ),
        SocialPreset(
            packageName = "com.google.android.youtube",
            defaultName = "YouTube",
            defaultEnabled = true,
            defaultScope = BlockScope.REELS_ONLY,
            reelsViewIdHints = listOf(
                "com.google.android.youtube:id/reel_recycler",
                "com.google.android.youtube:id/reel_watch_fragment",
                "com.google.android.youtube:id/shorts_pivot_button",
                "com.google.android.youtube:id/reel_player_page_container"
            ),
            reelsContentHints = listOf("Shorts", "Remix", "Subscriptions")
        ),
        SocialPreset(
            packageName = "com.instagram.android",
            defaultName = "Instagram",
            defaultEnabled = true,
            defaultScope = BlockScope.REELS_ONLY,
            reelsViewIdHints = listOf(
                "com.instagram.android:id/clips_viewer_view_pager",
                "com.instagram.android:id/clips_tab",
                "com.instagram.android:id/root_clips_layout",
                "com.instagram.android:id/reel_viewer_root"
            ),
            reelsContentHints = listOf("Reels", "Audio", "Original audio")
        ),
        SocialPreset(
            packageName = "com.facebook.katana",
            defaultName = "Facebook",
            defaultEnabled = true,
            defaultScope = BlockScope.REELS_ONLY,
            reelsViewIdHints = listOf(
                "reels",
                "fb_shorts",
                "short_form_video"
            ),
            reelsContentHints = listOf("Reels", "Watch", "Video")
        ),
        SocialPreset(
            packageName = "com.facebook.lite",
            defaultName = "Facebook Lite",
            defaultEnabled = true,
            defaultScope = BlockScope.REELS_ONLY,
            reelsContentHints = listOf("Reels")
        ),
        SocialPreset(
            packageName = "com.snapchat.android",
            defaultName = "Snapchat",
            defaultEnabled = false,
            defaultScope = BlockScope.REELS_ONLY,
            reelsViewIdHints = listOf("spotlight"),
            reelsContentHints = listOf("Spotlight")
        ),
        SocialPreset(
            packageName = "com.twitter.android",
            defaultName = "X (Twitter)",
            defaultEnabled = false,
            defaultScope = BlockScope.FULL_APP
        ),
        SocialPreset(
            packageName = "com.reddit.frontpage",
            defaultName = "Reddit",
            defaultEnabled = false,
            defaultScope = BlockScope.FULL_APP
        ),
        SocialPreset(
            packageName = "com.instagram.barcelona",
            defaultName = "Threads",
            defaultEnabled = false,
            defaultScope = BlockScope.FULL_APP
        ),
        SocialPreset(
            packageName = "com.pinterest",
            defaultName = "Pinterest",
            defaultEnabled = false,
            defaultScope = BlockScope.FULL_APP
        ),
        SocialPreset(
            packageName = "video.like",
            defaultName = "Likee",
            defaultEnabled = true,
            defaultScope = BlockScope.FULL_APP
        )
    )

    private val presetMap: Map<String, SocialPreset> = presets.associateBy { it.packageName }

    fun findPreset(packageName: String): SocialPreset? = presetMap[packageName]

    fun isSocialPackage(packageName: String): Boolean = presetMap.containsKey(packageName)
}
