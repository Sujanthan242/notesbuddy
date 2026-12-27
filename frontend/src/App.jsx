import { useEffect, useState } from "react";
import DocumentPanel from "./components/DocumentPanel.jsx";
import ChatPanel from "./components/ChatPanel.jsx";
import AuthPage from "./pages/AuthPage.jsx";
import {
  askQuestion,
  deleteDocument,
  getStatus,
  listDocuments,
  uploadDocument,
} from "./services/api.js";

export default function App() {
  const [user, setUser] = useState(() => {
    const saved = localStorage.getItem("notesbuddy-user");
    return saved ? JSON.parse(saved) : null;
  });
  const [documents, setDocuments] = useState([]);
  const [messages, setMessages] = useState([]);
  const [status, setStatus] = useState(null);
  const [uploading, setUploading] = useState(false);
  const [asking, setAsking] = useState(false);
  const [error, setError] = useState("");

  async function refresh() {
    try {
      const [docs, st] = await Promise.all([listDocuments(), getStatus()]);
      setDocuments(docs);
      setStatus(st);
      setError("");
    } catch (e) {
      if (e.response?.status === 401) { handleLogout(); return; }
      setError("Cannot reach the backend. Is Spring Boot running on port 8081?");
    }
  }

  useEffect(() => { if (user) refresh(); }, [user]);

  function handleAuth(result) {
    localStorage.setItem("notesbuddy-token", result.token);
    localStorage.setItem("notesbuddy-user", JSON.stringify({ name: result.name, email: result.email }));
    setUser({ name: result.name, email: result.email });
  }

  function handleLogout() {
    localStorage.removeItem("notesbuddy-token");
    localStorage.removeItem("notesbuddy-user");
    setUser(null);
    setDocuments([]);
    setMessages([]);
    setStatus(null);
  }

  if (!user) return <AuthPage onAuth={handleAuth} />;

  async function handleUpload(file) {
    setUploading(true);
    setError("");
    try {
      await uploadDocument(file);
      await refresh();
    } catch (e) {
      setError(e.response?.data?.error || "Upload failed. Please try a PDF or text file.");
    } finally {
      setUploading(false);
    }
  }

  async function handleDelete(id) {
    await deleteDocument(id);
    refresh();
  }

  async function handleAsk(question) {
    setMessages((m) => [...m, { role: "user", text: question }]);
    setAsking(true);
    try {
      const result = await askQuestion(question);
      setMessages((m) => [
        ...m,
        { role: "assistant", text: result.answer, sources: result.sources, mode: result.mode },
      ]);
    } catch {
      setMessages((m) => [
        ...m,
        { role: "assistant", text: "Something went wrong. Check the backend is running and try again." },
      ]);
    } finally {
      setAsking(false);
    }
  }

  return (
    <div className="mx-auto min-h-screen max-w-6xl px-4 py-6">
      <header className="mb-6 flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-3xl font-extrabold text-slate-900">
            Notes<span className="text-violet-600">Buddy</span>
          </h1>
          <p className="text-sm text-slate-500">
            Upload your lecture notes, ask questions, get answers from your own syllabus
          </p>
        </div>
        <div className="flex items-center gap-2">
          {status && (
            <span className="rounded-full bg-violet-100 px-4 py-2 text-sm font-medium text-violet-800">
              AI mode: {status.aiMode} · {status.chunkCount} {status.chunkCount === 1 ? 'chunk' : 'chunks'} indexed
            </span>
          )}
          <span className="text-sm font-medium text-slate-600">Hi, {user.name}</span>
          <button onClick={handleLogout}
            className="rounded-full border border-slate-300 bg-white px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50">
            Log out
          </button>
        </div>
      </header>

      {error && (
        <p className="mb-4 rounded-xl bg-red-50 px-4 py-3 text-sm font-medium text-red-700">{error}</p>
      )}

      <main className="flex flex-col gap-6 lg:flex-row">
        <DocumentPanel
          documents={documents}
          onUpload={handleUpload}
          onDelete={handleDelete}
          uploading={uploading}
        />
        <ChatPanel
          messages={messages}
          onAsk={handleAsk}
          asking={asking}
          hasDocuments={documents.length > 0}
        />
      </main>
    </div>
  );
}
