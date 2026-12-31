"use strict";
const $ = id => document.getElementById(id);
const icon = name => '<svg aria-hidden="true"><use href="#' + name + '"/></svg>';
const localDay = offset => {
    const now = new Date();
    return new Date(Date.UTC(now.getFullYear(), now.getMonth(), now.getDate() + offset)).toISOString().slice(0, 10);
};
const tasks = [
    ["Book a doctor’s visit",0,"10:30","Home"],
    ["Fill in the spreadsheet",0,"11:30","Work"],
    ["Pick up my order",1,"12:30","Shopping"],
    ["Water the plants",2,"13:30","Home"],
    ["Buy gifts",0,"09:15","Shopping",true],
    ["Send the report",0,"09:15","Work",true]
].map(([title,offset,time,kind,done=false]) => ({title,date:localDay(offset),time,kind,done,repeat:"Never"}));
let completed = false;
let current;
let photo;

function dayName(date) {
    if (!date) return "No due date";
    const prefix = date === localDay(0) ? "Today, " : date === localDay(1) ? "Tomorrow, " : "";
    return prefix + new Date(date).toLocaleDateString("en-US", {
        month:"short", day:"numeric", timeZone:"UTC",
        year:date.slice(0,4) === localDay(0).slice(0,4) ? undefined : "numeric"
    });
}

function render() {
    $("active").setAttribute("aria-pressed", !completed);
    $("done").setAttribute("aria-pressed", completed);
    const root = $("items");
    root.replaceChildren();
    const visible = tasks.filter(t => t.done === completed &&
        t.title.toLowerCase().includes($("query").value.trim().toLowerCase()) &&
        (!$("category").selectedIndex || t.kind === $("category").value))
        .sort((a,b) => ((a.date || "z")+a.time).localeCompare((b.date || "z")+b.time));
    if (!visible.length) root.textContent = "No matching reminders.";
    for (const date of new Set(visible.map(t => t.date))) {
        const group = visible.filter(t => t.date === date);
        const heading = document.createElement("h3");
        heading.textContent = dayName(date);
        const count = document.createElement("span");
        count.textContent = group.length;
        heading.append(count);
        root.append(heading);
        for (const t of group) {
            const row = document.createElement("article");
            row.innerHTML = '<button class="body"><span></span><span class="meta"></span></button>' +
                '<button class="mark">' + (completed ? icon("checked") : '<svg viewBox="0 0 24 24"><circle cx="12" cy="12" r="9.5"/></svg>') +
                '</button><button class="more" aria-label="Edit reminder">•••</button>';
            const label = row.querySelector(".body span");
            label.textContent = t.title;
            if (completed) label.style.textDecoration = "line-through";
            const meta = row.querySelector(".meta");
            if (date) meta.innerHTML = icon("clock") + t.time;
            const badge = document.createElement("span");
            badge.className = "badge " + t.kind;
            badge.innerHTML = icon(t.kind) + t.kind;
            meta.append(badge);
            if (t.repeat !== "Never") meta.append("↻ " + t.repeat);
            if (t.photo) meta.append("Photo");
            row.querySelector(".body").onclick = row.querySelector(".more").onclick = () => edit(t);
            const mark = row.querySelector(".mark");
            mark.setAttribute("aria-label", (completed ? "Restore " : "Complete ") + t.title);
            mark.onclick = () => {t.done = !t.done; render();};
            root.append(row);
        }
    }
}

function preview(url) {
    if (photo && photo !== current?.photo && photo !== url) URL.revokeObjectURL(photo);
    photo = url;
    $("image").hidden = $("remove").hidden = !url;
    if (url) $("image").src = url;
    else $("image").removeAttribute("src");
    $("attach").textContent = url ? "Replace photo" : "＋ Add a photo";
}
function updateDue() {
    $("date").disabled = $("time").disabled = $("repeat").disabled = $("undated").checked;
}
function edit(task) {
    current = task;
    $("heading").textContent = task ? "Edit reminder" : "New reminder";
    $("list").hidden = true;
    $("editor").hidden = false;
    $("exit").setAttribute("aria-label","Cancel editing");
    $("editor").reset();
    for (const field of ["title","date","time","kind","repeat"]) {
        if (task) $(field).value = task[field];
    }
    $("date").value ||= localDay(0);
    $("time").value ||= "09:00";
    $("undated").checked = Boolean(task && !task.date);
    $("delete").hidden = !task;
    preview(task?.photo);
    updateDue();
    $("title").focus();
}
function closeEditor() {
    preview(null);
    $("editor").hidden = true;
    $("list").hidden = false;
    $("heading").textContent = "All reminders";
    $("exit").setAttribute("aria-label","Back to playground");
    render();
}
$("editor").onsubmit = e => {
    e.preventDefault();
    if (!current) {
        current = {done:false};
        tasks.push(current);
    }
    if (current.photo && current.photo !== photo) URL.revokeObjectURL(current.photo);
    Object.assign(current, {
        title:$("title").value.trim(), kind:$("kind").value, photo,
        date:$("undated").checked ? "" : $("date").value,
        time:$("time").value, repeat:$("undated").checked ? "Never" : $("repeat").value
    });
    completed = current.done;
    $("query").value = "";
    $("category").selectedIndex = 0;
    closeEditor();
};
$("delete").onclick = () => {
    if (!confirm("Delete this demo reminder?")) return;
    if (current.photo) URL.revokeObjectURL(current.photo);
    tasks.splice(tasks.indexOf(current), 1);
    closeEditor();
};
$("active").onclick = () => {completed = false; render();};
$("done").onclick = () => {completed = true; render();};
$("theme").onclick = () => {
    const rose = document.querySelector("main").classList.toggle("rose");
    $("theme").setAttribute("aria-label", rose ? "Switch to Midnight theme" : "Switch to Rose theme");
};
$("toggle").onclick = () => {
    $("category").hidden = !$("category").hidden;
    $("toggle").setAttribute("aria-expanded", !$("category").hidden);
    if ($("category").hidden) $("category").selectedIndex = 0;
    render();
};
$("query").oninput = $("category").onchange = render;
$("add").onclick = () => edit(null);
$("cancel").onclick = closeEditor;
$("exit").onclick = e => {if (!$("editor").hidden) {e.preventDefault(); closeEditor();}};
$("undated").onchange = updateDue;
$("file").onchange = () => {
    const file = $("file").files[0];
    if (file?.type.startsWith("image/")) preview(URL.createObjectURL(file));
};
$("remove").onclick = () => {preview(null); $("file").value = "";};
render();
