package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.SweepGradient
import android.net.Uri
import android.os.Build
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.model.DiscStyle
import com.example.data.model.Track
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.Locale
import kotlin.math.sin

data class WidgetSnapshot(
    val trackId: String = "",
    val title: String = "Música Josh",
    val artist: String = "Toca para reproducir",
    val artworkUri: String? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val isFavorite: Boolean = false,
    val primaryColor: Int = 0xFF26CEAA.toInt(),
    val secondaryColor: Int = 0xFF5049CC.toInt(),
    val textColor: Int = 0xFFF6F8FC.toInt(),
    val mutedTextColor: Int = 0xFF9BA8BE.toInt(),
    val progressColor: Int = 0xFF26CEAA.toInt(),
    val discStyle: DiscStyle = DiscStyle.VINYL,
)

object WidgetSyncManager {
    private const val PREFS_NAME = "josh_widget_state"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val httpClient = OkHttpClient()

    @Volatile
    private var cachedRemoteUrl: String? = null

    @Volatile
    private var cachedRemoteBitmap: Bitmap? = null

    fun publishState(
        context: Context,
        track: Track?,
        isPlaying: Boolean,
        positionMs: Long,
        durationMs: Long,
        isFavorite: Boolean,
        primaryColor: Int,
        secondaryColor: Int,
        textColor: Int,
        progressColor: Int,
        discStyle: DiscStyle,
    ) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString("track_id", track?.id.orEmpty())
            .putString("title", track?.title ?: "Música Josh")
            .putString("artist", track?.artist ?: "Toca para reproducir")
            .putString("artwork_uri", track?.artworkUri)
            .putBoolean("is_playing", isPlaying)
            .putLong("position_ms", positionMs)
            .putLong("duration_ms", durationMs.coerceAtLeast(track?.durationMs ?: 0L))
            .putBoolean("is_favorite", isFavorite)
            .putInt("primary_color", primaryColor)
            .putInt("secondary_color", secondaryColor)
            .putInt("text_color", textColor)
            .putInt("progress_color", progressColor)
            .putString("disc_style", discStyle.name)
            .apply()

        val artUrl = track?.artworkUri
        if (!artUrl.isNullOrBlank() && artUrl.startsWith("http") && artUrl != cachedRemoteUrl) {
            prefetchRemoteArtwork(context.applicationContext, artUrl)
        }

        updateAllWidgets(context.applicationContext)
    }

    fun readSnapshot(context: Context): WidgetSnapshot {
        val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val text = p.getInt("text_color", 0xFFF6F8FC.toInt())
        val muted = Color.argb(180, Color.red(text), Color.green(text), Color.blue(text))
        val disc = p.getString("disc_style", null)
            ?.let { runCatching { DiscStyle.valueOf(it) }.getOrNull() }
            ?: DiscStyle.VINYL
        return WidgetSnapshot(
            trackId = p.getString("track_id", "").orEmpty(),
            title = p.getString("title", "Música Josh") ?: "Música Josh",
            artist = p.getString("artist", "Toca para reproducir") ?: "Toca para reproducir",
            artworkUri = p.getString("artwork_uri", null),
            isPlaying = p.getBoolean("is_playing", false),
            positionMs = p.getLong("position_ms", 0L),
            durationMs = p.getLong("duration_ms", 0L),
            isFavorite = p.getBoolean("is_favorite", false),
            primaryColor = p.getInt("primary_color", 0xFF26CEAA.toInt()),
            secondaryColor = p.getInt("secondary_color", 0xFF5049CC.toInt()),
            textColor = text,
            mutedTextColor = muted,
            progressColor = p.getInt("progress_color", 0xFF26CEAA.toInt()),
            discStyle = disc,
        )
    }

    fun updateAllWidgets(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val snap = readSnapshot(context)
        val baseArt = loadBaseArtworkBitmap(context, snap.artworkUri)

        val compactIds = manager.getAppWidgetIds(ComponentName(context, CompactMusicWidgetProvider::class.java))
        if (compactIds.isNotEmpty()) {
            val views = buildCompactViews(context, snap, baseArt)
            compactIds.forEach { manager.updateAppWidget(it, views) }
        }

        val extendedIds = manager.getAppWidgetIds(ComponentName(context, ExtendedDiscWidgetProvider::class.java))
        if (extendedIds.isNotEmpty()) {
            val views = buildExtendedViews(context, snap, baseArt)
            extendedIds.forEach { manager.updateAppWidget(it, views) }
        }

        val minimalIds = manager.getAppWidgetIds(ComponentName(context, MinimalTransparentWidgetProvider::class.java))
        if (minimalIds.isNotEmpty()) {
            val views = buildMinimalViews(context, snap, baseArt)
            minimalIds.forEach { manager.updateAppWidget(it, views) }
        }
    }

    fun buildCompactViews(context: Context, snap: WidgetSnapshot, art: Bitmap): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_compact_4x1)
        views.setOnClickPendingIntent(R.id.widget_compact_root, launchAppIntent(context))
        views.setTextViewText(R.id.widget_compact_title, snap.title)
        views.setTextViewText(R.id.widget_compact_artist, snap.artist)
        views.setTextColor(R.id.widget_compact_title, snap.textColor)
        views.setTextColor(R.id.widget_compact_artist, snap.mutedTextColor)
        views.setImageViewBitmap(R.id.widget_compact_art, createRoundedBitmap(art, 160, 26f))
        views.setImageViewResource(
            R.id.widget_compact_play,
            if (snap.isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
        )
        views.setInt(R.id.widget_compact_play, "setColorFilter", snap.primaryColor)
        views.setInt(R.id.widget_compact_prev, "setColorFilter", snap.textColor)
        views.setInt(R.id.widget_compact_next, "setColorFilter", snap.textColor)

        views.setOnClickPendingIntent(R.id.widget_compact_prev, actionIntent(context, WidgetActionReceiver.ACTION_PREV, 101))
        views.setOnClickPendingIntent(R.id.widget_compact_play, actionIntent(context, WidgetActionReceiver.ACTION_PLAY_PAUSE, 102))
        views.setOnClickPendingIntent(R.id.widget_compact_next, actionIntent(context, WidgetActionReceiver.ACTION_NEXT, 103))
        return views
    }

    fun buildExtendedViews(context: Context, snap: WidgetSnapshot, art: Bitmap): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_extended_4x2)
        views.setOnClickPendingIntent(R.id.widget_extended_root, launchAppIntent(context))
        views.setTextViewText(R.id.widget_extended_title, snap.title)
        views.setTextViewText(R.id.widget_extended_artist, snap.artist)
        views.setTextColor(R.id.widget_extended_title, snap.textColor)
        views.setTextColor(R.id.widget_extended_artist, snap.mutedTextColor)
        views.setTextColor(R.id.widget_extended_time, snap.mutedTextColor)

        val spinDeg = if (snap.isPlaying) ((snap.positionMs / 45L) % 360L).toFloat() else 0f
        val discBitmap = createStyledDiscBitmap(
            art = art,
            discStyle = snap.discStyle,
            primaryColor = snap.primaryColor,
            secondaryColor = snap.secondaryColor,
            rotationDeg = spinDeg,
            isPlaying = snap.isPlaying,
        )
        views.setImageViewBitmap(R.id.widget_extended_disc, discBitmap)

        views.setImageViewResource(
            R.id.widget_extended_play,
            if (snap.isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
        )
        views.setInt(R.id.widget_extended_play, "setColorFilter", snap.primaryColor)
        views.setInt(R.id.widget_extended_prev, "setColorFilter", snap.textColor)
        views.setInt(R.id.widget_extended_next, "setColorFilter", snap.textColor)

        views.setImageViewResource(
            R.id.widget_extended_fav,
            if (snap.isFavorite) android.R.drawable.btn_star_big_on else android.R.drawable.btn_star_big_off,
        )
        views.setInt(
            R.id.widget_extended_fav,
            "setColorFilter",
            if (snap.isFavorite) snap.primaryColor else snap.mutedTextColor,
        )

        val duration = snap.durationMs.coerceAtLeast(1L)
        val progress = ((snap.positionMs.toFloat() / duration.toFloat()) * 1000f).toInt().coerceIn(0, 1000)
        views.setProgressBar(R.id.widget_extended_progress, 1000, progress, false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            views.setColorStateList(
                R.id.widget_extended_progress,
                "setProgressTintList",
                ColorStateList.valueOf(snap.progressColor),
            )
        }
        views.setTextViewText(
            R.id.widget_extended_time,
            "${formatTime(snap.positionMs)} / ${formatTime(snap.durationMs)}",
        )

        views.setOnClickPendingIntent(R.id.widget_extended_prev, actionIntent(context, WidgetActionReceiver.ACTION_PREV, 201))
        views.setOnClickPendingIntent(R.id.widget_extended_play, actionIntent(context, WidgetActionReceiver.ACTION_PLAY_PAUSE, 202))
        views.setOnClickPendingIntent(R.id.widget_extended_next, actionIntent(context, WidgetActionReceiver.ACTION_NEXT, 203))
        views.setOnClickPendingIntent(R.id.widget_extended_fav, actionIntent(context, WidgetActionReceiver.ACTION_TOGGLE_FAV, 204))
        return views
    }

    fun buildMinimalViews(context: Context, snap: WidgetSnapshot, art: Bitmap): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_minimal_2x2)
        views.setOnClickPendingIntent(R.id.widget_minimal_root, launchAppIntent(context))
        views.setImageViewBitmap(R.id.widget_minimal_art, createRoundedBitmap(art, 240, 38f))
        views.setImageViewResource(
            R.id.widget_minimal_play,
            if (snap.isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
        )
        views.setInt(R.id.widget_minimal_play, "setColorFilter", snap.primaryColor)
        views.setOnClickPendingIntent(R.id.widget_minimal_play, actionIntent(context, WidgetActionReceiver.ACTION_PLAY_PAUSE, 301))
        return views
    }

    private fun launchAppIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        return PendingIntent.getActivity(
            context,
            10,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun actionIntent(context: Context, action: String, reqCode: Int): PendingIntent {
        val intent = Intent(context, WidgetActionReceiver::class.java).apply {
            this.action = action
        }
        return PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun prefetchRemoteArtwork(context: Context, url: String) {
        scope.launch {
            runCatching {
                val cacheDir = File(context.cacheDir, "widget_art").apply { mkdirs() }
                val file = File(cacheDir, "${url.hashCode()}.img")
                val bytes = if (file.exists() && file.length() > 0L) {
                    file.readBytes()
                } else {
                    val req = Request.Builder().url(url).build()
                    httpClient.newCall(req).execute().use { resp ->
                        resp.body?.bytes()?.also { if (it.isNotEmpty()) file.writeBytes(it) }
                    }
                }
                if (bytes != null && bytes.isNotEmpty()) {
                    val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    if (bmp != null) {
                        cachedRemoteUrl = url
                        cachedRemoteBitmap = bmp
                        updateAllWidgets(context)
                    }
                }
            }
        }
    }

    private fun loadBaseArtworkBitmap(context: Context, artworkUri: String?): Bitmap {
        if (!artworkUri.isNullOrBlank()) {
            if (artworkUri.startsWith("http")) {
                if (artworkUri == cachedRemoteUrl && cachedRemoteBitmap != null) {
                    return cachedRemoteBitmap!!
                }
                val file = File(File(context.cacheDir, "widget_art"), "${artworkUri.hashCode()}.img")
                if (file.exists() && file.length() > 0L) {
                    BitmapFactory.decodeFile(file.absolutePath)?.let { return it }
                }
            } else {
                runCatching {
                    context.contentResolver.openInputStream(Uri.parse(artworkUri))?.use { stream ->
                        val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
                        BitmapFactory.decodeStream(stream, null, opts)
                    }
                }.getOrNull()?.let { return it }
            }
        }
        return BitmapFactory.decodeResource(context.resources, R.drawable.josh_app_icon_fg)
    }

    private fun createRoundedBitmap(src: Bitmap, sizePx: Int, radiusPx: Float): Bitmap {
        val output = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val rect = RectF(0f, 0f, sizePx.toFloat(), sizePx.toFloat())
        canvas.drawRoundRect(rect, radiusPx, radiusPx, paint)
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        val srcRect = centerCropRect(src.width, src.height)
        canvas.drawBitmap(src, srcRect, rect, paint)
        return output
    }

    private fun createStyledDiscBitmap(
        art: Bitmap,
        discStyle: DiscStyle,
        primaryColor: Int,
        secondaryColor: Int,
        rotationDeg: Float,
        isPlaying: Boolean,
    ): Bitmap {
        val size = 220
        val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val cx = size / 2f
        val cy = size / 2f

        when (discStyle) {
            DiscStyle.MODERN_SQUARE -> {
                val rounded = createRoundedBitmap(art, size - 8, 32f)
                canvas.drawBitmap(rounded, 4f, 4f, null)
                val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 5f
                    color = primaryColor
                }
                canvas.drawRoundRect(RectF(4f, 4f, size - 4f, size - 4f), 32f, 32f, strokePaint)
                return out
            }

            DiscStyle.WAVEFORM -> {
                val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF151E2D.toInt() }
                canvas.drawRoundRect(RectF(4f, 4f, size - 4f, size - 4f), 28f, 28f, bgPaint)
                val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primaryColor }
                val barCount = 12
                val step = (size - 28f) / barCount
                for (i in 0 until barCount) {
                    val phase = (rotationDeg / 20f) + i * 0.6f
                    val hRatio = if (isPlaying) 0.25f + 0.60f * ((sin(phase) + 1f) / 2f) else 0.25f
                    val barH = (size - 40f) * hRatio
                    val left = 14f + i * step
                    barPaint.color = if (i % 2 == 0) primaryColor else secondaryColor
                    canvas.drawRoundRect(
                        RectF(left, cy - barH / 2f, left + step * 0.6f, cy + barH / 2f),
                        6f,
                        6f,
                        barPaint,
                    )
                }
                return out
            }

            DiscStyle.VINYL, DiscStyle.TRANSPARENT_CD -> {
                canvas.save()
                canvas.rotate(rotationDeg, cx, cy)

                if (discStyle == DiscStyle.VINYL) {
                    val vinylPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF10151F.toInt() }
                    canvas.drawCircle(cx, cy, cx - 4f, vinylPaint)
                    val groovePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.STROKE
                        strokeWidth = 2f
                        color = 0x26FFFFFF
                    }
                    for (r in 1..4) {
                        canvas.drawCircle(cx, cy, (cx - 10f) * (0.55f + r * 0.1f), groovePaint)
                    }
                } else {
                    val cdPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        shader = SweepGradient(
                            cx,
                            cy,
                            intArrayOf(primaryColor, secondaryColor, 0x88FFFFFF.toInt(), primaryColor),
                            null,
                        )
                        alpha = 180
                    }
                    canvas.drawCircle(cx, cy, cx - 4f, cdPaint)
                }

                val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 5f
                    color = primaryColor
                }
                canvas.drawCircle(cx, cy, cx - 5f, ringPaint)

                val centerSize = if (discStyle == DiscStyle.VINYL) 108 else 148
                val centerBitmap = createRoundedBitmap(art, centerSize, centerSize / 2f)
                canvas.drawBitmap(centerBitmap, cx - centerSize / 2f, cy - centerSize / 2f, null)

                val holePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF0A0D13.toInt() }
                canvas.drawCircle(cx, cy, 14f, holePaint)
                val holeBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 3f
                    color = 0xB3FFFFFF.toInt()
                }
                canvas.drawCircle(cx, cy, 14f, holeBorder)
                canvas.restore()
                return out
            }
        }
    }

    private fun centerCropRect(w: Int, h: Int): Rect {
        val side = minOf(w, h)
        val left = (w - side) / 2
        val top = (h - side) / 2
        return Rect(left, top, left + side, top + side)
    }

    private fun formatTime(ms: Long): String {
        val totalSec = (ms / 1000L).coerceAtLeast(0L)
        return String.format(Locale.US, "%d:%02d", totalSec / 60L, totalSec % 60L)
    }
}
