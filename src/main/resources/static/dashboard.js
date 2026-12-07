import { errorMessage, request, showNotice } from "./api.js";

const roleNames = { USER: "User", AUDITOR: "Auditor", ADMIN: "Admin" };
const eventNames = {
  REGISTERED: "Account created",
  LOGIN_SUCCEEDED: "Signed in",
  LOGIN_FAILED: "Failed sign-in",
  LOGGED_OUT: "Signed out",
  ROLE_CHANGED: "Role changed"
};
const dateFormat = new Intl.DateTimeFormat(undefined, { dateStyle: "medium", timeStyle: "short" });
const pageSize = 50;

function auditItem(event) {
  const item = document.createElement("li");
  const heading = document.createElement("div");
  heading.className = "audit-event-heading";
  const title = document.createElement("strong");
  title.textContent = eventNames[event.action] ?? event.action;
  const time = document.createElement("time");
  time.dateTime = event.occurredAt;
  time.textContent = dateFormat.format(new Date(event.occurredAt));
  heading.append(title, time);

  const details = document.createElement("p");
  details.className = "audit-detail";
  const parts = [event.subjectEmail ?? event.actorEmail];
  if (event.actorEmail && event.subjectEmail && event.actorEmail !== event.subjectEmail) {
    parts.push("Changed by " + event.actorEmail);
  }
  if (event.newRole) {
    parts.push(roleNames[event.previousRole] + " → " + roleNames[event.newRole]);
  }
  details.textContent = parts.filter(Boolean).join(" · ");
  item.append(heading, details);
  return item;
}

export function createDashboard(onSessionExpired) {
  const role = document.getElementById("account-role");
  const roles = document.getElementById("roles");
  const roleForm = document.getElementById("role-form");
  const roleSubmit = document.getElementById("role-submit");
  const roleStatus = document.getElementById("role-status");
  const audit = document.getElementById("audit");
  const auditStatus = document.getElementById("audit-status");
  const events = document.getElementById("audit-events");
  const refresh = document.getElementById("audit-refresh");
  const loadOlder = document.getElementById("audit-load");
  const accountStatus = document.getElementById("account-status");
  let session;
  let cursor;

  function handleError(error, signal, element, fallback) {
    if (signal.aborted) return;
    if (error.status === 401) {
      onSessionExpired();
      return;
    }
    showNotice(element, errorMessage(error, fallback), true);
  }

  async function loadAudit(before) {
    if (!session || refresh.disabled) return;
    const { signal } = session;
    refresh.disabled = true;
    loadOlder.disabled = true;
    audit.setAttribute("aria-busy", "true");
    showNotice(auditStatus);
    try {
      const path = before == null ? "/api/audit" : "/api/audit?before=" + before;
      const page = await request(path, { signal });
      if (signal.aborted) return;
      const entries = page.map(auditItem);
      if (before == null) events.replaceChildren(...entries);
      else events.append(...entries);
      cursor = page.at(-1)?.id;
      loadOlder.hidden = page.length < pageSize;
      if (!events.children.length) showNotice(auditStatus, "No audit events yet.");
      else if (before != null && !page.length) showNotice(auditStatus, "No older events.");
    } catch (error) {
      if (!signal.aborted && error.status === 403) {
        events.replaceChildren();
        loadOlder.hidden = true;
      }
      handleError(error, signal, auditStatus, "Could not load the audit log.");
    } finally {
      if (!signal.aborted) {
        refresh.disabled = false;
        loadOlder.disabled = false;
        audit.removeAttribute("aria-busy");
      }
    }
  }

  async function open() {
    close();
    session = new AbortController();
    const { signal } = session;
    try {
      const access = await request("/api/access", { signal });
      if (signal.aborted) return;
      role.textContent = roleNames[access.role] ?? access.role;
      role.hidden = false;
      roles.hidden = !access.permissions.includes("MANAGE_ROLES");
      audit.hidden = !access.permissions.includes("READ_AUDIT");
      if (!audit.hidden) loadAudit();
    } catch (error) {
      handleError(error, signal, accountStatus, "Could not load account permissions.");
    }
  }

  function close() {
    session?.abort();
    session = null;
    cursor = undefined;
    role.hidden = true;
    roles.hidden = true;
    audit.hidden = true;
    roleForm.reset();
    roleSubmit.disabled = false;
    events.replaceChildren();
    refresh.disabled = false;
    loadOlder.disabled = false;
    loadOlder.hidden = true;
    audit.removeAttribute("aria-busy");
    showNotice(roleStatus);
    showNotice(auditStatus);
  }

  roleForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    if (!session) return;
    const { signal } = session;
    const body = new URLSearchParams(new FormData(roleForm));
    roleSubmit.disabled = true;
    showNotice(roleStatus);
    try {
      await request(roleForm.action, { method: "POST", body, signal });
      if (signal.aborted) return;
      showNotice(roleStatus, "Role saved.");
      if (!audit.hidden) loadAudit();
    } catch (error) {
      handleError(error, signal, roleStatus, "Could not save the role.");
    } finally {
      if (!signal.aborted) roleSubmit.disabled = false;
    }
  });

  refresh.addEventListener("click", () => loadAudit());
  loadOlder.addEventListener("click", () => loadAudit(cursor));
  return { open, close };
}
