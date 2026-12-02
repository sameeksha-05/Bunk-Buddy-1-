// Handles buttons and forms
async function attempt(action) {
  try {
    await action();
  } catch (e) {
    showMessage("🙈 " + e.message, true);
  }
}

function connect(formId, action) {
  document.getElementById(formId).addEventListener("submit", event => {
    event.preventDefault();
    const form = event.target;
    attempt(() => action(Object.fromEntries(new FormData(form)), form));
  });
}

function dayData(period, status) {
  return {
    date: document.getElementById("dayDate").value,
    follow: document.getElementById("follow").value,
    period: period,
    status: status
  };
}

let saving = false;

// Marks one class from the timetable
async function markSlot(period, status) {
  if (saving || !currentDay) return;
  saving = true;
  try {
    const slot = currentDay.slots.find(s => s.period === period);
    const result = await api("mark", dayData(period, status));
    showMessage(result.message, result.message.startsWith("WARNING"));
    await refresh();
    await loadDay();
    const course = latest.courses.find(c => c.name === slot.subject);
    const kind = status === "ABSENT" ? "ABSENT" : "PRESENT";
    popup(course.state, pick(QUOTES[kind][course.state]), result.message);
  } catch (e) {
    showMessage("🙈 " + e.message, true);
  } finally {
    saving = false;
  }
}

// Marks every counted class of the day that is still unmarked
async function markAll(status) {
  if (saving || !currentDay) return;
  const open = currentDay.slots.filter(s => s.counted && !s.status);
  if (!open.length) {
    showMessage("Everything is already marked for this day");
    return;
  }
  saving = true;
  try {
    for (const slot of open) await api("mark", dayData(slot.period, status));
    await refresh();
    await loadDay();
    const kind = status === "ABSENT" ? "ABSENT" : "PRESENT";
    popup(mood, pick(QUOTES[kind][mood]), "Marked " + open.length + " class(es)");
  } catch (e) {
    showMessage("🙈 " + e.message, true);
    await refresh();
    await loadDay();
  } finally {
    saving = false;
  }
}

function deleteSubject(name) {
  if (!confirm("Delete " + name + " and all its attendance?")) return;
  attempt(async () => {
    await api("delete", { name: name });
    showMessage("👋 Bye bye " + name + "!");
    await refresh();
    await loadDay();
  });
}

connect("whatForm", async data => {
  const result = await api("whatif", data);
  const state = result.percent < 75 ? "SHORTAGE" : result.percent < 85 ? "RISKY" : "SAFE";
  const output = document.getElementById("whatResult");
  output.textContent = "Your attendance would be " + result.percent + "%";
  output.className = "result " + state.toLowerCase();
  const kind = Number(data.miss) > 0 ? "ABSENT" : "PRESENT";
  popup(state, pick(QUOTES[kind][state]), "Just imagining: " + result.percent + "%");
});

connect("startForm", async data => {
  const result = await api("start", data);
  showMessage("🔢 " + result.message);
  await refresh();
});

connect("subjectForm", async (data, form) => {
  data.lab = form.elements.lab.checked;
  const result = await api("subject", data);
  form.reset();
  showMessage("🎈 " + result.message);
  await refresh();
});

document.getElementById("dayDate").addEventListener("change", () => attempt(loadDay));
document.getElementById("follow").addEventListener("change", () => attempt(loadDay));
document.getElementById("allPresent").addEventListener("click", () => markAll("PRESENT"));
document.getElementById("allAbsent").addEventListener("click", () => markAll("ABSENT"));

document.getElementById("popupClose").addEventListener("click", () => {
  document.getElementById("popup").hidden = true;
});

document.getElementById("buddy").addEventListener("click", () => {
  document.getElementById("speech").textContent = pick(MOODS[mood].tips);
  burst(mood === "SHORTAGE" ? ["💧"] : ["💖", "🎋"], 14);
});

document.getElementById("reset").addEventListener("click", () => {
  if (!confirm("Clear all attendance, starting counts and added subjects?")) return;
  attempt(async () => {
    const result = await api("reset", { confirm: "yes" });
    showMessage(result.message);
    await refresh();
    await loadDay();
  });
});

document.getElementById("logout").addEventListener("click", () => attempt(async () => {
  await api("logout", { bye: "yes" });
  location.href = "login.html";
}));

document.getElementById("dayDate").value = todayText();
document.getElementById("dayDate").max = todayText();
attempt(async () => {
  await refresh();
  await loadDay();
});
