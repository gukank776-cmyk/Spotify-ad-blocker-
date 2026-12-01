package com.local.spotifyskipper

import android.content.ComponentName
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.materialswitch.MaterialSwitch

class MainActivity : AppCompatActivity() {

    private lateinit var statusSummaryView: TextView
    private lateinit var statsView: TextView
    private lateinit var lastEventView: TextView
    private lateinit var cooldownValueView: TextView
    private lateinit var autoResumeSwitch: MaterialSwitch

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scroll = ScrollView(this).apply {
            setBackgroundColor(color(R.color.bg_dark))
            isFillViewport = true
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 56, 40, 56)
        }
        scroll.addView(root)

        val titleView = TextView(this).apply {
            text = "⚡ PulseResume Pro"
            textSize = 26f
            setTextColor(color(R.color.text_primary))
            setPadding(0, 0, 0, 8)
        }
        root.addView(titleView)

        val subtitleView = TextView(this).apply {
            text = "Smooth Personal Playback Controller • No Shizuku"
            textSize = 14f
            setTextColor(color(R.color.text_secondary))
            setPadding(0, 0, 0, 28)
        }
        root.addView(subtitleView)

        val telemetryCard = makeCard()
        statusSummaryView = TextView(this).apply {
            textSize = 15f
            setTextColor(color(R.color.text_primary))
            setPadding(0, 0, 0, 14)
        }
        telemetryCard.addView(statusSummaryView)

        statsView = TextView(this).apply {
            textSize = 15f
            setTextColor(color(R.color.emerald_accent))
            setPadding(0, 0, 0, 10)
        }
        telemetryCard.addView(statsView)

        lastEventView = TextView(this).apply {
            textSize = 13f
            setTextColor(color(R.color.text_secondary))
        }
        telemetryCard.addView(lastEventView)
        root.addView(telemetryCard)

        spacer(root, 20)

        val controlsCard = makeCard()

        val switchLabel = TextView(this).apply {
            text = "Auto-Resume on Ad Notification"
            textSize = 15f
            setTextColor(color(R.color.text_primary))
            setPadding(0, 0, 0, 6)
        }
        controlsCard.addView(switchLabel)

        autoResumeSwitch = MaterialSwitch(this).apply {
            text = "Active Monitoring"
            isChecked = PrefsManager.isAutoResumeEnabled(this@MainActivity)
            setOnCheckedChangeListener { _, isChecked ->
                PrefsManager.setAutoResumeEnabled(this@MainActivity, isChecked)
                updateUI()
            }
        }
        controlsCard.addView(autoResumeSwitch)

        spacer(root, 16)

        cooldownValueView = TextView(this).apply {
            textSize = 14f
            setTextColor(color(R.color.text_secondary))
            setPadding(0, 0, 0, 10)
        }
        controlsCard.addView(cooldownValueView)

        val cooldownRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        for (sec in listOf(5, 10, 20)) {
            val chipBtn = Button(this).apply {
                text = "${sec}s"
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginEnd = if (sec != 20) 12 else 0
                }
                setOnClickListener {
                    PrefsManager.setCooldownSeconds(this@MainActivity, sec)
                    updateUI()
                }
            }
            if (PrefsManager.getCooldownSeconds(this) == sec) {
                stylePrimaryButton(chipBtn)
            } else {
                styleSecondaryButton(chipBtn)
            }
            cooldownRow.addView(chipBtn)
        }
        controlsCard.addView(cooldownRow)

        spacer(root, 18)

        val actionRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val testBtn = Button(this).apply {
            text = "▶ Test Resume"
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginEnd = 12
            }
            setOnClickListener {
                val comp = ComponentName(this@MainActivity, AdSkipListenerService::class.java)
                PlaybackResumer.resumeSpotify(this@MainActivity, comp, bringToFront = false)
                Toast.makeText(this@MainActivity, "Sent resume signal", Toast.LENGTH_SHORT).show()
                updateUI()
            }
        }
        stylePrimaryButton(testBtn)
        actionRow.addView(testBtn)

        val resetBtn = Button(this).apply {
            text = "Reset Stats"
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener {
                PrefsManager.resetStats(this@MainActivity)
                updateUI()
            }
        }
        styleSecondaryButton(resetBtn)
        actionRow.addView(resetBtn)
        controlsCard.addView(actionRow)

        root.addView(controlsCard)

        spacer(root, 20)

        val permCard = makeCard()
        val permTitle = TextView(this).apply {
            text = "System Permissions"
            textSize = 16f
            setTextColor(color(R.color.text_primary))
            setPadding(0, 0, 0, 14)
        }
        permCard.addView(permTitle)

        val btnNotif = Button(this).apply {
            text = "🔔 1. Notification Access"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            }
        }
        styleSecondaryButton(btnNotif)
        permCard.addView(btnNotif)
        spacer(permCard, 12)

        val btnOverlay = Button(this).apply {
            text = "🪟 2. Display Over Other Apps"
            setOnClickListener {
                startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                )
            }
        }
        styleSecondaryButton(btnOverlay)
        permCard.addView(btnOverlay)
        spacer(permCard, 12)

        val btnBattery = Button(this).apply {
            text = "🔋 3. App Battery Settings"
            setOnClickListener {
                startActivity(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.parse("package:$packageName")
                    }
                )
            }
        }
        styleSecondaryButton(btnBattery)
        permCard.addView(btnBattery)

        root.addView(permCard)

        setContentView(scroll)
    }

    override fun onResume() {
        super.onResume()
        updateUI()
    }

    private fun updateUI() {
        val enabledListeners = Settings.Secure.getString(
            contentResolver,
            "enabled_notification_listeners"
        ) ?: ""
        val notifOk = enabledListeners.contains(packageName)
        val overlayOk = Settings.canDrawOverlays(this)
        val cooldown = PrefsManager.getCooldownSeconds(this)

        autoResumeSwitch.isChecked = PrefsManager.isAutoResumeEnabled(this)
        autoResumeSwitch.text = if (autoResumeSwitch.isChecked) "Enabled" else "Paused"
        cooldownValueView.text = "Cooldown Window: ${cooldown}s between triggers"

        statusSummaryView.text = """
            • Notification Listener: ${if (notifOk) "ACTIVE ✓" else "NEEDS ACCESS"}
            • Display Over Apps: ${if (overlayOk) "ACTIVE ✓" else "OPTIONAL / OFF"}
        """.trimIndent()

        statsView.text = "Ads Caught: ${PrefsManager.getAdsCaught(this)}   •   Resumes: ${PrefsManager.getResumesCount(this)}"
        lastEventView.text = "Latest: ${PrefsManager.getLastEvent(this)}"
    }

    private fun makeCard(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(32, 28, 32, 28)
        background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 28f
            setColor(color(R.color.card_dark))
            setStroke(2, color(R.color.card_stroke))
        }
    }

    private fun stylePrimaryButton(btn: Button) {
        btn.backgroundTintList = ColorStateList.valueOf(color(R.color.emerald_accent))
        btn.setTextColor(Color.parseColor("#07110A"))
        btn.isAllCaps = false
    }

    private fun styleSecondaryButton(btn: Button) {
        btn.backgroundTintList = ColorStateList.valueOf(color(R.color.card_stroke))
        btn.setTextColor(color(R.color.text_primary))
        btn.isAllCaps = false
    }

    private fun spacer(parent: LinearLayout, heightPx: Int) {
        parent.addView(
            View(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    heightPx
                )
            }
        )
    }

    private fun color(id: Int): Int = ContextCompat.getColor(this, id)
}
