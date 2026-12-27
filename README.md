# NotesBuddy — Ask Your Lecture Notes (Spring Boot + React)

> I built this for my own revision: upload lecture notes (PDF or text) — DBMS,
> networks, DSA, Spring, whatever is in the syllabus — ask a question, and get an
> answer from those notes only, with the source cited. No guessing from the internet.

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4-brightgreen)
![React](https://img.shields.io/badge/React-19-blue)
![Tailwind CSS](https://img.shields.io/badge/Tailwind%20CSS-4-38bdf8)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-pgvector--ready-336791)
![RAG](https://img.shields.io/badge/AI-RAG%20%2B%20Embeddings-purple)
![Auth](https://img.shields.io/badge/Auth-Spring%20Security%20%2B%20JWT-red)

## Key Features

- **Accounts + security** — register/login with Spring Security + JWT (BCrypt passwords); every user sees only their own documents; rate-limited auth/chat, strict CORS, security headers, upload type/size checks
- **Document upload** — PDF and text notes, drag & drop, text extracted with Apache PDFBox
- **Chunking + embeddings** — notes split into overlapping chunks, each embedded and stored
- **Semantic retrieval** — questions are embedded and ranked against chunks by cosine similarity
- **Cited answers** — every answer shows its sources (document name, chunk number, excerpt, score)
- **Provider abstraction** — set `GEMINI_API_KEY` for generated answers; without a key the app
  still works in **extractive mode**, answering directly from the best-matching passage
- **Document management** — list indexed documents with chunk counts, delete anytime
- **Syllabus examples** — sample notes in `sample-notes/` (DBMS, networks, Spring, DSA) and example question chips in the UI
- **Responsive UI** — clean React + Tailwind chat interface that works on mobile and desktop

## Tech Stack

| Layer    | Technology |
|----------|------------|
| Backend  | Java 21, Spring Boot 3.4, Spring Web, Spring Data JPA |
| Auth | Spring Security, JWT (HS256), BCrypt |
| AI / RAG | Local hashing embeddings (no paid key needed), Gemini via REST when `GEMINI_API_KEY` is set |
| PDF      | Apache PDFBox |
| Database | H2 file DB for local dev, PostgreSQL profile included (pgvector-ready design) |
| Frontend | React 19, Vite, Tailwind CSS 4, Axios |

## Architecture

```mermaid
flowchart LR
    U[Student] -->|upload PDF/txt| FE[React + Tailwind UI]
    FE -->|REST| API[Spring Boot API]
    API --> DOC[DocumentService<br/>extract + chunk]
    DOC --> EMB[EmbeddingService]
    EMB --> DB[(H2 / PostgreSQL<br/>chunks + embeddings)]
    U -->|ask question| FE
    API --> CHAT[ChatService<br/>embed + cosine ranking]
    CHAT --> DB
    CHAT --> AI[AiAnswerService<br/>Gemini or extractive fallback]
    AI -->|answer + citations| FE
```

**How RAG works here:** upload → extract text → split into overlapping chunks → embed each
chunk → store. Ask → embed the question → rank chunks by cosine similarity → send the top
chunks as context to the answer service → return the answer with source citations.

## Screenshots

| Home | Cited Answer |
|------|--------------|
| ![Home](docs/screenshots/home.png) | ![Chat answer with sources](docs/screenshots/chat-answer.png) |

## How to Run

Backend (API on http://localhost:8081):

```bash
cd backend
JWT_SECRET=<long-random-secret> ./mvnw spring-boot:run
```

(`JWT_SECRET` has a local-dev default; always set a real one in production.
Then open the frontend, register an account, and upload your notes.)

Optional — enable Gemini-generated answers:

```bash
GEMINI_API_KEY=your_key ./mvnw spring-boot:run
```

Frontend (UI on http://localhost:5173):

```bash
cd frontend
npm install
npm run dev
```

PostgreSQL instead of H2:

```bash
cd backend
DB_PASSWORD=your_password ./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres
```

Tests:

```bash
cd backend && ./mvnw test
cd frontend && npm run build
```

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Create account, returns JWT |
| POST | `/api/auth/login` | Log in, returns JWT |
| POST | `/api/documents/upload` | Upload a PDF/text document (multipart `file`) |
| GET | `/api/documents` | List indexed documents |
| DELETE | `/api/documents/{id}` | Delete a document and its chunks |
| POST | `/api/chat/ask` | Ask a question, returns answer + cited sources |
| GET | `/api/status` | AI mode, your document and chunk counts |

All `/api/documents`, `/api/chat` and `/api/status` endpoints need `Authorization: Bearer <token>`.

Example:

```bash
TOKEN=$(curl -s -X POST http://localhost:8081/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Sujay","email":"sujay@example.com","password":"notes123"}' | python3 -c "import sys,json;print(json.load(sys.stdin)['token'])")
curl -H "Authorization: Bearer $TOKEN" -F "file=@sample-notes/dbms-notes.txt" http://localhost:8081/api/documents/upload
curl -X POST http://localhost:8081/api/chat/ask \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"question":"Explain normalisation with an example"}'
```

## Project Structure

```
rag-chatbot/
├── backend/                 Spring Boot API (Java 21, Maven)
│   └── src/main/java/com/sujanthan/notesbuddy/
│       ├── controller/      REST endpoints
│       ├── service/         document, embedding, chat, AI provider logic
│       ├── repository/      Spring Data JPA repositories
│       ├── model/           AppUser, StudyDocument, DocumentChunk entities
│       ├── dto/             request/response records
│       ├── security/        JWT filter, token utility, rate limiting
│       └── config/          Spring Security + CORS configuration
├── sample-notes/            my syllabus sample notes to try it quickly
└── frontend/                React + Tailwind UI (Vite)
    └── src/
        ├── components/      DocumentPanel, ChatPanel
        ├── pages/           AuthPage (register / login)
        └── services/        API client
```

## What I Learned

Mapped to the Telusko Java + Spring Boot course, Section 25 (Spring AI):

- **RAG pipeline** — why LLMs need retrieval: grounding answers in your own documents
  instead of relying on the model's memory
- **Embeddings & vector search** — turning text into vectors and ranking by cosine
  similarity, the same idea behind pgvector / Redis vector store in the course
- **Chunking strategy** — overlapping chunks so answers near a boundary are not lost
- **Provider abstraction** — designing the AI layer so Gemini, OpenAI, or a local
  fallback can be swapped without touching controllers or services
- **Spring Security** — stateless JWT auth, BCrypt, and per-user data isolation
- **Graceful degradation** — the app keeps working with no API key at all, which
  matters for student budgets and free-tier limits

## Design Decisions

- **Security first** — Spring Security + JWT (same pattern as my JobPortal LK),
  BCrypt passwords, per-user document isolation, rate limiting on auth/chat,
  strict CORS, security headers, and upload type/size validation. Secrets come
  from environment variables (`JWT_SECRET`, `GEMINI_API_KEY`), never from code.
- **Local embeddings by default** — a hashing embedding keeps the project runnable
  anywhere for free; `EmbeddingService` is the single swap point for a provider model.
- **pgvector-ready** — embeddings are stored per chunk, so moving retrieval into
  PostgreSQL with a `vector` column and an index is a contained change.

## Future Improvements

- pgvector similarity search inside PostgreSQL
- Provider embeddings (Gemini/OpenAI) behind the same `EmbeddingService` interface
- Chat history per document, follow-up questions with memory
- Refresh tokens and email verification
- Docker deployment

## Author

**Ramesh Sujanthan** — BICT Software, South Eastern University of Sri Lanka

- GitHub: [Sujanthan242](https://github.com/Sujanthan242)
- LinkedIn: [ramesh-sujanthan](https://www.linkedin.com/in/ramesh-sujanthan)
