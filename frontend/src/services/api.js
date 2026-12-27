import axios from "axios";

const api = axios.create({
  baseURL: "http://localhost:8081/api",
  timeout: 30000,
});

// Attach the login token to every request.
api.interceptors.request.use((config) => {
  const token = localStorage.getItem("notesbuddy-token");
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

export const register = (name, email, password) =>
  api.post("/auth/register", { name, email, password }).then((r) => r.data);
export const login = (email, password) =>
  api.post("/auth/login", { email, password }).then((r) => r.data);

export const getStatus = () => api.get("/status").then((r) => r.data);
export const listDocuments = () => api.get("/documents").then((r) => r.data);
export const deleteDocument = (id) => api.delete(`/documents/${id}`);
export const askQuestion = (question) =>
  api.post("/chat/ask", { question }).then((r) => r.data);

export function uploadDocument(file) {
  const form = new FormData();
  form.append("file", file);
  return api
    .post("/documents/upload", form, {
      headers: { "Content-Type": "multipart/form-data" },
    })
    .then((r) => r.data);
}
