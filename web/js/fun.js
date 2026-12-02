// Panda reactions, funny quotes and effects
const QUOTES = {
  PRESENT: {
    SAFE: ["Topper vibes! Keep shining 🌟", "Your professor is shedding happy tears 🥹",
      "Consistency looks great on you 💪", "Attendance so high it needs oxygen 🚀"],
    RISKY: ["Good move! A few more and you're golden ✨", "Small steps, big percentage 🐾",
      "You showed up. Panda is proud 🐼", "Keep going, green zone is waiting 💚"],
    SHORTAGE: ["Comeback season starts now 🔥", "One class closer to freedom 🏃",
      "The bench remembers you again 🪑", "Slow recovery is still recovery 💪"]
  },
  ABSENT: {
    SAFE: ["Enjoy the bunk, you earned it 😎", "Rich in attendance, spending wisely 💸",
      "Canteen mode unlocked 🍜"],
    RISKY: ["Careful! You're skating on thin ice 🧊", "Panda is sweating... no more bunks 😰",
      "Your 75% just asked where you went 👀"],
    SHORTAGE: ["KABOOM! Your attendance exploded 💥", "Your classroom filed a missing report 🕵️",
      "Even the Wi-Fi attends more than you 📶", "Proxy won't save you now 😭",
      "Your pillow is winning this semester 🛌"]
  }
};

const MOODS = {
  SAFE: { face: "🥳", title: "Party time!", tips: ["You're on fire! 🔥", "Legend behaviour 👑", "Dream big, attend bigger 🌈"] },
  RISKY: { face: "😬", title: "Hmm, careful!", tips: ["Almost there, don't relax 🐾", "Today's class is a good idea 📚", "Middle zone. Push to green 💛"] },
  SHORTAGE: { face: "😭", title: "Emergency!", tips: ["Set that alarm, buddy ⏰", "Go to class. Panda is begging 🙏", "Every class counts now 💪"] },
  "NO DATA": { face: "😴", title: "Waiting...", tips: ["Mark a class and wake me up 💤", "Hi! I'm your Bunk Buddy 🐼"] }
};

function pick(list) {
  return list[Math.floor(Math.random() * list.length)];
}

function spawn(emoji, className, x, y) {
  const item = document.createElement("span");
  item.className = className;
  item.textContent = emoji;
  item.style.setProperty("--x", x + "px");
  item.style.setProperty("--y", y + "px");
  document.body.append(item);
  setTimeout(() => item.remove(), 2600);
}

function burst(emojis, count) {
  for (let i = 0; i < count; i++) {
    const angle = Math.random() * Math.PI * 2;
    const reach = 80 + Math.random() * 330;
    spawn(pick(emojis), "burst", Math.cos(angle) * reach, Math.sin(angle) * reach);
  }
}

function effects(state) {
  if (state === "SAFE") {
    burst(["🎉", "🎊", "✨", "🥳"], 55);
  } else if (state === "SHORTAGE") {
    spawn("💣", "bomb", 0, 0);
    setTimeout(() => {
      burst(["💥", "🔥", "💨", "😵"], 45);
      document.body.classList.add("quake");
      setTimeout(() => document.body.classList.remove("quake"), 600);
    }, 700);
  } else {
    burst(["⚠️", "😬", "💛"], 20);
  }
}

function popup(state, line, detail) {
  const box = document.getElementById("popup");
  box.className = "overlay " + state.toLowerCase();
  document.getElementById("popupEmoji").textContent = "🐼" + MOODS[state].face;
  document.getElementById("popupTitle").textContent = line;
  document.getElementById("popupText").textContent = detail;
  box.hidden = false;
  document.getElementById("popupClose").focus();
  effects(state);
}
