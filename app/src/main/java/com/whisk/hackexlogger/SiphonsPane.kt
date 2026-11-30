package com.whisk.hackexlogger

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

/**
 * The Siphons tab (2026-11-29 layout; was SiphonAlertsActivity): how many siphons the tracker knows, then the alerts.
 * "Re-installed" clears an alert; "IP not found" clears it and deletes the target. [onChanged] refreshes the tab badge.
 */
class SiphonsPane(
    private val activity: AppCompatActivity,
    private val header: LinearLayout,
    recycler: RecyclerView,
    private val onChanged: () -> Unit
) {
    private val adapter = SiphonAlertAdapter(
        onReinstalled = { ip ->
            DatabaseManager.removeSiphonAlert(ip)
            render()
            Toast.makeText(activity, "Alert cleared", Toast.LENGTH_SHORT).show()
        },
        onNotFound = { ip ->
            DatabaseManager.removeSiphonAlert(ip)
            DatabaseManager.deleteTarget(ip)
            render()
            Toast.makeText(activity, "Target removed from DB", Toast.LENGTH_SHORT).show()
        }
    )

    init {
        recycler.adapter = adapter
    }

    fun alertCount(): Int = DatabaseManager.getSiphonAlerts().size

    fun render() {
        val alerts = DatabaseManager.getSiphonAlerts().sorted()
        val known = SiphonTracker.getKnownSiphons()
        header.removeAllViews()
        header.addView(UiCards.stats(activity, listOf(
            "${known.size} siphons known",
            "${known.values.sum()} siphoned in total"
        )))
        header.addView(UiCards.label(activity, if (alerts.isEmpty()) "No alerts" else "Alerts · ${alerts.size}"))
        if (alerts.isEmpty()) {
            header.addView(UiCards.card(activity, false, false,
                UiCards.body(activity, "You'll get an alert here when a known siphon disappears after a full scroll of SIPHON EARNINGS, or its total drops because it was re-installed.")
            ))
        }
        adapter.submitList(alerts)
        onChanged()
    }
}

class SiphonAlertAdapter(
    private val onReinstalled: (String) -> Unit,
    private val onNotFound: (String) -> Unit
) : ListAdapter<String, SiphonAlertAdapter.AlertViewHolder>(StringDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlertViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_siphon_alert, parent, false)
        return AlertViewHolder(view, onReinstalled, onNotFound)
    }

    override fun onBindViewHolder(holder: AlertViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class AlertViewHolder(
        itemView: View,
        private val onReinstalled: (String) -> Unit,
        private val onNotFound: (String) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {
        private val ipText: TextView = itemView.findViewById(R.id.ipText)
        private val reinstalledBtn: Button = itemView.findViewById(R.id.reinstalledBtn)
        private val notFoundBtn: Button = itemView.findViewById(R.id.notFoundBtn)

        fun bind(ip: String) {
            ipText.text = ip

            ipText.setOnClickListener {
                val clipboard = itemView.context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("IP Address", ip)
                clipboard.setPrimaryClip(clip)
                Toast.makeText(itemView.context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
            }

            reinstalledBtn.setOnClickListener { onReinstalled(ip) }
            notFoundBtn.setOnClickListener { onNotFound(ip) }
        }
    }

    class StringDiffCallback : DiffUtil.ItemCallback<String>() {
        override fun areItemsTheSame(oldItem: String, newItem: String): Boolean = oldItem == newItem
        override fun areContentsTheSame(oldItem: String, newItem: String): Boolean = oldItem == newItem
    }
}
