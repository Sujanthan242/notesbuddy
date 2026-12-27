import { useState } from "react";
import { login, register } from "../services/api.js";

export default function AuthPage({ onAuth }) {
  const [mode, setMode] = useState("login");
  const [name, setName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  async function submit(e) {
    e.preventDefault();
    setBusy(true);
    setError("");
    try {
      const result = mode === "register"
        ? await register(name, email, password)
        : await login(email, password);
      onAuth(result);
    } catch (err) {
      setError(err.response?.data?.error || "Something went wrong. Is the backend running?");
    } finally {
      setBusy(false);
    }
  }

  const input = "w-full rounded-xl border border-slate-300 px-4 py-3 outline-none focus:border-violet-500";

  return (
    <div className="mx-auto flex min-h-screen max-w-md flex-col justify-center px-4">
      <h1 className="text-center text-4xl font-extrabold text-slate-900">
        Notes<span className="text-violet-600">Buddy</span>
      </h1>
      <p className="mt-2 text-center text-sm text-slate-500">
        Your lecture notes, your questions — only you can see your documents.
      </p>
      <form onSubmit={submit} className="mt-8 space-y-3 rounded-2xl bg-white p-6 shadow-sm">
        <h2 className="text-lg font-bold text-slate-800">
          {mode === "register" ? "Create your account" : "Welcome back"}
        </h2>
        {error && <p className="rounded-xl bg-red-50 px-4 py-3 text-sm font-medium text-red-700">{error}</p>}
        {mode === "register" && (
          <input className={input} placeholder="Your name" value={name}
            onChange={(e) => setName(e.target.value)} required maxLength={60} />
        )}
        <input className={input} type="email" placeholder="Email" value={email}
          onChange={(e) => setEmail(e.target.value)} required />
        <input className={input} type="password" placeholder="Password (8+ chars, letter + number)"
          value={password} onChange={(e) => setPassword(e.target.value)} required />
        <button disabled={busy}
          className="w-full rounded-xl bg-violet-600 px-5 py-3 font-semibold text-white transition hover:bg-violet-700 disabled:opacity-50">
          {busy ? "Please wait..." : mode === "register" ? "Register" : "Log in"}
        </button>
        <button type="button"
          onClick={() => { setMode(mode === "register" ? "login" : "register"); setError(""); }}
          className="w-full text-sm font-medium text-violet-700 hover:underline">
          {mode === "register" ? "Already have an account? Log in" : "New here? Create an account"}
        </button>
      </form>
    </div>
  );
}
