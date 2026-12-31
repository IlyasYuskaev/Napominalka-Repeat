package io.github.ilyasyuskaev.repeat.demo

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.widget.*
import java.time.LocalDate

class RemindersActivity : DemoScreen() {
    private var completed = false
    private var filter = "All categories"
    private lateinit var list: LinearLayout
    private lateinit var tabs: LinearLayout
    private lateinit var search: EditText
    private lateinit var scroll: ScrollView
    private var items = mutableListOf<Reminder>()

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        completed = state?.getBoolean("completed") ?: false
        filter = state?.getString("filter") ?: filter
        val root = page("All reminders")
        tabs = row()
        root.add(tabs, gap = 14)
        search = EditText(this).apply {
            setSingleLine()
            hint = "Search reminders"
            setCompoundDrawables(Mark("Search", muted, dp(22)), null, null, null)
            compoundDrawablePadding = dp(12)
            setTextColor(ink)
            setHintTextColor(muted)
            textSize = 15f
            background = box()
            pad(18, 14)
            setText(state?.getString("search") ?: "")
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun afterTextChanged(s: Editable?) { render() }
            })
        }
        root.add(row().apply {
            add(search, 1f)
            add(icon("", "Filter by category") {
                menu("Filter by category", listOf("All categories") + categories) {
                    filter = it
                    render()
                }
            }.apply {
                background = box(card, 14)
                setCompoundDrawables(Mark("Filter", ink, dp(22)), null, null, null)
                pad(13, 13)
            }, gap = 8)
        }, gap = 14)
        list = column()
        scroll = ScrollView(this).apply { addView(list) }
        root.add(scroll, 1f)
        root.add(action("＋   New reminder", true) {
            completed = false
            filter = "All categories"
            search.setText("")
            edit(null)
        }, gap = 12)
    }

    override fun onResume() {
        super.onResume()
        if (dark != store.getBoolean("dark", false)) { recreate(); return }
        items = read()
        render()
    }

    override fun onSaveInstanceState(out: Bundle) {
        super.onSaveInstanceState(out)
        out.putString("search", search.text.toString())
        out.putBoolean("completed", completed)
        out.putString("filter", filter)
    }

    private fun edit(item: Reminder?) = startActivity(
        Intent(this, EditorActivity::class.java).putExtra("key", item?.key)
    )

    private fun render() {
        tabs.removeAllViews()
        for (done in listOf(false, true)) {
            val selected = done == completed
            tabs.add(column().apply {
                pad(16, 10)
                background = if (selected) box(active, 21, accent) else box()
                isSelected = selected
                addView(android.widget.ImageView(this@RemindersActivity).apply {
                    scaleType = android.widget.ImageView.ScaleType.FIT_START
                    setImageDrawable(Mark(if (done) "Completed" else "Active", if (selected) accent else ink, dp(22)))
                }, LinearLayout.LayoutParams(dp(22), dp(22)))
                add(text(if (done) "Completed" else "Active", 16, ink, true), gap = 4)
                tap { completed = done; render() }
            }, 1f, if (done) 12 else 0)
        }
        list.removeAllViews()
        scroll.scrollTo(0, 0)
        if (filter != "All categories") list.add(action("$filter   ×") {
            filter = "All categories"
            render()
        }, gap = 10)
        val groups = items.filter { it.done == completed && it.title.contains(search.text.trim(), true)
            && (filter == "All categories" || it.category == filter) }
            .sortedBy { if (it.timed) it.start else java.time.LocalDateTime.MAX }
            .groupBy { if (it.timed) it.start.toLocalDate() else null }
        if (groups.isEmpty()) list.add(text("No reminders here", 17, muted).apply {
            gravity = Gravity.CENTER
        }, gap = 42)
        val today = LocalDate.now()
        for ((date, entries) in groups) {
            val prefix = when (date) {
                today -> "Today, "
                today.plusDays(1) -> "Tomorrow, "
                else -> ""
            }
            val pattern = if (date?.year == today.year) "MMMM d" else "MMM d, uuuu"
            list.add(row().apply {
                add(text(prefix + (date?.atStartOfDay()?.pretty(pattern) ?: "No due date"), 18, ink, true), 1f)
                add(text(entries.size.toString(), 13).apply { pad(10, 4); background = box(card, 16, card) })
            }, gap = 22)
            for (item in entries) list.add(row().apply {
                background = box(radius = 24)
                pad(7, 6)
                add(column().apply {
                    pad(10, 10)
                    add(text(item.title, 17, ink, true))
                    add(row().apply {
                        add(text(if (item.timed) item.start.pretty("HH:mm") else "Any time", 12, muted).apply {
                            setCompoundDrawables(Mark("Active", muted, dp(16)), null, null, null)
                            compoundDrawablePadding = dp(5)
                        })
                        val fill = when (item.category) {
                            "Home" -> color("#D2D6D3", "#30444C")
                            "Work" -> color("#D3CED8", "#333D54")
                            else -> color("#DED4CC", "#403F49")
                        }
                        if (item.category != categories.first()) add(text(item.category, 12).apply {
                            background = box(fill, 8, fill)
                            val tone = when (item.category) {
                                "Home" -> color("#218871", "#9DE3C9")
                                "Work" -> color("#304293", "#9CB6DC")
                                else -> color("#907127", "#E5BD8E")
                            }
                            setCompoundDrawables(Mark(item.category, tone, dp(15)), null, null, null)
                            compoundDrawablePadding = dp(5)
                            pad(8, 4)
                        }, gap = 9)
                    }, gap = 6)
                    tap { edit(item) }
                }, 1f)
                add(icon("", if (completed) "Restore" else "Complete") {
                    item.done = !item.done
                    save(items)
                    render()
                }.apply {
                    setCompoundDrawables(Mark(if (completed) "Check" else "Ring", accent, dp(24)), null, null, null)
                    pad(10, 12)
                })
                add(icon("•••", "More options") {
                    menu(item.title, listOf("Edit", "Duplicate", "Delete")) {
                        when (it) {
                            "Edit" -> edit(item)
                            "Duplicate" -> {
                                items.add(item.copy(key = java.util.UUID.randomUUID().toString()))
                                save(items)
                                render()
                            }
                            else -> android.app.AlertDialog.Builder(this@RemindersActivity)
                                .setTitle("Delete this reminder?").setMessage(item.title)
                                .setNegativeButton("Cancel", null)
                                .setPositiveButton("Delete") { _, _ -> items.remove(item); save(items); render() }.show()
                        }
                    }
                }.apply { textSize = 14f })
            }, gap = 10)
        }
    }
}
