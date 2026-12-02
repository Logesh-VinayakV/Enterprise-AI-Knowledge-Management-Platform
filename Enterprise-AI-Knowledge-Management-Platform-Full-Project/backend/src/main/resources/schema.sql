CREATE EXTENSION IF NOT EXISTS vector;
CREATE TABLE IF NOT EXISTS knowledge_documents (
 id BIGSERIAL PRIMARY KEY,
 filename TEXT NOT NULL,
 content TEXT NOT NULL,
 created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE TABLE IF NOT EXISTS knowledge_chunks (
 id BIGSERIAL PRIMARY KEY,
 document_id BIGINT NOT NULL REFERENCES knowledge_documents(id) ON DELETE CASCADE,
 chunk_text TEXT NOT NULL,
 embedding vector(1536),
 created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS knowledge_chunks_embedding_idx
 ON knowledge_chunks USING ivfflat (embedding vector_cosine_ops) WITH (lists = 100);
