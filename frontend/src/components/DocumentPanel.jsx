import { useRef, useState } from "react";

export default function DocumentPanel({ documents, onUpload, onDelete, uploading }) {
  const fileInput = useRef(null);
  const [dragging, setDragging] = useState(false);

  function handleFiles(files) {
    if (files && files[0]) onUpload(files[0]);
  }

  return (
    <aside className="w-full shrink-0 lg:w-80">
      <div
        onDragOver={(e) => { e.preventDefault(); setDragging(true); }}
        onDragLeave={() => setDragging(false)}
        onDrop={(e) => { e.preventDefault(); setDragging(false); handleFiles(e.dataTransfer.files); }}
        onClick={() => fileInput.current.click()}
        className={`cursor-pointer rounded-2xl border-2 border-dashed p-6 text-center transition ${
          dragging ? "border-violet-500 bg-violet-50" : "border-slate-300 bg-white hover:border-violet-400"
        }`}
      >
        <p className="text-3xl">📄</p>
        <p className="mt-2 font-semibold text-slate-800">
          {uploading ? "Reading your notes..." : "Upload lecture notes"}
        </p>
        <p className="mt-1 text-sm text-slate-500">PDF or text — e.g. dbms-notes.pdf, networks-lecture-05.pdf</p>
        <input
          ref={fileInput}
          type="file"
          accept=".pdf,.txt,.md"
          className="hidden"
          onChange={(e) => handleFiles(e.target.files)}
        />
      </div>

      <h2 className="mt-6 text-sm font-bold uppercase tracking-wide text-slate-500">
        Your documents ({documents.length})
      </h2>
      <div className="mt-3 space-y-2">
        {documents.length === 0 && (
          <p className="rounded-xl bg-white p-4 text-sm text-slate-500">
            No notes yet. Upload something from your syllabus — DBMS, networks, DSA, Spring — and start asking.
          </p>
        )}
        {documents.map((doc) => (
          <div key={doc.id} className="flex items-center gap-3 rounded-xl bg-white p-3 shadow-sm">
            <span className="rounded-lg bg-violet-100 px-2 py-1 text-xs font-bold text-violet-700">
              {doc.fileType}
            </span>
            <div className="min-w-0 flex-1">
              <p className="truncate text-sm font-medium text-slate-800">{doc.fileName}</p>
              <p className="text-xs text-slate-500">{doc.chunkCount} {doc.chunkCount === 1 ? 'chunk' : 'chunks'} indexed</p>
            </div>
            <button
              onClick={() => onDelete(doc.id)}
              className="rounded-lg px-2 py-1 text-sm text-red-500 hover:bg-red-50"
              title="Delete document"
            >
              ✕
            </button>
          </div>
        ))}
      </div>
    </aside>
  );
}
