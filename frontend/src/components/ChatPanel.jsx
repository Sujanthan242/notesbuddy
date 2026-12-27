import { useEffect, useRef, useState } from "react";

// Example questions from my own syllabus — click one to try it.
const EXAMPLE_QUESTIONS = [
  "What is dependency injection?",
  "Explain normalisation with an example",
  "Difference between TCP and UDP?",
  "What is a binary search tree?",
  "Explain logic gates with a truth table",
];

export default function ChatPanel({ messages, onAsk, asking, hasDocuments }) {
  const [question, setQuestion] = useState("");
  const bottomRef = useRef(null);

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: "smooth" });
  }, [messages, asking]);

  function submit(e) {
    e.preventDefault();
    if (!question.trim() || asking) return;
    onAsk(question.trim());
    setQuestion("");
  }

  return (
    <section className="flex min-h-[70vh] flex-1 flex-col rounded-2xl bg-white shadow-sm">
      <div className="flex-1 space-y-4 overflow-y-auto p-5">
        {messages.length === 0 && (
          <div className="flex h-full flex-col items-center justify-center text-center">
            <p className="text-4xl">🎓</p>
            <h2 className="mt-3 text-xl font-bold text-slate-800">Ask your lecture notes</h2>
            <p className="mt-2 max-w-md text-sm text-slate-500">
              {hasDocuments
                ? "Answers come only from your uploaded notes, with the source cited — like checking the exact page before an exam."
                : "Upload your lecture notes first — dbms-notes.pdf, networks notes, Spring notes, anything from your syllabus. Then ask away."}
            </p>
            <div className="mt-5 flex max-w-lg flex-wrap justify-center gap-2">
              {EXAMPLE_QUESTIONS.map((q) => (
                <button
                  key={q}
                  onClick={() => (hasDocuments ? onAsk(q) : setQuestion(q))}
                  className="rounded-full border border-violet-200 bg-violet-50 px-3 py-1.5 text-sm text-violet-700 transition hover:bg-violet-100"
                >
                  {q}
                </button>
              ))}
            </div>
          </div>
        )}

        {messages.map((msg, i) =>
          msg.role === "user" ? (
            <div key={i} className="flex justify-end">
              <p className="max-w-[80%] rounded-2xl rounded-br-sm bg-violet-600 px-4 py-3 text-white">
                {msg.text}
              </p>
            </div>
          ) : (
            <div key={i} className="flex justify-start">
              <div className="max-w-[85%] rounded-2xl rounded-bl-sm bg-slate-100 px-4 py-3">
                <p className="whitespace-pre-wrap text-slate-800">{msg.text}</p>
                {msg.sources?.length > 0 && (
                  <div className="mt-3 space-y-2 border-t border-slate-200 pt-3">
                    <p className="text-xs font-bold uppercase tracking-wide text-slate-500">Sources</p>
                    {msg.sources.map((s, j) => (
                      <div key={j} className="rounded-lg bg-white p-3 text-sm">
                        <p className="font-medium text-violet-700">
                          {s.documentName} · chunk {s.chunkIndex}
                          <span className="ml-2 text-xs text-slate-400">score {s.score}</span>
                        </p>
                        <p className="mt-1 line-clamp-3 text-slate-600">{s.excerpt}</p>
                      </div>
                    ))}
                  </div>
                )}
                {msg.mode && <p className="mt-2 text-xs text-slate-400">Mode: {msg.mode}</p>}
              </div>
            </div>
          )
        )}
        {asking && <p className="text-sm text-slate-500">Searching your notes...</p>}
        <div ref={bottomRef} />
      </div>

      <form onSubmit={submit} className="flex gap-2 border-t border-slate-200 p-4">
        <input
          value={question}
          onChange={(e) => setQuestion(e.target.value)}
          placeholder="e.g. Difference between TCP and UDP?"
          className="flex-1 rounded-xl border border-slate-300 px-4 py-3 outline-none focus:border-violet-500"
        />
        <button
          type="submit"
          disabled={asking || !question.trim()}
          className="rounded-xl bg-violet-600 px-5 py-3 font-semibold text-white transition hover:bg-violet-700 disabled:opacity-50"
        >
          {asking ? "..." : "Ask"}
        </button>
      </form>
    </section>
  );
}
