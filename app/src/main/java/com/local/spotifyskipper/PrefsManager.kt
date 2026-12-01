package com.local.spotifyskipper

import android.content.Context

object PrefsManager {
    private const val PREFS_NAME = "pulse_resume_prefs"

    fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isAutoResumeEnabled(context: Context): Boolean =
        prefs(context).getBoolean("auto_resume", true)

    fun setAutoResumeEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean("auto_resume", enabled).apply()
    }

    fun getCooldownSeconds(context: Context): Int =
        prefs(context).getInt("cooldown_sec", 10)

    fun setCooldownSeconds(context: Context, seconds: Int) {
        prefs(context).edit().putInt("cooldown_sec", seconds).apply()
    }

    fun getAdsCaught(context: Context): Int =
        prefs(context).getInt("ads_caught", 0)

    fun incrementAdsCaught(context: Context) {
        prefs(context).edit().putInt("ads_caught", getAdsCaught(context) + 1).apply()
    }

    fun getResumesCount(context: Context): Int =
        prefs(context).getInt("resumes_count", 0)

    fun incrementResumesCount(context: Context) {
        prefs(context).edit().putInt("resumes_count", getResumesCount(context) + 1).apply()
    }

    fun getLastEvent(context: Context): String =
        prefs(context).getString("last_event", "Waiting for playback events...") ?: "Waiting for playback events..."

    fun setLastEvent(context: Context, event: String) {
        prefs(context).edit().putString("last_event", event).apply()
    }

    fun resetStats(context: Context) {
        prefs(context).edit()
            .putInt("ads_caught", 0)
            .putInt("resumes_count", 0)
            .putString("last_event", "Stats reset")
            .apply()
    }
}
