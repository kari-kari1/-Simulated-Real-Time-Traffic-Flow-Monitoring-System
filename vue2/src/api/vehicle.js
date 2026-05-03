import axios from "axios";

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || "/api",
  timeout: 8000,
});

export async function getVehicleList() {
  const res = await api.get("/cars");
  return Array.isArray(res.data) ? res.data : [];
}

export async function getVehicleHistory(carId, limit = 500) {
  const res = await api.get("/cars/history", {
    params: { carId, limit },
  });
  return Array.isArray(res.data) ? res.data : [];
}
