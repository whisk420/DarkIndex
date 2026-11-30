package com.whisk.hackexlogger

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.google.android.flexbox.FlexWrap
import com.google.android.flexbox.FlexboxLayout

/**
 * The boxes the Run tab and the Data & Settings page are built from (2026-11-29 layout): a section label, a card with
 * a title, a sentence on what it does, optional stat pills, and buttons. Same colours as the Knowledge Base.
 */
object UiCards {
    const val CARD = "#0a101d"
    const val STROKE = "#1e293b"
    const val DANGER_STROKE = "#7f1d1d"

    private fun dp(c: Context, v: Int) = KbViews.dp(c, v)

    fun label(c: Context, text: String, color: String = "#7c8ba1"): TextView =
        KbViews.text(c, text.uppercase(), color, 11f, bold = true).apply {
            letterSpacing = 0.08f
            setPadding(dp(c, 2), dp(c, 14), 0, dp(c, 6))
        }

    fun card(c: Context, danger: Boolean = false, dashed: Boolean = false, vararg children: View): LinearLayout =
        LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(c, 14), dp(c, 12), dp(c, 14), dp(c, 14))
            background = KbViews.rounded(CARD, if (danger) DANGER_STROKE else STROKE, dp(c, 14).toFloat()).apply {
                if (dashed) setStroke(1, Color.parseColor("#334155"), dp(c, 6).toFloat(), dp(c, 4).toFloat())
            }
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                .apply { bottomMargin = dp(c, 10) }
            children.forEach { addView(it) }
        }

    fun title(c: Context, text: String): TextView = KbViews.text(c, text, "#f1f5f9", 15f, bold = true)

    fun body(c: Context, text: String): TextView = KbViews.text(c, text, "#94a3b8", 13f).apply {
        setPadding(0, dp(c, 4), 0, 0)
    }

    /** A wrapping row of small grey pills ("212 never checked", "Lv 14"). */
    fun stats(c: Context, items: List<String>): View = FlexboxLayout(c).apply {
        flexWrap = FlexWrap.WRAP
        setPadding(0, dp(c, 8), 0, 0)
        for (s in items) addView(KbViews.text(c, s, "#cbd5e1", 12f).apply {
            background = KbViews.rounded("#0f172a", STROKE, dp(c, 8).toFloat())
            setPadding(dp(c, 8), dp(c, 5), dp(c, 8), dp(c, 5))
            layoutParams = FlexboxLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                .apply { setMargins(0, 0, dp(c, 6), dp(c, 6)) }
        })
    }

    enum class Style { NORMAL, PRIMARY, DANGER }

    fun button(c: Context, text: String, style: Style = Style.NORMAL, onClick: () -> Unit): Button = Button(c).apply {
        this.text = text
        isAllCaps = false
        textSize = 14f
        setTypeface(typeface, Typeface.BOLD)
        minHeight = dp(c, 44)
        minimumHeight = dp(c, 44)
        stateListAnimator = null
        val (fill, stroke, fg) = when (style) {
            Style.PRIMARY -> Triple("#0ea5e9", "#0ea5e9", "#04121f")
            Style.DANGER -> Triple("#2a0d0d", DANGER_STROKE, "#fca5a5")
            Style.NORMAL -> Triple("#0c2440", "#1e3a5f", "#7dd3fc")
        }
        background = KbViews.rounded(fill, stroke, dp(c, 10).toFloat())
        setTextColor(Color.parseColor(fg))
        setOnClickListener { onClick() }
    }

    /** Buttons side by side, sharing the width. */
    fun buttonRow(c: Context, vararg buttons: Button): LinearLayout = LinearLayout(c).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(0, dp(c, 10), 0, 0)
        buttons.forEachIndexed { i, b ->
            addView(b, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                if (i > 0) marginStart = dp(c, 8)
            })
        }
    }

    /** One full-width button under a card's text. */
    fun buttonLine(c: Context, button: Button): LinearLayout = buttonRow(c, button)

    /** Status line with a coloured dot (the overlay's state on the Run tab). */
    fun status(c: Context, ok: Boolean, title: String, detail: String): LinearLayout = LinearLayout(c).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        addView(View(c).apply {
            background = KbViews.rounded(if (ok) "#22c55e" else "#f59e0b", null, dp(c, 5).toFloat())
            layoutParams = LinearLayout.LayoutParams(dp(c, 10), dp(c, 10)).apply { marginEnd = dp(c, 10) }
        })
        addView(LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            addView(title(c, title).apply { textSize = 14f })
            addView(body(c, detail).apply { textSize = 12f })
        }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
    }
}
