package com.whisk.hackexlogger

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.SeekBar
import android.widget.TextView
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** The Targets tab's views, one chip each (they replaced the Recon and Spam Priority switches, 2026-11-29). */
enum class TargetView(val label: String, val hint: String, val usesFirewallSlider: Boolean) {
    ALL("All", "Every target. Search by IP, name or clan, lvl 30, fw 20, sw 20.", false),
    SPAM("Spam Priority", "Best Spam income for your level first, then the fastest upload. Only targets your Bypasser can open (FW ≤ the slider).", true),
    RECON("Recon", "Targets still missing a wallet or key software. Start the Recon run from the Run tab.", false);
}

/**
 * The dashboard (2026-11-29 layout, developer-approved mockup): a header with ⚙ (Data & Settings) and four tabs in
 * the bottom bar.
 * - Targets: search, the view chips ([TargetView]), the Max FW slider, the list and the per-card edit/delete.
 * - Run: [RunPane] (Marathon, Validate, Recon). Siphons: [SiphonsPane]. KB: [KbIndexPane].
 * The permission walkthrough is in [PermissionOnboarding].
 */
class MainActivity : AppCompatActivity() {

    private lateinit var targetAdapter: TargetAdapter
    private var currentRecords: List<TargetRecord> = emptyList()
    private var currentSearchQuery = ""
    private var isFullVisible = true
    private var isPartialVisible = false
    private var targetView = TargetView.ALL
    private val isGoodSpamEnabled get() = targetView == TargetView.SPAM
    private val isReconModeEnabled get() = targetView == TargetView.RECON
    private var maxFirewallLevel = 20
    private var searchJob: Job? = null
    private val permissions = PermissionOnboarding(this)
    private lateinit var runPane: RunPane
    private lateinit var siphonsPane: SiphonsPane
    private var currentTab = R.id.tab_targets

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialize local database storage
        DatabaseManager.init(this)
        setupUI()
        currentTab = savedInstanceState?.getInt(STATE_TAB, R.id.tab_targets) ?: R.id.tab_targets
        
        // Observe database updates reactively using StateFlow
        lifecycleScope.launch {
            DatabaseManager.recordsFlow.collect { records ->
                currentRecords = records
                refreshData()
            }
        }

        permissions.showDialog(force = false)
        showLoadReport()
    }

    /** Tells the developer once if loading the database had to set anything aside (nothing is deleted). */
    private fun showLoadReport() {
        val report = TargetRepository.loadReport ?: return
        TargetRepository.loadReport = null
        AlertDialog.Builder(this)
            .setTitle("Database loaded with problems")
            .setMessage("$report\n\nThe files are in the app's private storage; nothing was deleted.")
            .setPositiveButton("OK", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        
        updateSearchAvailability()
        updateLevelBanner()
        refreshData()
        siphonsPane.render()
        showTab(currentTab)
        if (permissions.hasAll()) {
            startService(Intent(this, OverlayService::class.java))
        } else if (permissions.expectingResult) {
            permissions.expectingResult = false
            permissions.showDialog(force = true)
        }
    }

    private fun setupUI() {
        targetAdapter = TargetAdapter(this::onEditTarget, this::onDeleteTarget, this::onToggleFull, this::onTogglePartial)
        findViewById<RecyclerView>(R.id.targetsRecycler).adapter = targetAdapter

        runPane = RunPane(this, findViewById(R.id.runContainer), permissions)
        siphonsPane = SiphonsPane(this, findViewById(R.id.siphonsHeader), findViewById(R.id.alertsRecycler)) { updateSiphonBadge() }
        KbIndexPane(this, findViewById(R.id.paneKb))

        findViewById<ImageButton>(R.id.settingsBtn).setOnClickListener {
            startActivity(Intent(this, DataSettingsActivity::class.java))
        }

        val nav = findViewById<BottomNavigationView>(R.id.bottomNav)
        nav.setOnItemSelectedListener { item -> showTab(item.itemId, syncNav = false); true }
        nav.setOnItemReselectedListener { }

        // View chips. The old Recon switch's pref is read once so a Recon user lands on Recon.
        val prefs = getSharedPreferences("HackExSettings", MODE_PRIVATE)
        targetView = prefs.getString(PREF_TARGET_VIEW, null)?.let { saved -> TargetView.values().firstOrNull { it.name == saved } }
            ?: if (prefs.getBoolean("pref_advanced_targeting", false)) TargetView.RECON else TargetView.ALL
        renderViewChips()
        applyTargetView(fromUser = false)

        val maxFirewallSeekBar = findViewById<SeekBar>(R.id.maxFirewallSeekBar)
        val maxFirewallValue = findViewById<TextView>(R.id.maxFirewallValue)

        maxFirewallSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                maxFirewallLevel = progress
                maxFirewallValue.text = if (progress == 31) "Uncapped" else progress.toString()
                if (isGoodSpamEnabled) {
                    searchJob?.cancel()
                    searchJob = lifecycleScope.launch {
                        delay(150)
                        refreshData()
                    }
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Debounced search text watcher
        val searchInput = findViewById<EditText>(R.id.searchInput)
        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                currentSearchQuery = s?.toString()?.trim()?.lowercase() ?: ""
                searchJob?.cancel()
                searchJob = lifecycleScope.launch {
                    delay(150)
                    refreshData()
                }
            }
        })
    }

    private var forceFastSwap = false

    private fun renderViewChips() {
        val row = findViewById<LinearLayout>(R.id.viewChips)
        row.removeAllViews()
        val dp = { v: Int -> KbViews.dp(this, v) }
        for (v in TargetView.values()) {
            val selected = v == targetView
            row.addView(TextView(this).apply {
                text = v.label
                textSize = 13f
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                gravity = android.view.Gravity.CENTER
                minHeight = dp(40)
                setPadding(dp(16), 0, dp(16), 0)
                setTextColor(android.graphics.Color.parseColor(if (selected) "#04121f" else "#cbd5e1"))
                background = KbViews.rounded(if (selected) "#0ea5e9" else UiCards.CARD, if (selected) "#0ea5e9" else UiCards.STROKE, dp(20).toFloat())
                isClickable = true
                contentDescription = "${v.label} view" + if (selected) ", selected" else ""
                setOnClickListener {
                    if (targetView != v) {
                        targetView = v
                        getSharedPreferences("HackExSettings", MODE_PRIVATE).edit().putString(PREF_TARGET_VIEW, v.name).apply()
                        renderViewChips()
                        applyTargetView(fromUser = true)
                    }
                }
            }, LinearLayout.LayoutParams(android.view.ViewGroup.LayoutParams.WRAP_CONTENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginEnd = dp(8) })
        }
    }

    /** Shows the slider and hint for the chosen view (Spam Priority starts the slider at your effective Bypasser). */
    private fun applyTargetView(fromUser: Boolean) {
        findViewById<TextView>(R.id.viewHint).text = targetView.hint
        findViewById<View>(R.id.firewallSliderLayout).visibility = if (targetView.usesFirewallSlider) View.VISIBLE else View.GONE
        if (targetView.usesFirewallSlider) {
            val playerBypasser = PlayerProfileRepository.getEffectiveBypasserLevel()
            maxFirewallLevel = playerBypasser
            findViewById<SeekBar>(R.id.maxFirewallSeekBar).progress = playerBypasser.coerceIn(0, 31)
            findViewById<TextView>(R.id.maxFirewallValue).text = if (playerBypasser >= 31) "Uncapped" else playerBypasser.toString()
        }
        forceFastSwap = true
        updateSearchAvailability()
        if (fromUser) refreshData()
    }

    /** [syncNav] false when the bar itself asked (setting its selection again would call back into here). */
    private fun showTab(tabId: Int, syncNav: Boolean = true) {
        currentTab = tabId
        findViewById<View>(R.id.paneTargets).visibility = if (tabId == R.id.tab_targets) View.VISIBLE else View.GONE
        findViewById<View>(R.id.paneRun).visibility = if (tabId == R.id.tab_run) View.VISIBLE else View.GONE
        findViewById<View>(R.id.paneSiphons).visibility = if (tabId == R.id.tab_siphons) View.VISIBLE else View.GONE
        findViewById<View>(R.id.paneKb).visibility = if (tabId == R.id.tab_kb) View.VISIBLE else View.GONE
        val nav = findViewById<BottomNavigationView>(R.id.bottomNav)
        if (syncNav && nav.selectedItemId != tabId) nav.selectedItemId = tabId
        when (tabId) {
            R.id.tab_run -> runPane.render(currentRecords)
            R.id.tab_siphons -> siphonsPane.render()
        }
        updateHeader()
    }

    private fun updateHeader() {
        val (title, subtitle) = when (currentTab) {
            R.id.tab_run -> "Run" to "Things that run over the game"
            R.id.tab_siphons -> "Siphons" to "Alerts and tracking"
            R.id.tab_kb -> "Knowledge Base" to "${KnowledgeBase.topics.size} topics"
            else -> "Targets" to "${String.format(java.util.Locale.US, "%,d", currentRecords.size)} saved"
        }
        findViewById<TextView>(R.id.headerTitle).text = title
        findViewById<TextView>(R.id.headerSubtitle).text = subtitle
    }

    private fun updateSiphonBadge() {
        val count = siphonsPane.alertCount()
        val nav = findViewById<BottomNavigationView>(R.id.bottomNav)
        if (count > 0) nav.getOrCreateBadge(R.id.tab_siphons).apply { number = count; isVisible = true }
        else nav.removeBadge(R.id.tab_siphons)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(STATE_TAB, currentTab)
    }

    companion object {
        private const val PREF_TARGET_VIEW = "pref_target_view"
        private const val STATE_TAB = "tab"
    }

    /** Search doesn't combine with Recon or Spam Priority (they show their own lists), so hide and clear it while either is on. */
    private fun updateSearchAvailability() {
        val searchLayout = findViewById<View>(R.id.searchLayout)
        val searchInput = findViewById<EditText>(R.id.searchInput)
        if (isReconModeEnabled || isGoodSpamEnabled) {
            if (!searchInput.text.isNullOrEmpty()) searchInput.setText("")
            currentSearchQuery = ""
            searchLayout.visibility = View.GONE
        } else {
            searchLayout.visibility = View.VISIBLE
        }
    }

    /** Warns while your own level is unknown (e.g. after a reinstall), since Spam advice depends on it. */
    private fun updateLevelBanner() {
        val unknown = PlayerProfileRepository.getProfile().playerLevel == null
        findViewById<View>(R.id.levelUnknownBanner).visibility = if (unknown) View.VISIBLE else View.GONE
    }

    private fun onToggleFull() {
        isFullVisible = !isFullVisible
        forceFastSwap = true
        refreshData()
    }

    private fun onTogglePartial() {
        isPartialVisible = !isPartialVisible
        forceFastSwap = true
        refreshData()
    }

    /**
     * Filters stored target records based on search criteria and posts the formatted list to RecyclerView.
     */
    private fun refreshData() {
        lifecycleScope.launch(Dispatchers.Default) {
            val allRecords = currentRecords
            var filtered = if (isReconModeEnabled) {
                allRecords.filter { it.needsAdvancedTargeting }
            } else {
                allRecords
            }

            // Search results come back best first (see TargetSearch); keep that order below
            val searchActive = currentSearchQuery.isNotEmpty()
            if (searchActive) {
                filtered = TargetSearch.search(allRecords, currentSearchQuery) // search ignores the Recon filter, as before
            }

            if (isReconModeEnabled && !isGoodSpamEnabled && currentSearchQuery.isEmpty()) {
                filtered = filtered.filter { it.needsAdvancedTargeting }
            }

            if (isGoodSpamEnabled) {
                val currentNetwork = PlayerProfileRepository.getCurrentNetwork()
                val installedSpam = PlayerProfileRepository.getInstalledSpamLevel()
                // Capping targets first, then the fastest upload (weakest device), then lowest Firewall
                filtered = GoodSpamUtils.rankForSpam(
                    filtered.filter { record -> GoodSpamUtils.isEligible(record.firewall, maxFirewallLevel) },
                    currentNetwork, installedSpam
                )
            }

            val fullTargets = if (isGoodSpamEnabled || searchActive) {
                filtered.filter { !it.isMasked } // already sorted
            } else {
                filtered.filter { !it.isMasked }.sortedBy { it.ip }
            }
            
            val partialTargets = if (isGoodSpamEnabled || searchActive) {
                filtered.filter { it.isMasked } // already sorted
            } else {
                filtered.filter { it.isMasked }.sortedBy { it.ip }
            }

            val items = mutableListOf<ListItem>()

            val fullHeaderTitle = if (isFullVisible) {
                "▲ FULL TARGETS (${fullTargets.size})"
            } else {
                "▼ FULL TARGETS (${fullTargets.size})"
            }
            items.add(ListItem.Header(fullHeaderTitle, isPartialHeader = false, isExpanded = isFullVisible))
            if (isFullVisible) {
                fullTargets.forEach { items.add(ListItem.Target(it)) }
            }

            val partialHeaderTitle = if (isPartialVisible) {
                "▲ PARTIAL / MASKED TARGETS (${partialTargets.size})"
            } else {
                "▼ PARTIAL / MASKED TARGETS (${partialTargets.size})"
            }
            items.add(ListItem.Header(partialHeaderTitle, isPartialHeader = true, isExpanded = isPartialVisible))
            if (isPartialVisible) {
                partialTargets.forEach { items.add(ListItem.Target(it)) }
            }

            withContext(Dispatchers.Main) {
                val recycler = findViewById<RecyclerView>(R.id.targetsRecycler)
                val emptyView = findViewById<View>(R.id.emptyStateView)
                val emptyText = findViewById<TextView>(R.id.emptyStateText)

                if (items.isEmpty()) {
                    recycler.visibility = View.GONE
                    emptyView.visibility = View.VISIBLE
                    if (currentSearchQuery.isNotEmpty()) {
                        emptyText.text = "No targets match your search criteria."
                    } else if (isGoodSpamEnabled) {
                        emptyText.text = "No targets your Bypasser can open with Max FW at this level."
                    } else if (isReconModeEnabled) {
                        emptyText.text = "Nothing left for Recon: every target has a wallet and its key software."
                    } else {
                        emptyText.text = "No targets captured yet.\n\nTap the 📸 overlay to scan your HackEx 2 game screens!"
                    }
                } else {
                    recycler.visibility = View.VISIBLE
                    emptyView.visibility = View.GONE
                }

                if (forceFastSwap) {
                    // Bypass expensive O(N^2) DiffUtil calculation on massive list re-sorts/filters
                    targetAdapter.submitList(null)
                    forceFastSwap = false
                }
                targetAdapter.submitList(items)
                updateHeader()
                if (currentTab == R.id.tab_run) runPane.render(allRecords)
            }
        }
    }



    override fun onStop() {
        super.onStop()
        // Don't leave the Downloads backup waiting on its timer while the app is in the background
        TargetRepository.flushBackupSoon()
    }

    private fun onEditTarget(target: TargetRecord) {
        val input = EditText(this)
        input.setText(target.ip)
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Edit IP")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                val newIp = input.text.toString().trim()
                if (newIp.isNotEmpty() && newIp != target.ip) {
                    DatabaseManager.editTargetIp(target.ip, newIp)
                    refreshData()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun onDeleteTarget(target: TargetRecord) {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Delete Target")
            .setMessage("Are you sure you want to delete ${target.ip}?")
            .setPositiveButton("Delete") { _, _ ->
                DatabaseManager.deleteTarget(target.ip)
                refreshData()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}