const get = (id) => document.getElementById(id);
const form = get("auth-form");
const submit = get("submit");
const logout = get("logout");
const switchMode = get("switch-mode");
let registering = false;

async function api(path, { method = "GET", body } = {}) {
  const options = { method, body };
  if (method === "POST") options.headers = { "X-Auth-Request": "1" };
  const response = await fetch(path, options);
  const data = await response.json();
  return { response, data };
}

function render(email = "") {
  const signedIn = Boolean(email);
  form.hidden = signedIn;
  get("switch-row").hidden = signedIn;
  get("account").hidden = !signedIn;
  get("account-email").textContent = email;
  get("page-title").textContent = signedIn ? "Your account" : registering ? "Create an account" : "Sign in";
  submit.textContent = registering ? "Create account" : "Sign in";
  get("password").autocomplete = registering ? "new-password" : "current-password";
  get("switch-prompt").textContent = registering ? "Already registered?" : "New here?";
  switchMode.textContent = registering ? "Sign in" : "Create an account";
}

switchMode.addEventListener("click", () => {
  registering = !registering;
  get("password").value = "";
  get("status").textContent = "";
  render();
  get("email").focus();
});

form.addEventListener("submit", async (event) => {
  event.preventDefault();
  get("status").textContent = "";
  submit.disabled = switchMode.disabled = true;
  try {
    const path = registering ? "/api/register" : "/api/login";
    const { response, data } = await api(path, {
      method: "POST",
      body: new URLSearchParams(new FormData(form))
    });
    if (!response.ok) {
      get("status").textContent = data.message;
      return;
    }
    form.reset();
    render(data.email);
    logout.focus();
  } catch {
    get("status").textContent = "Could not reach the server. Try again.";
  } finally {
    submit.disabled = switchMode.disabled = false;
  }
});

logout.addEventListener("click", async () => {
  logout.disabled = true;
  get("status").textContent = "";
  try {
    const { response, data } = await api("/api/logout", { method: "POST" });
    if (!response.ok) {
      get("status").textContent = data.message;
      return;
    }
    registering = false;
    render();
    get("status").textContent = data.message;
    get("email").focus();
  } catch {
    get("status").textContent = "Could not reach the server. Try again.";
  } finally {
    logout.disabled = false;
  }
});

async function restoreSession() {
  submit.disabled = switchMode.disabled = true;
  try {
    const { response, data } = await api("/api/me");
    if (response.ok) render(data.email);
    else if (response.status !== 401) get("status").textContent = data.message;
  } catch {
    get("status").textContent = "Could not reach the server. Try again.";
  } finally {
    submit.disabled = switchMode.disabled = false;
  }
}

restoreSession();
