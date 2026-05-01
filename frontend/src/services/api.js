import axios from "axios";

const api = axios.create({
  baseURL: "http://127.0.0.1:8080/api"
});

const storedToken = localStorage.getItem("token");
if (storedToken) {
  api.defaults.headers.common.Authorization = `Bearer ${storedToken}`;
}

export async function login(email, password) {
  const { data } = await api.post("/auth/login", { email, password });
  localStorage.setItem("token", data.token);
  api.defaults.headers.common.Authorization = `Bearer ${data.token}`;
  localStorage.setItem("currentUser", JSON.stringify(data));
  return data;
}

export function logout() {
  localStorage.removeItem("token");
  localStorage.removeItem("currentUser");
  delete api.defaults.headers.common.Authorization;
}

export function getStoredUser() {
  const raw = localStorage.getItem("currentUser");
  return raw ? JSON.parse(raw) : null;
}

export async function getDashboard() {
  const { data } = await api.get("/dashboard");
  return data;
}

export async function getAssets() {
  const { data } = await api.get("/assets");
  return data;
}

export async function getMyAssets() {
  const { data } = await api.get("/assets/mine");
  return data;
}

export async function createAsset(payload) {
  const { data } = await api.post("/assets", payload);
  return data;
}

export async function updateAsset(assetId, payload) {
  const { data } = await api.put(`/assets/${assetId}`, payload);
  return data;
}

export async function getBookings() {
  const { data } = await api.get("/bookings");
  return data;
}

export async function getOwnerBookings() {
  const { data } = await api.get("/bookings/owner");
  return data;
}

export async function createBooking(assetId, startDate, endDate) {
  const { data } = await api.post("/bookings", {
    assetId,
    startDate,
    endDate
  });
  return data;
}

export async function getAvailability(assetId) {
  const { data } = await api.get(`/bookings/availability/${assetId}`);
  return data;
}

export async function getAssetReviews(assetId) {
  const { data } = await api.get(`/reviews/assets/${assetId}`);
  return data;
}
