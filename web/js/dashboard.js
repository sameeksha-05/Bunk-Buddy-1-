// Draws the panda, subject cards and the classes of the chosen day
let latest = { courses: [] };
let currentDay = null;
let mood = "NO DATA";

function element(tag, text, className) {
  const node = document.createElement(tag);
  if (text !== undefined) node.textContent = text;
  if (className) node.className = className;
  return node;
}

function button(text, className, action) {
  const node = element("button", text, className);
  node.type = "button";
  node.addEventListener("click", action);
  return node;
}

function todayText() {
  const now = new Date();
  const month = String(now.getMonth() + 1).padStart(2, "0");
  const day = String(now.getDate()).padStart(2, "0");
  return now.getFullYear() + "-" + month + "-" + day;
}

function drawPanda(courses) {
  const attended = courses.reduce((sum, c) => sum + c.attended, 0);
  const total = courses.reduce((sum, c) => sum + c.total, 0);
  const percent = total ? attended * 100 / total : 0;
  mood = !total ? "NO DATA" : percent < 75 ? "SHORTAGE" : percent < 85 ? "RISKY" : "SAFE";
  document.getElementById("buddy").className = "buddy " + mood.toLowerCase().replace(" ", "-");
  document.getElementById("pandaFace").textContent = MOODS[mood].face;
  document.getElementById("overall").textContent =
    total ? "Overall: " + percent.toFixed(1) + "%" : MOODS[mood].title;
  document.getElementById("speech").textContent = pick(MOODS[mood].tips);
}

function drawCards(courses) {
  const cards = document.getElementById("cards");
  cards.replaceChildren();
  if (!courses.length) cards.append(element("p", "No subjects. Add one below 👇"));
  for (const c of courses) {
    const card = element("article", undefined, "card " + c.state.toLowerCase().replace(" ", "-"));
    const bar = element("progress");
    bar.max = 100;
    bar.value = c.total ? c.percent : 0;
    let advice = "Mark a class to begin.";
    if (c.needed > 0) advice = "Attend the next " + c.needed + " class(es).";
    else if (c.total > 0) advice = "You can miss " + c.canMiss + " class(es).";
    card.append(
      element("h3", MOODS[c.state].face + " " + c.name + (c.lab ? " 🧪" : "")),
      element("div", c.total ? c.percent + "%" : "--", "percent"),
      bar,
      element("p", c.attended + " of " + c.total + " attended"),
      element("p", advice),
      button("🗑️ Delete subject", "delete", () => deleteSubject(c.name)));
    cards.append(card);
  }
}

function fillSubjects(courses) {
  for (const select of document.querySelectorAll(".subjects")) {
    const chosen = select.value;
    select.replaceChildren(...courses.map(c => new Option(c.name, c.name)));
    if (courses.some(c => c.name === chosen)) select.value = chosen;
  }
}

function drawClasses(slots) {
  const box = document.getElementById("classes");
  box.replaceChildren();
  for (const s of slots) {
    const row = element("div", undefined, "slot " + (s.status || ""));
    row.append(
      element("strong", "P" + s.period),
      element("span", s.subject + (s.lab ? " 🧪 lab" : ""), "name"));
    if (!s.counted) {
      row.append(element("small", "not counted"));
    } else if (s.status) {
      row.append(element("small", s.status.replace("_", " ")));
    } else {
      row.append(
        button("✅", "yes", () => markSlot(s.period, "PRESENT")),
        button("❌", "no", () => markSlot(s.period, "ABSENT")));
    }
    box.append(row);
  }
}

async function loadDay() {
  const date = document.getElementById("dayDate").value;
  const follow = document.getElementById("follow").value;
  const box = document.getElementById("classes");
  // Saturday follows a weekday timetable, so ask which one
  document.getElementById("followLabel").hidden = new Date(date + "T00:00:00").getDay() !== 6;
  try {
    currentDay = await api("day?date=" + encodeURIComponent(date) + "&follow=" + follow);
  } catch (e) {
    currentDay = null;
    box.replaceChildren(element("p", "😴 " + e.message));
    return;
  }
  drawClasses(currentDay.slots);
}

async function refresh() {
  latest = await api("data");
  document.getElementById("hello").textContent = "Hi " + latest.user + "! 👋";
  drawPanda(latest.courses);
  drawCards(latest.courses);
  fillSubjects(latest.courses);
}
