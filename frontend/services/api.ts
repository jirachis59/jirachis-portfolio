
import axios from "axios";
import { BROWSER_API_BASE_URL } from "@/services/config";

export { BROWSER_API_BASE_URL };

export const api = axios.create({
  baseURL: BROWSER_API_BASE_URL,
  timeout: 15_000,
  withCredentials: true,
  headers: {
    "Content-Type": "application/json",
  },
});

api.interceptors.request.use((config) => {
  if (
    typeof document !== "undefined" &&
    ["post", "put", "patch", "delete"].includes(config.method ?? "")
  ) {
    const token = document.cookie
      .split("; ")
      .find((cookie) => cookie.startsWith("XSRF-TOKEN="))
      ?.slice("XSRF-TOKEN=".length);

    if (token) {
      config.headers.set("X-XSRF-TOKEN", decodeURIComponent(token));
    }
  }

  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    const message =
      error.response?.data?.message ??
      error.message ??
      "An unexpected request error occurred.";

    return Promise.reject(new Error(message));
  },
);
