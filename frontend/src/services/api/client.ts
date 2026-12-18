import axios from "axios";

export const apiClient = axios.create({
  baseURL: "/api/v1",
  headers: { "Content-Type": "application/json" }
});

const credentials = localStorage.getItem("platformCredentials");
if (credentials) {
  apiClient.defaults.auth = JSON.parse(credentials);
}
