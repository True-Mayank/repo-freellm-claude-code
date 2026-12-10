package com.luxe.music.player

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.media.session.MediaSession
import androidx.core.app.NotificationCompat
import androidx.media3.session.MediaController
import androidx.media3.session.MediaSession
import com.luxe.music.ui.MainActivity
import com.luxe.music.R
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlaybackNotificationManager @Inject constructor(
    private val context: Context
) {

    private val CHANNEL_ID = "luxe_music_playback"
    private val NOTIFICATION_ID = 1201

    private var notificationManager: NotificationManager? = null
    private var mediaSession: MediaSession? = null

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "LUXE Music Playback",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Playback controls for LUXE Music"
                setShowBadge(false)
            }
            notificationManager?.createNotificationChannel(channel)
        }
    }

    fun setMediaSession(session: MediaSession) {
        mediaSession = session
    }

    fun updateNotification(playbackState: Int) {
        val isPlaying = playbackState == androidx.media3.common.Player.STATE_READY
        showNotification(isPlaying)
    }

    fun updateNotification(isPlaying: Boolean) {
        showNotification(isPlaying)
    }

    fun updateMetadata() {
        showNotification(true)
    }

    private fun showNotification(isPlaying: Boolean) {
        val controller = getMediaController() ?: return

        val title = controller.getCurrentMediaItem()?.mediaMetadata?.title ?: "LUXE Music"
        val artist = controller.getCurrentMediaItem()?.mediaMetadata?.artist ?: "Unknown Artist"
        val artwork = controller.getCurrentMediaItem()?.mediaMetadata?.artwork

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_music)
            .setContentTitle(title)
            .setContentText(artist)
            .setSubText("LUXE Music")
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(isPlaying)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_TRANSPORT)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setStyle(androidx.media.app.NotificationCompat.MediaStyle()
                .setMediaSession(mediaSession?.sessionToken)
                .setShowActionsInCompactView(0, 1, 2))
            .addAction(R.drawable.ic_previous, "Previous", createActionPendingIntent("previous"))
            .addAction(if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play,
                if (isPlaying) "Pause" else "Play", createActionPendingIntent("play_pause"))
            .addAction(R.drawable.ic_next, "Next", createActionPendingIntent("next"))

        artwork?.let { bitmap ->
            builder.setLargeIcon(bitmap)
        }

        val notification = builder.build()
        notificationManager?.notify(NOTIFICATION_ID, notification)

        if (isPlaying && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            // Start foreground service
        }
    }

    private fun createActionPendingIntent(action: String): PendingIntent {
        val intent = Intent(context, MainActivity::class.java)
            .setAction("NOTIFICATION_$action")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        return PendingIntent.getActivity(
            context,
            action.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun getMediaController(): MediaController? {
        // Return media controller from service
        return null
    }

    fun showError(message: String?) {
        // Show error toast/notification
    }

    fun cancelNotification() {
        notificationManager?.cancel(NOTIFICATION_ID)
    }
}