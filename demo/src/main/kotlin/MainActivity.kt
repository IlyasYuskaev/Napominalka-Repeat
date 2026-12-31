package io.github.ilyasyuskaev.repeat.demo

import android.app.Activity
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

class MainActivity : Activity() {
    private val ink = Color.rgb(22, 49, 43)
    private val muted = Color.rgb(75, 99, 91)
    private val green = Color.rgb(0, 102, 82)
    private val mint = Color.rgb(191, 246, 208)
    private var anchor = LocalDateTime.now().plusDays(1).withHour(9).withMinute(0).withSecond(0).withNano(0)
    private var rule = "Weekdays"
    private var zone = ZoneId.systemDefault()
    private val zones = listOf(zone.id, "Europe/Berlin", "America/New_York", "Asia/Kolkata", "UTC").distinct()
    private lateinit var dates: LinearLayout
    private lateinit var day: TextView
    private lateinit var time: TextView
    private lateinit var frequency: TextView
    private lateinit var location: TextView
    private fun dp(px: Int) = (px * resources.displayMetrics.density).toInt()
    private fun fmt(pattern: String) = DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH)
    private fun tint(color: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(16).toFloat()
    }
    private fun column() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    private fun label(value: String, size: Int, color: Int = ink, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }
    private fun LinearLayout.stack(view: View, gap: Int = 0) {
        addView(view, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(gap) })
    }
    private fun control(action: () -> Unit) = Button(this).apply {
        isAllCaps = false
        textSize = 16f
        setTextColor(green)
        background = tint(Color.WHITE)
        foreground = obtainStyledAttributes(intArrayOf(android.R.attr.selectableItemBackground)).let {
            try { it.getDrawable(0) } finally { it.recycle() }
        }
        minimumHeight = dp(54)
        setPadding(dp(10), dp(10), dp(10), dp(10))
        setOnClickListener { action() }
    }
    private fun choose(title: String, options: List<String>, current: String, select: (String) -> Unit) {
        android.app.AlertDialog.Builder(this).setTitle(title)
            .setSingleChoiceItems(options.toTypedArray(), options.indexOf(current)) { dialog, i ->
                select(options[i])
                dialog.dismiss()
                render()
            }.setNegativeButton("Cancel", null).show()
    }

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        state?.let {
            anchor = LocalDateTime.parse(it.getString("anchor"))
            zone = ZoneId.of(it.getString("zone"))
            rule = it.getString("rule") ?: rule
        }
        val content = column().apply {
            setPadding(dp(20), dp(24), dp(20), dp(28))
            stack(label("REPEAT   /   ANDROID", 12, green, true).apply { letterSpacing = 0.12f })
            stack(label("Schedule preview", 30, ink, true), 7)
            stack(label("Choose a start time and see the first five dates. No alarms are set.", 15, muted), 6)
            stack(label("Start", 14, muted, true), 24)
            day = control {
                DatePickerDialog(this@MainActivity, { _, y, m, d ->
                    anchor = java.time.LocalDate.of(y, m + 1, d).atTime(anchor.toLocalTime())
                    render()
                }, anchor.year, anchor.monthValue - 1, anchor.dayOfMonth).show()
            }
            time = control {
                TimePickerDialog(this@MainActivity, { _, h, m ->
                    anchor = anchor.withHour(h).withMinute(m)
                    render()
                }, anchor.hour, anchor.minute, true).show()
            }
            stack(LinearLayout(this@MainActivity).apply {
                addView(day, LinearLayout.LayoutParams(0, -1, 2f))
                addView(time, LinearLayout.LayoutParams(0, -1, 1f).apply { leftMargin = dp(8) })
            }, 6)
            stack(label("Repeat", 14, muted, true), 15)
            frequency = control { choose("Repeat", rules.keys.toList(), rule) { rule = it } }
            stack(frequency, 6)
            stack(label("Time zone", 14, muted, true), 15)
            location = control { choose("Time zone", zones, zone.id) { zone = ZoneId.of(it) } }
            stack(location, 6)
            dates = column().apply { accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE }
            stack(dates, 20)
        }
        setContentView(ScrollView(this).apply {
            addView(content)
            if (android.os.Build.VERSION.SDK_INT >= 35) {
                setOnApplyWindowInsetsListener { view, insets ->
                    val bars = insets.getInsets(android.view.WindowInsets.Type.systemBars() or
                        android.view.WindowInsets.Type.displayCutout())
                    view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
                    insets
                }
            }
        })
        render()
    }

    private fun render() {
        day.text = anchor.format(fmt("MMM d, uuuu"))
        time.text = anchor.format(fmt("HH:mm"))
        frequency.text = rule
        location.text = zone.id
        dates.removeAllViews()
        occurrences(anchor, zone, rules.getValue(rule)).forEachIndexed { index, date ->
            val first = index == 0
            val title = if (first) Color.WHITE else ink
            val subtitle = if (first) mint else muted
            dates.stack(LinearLayout(this).apply {
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(16), dp(14), dp(16), dp(14))
                background = tint(if (first) green else Color.WHITE)
                addView(column().apply {
                    stack(label(if (first) "FIRST OCCURRENCE" else date.format(fmt("EEEE")), 12, subtitle, true))
                    stack(label(date.format(fmt(if (first) "EEE, MMM d, uuuu" else "MMM d, uuuu")), 17, title, true), 3)
                }, LinearLayout.LayoutParams(0, -2, 1f))
                addView(column().apply {
                    stack(label(date.format(fmt("HH:mm")), 21, title, true).apply { gravity = Gravity.END })
                    stack(label(date.format(fmt("OOOO")), 12, subtitle).apply { gravity = Gravity.END })
                }, LinearLayout.LayoutParams(-2, -2))
            }, 6)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("anchor", anchor.toString())
        outState.putString("zone", zone.id)
        outState.putString("rule", rule)
    }
}
