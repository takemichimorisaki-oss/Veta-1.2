package com.example.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.JoshMusicApp
import com.example.player.PlaybackService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CompactMusicWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val snap = WidgetSyncManager.readSnapshot(context)
        WidgetSyncManager.updateAllWidgets(context)
        if (snap.trackId.isBlank()) {
            // Ensure initial visuals are populated even before first track plays
            val art = android.graphics.BitmapFactory.decodeResource(context.resources, com.example.R.drawable.josh_app_icon_fg)
            val views = WidgetSyncManager.buildCompactViews(context, snap, art)
            appWidgetIds.forEach { appWidgetManager.updateAppWidget(it, views) }
        }
    }
}

class ExtendedDiscWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        WidgetSyncManager.updateAllWidgets(context)
    }
}

class MinimalTransparentWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        WidgetSyncManager.updateAllWidgets(context)
    }
}

class WidgetActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val app = context.applicationContext as? JoshMusicApp
        val controller = app?.container?.audioEngineController

        when (action) {
            ACTION_PLAY_PAUSE -> {
                if (controller != null && controller.state.value.queue.isNotEmpty()) {
                    controller.togglePlayPause()
                } else {
                    dispatchServiceCommand(context, PlaybackService.ACTION_TOGGLE_PLAY)
                }
            }
            ACTION_NEXT -> {
                if (controller != null && controller.state.value.queue.isNotEmpty()) {
                    controller.skipToNext()
                } else {
                    dispatchServiceCommand(context, PlaybackService.ACTION_NEXT)
                }
            }
            ACTION_PREV -> {
                if (controller != null && controller.state.value.queue.isNotEmpty()) {
                    controller.skipToPrevious()
                } else {
                    dispatchServiceCommand(context, PlaybackService.ACTION_PREV)
                }
            }
            ACTION_TOGGLE_FAV -> {
                val currentId = controller?.state?.value?.currentTrack?.id
                    ?: WidgetSyncManager.readSnapshot(context).trackId
                if (currentId.isNotBlank() && app != null) {
                    val wasFav = WidgetSyncManager.readSnapshot(context).isFavorite
                    CoroutineScope(Dispatchers.IO).launch {
                        app.container.localMediaRepository.toggleFavorite(currentId, wasFav)
                        controller?.refreshWidgetsNow()
                    }
                }
            }
            ACTION_REFRESH -> {
                WidgetSyncManager.updateAllWidgets(context)
            }
        }
    }

    private fun dispatchServiceCommand(context: Context, serviceAction: String) {
        val svcIntent = Intent(context, PlaybackService::class.java).apply {
            this.action = serviceAction
        }
        runCatching { context.startService(svcIntent) }
    }

    companion object {
        const val ACTION_PLAY_PAUSE = "com.example.joshmusic.WIDGET_PLAY_PAUSE"
        const val ACTION_NEXT = "com.example.joshmusic.WIDGET_NEXT"
        const val ACTION_PREV = "com.example.joshmusic.WIDGET_PREV"
        const val ACTION_TOGGLE_FAV = "com.example.joshmusic.WIDGET_TOGGLE_FAV"
        const val ACTION_REFRESH = "com.example.joshmusic.WIDGET_REFRESH"
    }
}
