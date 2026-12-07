import { errorMessage, request, showNotice } from "./api.js";
import { createDashboard } from "./dashboard.js";

const authView = document.getElementById("auth-view");
const accountView = document.getElementById("account-view");
const form = document.getElementById("auth-form");
const email = document.getElementById("email");
const password = document.getElementById("password");
const passwordToggle = document.getElementById("toggle-password");
const submit = document.getElementById("auth-submit");
const switchMode = document.getElementById("switch-mode");
const logout = document.getElementById("logout");
const authStatus = document.getElementById("auth-status");
const accountStatus = document.getElementById("account-status");

const modes = {
  login: {
    title: "Sign in",
    intro: "Enter your email and password to continue.",
    prompt: "New to the portal?",
    switchLabel: "Create an account",
    autocomplete: "current-password"
  },
  register: {
    title: "Create an account",
    intro: "Use your email address to get started.",
    prompt: "Already have an account?",
    switchLabel: "Sign in",
    autocomplete: "new-password"
  }
};

let mode = "login";
const dashboard = createDashboard(() => showAuth("Your session has ended. Sign in again."));

function setMode(nextMode) {
  mode = nextMode;
  const copy = modes[mode];
  document.getElementById("auth-title").textContent = copy.title;
  document.getElementById("auth-intro").textContent = copy.intro;
  document.getElementById("switch-prompt").textContent = copy.prompt;
  document.getElementById("password-hint").hidden = mode !== "register";
  switchMode.textContent = copy.switchLabel;
  submit.textContent = copy.title;
  password.autocomplete = copy.autocomplete;
  form.action = "/api/" + mode;
  setPasswordVisible(false);
}

function setPasswordVisible(visible) {
  password.type = visible ? "text" : "password";
  passwordToggle.textContent = visible ? "Hide" : "Show";
  passwordToggle.setAttribute("aria-label", visible ? "Hide password" : "Show password");
}

function setFormBusy(busy) {
  for (const control of [email, password, passwordToggle, submit, switchMode]) {
    control.disabled = busy;
  }
  form.setAttribute("aria-busy", String(busy));
}

function showAuth(message) {
  dashboard.close();
  accountView.hidden = true;
  authView.hidden = false;
  form.reset();
  setMode("login");
  showNotice(authStatus, message);
  email.focus();
}

function showAccount(account, moveFocus = false) {
  authView.hidden = true;
  accountView.hidden = false;
  form.reset();
  setPasswordVisible(false);
  showNotice(authStatus);
  showNotice(accountStatus);
  document.getElementById("account-email").textContent = account.email;
  dashboard.open();
  if (moveFocus) document.getElementById("account-title").focus();
}

passwordToggle.addEventListener("click", () => setPasswordVisible(password.type === "password"));

switchMode.addEventListener("click", () => {
  setMode(mode === "login" ? "register" : "login");
  password.value = "";
  showNotice(authStatus);
  email.focus();
});

form.addEventListener("submit", async (event) => {
  event.preventDefault();
  const body = new URLSearchParams(new FormData(form));
  setFormBusy(true);
  showNotice(authStatus);
  submit.textContent = mode === "login" ? "Signing in…" : "Creating account…";
  try {
    const account = await request(form.action, { method: "POST", body });
    showAccount(account, true);
  } catch (error) {
    showNotice(authStatus, errorMessage(error, "Could not reach the server. Try again."), true);
  } finally {
    setFormBusy(false);
    submit.textContent = modes[mode].title;
  }
});

logout.addEventListener("click", async () => {
  logout.disabled = true;
  showNotice(accountStatus);
  try {
    const response = await request("/api/logout", { method: "POST" });
    showAuth(response.message);
  } catch (error) {
    showNotice(accountStatus, errorMessage(error, "Could not sign out. Try again."), true);
  } finally {
    logout.disabled = false;
  }
});

async function restoreSession() {
  setPasswordVisible(false);
  try {
    const account = await request("/api/me");
    showAccount(account);
  } catch (error) {
    if (error.status !== 401) {
      showNotice(authStatus, errorMessage(error, "Could not check your session. Try signing in."), true);
    }
  } finally {
    setFormBusy(false);
  }
}

restoreSession();
