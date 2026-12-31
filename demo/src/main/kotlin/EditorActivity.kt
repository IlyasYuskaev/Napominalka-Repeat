package io.github.ilyasyuskaev.repeat.demo

import android.app.*
import android.content.*
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.view.*
import android.widget.*
import java.time.*
import org.json.JSONObject

class EditorActivity : DemoScreen() {
    private lateinit var item: Reminder
    private lateinit var titleInput: EditText
    private lateinit var fields: LinearLayout
    private lateinit var image: TextView
    private val zone = ZoneId.systemDefault()

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        val key = intent.getStringExtra("key")
        item = state?.getString("draft")?.let { Reminder.decode(JSONObject(it)) }
            ?: read().firstOrNull { it.key == key } ?: Reminder()
        val root = page(if (key == null) "New reminder" else "Edit reminder")
        val form = column()
        titleInput = EditText(this).apply {
            setText(item.title)
            setTextColor(ink)
            setHintTextColor(muted)
            hint = "Remind me to…"
            gravity = Gravity.TOP
            textSize = 18f
            minLines = 5
            background = null
            pad(4, 6)
            filters = arrayOf(android.text.InputFilter.LengthFilter(200))
        }
        image = icon("", "Attach a photo") {
            if (item.image.isEmpty()) pickPhoto()
            else menu("Photo", listOf("View photo", "Replace photo", "Remove photo")) {
                when (it) {
                    "View photo" -> {
                        try {
                            startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(Uri.parse(item.image), "image/*")
                                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
                        } catch (_: ActivityNotFoundException) { note("No photo viewer is available.") }
                        catch (_: SecurityException) { note("Please select the photo again.") }
                    }
                    "Replace photo" -> pickPhoto()
                    else -> { item.image = ""; refresh() }
                }
            }
        }.apply { setTextColor(accent); background = box(color("#F3E2E6", "#373D50"), 12) }
        form.add(row().apply {
            gravity = Gravity.TOP
            background = box()
            pad(12)
            minimumHeight = dp(172)
            add(titleInput, 1f)
            add(image)
        }, gap = 14)
        fields = column()
        form.add(fields, gap = 14)
        form.add(text("Voice input", 16, ink, true).apply {
            setCompoundDrawables(null, Mark("Voice", accent, dp(26)), null, null)
            compoundDrawablePadding = dp(6)
            pad(10, 17)
            gravity = Gravity.CENTER
            minimumHeight = dp(94)
            background = box(color("#F3E2E6", "#373D50"), 16)
            tap {
                try {
                    startActivityForResult(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                        .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
                        .putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true), 2)
                } catch (_: ActivityNotFoundException) {
                    note("Voice input requires a speech recognition app.")
                }
            }
        }, gap = 20)
        root.add(ScrollView(this).apply { addView(form) }, 1f)
        root.add(row().apply {
            add(action("All reminders") { finish() }, 1f)
            add(action("✓   Save", true) {
                item.title = titleInput.text.toString().trim()
                if (item.title.isEmpty()) {
                    titleInput.error = "Enter a reminder"
                    titleInput.requestFocus()
                } else {
                    if (!item.timed) item.rule = "Never"
                    val list = read()
                    list.removeAll { it.key == item.key }
                    list.add(item)
                    save(list)
                    finish()
                }
            }, 1f, 10)
        }, gap = 12)
        refresh()
    }

    private fun note(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()
    private fun pickPhoto() {
        try {
            startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"), 1)
        } catch (_: ActivityNotFoundException) { note("No photo picker is available.") }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK) return
        if (requestCode == 1) data?.data?.let { uri ->
            if (uri.scheme != "content") return
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                item.image = uri.toString()
                refresh()
            } catch (_: SecurityException) { note("Please choose a photo stored on this device.") }
        }
        if (requestCode == 2) data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.let {
            titleInput.setText(it)
        }
    }

    private fun field(name: String, value: String, action: () -> Unit) = column().apply {
        background = box()
        pad(14, 14)
        add(text(name, 13, muted).apply {
            setCompoundDrawables(Mark(if (name == "Time") "Active" else name, accent, dp(17)), null, null, null)
            compoundDrawablePadding = dp(6)
        })
        add(text(value, 15, ink, true), gap = 5)
        tap(action)
    }

    private fun refresh() {
        image.text = ""
        image.setCompoundDrawables(Mark(if (item.image.isEmpty()) "Image" else "Check", accent, dp(21)), null, null, null)
        image.pad(12, 13)
        image.contentDescription = if (item.image.isEmpty()) "Attach a photo" else "Photo options"
        fields.removeAllViews()
        val date = item.start
        if (item.timed) fields.add(row().apply {
            add(field("Date", date.pretty("MMM d, uuuu")) {
                DatePickerDialog(this@EditorActivity, { _, year, month, day ->
                    item.start = LocalDate.of(year, month + 1, day).atTime(date.toLocalTime())
                    refresh()
                }, date.year, date.monthValue - 1, date.dayOfMonth).show()
            }, 3f)
            add(field("Time", date.pretty("HH:mm")) {
                TimePickerDialog(this@EditorActivity, { _, h, m ->
                    item.start = date.withHour(h).withMinute(m)
                    refresh()
                }, date.hour, date.minute, true).show()
            }, 2f, 10)
        })
        fields.add(CheckBox(this).apply {
            text = "No due date"
            setTextColor(ink)
            isChecked = !item.timed
            minimumHeight = dp(48)
            setOnCheckedChangeListener { _, checked -> item.timed = !checked; refresh() }
        }, gap = 4)
        fields.add(row().apply {
            add(field("Category", item.category) {
                menu("Category", categories) { item.category = it; refresh() }
            }, 1f)
            if (item.timed) add(field("Repeat", item.rule) {
                menu("Repeat", listOf("Never") + rules.keys) { item.rule = it; refresh() }
            }, 1f, 10)
        }, gap = 4)
        if (item.timed) rules[item.rule]?.let { schedule ->
            val upcoming = occurrences(item.start, zone, schedule)
            fields.add(text("First three dates · " + upcoming.take(3).joinToString(" / ") {
                it.toLocalDateTime().pretty("MMM d")
            }, 13, muted), gap = 12)
        }
        fields.add(text("Preview only · No alarms or notifications", 13, muted), gap = 12)
    }

    override fun onSaveInstanceState(out: Bundle) {
        item.title = titleInput.text.toString()
        out.putString("draft", item.encode().toString())
        super.onSaveInstanceState(out)
    }
}
