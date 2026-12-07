export class ApiError extends Error {
  constructor(status, message) {
    super(message);
    this.status = status;
  }
}

export async function request(path, { method = "GET", body, signal } = {}) {
  const options = { method, body, signal };
  if (method === "POST") {
    options.headers = { "X-Auth-Request": "1" };
  }

  const response = await fetch(path, options);
  if (response.status === 204) return null;

  const isJson = response.headers.get("Content-Type")?.includes("application/json");
  const data = isJson ? await response.json() : null;
  if (!response.ok) {
    throw new ApiError(response.status, data?.message ?? "The request could not be completed.");
  }
  if (data === null) {
    throw new Error("Expected a JSON response.");
  }
  return data;
}

export function showNotice(element, text = "", error = false) {
  element.textContent = text;
  element.dataset.error = String(error);
}

export function errorMessage(error, fallback) {
  return error instanceof ApiError ? error.message : fallback;
}
