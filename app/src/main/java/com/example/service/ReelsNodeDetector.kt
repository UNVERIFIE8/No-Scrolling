package com.example.service

import android.graphics.Rect
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.example.domain.SocialAppCatalog

object ReelsNodeDetector {

    private const val MAX_DEPTH = 16
    private const val MAX_NODES = 220

    fun isShortFormFeedVisible(
        packageName: String,
        rootNode: AccessibilityNodeInfo?,
        eventType: Int
    ): Boolean {
        if (rootNode == null || !rootNode.isVisibleToUser) return false
        val rootPkg = rootNode.packageName?.toString()
        if (rootPkg != null && rootPkg != packageName) return false

        if (packageName == "com.zhiliaoapp.musically" ||
            packageName == "com.ss.android.ugc.trill" ||
            packageName == "video.like"
        ) {
            // TikTok and Likee open directly into a vertical feed; detect scroll or window entry
            return eventType == AccessibilityEvent.TYPE_VIEW_SCROLLED ||
                eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
        }

        return runCatching {
            val rootRect = Rect()
            rootNode.getBoundsInScreen(rootRect)
            if (rootRect.width() <= 0 || rootRect.height() <= 0) return@runCatching false

            val minPlayerHeight = (rootRect.height() * 0.45f).toInt()
            val minFeedHeight = (rootRect.height() * 0.55f).toInt()
            val minFeedWidth = (rootRect.width() * 0.65f).toInt()
            val nodeRect = Rect()

            val preset = SocialAppCatalog.findPreset(packageName)
            val idHints = preset?.reelsViewIdHints ?: DEFAULT_VIEW_ID_HINTS

            var visited = 0
            val queue = ArrayDeque<Pair<AccessibilityNodeInfo, Int>>()
            queue.add(rootNode to 0)

            var matchedSignal = false
            while (queue.isNotEmpty() && visited < MAX_NODES) {
                val (node, depth) = queue.removeFirst()
                visited++

                if (!node.isVisibleToUser) continue

                val viewId = node.viewIdResourceName.orEmpty()
                val desc = node.contentDescription?.toString().orEmpty()
                val text = node.text?.toString().orEmpty()

                if (matchesShortFormNode(packageName, viewId, desc, text, node.isSelected, idHints)) {
                    val lowerId = viewId.lowercase()
                    val isBottomTabSignal = lowerId.contains("shorts_pivot_button") ||
                        lowerId.contains("clips_tab") ||
                        node.isSelected

                    if (isBottomTabSignal) {
                        node.getBoundsInScreen(nodeRect)
                        if (Rect.intersects(rootRect, nodeRect)) {
                            matchedSignal = true
                            break
                        }
                    } else {
                        node.getBoundsInScreen(nodeRect)
                        val requiresFullFeedBounds = lowerId.contains("reel_recycler") ||
                            lowerId.contains("short_form_video") ||
                            lowerId.contains("spotlight") ||
                            lowerId.contains("reels")
                        val meetsBounds = Rect.intersects(rootRect, nodeRect) && if (requiresFullFeedBounds) {
                            nodeRect.height() >= minFeedHeight && nodeRect.width() >= minFeedWidth
                        } else {
                            nodeRect.height() >= minPlayerHeight && nodeRect.width() >= minFeedWidth
                        }
                        if (meetsBounds) {
                            matchedSignal = true
                            break
                        }
                    }
                }

                if (depth < MAX_DEPTH) {
                    for (i in 0 until node.childCount) {
                        val child = node.getChild(i) ?: continue
                        if (child.isVisibleToUser) {
                            queue.add(child to (depth + 1))
                        }
                    }
                }
            }
            matchedSignal
        }.getOrDefault(false)
    }

    internal fun matchesShortFormNode(
        packageName: String,
        viewId: String,
        contentDescription: String,
        text: String,
        isSelected: Boolean,
        viewIdHints: List<String> = DEFAULT_VIEW_ID_HINTS
    ): Boolean {
        val lowerId = if (viewId.isNotEmpty()) viewId.lowercase() else ""
        val lowerDesc = if (contentDescription.isNotEmpty()) contentDescription.lowercase() else ""
        val lowerText = if (text.isNotEmpty()) text.lowercase() else ""

        for (i in viewIdHints.indices) {
            val hint = viewIdHints[i]
            if (lowerId.contains(hint, ignoreCase = true)) {
                // Bottom tab buttons in YouTube / Instagram exist on all screens; only match when actively selected.
                if (lowerId.contains("shorts_pivot_button") || lowerId.contains("clips_tab")) {
                    return isSelected
                }
                return true
            }
        }

        return when (packageName) {
            "com.google.android.youtube" -> {
                lowerId.contains("reel_watch_fragment") ||
                    lowerId.contains("reel_player_page_container") ||
                    lowerId.contains("reel_watch_pager") ||
                    lowerId.contains("reel_vod_player") ||
                    lowerId.contains("shorts_player")
            }
            "com.instagram.android" -> {
                lowerId.contains("clips_viewer_view_pager") ||
                    lowerId.contains("root_clips_layout") ||
                    lowerId.contains("reel_viewer_root") ||
                    (lowerDesc == "reels" && isSelected)
            }
            "com.facebook.katana", "com.facebook.lite" -> {
                lowerId.contains("short_form_video") ||
                    lowerId.contains("fb_shorts") ||
                    (lowerText == "reels" && isSelected) ||
                    (lowerDesc == "reels" && isSelected)
            }
            "com.snapchat.android" -> {
                lowerId.contains("spotlight_feed") ||
                    lowerId.contains("spotlight_player") ||
                    (lowerDesc == "spotlight" && isSelected)
            }
            else -> {
                lowerId.contains("reels_player") ||
                    lowerId.contains("shorts_player") ||
                    lowerId.contains("short_video_player")
            }
        }
    }

    private val DEFAULT_VIEW_ID_HINTS = listOf(
        "reel_recycler",
        "reel_watch_fragment",
        "clips_viewer_view_pager",
        "root_clips_layout",
        "short_form_video",
        "spotlight"
    )
}
