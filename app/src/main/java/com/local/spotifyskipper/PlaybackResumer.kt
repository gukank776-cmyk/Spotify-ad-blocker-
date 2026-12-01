package com.local.spotifyskipper

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.session.MediaSessionManager
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent

object PlaybackResumer {
    private const val SPOTIFY_PKG = "com.spotify.music"

    fun resumeSpotify(context: Context, listenerComponent: ComponentName? = null, bringToFront: Boolean = false) {
        val handler = Handler(Looper.getMainLooper())

        if (bringToFront) {
            val launchIntent = context.packageManager.getLaunchIntentForPackage(SPOTIFY_PKG)?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            if (launchIntent != null) {
                try {
                    context.startActivity(launchIntent)
                } catch (_: Exception) {
                }
            }
        }

        val delayMs = if (bringToFront) 900L else 250L
        handler.postDelayed({
            try {
                if (listenerComponent != null) {
                    val msm = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
                    val controllers = msm.getActiveSessions(listenerComponent)
                    val spotifyController = controllers.firstOrNull { it.packageName == SPOTIFY_PKG }
                    spotifyController?.transportControls?.play()
                }
            } catch (_: SecurityException) {
            } catch (_: Exception) {
            }

            try {
                val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                audioManager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PLAY))
                audioManager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PLAY))
            } catch (_: Exception) {
            }
        }, delayMs)

        PrefsManager.incrementResumesCount(context)
        PrefsManager.setLastEvent(context, "Resumed Spotify playback smoothly")
    }
}
