// Login and sign up
document.getElementById("loginForm").addEventListener("submit", async event => {
  event.preventDefault();
  const action = event.submitter ? event.submitter.value : "login";
  try {
    await api(action, Object.fromEntries(new FormData(event.target)));
    location.href = "index.html";
  } catch (e) {
    showMessage("🙈 " + e.message, true);
  }
});
