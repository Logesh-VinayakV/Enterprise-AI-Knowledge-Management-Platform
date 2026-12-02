# Enterprise AI Knowledge Management Platform

A Java full-stack RAG application: upload organizational documents, split them into chunks, create embeddings, store them in PostgreSQL + pgvector, retrieve relevant passages, and answer questions with source labels.

## Architecture
- Frontend: React + Vite
- Backend: Java 17 + Spring Boot REST API
- Document parsing: Apache Tika (PDF, DOC/DOCX, TXT, Markdown where supported)
- RAG: chunking → embedding API → pgvector cosine retrieval → LLM answer
- Database: PostgreSQL 16 with pgvector
- Model provider: OpenAI-compatible `/embeddings` and `/chat/completions` endpoints

## Requirements
JDK 17, Maven 3.9+, Node.js 20+, Docker Desktop, and an API key for an OpenAI-compatible model provider.

## Setup (Windows PowerShell)
1. Start PostgreSQL from the project root:
   ```powershell
   docker compose up -d
   ```
2. Set environment variables in the PowerShell terminal that will run the backend:
   ```powershell
   $env:OPENAI_API_KEY="your_api_key"
   $env:DATABASE_URL="jdbc:postgresql://localhost:5432/knowledge_db"
   $env:DATABASE_USER="knowledge"
   $env:DATABASE_PASSWORD="knowledge_dev_password"
   $env:OPENAI_BASE_URL="https://api.openai.com/v1"
   $env:CHAT_MODEL="gpt-4o-mini"
   $env:EMBEDDING_MODEL="text-embedding-3-small"
   ```
   `.env.example` is a reference template; Spring Boot does not automatically load a plain `.env` file.
3. Backend:
   ```powershell
   cd backend
   mvn spring-boot:run
   ```
4. Frontend (new terminal):
   ```powershell
   cd frontend
   npm install
   npm run dev
   ```
5. Open http://localhost:5173

## API
- `GET /api/health`
- `GET /api/documents`
- `POST /api/documents` multipart field `file`
- `POST /api/ask` JSON `{"question":"..."}`

## Notes and limitations
- The database schema fixes vector dimensions at 1536 to match `text-embedding-3-small`. If you choose another embedding model/dimension, update `schema.sql` and the provider configuration consistently.
- Initial schema runs when the backend starts. The PostgreSQL container must be ready first.
- This starter does not implement user accounts, document-level authorization, malware scanning, encryption-at-rest configuration, deletion UI, or production audit controls. Do not upload confidential data or deploy publicly without adding these.
- AI API calls require a valid key and may incur provider charges. This project has not been run or integration-tested in your local environment.
