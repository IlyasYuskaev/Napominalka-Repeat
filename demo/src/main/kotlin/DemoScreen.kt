package io.github.ilyasyuskaev.repeat.demo

import android.app.*
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.*
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.*

internal val categories = listOf("No category", "Home", "Work", "Shopping", "Health")
internal fun LocalDateTime.pretty(pattern: String) = format(DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH))
internal data class Reminder(
    val key: String = UUID.randomUUID().toString(),
    var title: String = "",
    var start: LocalDateTime = LocalDateTime.now().plusMinutes(1).withSecond(0).withNano(0),
    var category: String = categories.first(),
    var rule: String = "Never",
    var done: Boolean = false,
    var timed: Boolean = true, var image: String = ""
) {
    fun encode() = JSONObject().put("id", key).put("title", title).put("start", start.toString())
        .put("category", category).put("rule", rule).put("done", done).put("timed", timed).put("image", image)

    companion object {
        fun decode(item: JSONObject) = Reminder(item.getString("id"), item.getString("title"),
            LocalDateTime.parse(item.getString("start")), item.getString("category"),
            item.getString("rule"), item.getBoolean("done"), item.getBoolean("timed"), item.optString("image"))
    }
}

abstract class DemoScreen : Activity() {
    val store by lazy { getSharedPreferences("reminders", MODE_PRIVATE) }
    val dark by lazy { store.getBoolean("dark", false) }
    fun color(day: String, night: String) = Color.parseColor(if (dark) night else day)
    val ink get() = color("#47363F", "#F6F2EB")
    val muted get() = color("#715D66", "#BFC4D7")
    val accent get() = color("#885066", "#E3C995")
    val paper get() = color("#DCD3D4", "#1C2132")
    val card get() = color("#E8DEDF", "#242A3E")
    val line get() = color("#D2C7C9", "#3F4455")
    val active get() = color("#D8C7CC", "#393B46")
    fun dp(n: Int) = (n * resources.displayMetrics.density).toInt()
    fun View.pad(x: Int, y: Int = x) = setPadding(dp(x), dp(y), dp(x), dp(y))
    fun box(fill: Int = card, radius: Int = 22, edge: Int = line) = GradientDrawable().apply {
        cornerRadius = dp(radius).toFloat()
        setColor(fill)
        setStroke(dp(1), edge)
    }
    fun row() = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
    fun column() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    fun LinearLayout.add(v: View, weight: Float = 0f, gap: Int = 0) {
        val vert = orientation == LinearLayout.VERTICAL
        val w = if (vert) -1 else if (weight > 0) 0 else -2
        addView(v, LinearLayout.LayoutParams(w, if (vert && weight > 0) 0 else -2, weight).apply {
            if (vert) topMargin = dp(gap) else leftMargin = dp(gap)
        })
    }
    fun text(s: String, size: Int = 16, tint: Int = ink, bold: Boolean = false) = TextView(this).apply {
        text = s
        setTextColor(tint)
        textSize = size.toFloat()
        if (bold) typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    }
    fun View.tap(action: () -> Unit) {
        val attrs = obtainStyledAttributes(intArrayOf(android.R.attr.selectableItemBackground))
        foreground = attrs.getDrawable(0)
        attrs.recycle()
        isFocusable = true
        setOnClickListener { action() }
    }
    fun action(title: String, primary: Boolean = false, onTap: () -> Unit) =
        text(title, 15, if (primary) color("#FFFFFF", "#312620") else ink, true).apply {
            gravity = Gravity.CENTER
            minimumHeight = dp(50)
            background = if (primary) box(accent, 15, accent) else box(card, 15)
            pad(8, 10)
            tap(onTap)
        }
    fun icon(symbol: String, description: String, action: () -> Unit) = text(symbol, 23).apply {
        contentDescription = description
        gravity = Gravity.CENTER
        minimumWidth = dp(44)
        minimumHeight = dp(48)
        tap(action)
    }
    fun menu(title: String, options: List<String>, choose: (String) -> Unit) {
        AlertDialog.Builder(this).setTitle(title).setItems(options.toTypedArray()) { _, i ->
            choose(options[i])
        }.show()
    }
    fun settings() {
        val toggle = if (dark) "Use Rose theme" else "Use Midnight theme"
        menu("Demo settings", listOf("Repeat Lab", toggle, "About this demo")) {
            when (it) {
                "Repeat Lab" -> startActivity(Intent(this, MainActivity::class.java))
                toggle -> {
                    store.edit().putBoolean("dark", !dark).apply()
                    recreate()
                }
                else -> AlertDialog.Builder(this).setTitle("Napominalka Demo")
                    .setMessage("Reminders stay on this device. Voice input uses your speech provider. No notifications or alarms are scheduled.")
                    .setPositiveButton("OK", null).show()
            }
        }
    }
    @Suppress("DEPRECATION")
    fun page(title: String): LinearLayout {
        window.statusBarColor = paper
        window.navigationBarColor = paper
        if (dark) window.decorView.systemUiVisibility = 0
        val root = column()
        root.setBackgroundColor(paper)
        root.pad(20, 12)
        if (android.os.Build.VERSION.SDK_INT >= 35) root.setOnApplyWindowInsetsListener { v, insets ->
            val b = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
            v.setPadding(dp(20)+b.left, dp(12)+b.top, dp(20)+b.right, dp(12)+b.bottom)
            insets
        }
        root.add(row().apply {
            add(icon("×", "Close") { finish() })
            add(text(title, 23, ink, true).apply { pad(6, 0) }, 1f)
            add(icon("", "Demo settings and Repeat Lab") { settings() }.apply {
                setCompoundDrawables(Mark("Settings", ink, dp(22)), null, null, null)
                pad(10, 13)
            })
        })
        setContentView(root)
        return root
    }
    internal fun save(items: List<Reminder>) {
        val used = items.map { it.image }.toSet()
        contentResolver.persistedUriPermissions.filter { it.uri.toString() !in used }.forEach {
            try { contentResolver.releasePersistableUriPermission(it.uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            catch (_: SecurityException) { /* The provider already revoked the grant. */ }
        }
        val data = JSONArray()
        items.forEach { data.put(it.encode()) }
        store.edit().putString("items", data.toString()).apply()
    }
    internal fun read(): MutableList<Reminder> {
        val data = store.getString("items", null)
        if (data == null) {
            val today = LocalDate.now().atTime(10, 30)
            return mutableListOf(
                Reminder(title = "Book a checkup", start = today, category = "Home"),
                Reminder(title = "Update the sheet", start = today.plusHours(1), category = "Work"),
                Reminder(title = "Pick up the order", start = today.plusHours(26), category = "Shopping"),
                Reminder(title = "Water the plants", start = today.plusHours(51), category = "Home", rule = "Every 3 days"),
                Reminder(title = "Send the report", start = today.minusDays(1), category = "Work", done = true)
            ).also(::save)
        }
        val array = JSONArray(data)
        return MutableList(array.length()) { Reminder.decode(array.getJSONObject(it)) }
    }
}
