-- Enable pgvector extension
CREATE EXTENSION IF NOT EXISTS vector;

-- Create vector index table for storing analysis vectors
CREATE TABLE IF NOT EXISTS analysis_vectors (
    id BIGSERIAL PRIMARY KEY,
    stock_code VARCHAR(20) NOT NULL,
    analysis_type VARCHAR(50) NOT NULL,
    summary TEXT,
    embedding VECTOR(1536),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create index for vector similarity search
CREATE INDEX IF NOT EXISTS idx_analysis_vectors_embedding
ON analysis_vectors
USING ivfflat (embedding vector_cosine_ops)
WITH (lists = 100);

-- Create index for stock code lookup
CREATE INDEX IF NOT EXISTS idx_analysis_vectors_stock_code
ON analysis_vectors(stock_code);

-- Create index for time-based queries
CREATE INDEX IF NOT EXISTS idx_analysis_vectors_created_at
ON analysis_vectors(created_at DESC);

-- Create function to update timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Create trigger for auto-updating updated_at
DROP TRIGGER IF EXISTS update_analysis_vectors_updated_at ON analysis_vectors;
CREATE TRIGGER update_analysis_vectors_updated_at
    BEFORE UPDATE ON analysis_vectors
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- Grant permissions
GRANT ALL PRIVILEGES ON TABLE analysis_vectors TO stockuser;
GRANT USAGE, SELECT ON SEQUENCE analysis_vectors_id_seq TO stockuser;

-- Create vector search function
CREATE OR REPLACE FUNCTION search_similar_analysis(
    query_embedding VECTOR(1536),
    match_stock_code VARCHAR(20) DEFAULT NULL,
    top_k INTEGER DEFAULT 5
)
RETURNS TABLE(
    id BIGINT,
    stock_code VARCHAR(20),
    analysis_type VARCHAR(50),
    summary TEXT,
    similarity FLOAT
) AS $$
BEGIN
    RETURN QUERY
    SELECT
        av.id,
        av.stock_code,
        av.analysis_type,
        av.summary,
        1 - (av.embedding <=> query_embedding) AS similarity
    FROM analysis_vectors av
    WHERE match_stock_code IS NULL OR av.stock_code = match_stock_code
    ORDER BY av.embedding <=> query_embedding
    LIMIT top_k;
END;
$$ LANGUAGE plpgsql;

-- Grant execute permission
GRANT EXECUTE ON FUNCTION search_similar_analysis TO stockuser;
