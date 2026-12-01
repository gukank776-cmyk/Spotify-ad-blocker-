package com.local.spotifyskipper

import android.content.ComponentName
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class AdSkipListenerService : NotificationListenerService() {

    private var lastTriggerTime = 0L
    private val spotifyPkg = "com.spotify.music"

    override fun onListenerConnected() {
        super.onListenerConnected()
        PrefsManager.setLastEvent(this, "Listener connected & watching notifications")
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn?.packageName != spotifyPkg) return
        if (!PrefsManager.isAutoResumeEnabled(this)) return

        val extras = sbn.notification?.extras ?: return
        val title = extras.getCharSequence("android.title")?.toString() ?: ""
        val text = extras.getCharSequence("android.text")?.toString() ?: ""

        val isAd = title.contains("Advertisement", ignoreCase = true) ||
                   text.contains("Advertisement", ignoreCase = true) ||
                   title.contains("Spotify Ad", ignoreCase = true) ||
                   text.contains("Spotify Ad", ignoreCase = true) ||
                   (title.equals("Spotify", ignoreCase = true) && text.isBlank())

        val cooldownMs = PrefsManager.getCooldownSeconds(this) * 1000L
        val now = System.currentTimeMillis()

        if (isAd && (now - lastTriggerTime > cooldownMs)) {
            lastTriggerTime = now
            PrefsManager.incrementAdsCaught(this)
            PrefsManager.setLastEvent(this, "Ad detected: ${title.ifBlank { "Spotify Ad" }}")

            val overlayAllowed = android.provider.Settings.canDrawOverlays(this)
            val comp = ComponentName(this, AdSkipListenerService::class.java)
            PlaybackResumer.resumeSpotify(
                context = this,
                listenerComponent = comp,
                bringToFront = overlayAllowed
            )
        }
    }
}
