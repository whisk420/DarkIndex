package com.whisk.hackexlogger

import android.content.Intent
import android.os.Bundle
import android.text.format.DateUtils
import android.view.Gravity
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.switchmaterial.SwitchMaterial
import java.io.File
import java.util.Locale

/**
 * ⚙ Data & Settings (2026-11-29 layout, developer request): replaces the ⋮ menu, the old Settings screen and the Raw
 * Dumps toolbar button. One box per item, each saying what it does before the button. Sections: You, Backups,
 * Maintenance, Danger zone, Developer tools. The actions are the same as before ([DashboardDataActions]).
 */
class DataSettingsActivity : AppCompatActivity() {

    private val dataActions = DashboardDataActions(this) { render() }
    private lateinit var content: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        DatabaseManager.init(this)

        val dp = { v: Int -> KbViews.dp(this, v) }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(android.graphics.Color.parseColor("#0b1120"))
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), dp(10), dp(16), dp(8))
        }
        header.addView(ImageButton(this).apply {
            setImageResource(R.drawable.ic_back)
            setColorFilter(android.graphics.Color.parseColor("#cbd5e1"))
            background = null
            contentDescription = "Back"
            setOnClickListener { finish() }
        }, LinearLayout.LayoutParams(dp(48), dp(48)))
        header.addView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(KbViews.text(this@DataSettingsActivity, "Data & Settings", "#f8fafc", 20f, bold = true))
            addView(KbViews.text(this@DataSettingsActivity, "Profile, backups, maintenance", "#7c8ba1", 12f))
        }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(4) })
        root.addView(header)

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), 0, dp(16), dp(24))
        }
        root.addView(ScrollView(this).apply { addView(content) },
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)

        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    private fun render() {
        content.removeAllViews()
        val c = this

        // ── You ──
        content.addView(UiCards.label(c, "You"))
        content.addView(profileCard())

        // ── Backups ──
        content.addView(UiCards.label(c, "Backups"))
        val backup = TargetRepository.backupDirProvider()?.let { File(it, "darkindex_database.json") }
        val lastWritten = backup?.takeIf { it.exists() }?.lastModified()?.let {
            "Last written " + DateUtils.getRelativeTimeSpanString(it, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS)
        } ?: "Not written yet"
        content.addView(UiCards.card(c, false, false,
            UiCards.title(c, "Automatic backup"),
            UiCards.body(c, "A full copy of your targets and profile is written to Download/DarkIndex about 30 seconds after changes, and when you leave the app. After a reinstall, import it to get everything back."),
            UiCards.stats(c, listOf(lastWritten, "${String.format(Locale.US, "%,d", DatabaseManager.getAllRecords().size)} targets")),
            UiCards.buttonRow(c,
                UiCards.button(c, "Export") { dataActions.openExportPicker() },
                UiCards.button(c, "Import") { dataActions.openImportPicker() })
        ))

        // ── Maintenance ──
        content.addView(UiCards.label(c, "Maintenance"))
        content.addView(UiCards.card(c, false, false,
            UiCards.title(c, "Database maintenance"),
            UiCards.body(c, "Fixes records older builds got wrong: clears targets holding several log-guessed wallets, software saved on masked IPs, and moves masked wallets to placeholders. A backup copy is saved first."),
            UiCards.buttonLine(c, UiCards.button(c, "Run maintenance") { dataActions.runMaintenance() })
        ))
        content.addView(UiCards.card(c, false, false,
            UiCards.title(c, "Purge old thefts"),
            UiCards.body(c, "Deletes steals older than 30 days. A target keeps its old steals when they're the only ones that give it an income estimate."),
            UiCards.buttonLine(c, UiCards.button(c, "Purge thefts") { confirmPurge() })
        ))

        // ── Danger zone ──
        content.addView(UiCards.label(c, "Danger zone", "#f87171"))
        content.addView(UiCards.card(c, true, false,
            UiCards.title(c, "Reset Siphon tracker"),
            UiCards.body(c, "Forgets every known siphon and alert. Use it after a reboot, when all your siphons are gone anyway."),
            UiCards.buttonLine(c, UiCards.button(c, "Reset tracker", UiCards.Style.DANGER) { confirmResetSiphons() })
        ))
        content.addView(UiCards.card(c, true, false,
            UiCards.title(c, "Wipe database"),
            UiCards.body(c, "Deletes every target. You'll be asked to type WIPE, with an option to export first."),
            UiCards.buttonLine(c, UiCards.button(c, "Wipe…", UiCards.Style.DANGER) { dataActions.confirmWipeDatabase() })
        ))

        // ── Developer tools ──
        content.addView(UiCards.label(c, "Developer tools"))
        val dumpSwitch = SwitchMaterial(c).apply {
            text = "Raw Dump Mode"
            setTextColor(android.graphics.Color.parseColor("#f1f5f9"))
            textSize = 15f
            isChecked = RawDumpSettings.isEnabled(c)
            setOnCheckedChangeListener { _, on ->
                RawDumpSettings.setEnabled(c, on)
                Toast.makeText(c, if (on) "Raw Dump Mode ON: 📸 scrapes are recorded" else "Raw Dump Mode OFF", Toast.LENGTH_SHORT).show()
            }
        }
        content.addView(UiCards.card(c, false, false,
            dumpSwitch,
            UiCards.body(c, "Records every scrape (screen text, what was parsed and saved) for troubleshooting. Scrapes still save normally. While it's on, the 📸 button shows 📼."),
            UiCards.buttonLine(c, UiCards.button(c, "Open Raw Dumps (${RawDumpStore.forContext(c).count()})") {
                startActivity(Intent(c, RawDumpsActivity::class.java))
            })
        ))
    }

    /** What DarkIndex knows about you (the old Settings screen). The profile stores NEXT levels, so subtract 1. */
    private fun profileCard(): LinearLayout {
        val c = this
        val profile = PlayerProfileRepository.getProfile()
        val device = (PlayerProfileRepository.getCurrentDevice() ?: "Unknown") + if (profile.currentDevice != null && profile.nextDevice == null) " (MAX)" else ""
        val network = (PlayerProfileRepository.getCurrentNetwork() ?: "Unknown") + if (profile.currentNetwork != null && profile.nextNetwork == null) " (MAX)" else ""
        val who = listOfNotNull(profile.username, profile.playerLevel?.let { "Lv $it" }).joinToString(" · ").ifEmpty { "Level unknown" }
        val software = profile.softwareLevels.entries.map { "${it.key} ${it.value - 1}" }
        return UiCards.card(c, false, false,
            UiCards.title(c, "Your profile"),
            UiCards.body(c, "Read from your own Home, Apps and Store screens and your own log. Odds, Spam advice and filters use these."),
            UiCards.stats(c, listOf(who, device, network, profile.botnetStatus ?: "Botnet unknown")),
            UiCards.stats(c, software.ifEmpty { listOf("No software read yet: scrape your Apps page") })
        )
    }

    private fun confirmPurge() {
        AlertDialog.Builder(this)
            .setTitle("Purge old thefts?")
            .setMessage("Deletes every steal older than 30 days. Steals that are a target's only income data are kept.")
            .setPositiveButton("Purge") { _, _ ->
                val purged = DatabaseManager.purgeOldTheftEvents()
                Toast.makeText(this, "Purged $purged old theft events", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun confirmResetSiphons() {
        AlertDialog.Builder(this)
            .setTitle("Reset the Siphon tracker?")
            .setMessage("Forgets every known siphon and every alert. Scroll through SIPHON EARNINGS again afterwards to rebuild it.")
            .setPositiveButton("Reset") { _, _ ->
                DatabaseManager.clearSiphonTracking()
                Toast.makeText(this, "Siphon tracker reset", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
