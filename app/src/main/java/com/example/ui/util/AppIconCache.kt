package com.example.ui.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext

/**
 * Shared thread-safe icon cache with bounded background decoding and GPU upload preparation
 * so LazyColumn flings on AppsScreen and AddAppBottomSheet never drop frames.
 */
object AppIconCache {
    private val cache = LruCache<String, ImageBitmap>(160)
    private val decodeSemaphore = Semaphore(permits = 3)

    fun get(packageName: String): ImageBitmap? = synchronized(cache) {
        cache.get(packageName)
    }

    suspend fun getOrLoad(context: Context, packageName: String): ImageBitmap? {
        get(packageName)?.let { return it }
        return decodeSemaphore.withPermit {
            get(packageName)?.let { return@withPermit it }
            withContext(Dispatchers.IO) {
                runCatching {
                    val drawable = context.applicationContext.packageManager.getApplicationIcon(packageName)
                    val bmp = drawableToBitmap(drawable)
                    bmp.prepareToDraw()
                    bmp.asImageBitmap()
                }.getOrNull()?.also { loaded ->
                    synchronized(cache) {
                        cache.put(packageName, loaded)
                    }
                }
            }
        }
    }

    suspend fun prewarm(context: Context, packageNames: List<String>, maxCount: Int = 24) {
        if (packageNames.isEmpty()) return
        withContext(Dispatchers.IO) {
            val appContext = context.applicationContext
            var loaded = 0
            for (pkg in packageNames) {
                if (loaded >= maxCount) break
                if (get(pkg) == null) {
                    getOrLoad(appContext, pkg)
                }
                loaded++
            }
        }
    }

    private fun drawableToBitmap(drawable: Drawable): Bitmap {
        val maxPx = 112
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            val raw = drawable.bitmap
            if (raw.width <= maxPx && raw.height <= maxPx) {
                return raw
            }
            return Bitmap.createScaledBitmap(raw, maxPx, maxPx, true)
        }
        val width = drawable.intrinsicWidth.coerceIn(1, maxPx)
        val height = drawable.intrinsicHeight.coerceIn(1, maxPx)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }
}
