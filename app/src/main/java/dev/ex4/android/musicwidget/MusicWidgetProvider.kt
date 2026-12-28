package dev.ex4.android.musicwidget

import android.app.Notification
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import kotlin.math.ceil
import kotlin.math.roundToInt
import android.media.AudioManager
import android.media.session.MediaController
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.view.KeyEvent
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.util.SizeF
import android.widget.RemoteViews
import android.os.Looper
import android.service.notification.StatusBarNotification
import android.view.View


open class MusicWidgetProvider : AppWidgetProvider() {


    override fun onReceive(context: Context?, intent: Intent?) {
        super.onReceive(context, intent)
        if (intent == null || context == null) return
        if (intent.action == "w98.MEDIA_KEY") {
            val code = intent.getIntExtra("key", 0)
            val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code))
            audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code))
            return
        }
        if (intent.action != context.getString(R.string.widget_update_intent)) return


        val extras = intent.extras
        if (extras != null) {
            val appWidgetIds = extras.getIntArray(AppWidgetManager.EXTRA_APPWIDGET_IDS)

            latestNotification = extras.getParcelable("notificationObject") as Notification?
            latestTimestamp = extras.getLong("notificationTime", 0)
            hideLatestNotification = extras.getBoolean("hideLatestNotification", false)

            if (appWidgetIds != null && appWidgetIds.isNotEmpty()) {
                onUpdate(context, AppWidgetManager.getInstance(context), appWidgetIds)
            }
        }

    }

    var latestNotification: Notification? = null
    var latestTimestamp = 0L
    var hideLatestNotification = false



    override fun onUpdate(
        context: Context?,
        appWidgetManager: AppWidgetManager?,
        appWidgetIds: IntArray?
    ) {
        if (appWidgetIds == null) return // No widgets
        if (appWidgetManager == null) return
        for (appWidgetId in appWidgetIds) {

            if (context == null) return
            val sharedPref =
                context.getSharedPreferences(
                    context.getString(R.string.config_file),
                    Context.MODE_PRIVATE
                )

            val reduceStuttering = sharedPref.getBoolean("setting_reduce_stuttering_$appWidgetId", true)

            // Al recargar desde ajustes no llega la notificación: usar la última conocida
            val noti = latestNotification ?: MusicNotiListener.latestNotification
            val notiTime = if (latestNotification != null) latestTimestamp else MusicNotiListener.latestTimestamp
            // El tema depende de cuál de los tres widgets se agregó
            val theme = when (appWidgetManager.getAppWidgetInfo(appWidgetId)?.provider?.className) {
                WineWidgetProvider::class.java.name -> "wine"
                XpWidgetProvider::class.java.name -> "xp"
                OliveWidgetProvider::class.java.name -> "olive"
                SilverWidgetProvider::class.java.name -> "silver"
                ContrastWidgetProvider::class.java.name -> "contrast"
                else -> "win98"
            }

            // Update layout
            val tinyView = RemoteViews(context.packageName, R.layout.music_widget_size_1)
            val smallView = RemoteViews(context.packageName, R.layout.music_widget_size_2)
            val mediumView = RemoteViews(context.packageName, R.layout.music_widget_size_3)
            val largeView = RemoteViews(context.packageName, when (theme) {
                "xp" -> R.layout.music_widget_xp
                "olive" -> R.layout.music_widget_olive
                "silver" -> R.layout.music_widget_silver
                "contrast" -> R.layout.music_widget_contrast
                else -> R.layout.music_widget
            })
            val xlView = RemoteViews(context.packageName, R.layout.music_widget_size_5)

            updateData(context, tinyView, noti, sharedPref, appWidgetId)
            updateData(context, smallView, noti, sharedPref, appWidgetId)
            updateData(context, mediumView, noti, sharedPref, appWidgetId)
            updateData(context, largeView, noti, sharedPref, appWidgetId)
            updateData(context, xlView, noti, sharedPref, appWidgetId)

            val views = largeView
            // Tahoma solo para los temas XP
            val luna = theme == "xp" || theme == "olive" || theme == "silver"
            val ink = if (theme == "contrast") Color.WHITE else Color.BLACK
            val body = if (luna) R.font.xp_tahoma else R.font.w98_regular
            val title = if (luna) R.font.xp_tahoma_bold else R.font.w98_bold
            if (theme == "win98" || theme == "wine") views.setInt(R.id.w98_titlebar, "setBackgroundResource",
                if (theme == "wine") R.drawable.wine_title else R.drawable.w98_title)
            views.setImageViewBitmap(R.id.w98_caption, pixelText(context, "CD Player", if (theme == "silver") Color.rgb(20, 20, 40) else Color.WHITE, title,
                theme == "xp" || theme == "olive", if (theme == "olive") Color.rgb(63, 80, 16) else Color.rgb(10, 24, 131)))
            views.setImageViewBitmap(R.id.w98_lbl_artist, pixelText(context, "Artist:", ink, body))
            views.setImageViewBitmap(R.id.w98_lbl_track, pixelText(context, "Track:", ink, body))
            views.setImageViewBitmap(R.id.w98_drive1, pixelText(context, "<D:>", ink, body))
            views.setImageViewBitmap(R.id.w98_drive2, pixelText(context, "<D:>", ink, body))
            val artist = noti?.extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""
            val track = noti?.extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString()
                ?: if (sharedPref.getBoolean("permission_granted", false)) "No media playing" else "Tap to fix permissions"
            views.setImageViewBitmap(R.id.w98_artist, pixelText(context, artist, ink, body))
            views.setImageViewBitmap(R.id.w98_track, pixelText(context, track, ink, body))
            views.setOnClickPendingIntent(R.id.back_button, mediaKey(context, KeyEvent.KEYCODE_MEDIA_PREVIOUS))
            views.setOnClickPendingIntent(R.id.next_button, mediaKey(context, KeyEvent.KEYCODE_MEDIA_NEXT))
            views.setOnClickPendingIntent(R.id.play_button, mediaKey(context, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE))
            views.setOnClickPendingIntent(R.id.w98_stop_button, mediaKey(context, KeyEvent.KEYCODE_MEDIA_STOP))
            val token = noti?.extras?.getParcelable<MediaSession.Token>(Notification.EXTRA_MEDIA_SESSION)
            val playing = token != null && MediaController(context, token).playbackState?.state == PlaybackState.STATE_PLAYING
            views.setImageViewResource(R.id.play_button, if (playing) R.drawable.w98_pause else R.drawable.w98_play)




            // appWidgetManager.updateAppWidget(appWidgetId, views)

            if (noti != null && Looper.myLooper() != null) Handler(Looper.myLooper()!!).postDelayed({
                if (notiTime == MusicNotiListener.latestTimestamp) {
                    Log.i("MW", "Loading noti")
                    appWidgetManager.updateAppWidget(appWidgetId, views)
                } else Log.i("MW", "Notification changed recently")
            }, if (reduceStuttering) 20 else 0)
            // When the notification was cleared, wait 2 seconds before deciding whether to clear the widget to avoid stuttering
            else if (Looper.myLooper() != null) Handler(Looper.myLooper()!!).postDelayed({
                Log.i("MW", "Clearing music widget.")
                if (MusicNotiListener.latestNotification == null)
                    appWidgetManager.updateAppWidget(appWidgetId, views)
                // else Log.i("MW", "Notification received within 5 second of being cleared.")
            }, if (reduceStuttering) 2000 else 0)
        }
    }

    // Dibuja el texto sin suavizado al tamaño nativo (11 px) y lo agranda por un factor entero
    private fun pixelText(context: Context, text: String, color: Int = Color.BLACK, font: Int = R.font.w98_regular, shadow: Boolean = false, shadowColor: Int = Color.BLACK): Bitmap {
        val paint = Paint()
        // XP suaviza el texto: Tahoma se dibuja al tamaño final; 98 sigue pixelado
        val smooth = font == R.font.xp_tahoma || font == R.font.xp_tahoma_bold
        val display = context.resources.displayMetrics
        val factor = maxOf(2, (display.density * 1.2f).roundToInt())
        val drawn = if (smooth) factor else 1
        val scale = if (smooth) 1 else factor
        paint.isAntiAlias = smooth
        paint.typeface = context.resources.getFont(font)
        paint.textSize = 11f * drawn
        paint.color = color
        paint.hinting = if (smooth) Paint.HINTING_OFF else Paint.HINTING_ON
        val clipped = text.take(48)
        val metrics = paint.fontMetricsInt
        val width = maxOf(1, ceil(paint.measureText(clipped)).toInt()) + drawn
        val height = metrics.bottom - metrics.top
        val small = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(small)
        if (shadow) {
            paint.color = shadowColor
            canvas.drawText(clipped, drawn.toFloat(), drawn.toFloat() - metrics.top, paint)
            paint.color = color
        }
        canvas.drawText(clipped, 0f, -metrics.top.toFloat(), paint)
        val big = Bitmap.createScaledBitmap(small, width * scale, height * scale, false)
        big.density = display.densityDpi
        return big
    }

    private fun mediaKey(context: Context, code: Int): PendingIntent {
        val intent = Intent(context, MusicWidgetProvider::class.java).setAction("w98.MEDIA_KEY").putExtra("key", code)
        return PendingIntent.getBroadcast(context, code, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    fun updateData(context: Context?, views: RemoteViews, noti: Notification?, sharedPref: SharedPreferences, appWidgetId: Int) {

        // Load preferences
        var settingsIcon = true
        var hideEmptyWidget = false

        settingsIcon = sharedPref.getBoolean("setting_settings_icon_$appWidgetId", settingsIcon)
        hideEmptyWidget = sharedPref.getBoolean("setting_hide_empty_widget_$appWidgetId", hideEmptyWidget)

        var permissionGranted = sharedPref.getBoolean("permission_granted", false)

        // Settings icon setting
        if (sizeMin(views, 4)) views.setViewVisibility(R.id.settings_button, if (settingsIcon) View.VISIBLE else View.GONE)


        val openSettingsIntent = Intent(context, WidgetConfigActivity::class.java)
        openSettingsIntent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        val openSettingsPendingIntent =
            PendingIntent.getActivity(
                context,
                appWidgetId,
                openSettingsIntent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

        var openDefaultAppIntent = openSettingsIntent
        if (context != null) {
            val packageManager = context.packageManager
            val packageName = sharedPref.getString("default_player", context.packageName)
            val launchIntent = packageManager.getLaunchIntentForPackage(packageName!!)
            if (launchIntent != null) openDefaultAppIntent =
                packageManager.getLaunchIntentForPackage(packageName)!!
        }

        var openDefaultAppPendingIntent = PendingIntent.getActivity(
            context,
            0,
            openDefaultAppIntent,
            PendingIntent.FLAG_IMMUTABLE
        )


        if (sizeMin(views, 4)) views.setOnClickPendingIntent(
            R.id.settings_button,
            openSettingsPendingIntent
        )

        if (noti != null) {
            views.setViewVisibility(R.id.music_widget_layout, View.VISIBLE)
            // Set up the song details, including the title, artist, and image
            val title = noti.extras.get(Notification.EXTRA_TITLE)
            val subtext = noti.extras.get(Notification.EXTRA_TEXT)
            noti.extras.get(Notification.EXTRA_LARGE_ICON_BIG)
            val icon = noti.getLargeIcon()

            if (sizeMin(views, 2)) views.setImageViewIcon(R.id.musicThumbnail, icon)
            for (key in noti.extras.keySet()) {
                Log.i("MusicWidgetProvider", key + "=" + noti.extras.get(key).toString())
            }

            // Update back/foward buttons to make them work with this new notification
            var backIntent: PendingIntent? = null
            var playPauseIntent: PendingIntent? = null
            var forwardIntent: PendingIntent? = null
            var openAppIntent: PendingIntent? = null
            var playPauseIcon: String? = "play"

            if (noti.actions != null)
            for (action in noti.actions) {
                Log.v("MusicNotificationListener", "Action: " + action.title)
                val actionTitle = action.title.toString().lowercase()
                val paused = isPaused(noti)
                when {
                    actionTitle.contains("previous") -> backIntent =
                        action.actionIntent
                    actionTitle.contains("play") && actionTitle != "don't play this" -> {
                        playPauseIntent = action.actionIntent
                        playPauseIcon = "play"
                    }
                    actionTitle.contains("pause") -> {
                        playPauseIntent = action.actionIntent
                        playPauseIcon = "pause"
                    }
                    actionTitle.contains("next") -> forwardIntent =
                        action.actionIntent
                }
            }

            openAppIntent = noti.contentIntent

            if (sizeMin(views, 2)) {
                if (backIntent != null) views.setOnClickPendingIntent(R.id.back_button, backIntent)
                if (forwardIntent != null) views.setOnClickPendingIntent(R.id.next_button, forwardIntent)
                if (openAppIntent != null) views.setOnClickPendingIntent(R.id.musicThumbnail, openAppIntent)
            }

            if (sizeMin(views, 3)) {
                if (openAppIntent != null) {
                    views.setOnClickPendingIntent(R.id.titleText, openAppIntent)
                    views.setOnClickPendingIntent(R.id.subtitleText, openAppIntent)
                }
                views.setTextViewText(
                    R.id.titleText,
                    // noti.tickerText
                    "$title"
                )
                views.setTextViewText(R.id.subtitleText, "$subtext")
            }

            if (playPauseIntent != null) views.setOnClickPendingIntent(
                R.id.play_button,
                playPauseIntent
            )
            if (openAppIntent != null)
                views.setOnClickPendingIntent(R.id.music_widget_layout, openAppIntent)

            if (playPauseIcon == "pause") views.setImageViewResource(
                R.id.play_button,
                R.drawable.pause_icon
            )
            else views.setImageViewResource(R.id.play_button, R.drawable.play_icon)
        } else {
            // When no music, the text just opens the Music Widget app
            // If no notification
            if (!permissionGranted) {
                if (sizeMin(views, 2)) {
                    views.setTextViewText(R.id.titleText, "Tap to fix permissions")
                    views.setTextViewText(R.id.subtitleText, "")
                    views.setOnClickPendingIntent(R.id.titleText, openSettingsPendingIntent)
                }
                views.setOnClickPendingIntent(R.id.music_widget_layout, openSettingsPendingIntent)
                views.setOnClickPendingIntent(R.id.play_button, openSettingsPendingIntent)
                return
            }

            if (hideEmptyWidget) {
                views.setViewVisibility(R.id.music_widget_layout, View.GONE)
                return
            }
            views.setViewVisibility(R.id.music_widget_layout, View.VISIBLE)

            if (sizeMin(views, 3)) {
                views.setTextViewText(R.id.titleText, "No media playing")
                views.setTextViewText(R.id.subtitleText, "")
                views.setOnClickPendingIntent(R.id.titleText, openDefaultAppPendingIntent)
                views.setOnClickPendingIntent(R.id.subtitleText, openDefaultAppPendingIntent)
            }
            if (sizeMin(views, 2)) {
                views.setOnClickPendingIntent(R.id.musicThumbnail, null)
                views.setOnClickPendingIntent(R.id.music_widget_layout, openDefaultAppPendingIntent)
                views.setImageViewIcon(R.id.musicThumbnail, null)
            }
            views.setOnClickPendingIntent(R.id.play_button, openDefaultAppPendingIntent)
            views.setImageViewResource(R.id.play_button, R.drawable.play_icon)
        }
    }

    companion object {
        fun allWidgetIds(context: Context): IntArray {
            val manager = AppWidgetManager.getInstance(context)
            return listOf(MusicWidgetProvider::class.java, WineWidgetProvider::class.java, XpWidgetProvider::class.java,
                OliveWidgetProvider::class.java, SilverWidgetProvider::class.java, ContrastWidgetProvider::class.java)
                .flatMap { manager.getAppWidgetIds(ComponentName(context, it)).toList() }.toIntArray()
        }

        @JvmStatic
        fun isPaused(noti: Notification): Boolean {
            for (action in noti.actions ?: emptyArray()) {
                val actionTitle = action.title.toString().lowercase()
                if (actionTitle.contains("play") && actionTitle != "don't play this") {
                    return true
                }
                if (actionTitle.contains("pause")) {
                    return false
                }
            }
            return false
        }
    }

    private val themedLayouts
        get() = listOf(R.layout.music_widget_xp, R.layout.music_widget_olive, R.layout.music_widget_silver, R.layout.music_widget_contrast)

    fun sizeMin(view: RemoteViews, min: Int): Boolean {
        if (min == 4) return (view.layoutId == R.layout.music_widget_size_5 || view.layoutId == R.layout.music_widget || view.layoutId in themedLayouts)
        if (min == 3) return (view.layoutId == R.layout.music_widget_size_5 || view.layoutId == R.layout.music_widget || view.layoutId in themedLayouts || view.layoutId == R.layout.music_widget_size_3)
        if (min == 2) return (view.layoutId == R.layout.music_widget_size_5 || view.layoutId == R.layout.music_widget || view.layoutId in themedLayouts || view.layoutId == R.layout.music_widget_size_3 || view.layoutId == R.layout.music_widget_size_2)
        if (min == 1) return (view.layoutId == R.layout.music_widget_size_5 || view.layoutId == R.layout.music_widget || view.layoutId in themedLayouts || view.layoutId == R.layout.music_widget_size_3 || view.layoutId == R.layout.music_widget_size_2 || view.layoutId == R.layout.music_widget_size_1)
        return false
    }
}

class WineWidgetProvider : MusicWidgetProvider()
class XpWidgetProvider : MusicWidgetProvider()
class OliveWidgetProvider : MusicWidgetProvider()
class SilverWidgetProvider : MusicWidgetProvider()
class ContrastWidgetProvider : MusicWidgetProvider()
