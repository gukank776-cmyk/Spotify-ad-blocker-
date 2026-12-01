package com.local.spotifyskipper

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.view.KeyEvent
import rikka.shizuku.Shizuku

class AdSkipListenerService : NotificationListenerService() {

    private var lastTriggerTime = 0L
    private val cooldownMs = 10_000L
    private val spotifyPkg = "com.spotify.music"

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn?.packageName != spotifyPkg) return

        val extras = sbn.notification?.extras ?: return
        val title = extras.getCharSequence("android.title")?.toString() ?: ""
        val text = extras.getCharSequence("android.text")?.toString() ?: ""

        val isAd = title.contains("Advertisement", ignoreCase = true) ||
                   text.contains("Advertisement", ignoreCase = true) ||
                   (title.equals("Spotify", ignoreCase = true) && text.isBlank())

        val now = System.currentTimeMillis()
        if (isAd && (now - lastTriggerTime > cooldownMs)) {
            lastTriggerTime = now
            restartAndResumeSpotify()
        }
    }

    private fun restartAndResumeSpotify() {
        if (Shizuku.pingBinder() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
            try {
                Shizuku.newProcess(arrayOf("am", "force-stop", spotifyPkg), null, null).waitFor()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        val handler = Handler(Looper.getMainLooper())

        handler.postDelayed({
            val launchIntent = packageManager.getLaunchIntentForPackage(spotifyPkg)?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            if (launchIntent != null) {
                startActivity(launchIntent)
            }
        }, 1500L)

        handler.postDelayed({
            val audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val downEvent = KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PLAY)
            val upEvent = KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PLAY)
            audioManager.dispatchMediaKeyEvent(downEvent)
            audioManager.dispatchMediaKeyEvent(upEvent)
        }, 3500L)
    }
}
