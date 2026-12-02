// Talks to the Java server
async function api(path, data) {
  const options = data ? { method: "POST", body: new URLSearchParams(data) } : {};
  let response;
  try {
    response = await fetch("/api/" + path, options);
  } catch (e) {
    throw new Error("Cannot reach the server. Run Main.java first.");
  }
  const onLogin = location.pathname.endsWith("login.html");
  if (response.status === 401 && !onLogin) location.href = "login.html";
  const result = await response.json();
  if (!response.ok) throw new Error(result.error);
  return result;
}

function showMessage(text, isError) {
  const box = document.getElementById("message");
  box.textContent = text;
  box.className = isError ? "error" : "";
  box.hidden = false;
}
