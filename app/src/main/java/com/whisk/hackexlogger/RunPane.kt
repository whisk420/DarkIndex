package com.whisk.hackexlogger

import android.content.Intent
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * The Run tab (2026-11-29 layout): everything that runs over the game, one card each, replacing the MARATHON and
 * VALIDATE/RECON floating buttons. Each card says what it does and how much is waiting; the actions send the same
 * [OverlayService] intents the buttons did.
 */
class RunPane(
    private val activity: AppCompatActivity,
    private val container: LinearLayout,
    private val permissions: PermissionOnboarding
) {
    private val c get() = activity

    fun render(records: List<TargetRecord>) {
        container.removeAllViews()
        val hasAll = permissions.hasAll()

        container.addView(UiCards.card(c, false, false,
            if (hasAll) UiCards.status(c, true, "Overlay ready", "The 📸 button runs over the game. Overlay and accessibility are allowed.")
            else UiCards.status(c, false, "Permissions needed", "DarkIndex needs the overlay and accessibility permissions before anything here can run.")
        ).apply {
            if (!hasAll) addView(UiCards.buttonLine(c, UiCards.button(c, "Set up permissions", UiCards.Style.PRIMARY) { permissions.showDialog(force = true) }))
        })

        container.addView(UiCards.label(c, "Over the game"))
        container.addView(marathonCard())
        container.addView(validateCard(records))
        container.addView(reconCard(records))
    }

    private fun marathonCard(): LinearLayout {
        val card = UiCards.card(c, false, false,
            UiCards.title(c, "Marathon"),
            UiCards.body(c, "Steal from as many targets as you can against the clock, then grab your own log. DarkIndex ranks who paid best per hour.")
        )
        if (Marathon.isActive) {
            card.addView(UiCards.stats(c, listOf("Run ${Marathon.runNumber} in progress: use the 🏃 bar over the game")))
            card.addView(UiCards.buttonLine(c, UiCards.button(c, "End marathon", UiCards.Style.DANGER) { confirmEndMarathon() }))
        } else {
            val buttons = Marathon.DURATIONS_MINUTES.mapIndexed { i, minutes ->
                UiCards.button(c, "$minutes min", if (i == 1) UiCards.Style.PRIMARY else UiCards.Style.NORMAL) { startMarathon(minutes) }
            }
            card.addView(UiCards.buttonRow(c, *buttons.toTypedArray()))
            Marathon.lastRun?.let { run ->
                val best = run.rows.firstOrNull()
                val bestText = best?.let { r -> " · best ${r.target.label}" + (r.ratePerHour?.let { " at ${Marathon.formatCrypto(it)}/hr" } ?: "") } ?: ""
                card.addView(UiCards.stats(c, listOf("Last run: ${run.rows.size} paying targets$bestText")))
            }
        }
        return card
    }

    private fun validateCard(records: List<TargetRecord>): LinearLayout {
        val unmasked = records.filter { !it.isMasked }
        val never = unmasked.count { it.lastValidated == null }
        val weekAgo = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(System.currentTimeMillis() - 7L * 24 * 3600 * 1000))
        val stale = unmasked.count { it.lastValidated != null && it.lastValidated < weekAgo }
        return UiCards.card(c, false, false,
            UiCards.title(c, "Validate"),
            UiCards.body(c, "Walks your targets, never-checked first, then the oldest. Each IP is copied for you: ✓ if it's still there, 🗑 if it's gone."),
            UiCards.stats(c, listOf("${n(never)} never checked", "${n(stale)} older than a week")),
            UiCards.buttonLine(c, UiCards.button(c, "Start / stop validating", UiCards.Style.PRIMARY) {
                send(OverlayService.ACTION_TOGGLE_VALIDATION)
            })
        )
    }

    private fun reconCard(records: List<TargetRecord>): LinearLayout {
        val needs = records.filter { it.needsAdvancedTargeting }
        val noWallet = needs.count { it.wallets.isEmpty() }
        return UiCards.card(c, false, false,
            UiCards.title(c, "Recon"),
            UiCards.body(c, "Visits targets still missing a wallet or key software (Bypasser, Firewall, Password Encryptor), so their cards fill in. ⏭ sends a target you can't bypass yet to the back."),
            UiCards.stats(c, listOf("${n(needs.size)} missing info", "${n(noWallet)} without a wallet")),
            UiCards.buttonLine(c, UiCards.button(c, "Start / stop recon", UiCards.Style.PRIMARY) {
                send(OverlayService.ACTION_TOGGLE_ADVANCED_TARGETING)
            })
        )
    }

    private fun n(v: Int) = String.format(Locale.US, "%,d", v)

    private fun send(action: String, extra: ((Intent) -> Unit)? = null) {
        if (!permissions.hasAll()) {
            permissions.showDialog(force = true)
            return
        }
        activity.startService(Intent(activity, OverlayService::class.java).apply {
            this.action = action
            extra?.invoke(this)
        })
    }

    private fun startMarathon(minutes: Int) {
        send(OverlayService.ACTION_START_MARATHON) { it.putExtra(OverlayService.EXTRA_MARATHON_MINUTES, minutes) }
    }

    private fun confirmEndMarathon() {
        AlertDialog.Builder(activity)
            .setTitle("End the marathon?")
            .setMessage("Run ${Marathon.runNumber} is in progress. Ending it stops the marathon; finished runs stay in the history.")
            .setPositiveButton("End marathon") { _, _ -> Marathon.end() }
            .setNegativeButton("Keep going", null)
            .show()
    }
}
