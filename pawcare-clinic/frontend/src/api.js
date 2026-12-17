// Small fetch wrapper: returns parsed JSON or throws Error with the backend's { error } message.
async function request(path, options = {}) {
  const res = await fetch(path, {
    headers: { "Content-Type": "application/json" },
    ...options,
  });
  const text = await res.text();
  const data = text ? JSON.parse(text) : null;
  if (!res.ok) {
    const message = data && data.error ? data.error : `HTTP ${res.status}`;
    throw new Error(`${res.status}: ${message}`);
  }
  return data;
}

const post = (path, body) => request(path, { method: "POST", body: JSON.stringify(body ?? {}) });

export const api = {
  health: () => request("/api/health"),
  listStays: (petName, status) => {
    const params = new URLSearchParams();
    if (petName) params.set("petName", petName);
    if (status) params.set("status", status);
    const query = params.toString();
    return request(`/api/stays${query ? `?${query}` : ""}`);
  },
  createStay: (stay) => post("/api/stays", stay),
  cancelStay: (id) => post(`/api/stays/${id}/cancel`),
  rescheduleStay: (id, newDate) => post(`/api/stays/${id}/reschedule`, { newDate }),
  getHistory: (id) => request(`/api/stays/${id}/history`),
  completeStay: (id, loyaltyCode) => post(`/api/stays/${id}/complete`, loyaltyCode ? { loyaltyCode } : {}),
  dailyReport: (date) => request(`/api/reports/daily?date=${encodeURIComponent(date)}`),
};
