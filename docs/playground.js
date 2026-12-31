"use strict";
const el = id => document.getElementById(id);
const labels = ["Mon","Tue","Wed","Thu","Fri","Sat","Sun"];
const names = ["Monday","Tuesday","Wednesday","Thursday","Friday","Saturday","Sunday"];
const today = new Date();
const start = el("start");
const rule = el("rule");
const gap = el("gap");
const pad = n => String(n).padStart(2, "0");
start.value = today.getFullYear() + "-" + pad(today.getMonth()+1) + "-01";
let cursor = start.valueAsDate;
let reset;

function cell(parent, text, tag = "span") {
    const item = document.createElement(tag);
    item.textContent = text;
    el(parent).append(item);
    return item;
}

labels.forEach((name, i) => {
    cell("week", name);
    const b = cell("days", name.slice(0,2), "button");
    b.setAttribute("aria-label", names[i]);
    b.setAttribute("aria-pressed", [0,2,4].includes(i));
    b.onclick = () => {
        b.setAttribute("aria-pressed", b.getAttribute("aria-pressed") !== "true");
        draw();
    };
});

// Use UTC midnights solely for calendar arithmetic, so DST cannot change day counts.
function draw() {
    const anchor = start.valueAsDate;
    const mode = rule.value;
    const chosen = Array.from(el("days").children)
        .flatMap((b, i) => b.getAttribute("aria-pressed") === "true" ? [i+1] : []);
    el("custom").hidden = mode !== "custom";
    el("interval").hidden = mode !== "interval";
    const error = !start.validity.valid || !anchor ? "Enter a start date between years 1 and 9999."
        : mode === "custom" && !chosen.length ? "Select at least one day."
        : mode === "interval" && !gap.validity.valid ? "Enter a whole number from 1 to 365." : "";
    const hints = {
        daily: "Every calendar day, including weekends.",
        weekly: "The weekday follows your start date.",
        weekdays: "Monday through Friday, including public holidays.",
        custom: "The first match can fall after your start date.",
        interval: "Count calendar days from the original start date.",
        monthly: "Short months use their last day. Longer months restore the original day.",
        lastDayOfMonth: "The final calendar day of each month, including leap days."
    };
    el("hint").textContent = error || hints[mode];
    el("hint").classList.toggle("error", Boolean(error));
    el("month").textContent = cursor.toLocaleDateString("en-US", {month:"long",year:"numeric",timeZone:"UTC"});
    const month = cursor.getUTCMonth();
    const year = cursor.getUTCFullYear();
    el("prev").disabled = year === 1 && month === 0;
    el("next").disabled = year === 9999 && month === 11;
    const date = new Date(cursor);
    date.setUTCMonth(month+1,0);
    const last = date.getUTCDate();
    el("dates").replaceChildren();
    let count = 0;
    for (let n = 1; n <= last; n++) {
        date.setUTCDate(n);
        const day = date.getUTCDay() || 7;
        const item = cell("dates", n);
        if (n === 1) item.style.gridColumnStart = day;
        if (error || date < anchor) continue;
        const delta = (date - anchor) / 86400000;
        const match = {
            daily: true,
            weekdays: day <= 5,
            weekly: delta % 7 === 0,
            custom: chosen.includes(day),
            interval: delta % gap.valueAsNumber === 0,
            monthly: n === Math.min(last, anchor.getUTCDate()),
            lastDayOfMonth: n === last
        }[mode];
        item.classList.toggle("hit", match);
        item.classList.toggle("start", delta === 0);
        if (match) count++;
        item.setAttribute("aria-label", n + (match ? ", repeat date" : "") + (delta === 0 ? ", start date" : ""));
    }
    el("count").textContent = error ? "" : count + (count === 1 ? " match" : " matches");
    const method = mode === "custom" ? "onDays(" + chosen.join(", ") + ")"
        : mode === "interval" ? "every(" + gap.valueAsNumber + ")" : mode + "()";
    el("snippet").textContent = error || [
        "import io.github.ilyasyuskaev.repeat.RepeatSchedule",
        "import java.time.*", "",
        "fun main() {",
        '    val anchor = LocalDateTime.parse("' + start.value + 'T09:00")',
        "    val zone = ZoneId.systemDefault()",
        "    val rule = RepeatSchedule." + method,
        "    val from = anchor.atZone(zone).toInstant().toEpochMilli()",
        "    println(rule.dateAtOrAfter(anchor, from, zone))",
        "}"
    ].join("\n");
    el("copy").disabled = Boolean(error);
    el("copy").textContent = "Copy code";
}
start.oninput = () => {
    if (start.validity.valid && start.valueAsDate) {
        cursor = start.valueAsDate;
        cursor.setUTCDate(1);
    }
    draw();
};
rule.onchange = gap.oninput = draw;
el("prev").onclick = () => {cursor.setUTCMonth(cursor.getUTCMonth()-1); draw();};
el("next").onclick = () => {cursor.setUTCMonth(cursor.getUTCMonth()+1); draw();};
el("copy").onclick = async () => {
    try {
        await navigator.clipboard.writeText(el("snippet").textContent);
        el("copy").textContent = "Copied!";
    } catch {
        const range = document.createRange();
        range.selectNodeContents(el("snippet"));
        const selection = window.getSelection();
        selection.removeAllRanges();
        selection.addRange(range);
        el("copy").textContent = "Copy selection";
    }
    clearTimeout(reset);
    reset = setTimeout(() => el("copy").textContent = "Copy code", 2000);
};
draw();
