package com.whisk.hackexlogger

import android.content.Intent
import android.graphics.Color
import android.text.Editable
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextWatcher
import android.text.style.ForegroundColorSpan
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/**
 * The KB tab (2026-11-29 layout; was KnowledgeBaseActivity): one card per topic (icon, title, overview, source tally),
 * search across all topics and the badge legend. Tapping a topic opens [KnowledgeTopicActivity].
 */
class KbIndexPane(private val activity: AppCompatActivity, root: View) {

    private val container: LinearLayout = root.findViewById(R.id.topicsContainer)

    init {
        val legend = root.findViewById<LinearLayout>(R.id.legendContainer)
        buildLegend(legend)
        root.findViewById<TextView>(R.id.legendToggle).setOnClickListener {
            legend.visibility = if (legend.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }
        root.findViewById<EditText>(R.id.kbSearch).addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) = render(s?.toString().orEmpty())
        })
        render("")
    }

    private fun buildLegend(legend: LinearLayout) {
        val intro = TextView(activity).apply {
            text = "Every number carries a badge saying where it comes from:"
            setTextColor(Color.parseColor("#cbd5e1"))
            textSize = 13f
        }
        legend.addView(intro)
        for (source in KbSource.values()) {
            val row = LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, KbViews.dp(activity, 6), 0, 0)
            }
            row.addView(KbViews.badge(activity, source))
            row.addView(TextView(activity).apply {
                text = source.meaning
                setTextColor(Color.parseColor("#94a3b8"))
                textSize = 12f
                setPadding(KbViews.dp(activity, 8), 0, 0, 0)
            })
            legend.addView(row)
        }
    }

    private fun render(query: String) {
        container.removeAllViews()
        val inflater = LayoutInflater.from(activity)
        val topics = KnowledgeBase.search(query)

        if (topics.isEmpty()) {
            container.addView(TextView(activity).apply {
                text = "Nothing matches \"$query\"."
                setTextColor(Color.parseColor("#94a3b8"))
                textSize = 14f
                setPadding(0, KbViews.dp(activity, 24), 0, 0)
            })
            return
        }

        for (topic in topics) {
            val view = inflater.inflate(R.layout.item_kb_topic, container, false)
            view.findViewById<TextView>(R.id.topicIcon).text = topic.icon
            view.findViewById<TextView>(R.id.topicTitle).text = topic.title
            view.findViewById<TextView>(R.id.topicOverview).text = topic.overview
            view.findViewById<TextView>(R.id.topicTally).text = tally(topic)

            val snippetView = view.findViewById<TextView>(R.id.topicSnippet)
            val snippet = topic.matchSnippet(query)
            if (query.isNotBlank() && snippet != null) {
                snippetView.text = "“$snippet”"
                snippetView.visibility = View.VISIBLE
            }

            view.setOnClickListener {
                activity.startActivity(
                    Intent(activity, KnowledgeTopicActivity::class.java)
                        .putExtra(KnowledgeTopicActivity.EXTRA_TOPIC_ID, topic.id)
                )
            }
            container.addView(view)
        }
    }

    /** Coloured "4 measured · 12 guide · 2 unknown" line. */
    private fun tally(topic: KbTopic): CharSequence {
        val counts = topic.sourceCounts()
        val out = SpannableStringBuilder()
        for (source in KbSource.values()) {
            val n = counts[source] ?: continue
            if (out.isNotEmpty()) out.append("  ·  ")
            val start = out.length
            out.append("$n ${source.badge.lowercase()}")
            out.setSpan(ForegroundColorSpan(Color.parseColor(source.colorHex)), start, out.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        return out
    }
}
